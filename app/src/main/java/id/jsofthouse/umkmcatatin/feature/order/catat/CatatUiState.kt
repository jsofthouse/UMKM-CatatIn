package id.jsofthouse.umkmcatatin.feature.order.catat

import id.jsofthouse.umkmcatatin.domain.model.MenuItem
import id.jsofthouse.umkmcatatin.domain.model.ParsedOrderDraft

enum class CatatMode { WA, MANUAL }

data class ManualCatalogEntry(val menuItem: MenuItem, val qty: Int)

data class CatatUiState(
    val mode: CatatMode = CatatMode.WA,
    val waText: String = "",
    val parsedPreview: ParsedOrderDraft? = null,
    val parsedHasUnresolved: Boolean = false,
    val catalogForPicker: List<MenuItem> = emptyList(),
    val manualCustomer: String = "",
    val manualCatalog: List<ManualCatalogEntry> = emptyList(),
    val manualCartCount: Int = 0,
    val manualCartTotal: Long = 0,
    val toast: String? = null
)
