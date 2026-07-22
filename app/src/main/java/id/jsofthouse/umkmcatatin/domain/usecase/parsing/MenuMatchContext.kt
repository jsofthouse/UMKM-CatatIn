package id.jsofthouse.umkmcatatin.domain.usecase.parsing

import id.jsofthouse.umkmcatatin.domain.model.MenuItem

/** Konteks matching parsing WA — katalog ACTIVE-only + alias per menu + kata yang diabaikan. */
data class MenuMatchContext(
    val catalog: List<MenuItem>,
    val aliasesByMenuId: Map<Long, List<String>>,
    val ignoreWords: Set<String>
)
