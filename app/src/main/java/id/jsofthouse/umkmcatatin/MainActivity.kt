package id.jsofthouse.umkmcatatin

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import id.jsofthouse.umkmcatatin.navigation.AppNavGraph
import id.jsofthouse.umkmcatatin.navigation.BottomNavBar
import id.jsofthouse.umkmcatatin.navigation.MasterMenuRoute
import id.jsofthouse.umkmcatatin.navigation.Screen
import id.jsofthouse.umkmcatatin.navigation.SettingsRoute
import id.jsofthouse.umkmcatatin.ui.theme.UMKMCatatInTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            UMKMCatatInTheme {
                UmkmCatatInApp()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun UmkmCatatInApp() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val isTopLevel = Screen.bottomNavScreens.any { it.route == currentRoute }
    val settingsTitle = SettingsRoute.all.firstOrNull { it.route == currentRoute }?.label
        ?: MasterMenuRoute.all.firstOrNull { it.route == currentRoute }?.label

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text(settingsTitle.orEmpty()) },
                navigationIcon = {
                    if (!isTopLevel) {
                        IconButton(onClick = { navController.navigateUp() }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                        }
                    }
                },
                actions = {
                    if (isTopLevel) {
                        IconButton(onClick = { navController.navigate(SettingsRoute.Settings.route) }) {
                            Icon(Icons.Filled.Settings, contentDescription = "Pengaturan")
                        }
                    }
                }
            )
        },
        bottomBar = { if (isTopLevel) BottomNavBar(navController) }
    ) { innerPadding ->
        AppNavGraph(
            navController = navController,
            modifier = Modifier.padding(innerPadding)
        )
    }
}
