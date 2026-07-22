package id.jsofthouse.umkmcatatin.feature.settings.mastermenu

import id.jsofthouse.umkmcatatin.domain.model.IgnoreWord

data class IgnoreWordUiState(
    val words: List<IgnoreWord> = emptyList(),
    val newWord: String = "",
    val toast: String? = null
)
