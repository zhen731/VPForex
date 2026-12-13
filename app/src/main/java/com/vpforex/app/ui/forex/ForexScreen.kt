package com.vpforex.app.ui.forex

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddToHomeScreen
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vpforex.app.data.CurrencyMeta
import com.vpforex.app.data.ForexRepository
import com.vpforex.app.data.TrendData
import com.vpforex.app.data.TrendRange
import com.vpforex.app.widget.ForexWidgetProvider
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ForexScreen(
    repository: ForexRepository,
    onDataChanged: () -> Unit,
    openAddCurrencyOnLaunch: Boolean = false,
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val initial = remember { repository.loadCachedSnapshot() }

    var rates by remember { mutableStateOf(initial.rates) }
    var updatedDate by remember { mutableStateOf(initial.updatedDate) }
    var baseCurrency by remember { mutableStateOf(initial.baseCurrency) }
    var baseAmountText by remember { mutableStateOf(initial.baseAmount) }
    var activeCurrencies by remember { mutableStateOf(initial.activeCurrencies) }
    var isRefreshing by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    var expandedCurrency by remember { mutableStateOf<String?>(null) }
    var selectedRange by remember { mutableStateOf(TrendRange.M1) }
    var trendCache by remember { mutableStateOf<Map<String, TrendData>>(emptyMap()) }
    var trendLoading by remember { mutableStateOf(false) }
    var trendError by remember { mutableStateOf<String?>(null) }

    var showCurrencyPickerForBase by remember { mutableStateOf(false) }
    var showAddCurrencySheet by remember { mutableStateOf(openAddCurrencyOnLaunch) }

    fun persistAndNotify(base: String = baseCurrency, amount: String = baseAmountText, list: List<String> = activeCurrencies) {
        repository.savePreferences(base, amount, list)
        onDataChanged()
    }

    fun refreshRates() {
        scope.launch {
            isRefreshing = true
            errorMessage = null
            repository.fetchLatestRates()
                .onSuccess { (newRates, dateLabel) ->
                    rates = newRates
                    updatedDate = dateLabel
                    onDataChanged()
                }
                .onFailure {
                    errorMessage = "网络更新失败，当前显示缓存汇率"
                }
            isRefreshing = false
        }
    }

    fun loadTrend(targetCurrency: String, range: TrendRange) {
        val cacheKey = "${baseCurrency}_${targetCurrency}_${range.key}"
        if (trendCache.containsKey(cacheKey)) {
            trendError = null
            return
        }
        scope.launch {
            trendLoading = true
            trendError = null
            repository.fetchTrend(baseCurrency, targetCurrency, range)
                .onSuccess { data ->
                    trendCache = trendCache + (cacheKey to data)
                }
                .onFailure {
                    trendError = "该货币对暂不支持历史走势"
                }
            trendLoading = false
        }
    }

    LaunchedEffect(Unit) {
        refreshRates()
    }

    val parsedAmount = baseAmountText.toDoubleOrNull() ?: 0.0
    val baseRate = rates[baseCurrency] ?: 1.0
    val visibleTargets = remember(activeCurrencies, baseCurrency) {
        activeCurrencies.filter { it != baseCurrency }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(8.dp))

        // Header status bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "实时汇率",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = errorMessage ?: "更新于 $updatedDate",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (errorMessage != null) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = { ForexWidgetProvider.requestPinWidget(context) }
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AddToHomeScreen,
                        contentDescription = "添加到桌面",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }

                IconButton(
                    onClick = { if (!isRefreshing) refreshRates() }
                ) {
                    if (isRefreshing) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = "刷新汇率",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Base currency hero card
        val baseInfo = CurrencyMeta.get(baseCurrency)
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.clickable { showCurrencyPickerForBase = true }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = baseInfo.flag, fontSize = 22.sp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = baseCurrency,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = baseInfo.name,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(
                            imageVector = Icons.Rounded.ExpandMore,
                            contentDescription = "切换基准货币",
                            modifier = Modifier.size(18.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.End
                ) {
                    Text(
                        text = "基准金额",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    BasicTextField(
                        value = baseAmountText,
                        onValueChange = { input ->
                            val filtered = input.filter { it.isDigit() || it == '.' }
                            if (filtered.count { it == '.' } <= 1) {
                                baseAmountText = filtered
                                persistAndNotify(amount = filtered)
                            }
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        textStyle = TextStyle(
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = androidx.compose.ui.text.style.TextAlign.End
                        ),
                        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Currency cards list
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(bottom = 16.dp)
        ) {
            items(visibleTargets, key = { it }) { code ->
                val info = CurrencyMeta.get(code)
                val targetRate = rates[code] ?: 0.0
                val converted = if (baseRate > 0) (parsedAmount / baseRate) * targetRate else 0.0
                val unitRate = if (baseRate > 0) targetRate / baseRate else 0.0
                val isExpanded = expandedCurrency == code
                val cacheKey = "${baseCurrency}_${code}_${selectedRange.key}"

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.5.dp)
                ) {
                    Column {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    if (isExpanded) {
                                        expandedCurrency = null
                                    } else {
                                        expandedCurrency = code
                                        loadTrend(code, selectedRange)
                                    }
                                }
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = info.flag, fontSize = 26.sp)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = code,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = info.name,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    text = "1 $baseCurrency = ${String.format("%.4f", unitRate)} $code",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "${info.symbol} ${CurrencyMeta.formatAmount(code, converted)}",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(
                                        onClick = {
                                            // Swap this currency to base
                                            val oldBase = baseCurrency
                                            baseCurrency = code
                                            val updatedList = activeCurrencies.toMutableList()
                                            if (!updatedList.contains(oldBase)) updatedList.add(oldBase)
                                            activeCurrencies = updatedList
                                            expandedCurrency = null
                                            persistAndNotify(base = code, list = updatedList)
                                        },
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.SwapVert,
                                            contentDescription = "设为基准货币",
                                            modifier = Modifier.size(16.dp),
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    IconButton(
                                        onClick = {
                                            val updated = activeCurrencies.filter { it != code }
                                            activeCurrencies = updated
                                            if (expandedCurrency == code) expandedCurrency = null
                                            persistAndNotify(list = updated)
                                        },
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Close,
                                            contentDescription = "移除货币",
                                            modifier = Modifier.size(16.dp),
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Icon(
                                        imageVector = if (isExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp),
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        AnimatedVisibility(
                            visible = isExpanded,
                            enter = expandVertically(),
                            exit = shrinkVertically()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 16.dp, end = 16.dp, bottom = 14.dp)
                            ) {
                                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                                Spacer(modifier = Modifier.height(10.dp))

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    TrendRange.entries.forEach { range ->
                                        FilterChip(
                                            selected = selectedRange == range,
                                            onClick = {
                                                selectedRange = range
                                                loadTrend(code, range)
                                            },
                                            label = { Text(range.label, fontSize = 12.sp) }
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                val chartData = trendCache[cacheKey]
                                when {
                                    chartData != null -> ForexTrendChart(data = chartData)
                                    trendLoading -> Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(140.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        CircularProgressIndicator(modifier = Modifier.size(26.dp), strokeWidth = 2.5.dp)
                                    }
                                    trendError != null -> Text(
                                        text = trendError ?: "",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.error,
                                        modifier = Modifier.padding(vertical = 16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item {
                FilledTonalButton(
                    onClick = { showAddCurrencySheet = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("添加货币", fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }

    if (showCurrencyPickerForBase || showAddCurrencySheet) {
        val isPickingBase = showCurrencyPickerForBase
        val availableCodes = remember(rates, activeCurrencies, isPickingBase) {
            val all = rates.keys.sorted()
            if (isPickingBase) all else all.filter { it !in activeCurrencies && it != baseCurrency }
        }
        var query by remember { mutableStateOf("") }
        val filtered = remember(availableCodes, query) {
            val q = query.trim().lowercase()
            if (q.isEmpty()) availableCodes
            else availableCodes.filter { code ->
                val info = CurrencyMeta.get(code)
                code.lowercase().contains(q) || info.name.lowercase().contains(q)
            }
        }

        ModalBottomSheet(
            onDismissRequest = {
                showCurrencyPickerForBase = false
                showAddCurrencySheet = false
            }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Text(
                    text = if (isPickingBase) "选择基准货币" else "添加对比货币",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("搜索货币代码或中文名 (如 USD / 美元)") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(12.dp))
                LazyColumn(
                    modifier = Modifier.height(360.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    items(filtered, key = { it }) { code ->
                        val info = CurrencyMeta.get(code)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    if (isPickingBase) {
                                        baseCurrency = code
                                        expandedCurrency = null
                                        persistAndNotify(base = code)
                                    } else {
                                        val updated = activeCurrencies + code
                                        activeCurrencies = updated
                                        persistAndNotify(list = updated)
                                    }
                                    showCurrencyPickerForBase = false
                                    showAddCurrencySheet = false
                                }
                                .padding(horizontal = 12.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = info.flag, fontSize = 22.sp)
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = code,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = info.name,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}
