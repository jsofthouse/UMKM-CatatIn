package id.jsofthouse.umkmcatatin.domain.model

data class Store(
    val name: String,
    val address: String,
    val phone: String,
    val receiptFooter: String
) {
    companion object {
        val DEFAULT = Store(
            name = "Warung Ibu Sari",
            address = "",
            phone = "",
            receiptFooter = "Terima kasih telah berbelanja."
        )
    }
}
