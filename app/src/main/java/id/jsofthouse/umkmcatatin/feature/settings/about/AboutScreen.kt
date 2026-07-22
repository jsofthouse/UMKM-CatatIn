package id.jsofthouse.umkmcatatin.feature.settings.about

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import id.jsofthouse.umkmcatatin.R
import id.jsofthouse.umkmcatatin.ui.component.TopToast
import kotlinx.coroutines.delay

private const val SAWERIA_URL = "https://saweria.co/gennosukenokoga"

@Composable
fun AboutScreen(modifier: Modifier = Modifier) {
    val appName = stringResource(R.string.app_name)
    val context = LocalContext.current
    val uriHandler = LocalUriHandler.current
    val versionName = remember {
        runCatching {
            context.packageManager.getPackageInfo(context.packageName, 0).versionName
        }.getOrNull().orEmpty()
    }
    var toast by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(toast) {
        if (toast != null) {
            delay(2200)
            toast = null
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 24.dp)
        ) {
            item {
                Text(text = "Tentang $appName", style = MaterialTheme.typography.headlineSmall)
                Text(
                    text = "Versi $versionName",
                    modifier = Modifier.padding(top = 3.dp),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 20.dp)
                        .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(16.dp))
                        .padding(16.dp)
                ) {
                    Text(
                        text = "$appName dikembangkan secara independen oleh JSoftHouse, " +
                            "studio pengembangan perangkat lunak asal Indonesia yang fokus " +
                            "bikin aplikasi sederhana, ringan, dan bermanfaat untuk kebutuhan " +
                            "sehari-hari.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = "Aplikasi ini lahir dari keinginan membantu pelaku UMKM mengelola " +
                            "pesanan dan keuangan tanpa harus bergantung pada internet, server, " +
                            "atau biaya langganan. Karena itu, seluruh fitur utama $appName akan " +
                            "tetap dapat digunakan secara gratis.",
                        modifier = Modifier.padding(top = 12.dp),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp)
                        .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(16.dp))
                        .padding(16.dp)
                ) {
                    Text(
                        text = "☕ Belikan Developer Secangkir Kopi",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "Jika $appName membantu usaha Anda menjadi lebih rapi, lebih cepat, " +
                            "atau sekadar mengurangi kerepotan sehari-hari, Anda dapat mendukung " +
                            "pengembangannya dengan mentraktir developer secangkir kopi.",
                        modifier = Modifier.padding(top = 8.dp),
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = "Setiap dukungan akan digunakan untuk mengembangkan fitur baru, " +
                            "memperbaiki bug, serta menjaga $appName tetap gratis bagi seluruh " +
                            "pelaku UMKM. Tidak ada nominal yang terlalu kecil.",
                        modifier = Modifier.padding(top = 8.dp),
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = "Terima kasih telah menjadi bagian dari perjalanan $appName. ❤️",
                        modifier = Modifier.padding(top = 8.dp),
                        style = MaterialTheme.typography.bodyMedium
                    )
                    OutlinedButton(
                        onClick = { uriHandler.openUri(SAWERIA_URL) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 16.dp)
                    ) {
                        Text("☕ Traktir Developer di Saweria")
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp)
                        .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(16.dp))
                        .padding(16.dp)
                ) {
                    Text(
                        text = "Terima kasih telah menggunakan $appName.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = "Dikembangkan dengan ❤️ oleh",
                        modifier = Modifier.padding(top = 8.dp),
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = "JSoftHouse - Janoko Lintang Pratama (gennosukenokoga)",
                        modifier = Modifier.padding(top = 2.dp),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp)
                        .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(16.dp))
                        .padding(16.dp)
                ) {
                    Text(text = "Kebijakan Privasi", style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = "Seluruh data usaha Anda tersimpan lokal di perangkat ini saja.",
                        modifier = Modifier.padding(top = 4.dp),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))
                    OutlinedButton(
                        onClick = { toast = "Segera hadir" },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Lihat Privacy Policy")
                    }
                }
            }
        }

        TopToast(message = toast)
    }
}
