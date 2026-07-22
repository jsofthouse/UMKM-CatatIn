package id.jsofthouse.umkmcatatin.feature.settings.mastermenu

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import id.jsofthouse.umkmcatatin.data.local.entity.MenuItemStatus
import id.jsofthouse.umkmcatatin.data.repository.MenuRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

internal const val TANPA_KATEGORI_LABEL = "Tanpa Kategori"

@HiltViewModel
class MasterMenuListViewModel @Inject constructor(
    private val menuRepository: MenuRepository
) : ViewModel() {

    private val searchQuery = MutableStateFlow("")
    private val statusFilter = MutableStateFlow(MenuStatusFilter.SEMUA)
    private val toast = MutableStateFlow<String?>(null)
    private var toastJob: Job? = null

    val uiState = combine(
        menuRepository.observeAllForManagement(),
        menuRepository.observeCategories(),
        searchQuery,
        statusFilter,
        toast
    ) { items, categories, query, filter, toastMsg ->
        val categoryOrder = categories
            .sortedBy { it.sortOrder }
            .mapIndexed { index, category -> category.name to index }
            .toMap()

        val groups = items
            .filter { matchesFilter(it.status, filter) }
            .filter { query.isBlank() || it.name.contains(query, ignoreCase = true) }
            .groupBy { it.categoryName ?: TANPA_KATEGORI_LABEL }
            .map { (label, groupItems) -> MenuGroupUi(label, groupItems.sortedBy { it.sortOrder }) }
            .sortedBy { categoryOrder[it.categoryLabel] ?: Int.MAX_VALUE }

        MasterMenuListUiState(
            searchQuery = query,
            statusFilter = filter,
            groups = groups,
            toast = toastMsg
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), MasterMenuListUiState())

    fun onSearchChange(query: String) {
        searchQuery.value = query
    }

    fun onFilterChange(filter: MenuStatusFilter) {
        statusFilter.value = filter
    }

    fun archiveMenuItem(id: Long) {
        viewModelScope.launch {
            menuRepository.archiveMenuItem(id)
            showToast("Menu diarsipkan")
        }
    }

    fun restoreMenuItem(id: Long) {
        viewModelScope.launch {
            menuRepository.setMenuItemStatus(id, MenuItemStatus.ACTIVE)
            showToast("Menu diaktifkan kembali")
        }
    }

    private fun matchesFilter(status: MenuItemStatus, filter: MenuStatusFilter): Boolean = when (filter) {
        MenuStatusFilter.SEMUA -> true
        MenuStatusFilter.AKTIF -> status == MenuItemStatus.ACTIVE
        MenuStatusFilter.HIDDEN -> status == MenuItemStatus.HIDDEN
        MenuStatusFilter.HABIS -> status == MenuItemStatus.OUT_OF_STOCK
        MenuStatusFilter.ARSIP -> status == MenuItemStatus.ARCHIVED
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
