package com.example.umkmcatatin.domain.model

data class ParsedOrderDraft(
    val customerName: String,
    val items: List<ParsedOrderItem>,
    val skippedLines: Int
)

data class ParsedOrderItem(
    val menuItemId: Long,
    val name: String,
    val price: Long,
    val qty: Int
)
