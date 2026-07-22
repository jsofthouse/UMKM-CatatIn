package id.jsofthouse.umkmcatatin.feature.settings.mastermenu

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import id.jsofthouse.umkmcatatin.data.local.entity.MenuItemStatus
import id.jsofthouse.umkmcatatin.data.repository.MenuRepository
import id.jsofthouse.umkmcatatin.domain.model.MenuCategory
import id.jsofthouse.umkmcatatin.domain.model.MenuItemAlias
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private const val NEW_MENU_SENTINEL = -1L

private data class BaseFormFields(
    val name: String,
    val price: String,
    val categoryId: Long?,
    val status: MenuItemStatus,
    val sortOrder: String
)

private data class FormFieldsState(
    val base: BaseFormFields,
    val menuItemId: Long?
)

private data class SideDataState(
    val categories: List<MenuCategory>,
    val aliases: List<MenuItemAlias>,
    val newAliasText: String,
    val toast: String?
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class MenuEditViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val menuRepository: MenuRepository
) : ViewModel() {

    private val menuItemIdFlow = MutableStateFlow(
        savedStateHandle.get<Long>("menuItemId")?.takeIf { it != NEW_MENU_SENTINEL }
    )

    private val name = MutableStateFlow("")
    private val price = MutableStateFlow("")
    private val categoryId = MutableStateFlow<Long?>(null)
    private val status = MutableStateFlow(MenuItemStatus.ACTIVE)
    private val sortOrder = MutableStateFlow("0")
    private val newAliasText = MutableStateFlow("")
    private val toast = MutableStateFlow<String?>(null)
    private var toastJob: Job? = null

    private val aliases = menuItemIdFlow.flatMapLatest { id ->
        if (id != null) menuRepository.observeAliases(id) else flowOf(emptyList())
    }

    private val baseFormFields = combine(name, price, categoryId, status, sortOrder) { n, p, cat, st, so ->
        BaseFormFields(n, p, cat, st, so)
    }

    private val formFields = combine(baseFormFields, menuItemIdFlow) { base, id -> FormFieldsState(base, id) }

    private val sideData = combine(
        menuRepository.observeCategories(),
        aliases,
        newAliasText,
        toast
    ) { categories, aliasList, aliasText, toastMsg -> SideDataState(categories, aliasList, aliasText, toastMsg) }

    val uiState = combine(formFields, sideData) { form, side ->
        MenuEditUiState(
            canManageAliases = form.menuItemId != null,
            name = form.base.name,
            price = form.base.price,
            categoryId = form.base.categoryId,
            categories = side.categories,
            status = form.base.status,
            sortOrder = form.base.sortOrder,
            aliases = side.aliases,
            newAliasText = side.newAliasText,
            toast = side.toast
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), MenuEditUiState())

    init {
        menuItemIdFlow.value?.let { id ->
            viewModelScope.launch {
                menuRepository.getMenuItem(id)?.let { item ->
                    name.value = item.name
                    price.value = item.price.toString()
                    categoryId.value = item.categoryId
                    status.value = item.status
                    sortOrder.value = item.sortOrder.toString()
                }
            }
        }
    }

    fun onNameChange(value: String) {
        name.value = value
    }

    fun onPriceChange(value: String) {
        price.value = value.filter { it.isDigit() }
    }

    fun onCategoryChange(id: Long?) {
        categoryId.value = id
    }

    fun onStatusChange(value: MenuItemStatus) {
        status.value = value
    }

    fun onSortOrderChange(value: String) {
        sortOrder.value = value.filter { it.isDigit() }
    }

    fun addCategoryInline(categoryName: String) {
        val trimmed = categoryName.trim()
        if (trimmed.isBlank()) return
        viewModelScope.launch {
            val id = menuRepository.createCategory(trimmed)
            categoryId.value = id
        }
    }

    fun onNewAliasTextChange(value: String) {
        newAliasText.value = value
    }

    fun addAlias() {
        val id = menuItemIdFlow.value ?: return
        val text = newAliasText.value.trim()
        if (text.isBlank()) return
        viewModelScope.launch {
            menuRepository.addAlias(id, text)
            newAliasText.value = ""
        }
    }

    fun deleteAlias(alias: MenuItemAlias) {
        viewModelScope.launch { menuRepository.deleteAlias(alias) }
    }

    fun save() {
        val trimmedName = name.value.trim()
        if (trimmedName.isBlank()) {
            showToast("Nama menu tidak boleh kosong")
            return
        }
        val priceValue = price.value.toLongOrNull() ?: 0L
        if (priceValue <= 0) {
            showToast("Harga harus lebih dari 0")
            return
        }
        val sortOrderValue = sortOrder.value.toIntOrNull() ?: 0

        viewModelScope.launch {
            val currentId = menuItemIdFlow.value
            if (currentId == null) {
                val newId = menuRepository.createMenuItem(trimmedName, priceValue, categoryId.value, sortOrderValue)
                menuItemIdFlow.value = newId
                showToast("Menu tersimpan — tambahkan alias di bawah kalau perlu")
            } else {
                menuRepository.updateMenuItem(currentId, trimmedName, priceValue, categoryId.value, status.value, sortOrderValue)
                showToast("Perubahan tersimpan")
            }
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
