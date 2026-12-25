package com.catatkeuangan.app

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.catatkeuangan.app.data.TxType
import com.catatkeuangan.app.ui.AddTransactionScreen
import com.catatkeuangan.app.ui.AppTheme
import com.catatkeuangan.app.ui.FinanceViewModel
import com.catatkeuangan.app.ui.HomeScreen
import com.catatkeuangan.app.ui.ScanScreen
import com.catatkeuangan.app.ui.TransferScreen
import com.catatkeuangan.app.ui.WalletsScreen
import com.catatkeuangan.app.ui.isAppDark

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val vm: FinanceViewModel = viewModel()
            val mode by vm.theme.collectAsState()
            val dark = isAppDark(mode)
            // Ikon status bar menyesuaikan tema aplikasi, bukan tema sistem.
            DisposableEffect(dark) {
                val style = if (dark) SystemBarStyle.dark(Color.TRANSPARENT)
                else SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
                onDispose {}
            }
            AppTheme(dark = dark) {
                // "home" | "PEMASUKAN" | "PENGELUARAN" | "transfer" | "scan" | "wallets"
                var screen by rememberSaveable { mutableStateOf("home") }
                val goHome = { screen = "home" }
                if (screen != "home") BackHandler { vm.resetScan(); goHome() }

                when (screen) {
                    "home" -> HomeScreen(
                        vm = vm,
                        onAdd = { type -> screen = type.name },
                        onScan = { vm.resetScan(); screen = "scan" },
                        onTransfer = { screen = "transfer" },
                        onWallets = { screen = "wallets" },
                    )
                    "scan" -> ScanScreen(vm = vm, onDone = goHome)
                    "transfer" -> TransferScreen(vm = vm, onDone = goHome)
                    "wallets" -> WalletsScreen(vm = vm, onBack = goHome)
                    else -> AddTransactionScreen(vm = vm, type = TxType.valueOf(screen), onDone = goHome)
                }
            }
        }
    }
}
