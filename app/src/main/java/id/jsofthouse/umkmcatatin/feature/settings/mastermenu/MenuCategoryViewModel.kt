package id.jsofthouse.umkmcatatin.feature.settings.mastermenu

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import id.jsofthouse.umkmcatatin.data.repository.MenuRepository
import id.jsofthouse.umkmcatatin.domain.model.MenuCategory
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class MenuCategoryViewModel @Inject constructor(
    private val menuRepository: MenuRepository
) : ViewModel() {

    private val newCategoryName = MutableStateFlow("")
    private val toast = MutableStateFlow<String?>(null)
    private var toastJob: Job? = null

    val uiState = combine(menuRepository.observeCategories(), newCategoryName, toast) { categories, name, toastMsg ->
        MenuCategoryUiState(categories = categories, newCategoryName = name, toast = toastMsg)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), MenuCategoryUiState())

    fun onNewCategoryNameChange(value: String) {
        newCategoryName.value = value
    }

    fun addCategory() {
        val trimmed = newCategoryName.value.trim()
        if (trimmed.isBlank()) {
            showToast("Nama kategori tidak boleh kosong")
            return
        }
        viewModelScope.launch {
            menuRepository.createCategory(trimmed)
            newCategoryName.value = ""
        }
    }

    fun moveUp(id: Long) {
        viewModelScope.launch { menuRepository.moveCategory(id, -1) }
    }

    fun moveDown(id: Long) {
        viewModelScope.launch { menuRepository.moveCategory(id, 1) }
    }

    fun deleteCategory(category: MenuCategory) {
        viewModelScope.launch {
            menuRepository.deleteCategory(category)
            showToast("Kategori dihapus, menu terkait jadi Tanpa Kategori")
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
