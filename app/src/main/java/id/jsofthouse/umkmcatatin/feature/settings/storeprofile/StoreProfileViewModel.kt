package id.jsofthouse.umkmcatatin.feature.settings.storeprofile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import id.jsofthouse.umkmcatatin.data.repository.StoreRepository
import id.jsofthouse.umkmcatatin.domain.model.Store
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class StoreProfileViewModel @Inject constructor(
    private val storeRepository: StoreRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(StoreProfileUiState())
    val uiState: StateFlow<StoreProfileUiState> = _uiState.asStateFlow()

    private var toastJob: Job? = null

    init {
        viewModelScope.launch {
            val store = storeRepository.observeStore().first()
            _uiState.update {
                it.copy(
                    name = store.name,
                    address = store.address,
                    phone = store.phone,
                    receiptFooter = store.receiptFooter
                )
            }
        }
    }

    fun onNameChange(value: String) = _uiState.update { it.copy(name = value) }

    fun onAddressChange(value: String) = _uiState.update { it.copy(address = value) }

    fun onPhoneChange(value: String) = _uiState.update { it.copy(phone = value) }

    fun onReceiptFooterChange(value: String) = _uiState.update { it.copy(receiptFooter = value) }

    fun save() {
        val state = _uiState.value
        if (state.name.isBlank()) {
            showToast("Nama toko tidak boleh kosong")
            return
        }
        viewModelScope.launch {
            storeRepository.updateStore(
                Store(
                    name = state.name.trim(),
                    address = state.address.trim(),
                    phone = state.phone.trim(),
                    receiptFooter = state.receiptFooter.trim()
                )
            )
            showToast("Profil toko tersimpan")
        }
    }

    private fun showToast(message: String) {
        toastJob?.cancel()
        _uiState.update { it.copy(toast = message) }
        toastJob = viewModelScope.launch {
            delay(2200)
            _uiState.update { it.copy(toast = null) }
        }
    }
}
