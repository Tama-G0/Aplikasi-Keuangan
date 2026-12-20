package com.catatkeuangan.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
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

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AppTheme {
                val vm: FinanceViewModel = viewModel()
                // "home" | "PEMASUKAN" | "PENGELUARAN" | "scan"
                var screen by rememberSaveable { mutableStateOf("home") }
                val goHome = { screen = "home" }
                if (screen != "home") BackHandler { vm.resetScan(); goHome() }

                when (screen) {
                    "home" -> HomeScreen(
                        vm = vm,
                        onAdd = { type -> screen = type.name },
                        onScan = { vm.resetScan(); screen = "scan" },
                    )
                    "scan" -> ScanScreen(vm = vm, onDone = goHome)
                    else -> AddTransactionScreen(
                        type = TxType.valueOf(screen),
                        onSave = { type, amount, cat, note, date -> vm.addManual(type, amount, cat, note, date); goHome() },
                        onBack = goHome,
                    )
                }
            }
        }
    }
}
