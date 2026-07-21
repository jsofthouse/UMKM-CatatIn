package com.example.umkmcatatin.feature.settings.mastermenu

import com.example.umkmcatatin.domain.model.IgnoreWord

data class IgnoreWordUiState(
    val words: List<IgnoreWord> = emptyList(),
    val newWord: String = "",
    val toast: String? = null
)
