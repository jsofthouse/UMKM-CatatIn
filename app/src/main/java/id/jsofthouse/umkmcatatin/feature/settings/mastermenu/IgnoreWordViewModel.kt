package id.jsofthouse.umkmcatatin.feature.settings.mastermenu

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import id.jsofthouse.umkmcatatin.data.repository.MenuRepository
import id.jsofthouse.umkmcatatin.domain.model.IgnoreWord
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
class IgnoreWordViewModel @Inject constructor(
    private val menuRepository: MenuRepository
) : ViewModel() {

    private val newWord = MutableStateFlow("")
    private val toast = MutableStateFlow<String?>(null)
    private var toastJob: Job? = null

    val uiState = combine(menuRepository.observeIgnoreWords(), newWord, toast) { words, word, toastMsg ->
        IgnoreWordUiState(words = words, newWord = word, toast = toastMsg)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), IgnoreWordUiState())

    fun onNewWordChange(value: String) {
        newWord.value = value
    }

    fun addWord() {
        val trimmed = newWord.value.trim()
        if (trimmed.isBlank()) {
            showToast("Kata tidak boleh kosong")
            return
        }
        viewModelScope.launch {
            menuRepository.addIgnoreWord(trimmed)
            newWord.value = ""
        }
    }

    fun deleteWord(word: IgnoreWord) {
        viewModelScope.launch { menuRepository.deleteIgnoreWord(word) }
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
