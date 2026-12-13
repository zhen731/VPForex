package com.vpforex.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CurrencyExchange
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import com.vpforex.app.data.CalcHistoryStore
import com.vpforex.app.data.ForexRepository
import com.vpforex.app.ui.base.BaseConverterScreen
import com.vpforex.app.ui.calculator.CalculatorScreen
import com.vpforex.app.ui.forex.ForexScreen
import com.vpforex.app.ui.theme.VPForexTheme
import com.vpforex.app.widget.ForexWidgetProvider

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val initialTab = intent?.getIntExtra(EXTRA_INITIAL_TAB, 0) ?: 0
        val openAddCurrency = intent?.getBooleanExtra(EXTRA_OPEN_ADD_CURRENCY, false) ?: false

        setContent {
            VPForexTheme {
                VPForexApp(initialTab = initialTab, openAddCurrency = openAddCurrency)
            }
        }
    }

    companion object {
        const val EXTRA_INITIAL_TAB = "extra_initial_tab"
        const val EXTRA_OPEN_ADD_CURRENCY = "extra_open_add_currency"
    }
}

private data class NavTab(
    val label: String,
    val icon: ImageVector
)

@Composable
private fun VPForexApp(initialTab: Int, openAddCurrency: Boolean) {
    val context = LocalContext.current
    val forexRepository = remember { ForexRepository(context) }
    val calcHistoryStore = remember { CalcHistoryStore(context) }

    val tabs = remember {
        listOf(
            NavTab("汇率", Icons.Rounded.CurrencyExchange),
            NavTab("计算器", Icons.Rounded.Calculate),
            NavTab("进制", Icons.Rounded.Memory)
        )
    }

    var selectedTab by rememberSaveable { mutableIntStateOf(initialTab.coerceIn(0, tabs.lastIndex)) }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface
            ) {
                tabs.forEachIndexed { index, tab ->
                    NavigationBarItem(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        icon = { Icon(tab.icon, contentDescription = tab.label) },
                        label = { Text(tab.label) }
                    )
                }
            }
        }
    ) { innerPadding ->
        when (selectedTab) {
            0 -> ForexScreen(
                repository = forexRepository,
                onDataChanged = { ForexWidgetProvider.updateAllWidgets(context) },
                openAddCurrencyOnLaunch = openAddCurrency,
                modifier = Modifier.padding(innerPadding)
            )
            1 -> CalculatorScreen(
                historyStore = calcHistoryStore,
                modifier = Modifier.padding(innerPadding)
            )
            2 -> BaseConverterScreen(
                modifier = Modifier.padding(innerPadding)
            )
        }
    }
}
