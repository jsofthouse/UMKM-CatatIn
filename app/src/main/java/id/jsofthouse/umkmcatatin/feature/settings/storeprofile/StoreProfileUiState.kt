package id.jsofthouse.umkmcatatin.feature.settings.storeprofile

data class StoreProfileUiState(
    val name: String = "",
    val address: String = "",
    val phone: String = "",
    val receiptFooter: String = "",
    val toast: String? = null
)
