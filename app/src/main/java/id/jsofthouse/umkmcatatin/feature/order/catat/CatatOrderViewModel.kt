package id.jsofthouse.umkmcatatin.feature.order.catat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import id.jsofthouse.umkmcatatin.data.local.entity.OrderChannel
import id.jsofthouse.umkmcatatin.data.repository.CustomerRepository
import id.jsofthouse.umkmcatatin.data.repository.NewOrderItemInput
import id.jsofthouse.umkmcatatin.data.repository.NewOrderRequest
import id.jsofthouse.umkmcatatin.data.repository.OrderRepository
import id.jsofthouse.umkmcatatin.data.repository.MenuRepository
import id.jsofthouse.umkmcatatin.domain.model.MatchStatus
import id.jsofthouse.umkmcatatin.domain.model.MenuItem
import id.jsofthouse.umkmcatatin.domain.model.ParsedOrderDraft
import id.jsofthouse.umkmcatatin.domain.usecase.ParseWaOrderUseCase
import id.jsofthouse.umkmcatatin.domain.usecase.parsing.MenuMatchContext
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private data class ManualSectionState(
    val customerName: String,
    val catalogEntries: List<ManualCatalogEntry>,
    val cartEntries: List<ManualCatalogEntry>,
    val catalog: List<MenuItem>
)

@HiltViewModel
class CatatOrderViewModel @Inject constructor(
    private val menuRepository: MenuRepository,
    private val customerRepository: CustomerRepository,
    private val orderRepository: OrderRepository,
    private val parseWaOrderUseCase: ParseWaOrderUseCase
) : ViewModel() {

    private val catalog = menuRepository.observeCatalog()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val menuMatchContext = menuRepository.observeMatchContext()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), MenuMatchContext(emptyList(), emptyMap(), emptySet()))

    private val mode = MutableStateFlow(CatatMode.WA)
    private val waText = MutableStateFlow("")
    private val parsedPreview = MutableStateFlow<ParsedOrderDraft?>(null)
    private val manualCustomer = MutableStateFlow("")
    private val manualQtyByMenuId = MutableStateFlow<Map<Long, Int>>(emptyMap())
    private val toast = MutableStateFlow<String?>(null)
    private var toastJob: Job? = null

    private val orderSavedChannel = Channel<Unit>(Channel.BUFFERED)
    val orderSaved: Flow<Unit> = orderSavedChannel.receiveAsFlow()

    private val manualSection = combine(catalog, manualCustomer, manualQtyByMenuId) { cat, name, qtyMap ->
        val entries = cat.map { item -> ManualCatalogEntry(item, qtyMap[item.id] ?: 0) }
        val cartEntries = entries.filter { it.qty > 0 }
        ManualSectionState(name, entries, cartEntries, cat)
    }

    val uiState = combine(mode, waText, parsedPreview, manualSection, toast) { m, text, preview, manual, toastMsg ->
        CatatUiState(
            mode = m,
            waText = text,
            parsedPreview = preview,
            parsedHasUnresolved = preview?.items?.any { it.matchStatus != MatchStatus.AUTO } ?: false,
            catalogForPicker = manual.catalog,
            manualCustomer = manual.customerName,
            manualCatalog = manual.catalogEntries,
            manualCartCount = manual.cartEntries.sumOf { it.qty },
            manualCartTotal = manual.cartEntries.sumOf { it.qty * it.menuItem.price },
            toast = toastMsg
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), CatatUiState())

    fun setMode(newMode: CatatMode) {
        mode.value = newMode
    }

    fun onWaTextChange(text: String) {
        waText.value = text
    }

    fun processWa() {
        val text = waText.value.trim()
        if (text.isEmpty()) {
            showToast("Tempel dulu teks pesanan WhatsApp-nya")
            return
        }
        val draft = parseWaOrderUseCase.execute(text, menuMatchContext.value)
        if (draft.items.isEmpty()) {
            showToast("Menu tidak dikenali, coba format lain")
            return
        }
        parsedPreview.value = draft
    }

    fun discardParsed() {
        parsedPreview.value = null
        waText.value = ""
    }

    fun onParsedNameChange(name: String) {
        parsedPreview.update { it?.copy(customerName = name) }
    }

    fun adjustParsedQty(index: Int, delta: Int) {
        parsedPreview.update { draft ->
            draft?.copy(items = draft.items.mapIndexed { i, item ->
                if (i == index) item.copy(qty = (item.qty + delta).coerceAtLeast(1)) else item
            })
        }
    }

    /** User terima saran CONFIRM apa adanya — tanpa Unknown Item Learning (bukan override). */
    fun confirmParsedItem(index: Int) {
        parsedPreview.update { draft ->
            draft?.copy(items = draft.items.mapIndexed { i, item ->
                if (i == index) item.copy(matchStatus = MatchStatus.AUTO) else item
            })
        }
    }

    /**
     * User pilih/ganti menu manual buat item CONFIRM/UNKNOWN. Kalau item awalnya UNKNOWN (belum ada
     * saran), atau CONFIRM tapi user ganti ke menu lain dari yang disarankan, catat sebagai
     * Unknown Item Learning (alias baru isAutoLearned=true) — lihat docs/PARSING_ENGINE.md.
     */
    fun resolveParsedItem(index: Int, chosen: MenuItem) {
        val current = parsedPreview.value?.items?.getOrNull(index) ?: return
        val shouldLearn = current.matchStatus != MatchStatus.AUTO && current.menuItemId != chosen.id
        parsedPreview.update { draft ->
            draft?.copy(items = draft.items.mapIndexed { i, item ->
                if (i == index) {
                    item.copy(
                        menuItemId = chosen.id,
                        name = chosen.name,
                        price = chosen.price,
                        matchStatus = MatchStatus.AUTO,
                        confidence = 1.0
                    )
                } else item
            })
        }
        if (shouldLearn) {
            viewModelScope.launch { menuRepository.recordUnknownItemAlias(chosen.id, current.matchedText) }
        }
    }

    fun saveParsedOrder() {
        val draft = parsedPreview.value ?: return
        if (draft.items.any { it.matchStatus != MatchStatus.AUTO }) {
            showToast("Ada item yang belum ditentukan menunya")
            return
        }
        viewModelScope.launch {
            val customerId = customerRepository.findOrCreateByName(draft.customerName)
            orderRepository.saveOrder(
                NewOrderRequest(
                    customerName = draft.customerName,
                    channel = OrderChannel.WA_CHAT,
                    items = draft.items.mapNotNull { item ->
                        val menuItemId = item.menuItemId ?: return@mapNotNull null
                        NewOrderItemInput(menuItemId, item.name, item.price, item.qty)
                    },
                    rawWaText = waText.value
                ),
                customerId = customerId
            )
            parsedPreview.value = null
            waText.value = ""
            showToast("Pesanan dari WhatsApp berhasil disimpan")
            orderSavedChannel.trySend(Unit)
        }
    }

    fun onManualCustomerChange(name: String) {
        manualCustomer.value = name
    }

    fun incManual(menuItemId: Long) {
        manualQtyByMenuId.update { it + (menuItemId to ((it[menuItemId] ?: 0) + 1)) }
    }

    fun decManual(menuItemId: Long) {
        manualQtyByMenuId.update { current ->
            val qty = (current[menuItemId] ?: 0) - 1
            if (qty <= 0) current - menuItemId else current + (menuItemId to qty)
        }
    }

    fun saveManualOrder() {
        val name = manualCustomer.value.trim()
        if (name.isEmpty()) {
            showToast("Isi nama pelanggan dulu")
            return
        }
        val qtyMap = manualQtyByMenuId.value
        val items = catalog.value.filter { (qtyMap[it.id] ?: 0) > 0 }
        if (items.isEmpty()) {
            showToast("Tambah menu dulu")
            return
        }
        viewModelScope.launch {
            val customerId = customerRepository.findOrCreateByName(name)
            orderRepository.saveOrder(
                NewOrderRequest(
                    customerName = name,
                    channel = OrderChannel.LANGSUNG,
                    items = items.map { NewOrderItemInput(it.id, it.name, it.price, qtyMap.getValue(it.id)) }
                ),
                customerId = customerId
            )
            manualCustomer.value = ""
            manualQtyByMenuId.value = emptyMap()
            showToast("Pesanan manual berhasil disimpan")
            orderSavedChannel.trySend(Unit)
        }
    }

    private fun showToast(message: String) {
        toastJob?.cancel()
        toast.value = message
        toastJob = viewModelScope.launch {
            delay(2200)
            toast.value = null
        }
    }
}
