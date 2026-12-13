package com.vpforex.app.widget

import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import android.widget.RemoteViewsService
import com.vpforex.app.R
import com.vpforex.app.data.CurrencyMeta
import com.vpforex.app.data.ForexRepository

class ForexWidgetService : RemoteViewsService() {
    override fun onGetViewFactory(intent: Intent): RemoteViewsFactory {
        return ForexWidgetFactory(applicationContext)
    }
}

private class ForexWidgetFactory(
    private val context: Context
) : RemoteViewsService.RemoteViewsFactory {

    private data class Item(val codeText: String, val valueText: String)
    private var items: List<Item> = emptyList()

    override fun onCreate() {
        loadData()
    }

    override fun onDataSetChanged() {
        loadData()
    }

    private fun loadData() {
        val snapshot = ForexRepository(context).loadCachedSnapshot()
        val amount = snapshot.baseAmount.toDoubleOrNull() ?: 100.0
        val baseRate = snapshot.rates[snapshot.baseCurrency] ?: 1.0

        items = snapshot.activeCurrencies
            .filter { it != snapshot.baseCurrency }
            .map { code ->
                val info = CurrencyMeta.get(code)
                val targetRate = snapshot.rates[code] ?: 0.0
                val converted = if (baseRate > 0) (amount / baseRate) * targetRate else 0.0
                Item(
                    codeText = "${info.flag} $code",
                    valueText = "${info.symbol} ${CurrencyMeta.formatAmount(code, converted)}"
                )
            }
    }

    override fun onDestroy() {
        items = emptyList()
    }

    override fun getCount(): Int = items.size

    override fun getViewAt(position: Int): RemoteViews {
        val views = RemoteViews(context.packageName, R.layout.widget_forex_item)
        if (position in items.indices) {
            val item = items[position]
            views.setTextViewText(R.id.widget_item_code, item.codeText)
            views.setTextViewText(R.id.widget_item_val, item.valueText)
            // Fill-in intent so tapping any item opens the app
            views.setOnClickFillInIntent(R.id.widget_item_root, Intent())
        }
        return views
    }

    override fun getLoadingView(): RemoteViews? = null
    override fun getViewTypeCount(): Int = 1
    override fun getItemId(position: Int): Long = position.toLong()
    override fun hasStableIds(): Boolean = false
}
