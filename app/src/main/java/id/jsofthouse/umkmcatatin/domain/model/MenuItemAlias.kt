package id.jsofthouse.umkmcatatin.domain.model

data class MenuItemAlias(
    val id: Long,
    val menuItemId: Long,
    val aliasText: String,
    val isAutoLearned: Boolean
)
