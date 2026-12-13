package com.vpforex.app.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.widget.RemoteViews
import android.widget.Toast
import com.vpforex.app.MainActivity
import com.vpforex.app.R
import com.vpforex.app.data.CurrencyMeta
import com.vpforex.app.data.ForexRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class ForexWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        appWidgetIds.forEach { id ->
            renderWidget(context, appWidgetManager, id)
        }
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                ForexRepository(context).fetchLatestRates()
                updateAllWidgets(context)
            } finally {
                pendingResult.finish()
            }
        }
    }

    override fun onAppWidgetOptionsChanged(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        newOptions: Bundle
    ) {
        super.onAppWidgetOptionsChanged(context, appWidgetManager, appWidgetId, newOptions)
        renderWidget(context, appWidgetManager, appWidgetId)
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == ACTION_REFRESH) {
            val pendingResult = goAsync()
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    ForexRepository(context).fetchLatestRates()
                    updateAllWidgets(context)
                } finally {
                    pendingResult.finish()
                }
            }
        }
    }

    companion object {
        const val ACTION_REFRESH = "com.vpforex.app.widget.ACTION_REFRESH"

        fun updateAllWidgets(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(ComponentName(context, ForexWidgetProvider::class.java))
            if (ids.isEmpty()) return
            ids.forEach { id ->
                renderWidget(context, manager, id)
            }
            @Suppress("DEPRECATION")
            manager.notifyAppWidgetViewDataChanged(ids, R.id.widget_grid)
        }

        fun requestPinWidget(context: Context) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val manager = AppWidgetManager.getInstance(context)
                val provider = ComponentName(context, ForexWidgetProvider::class.java)
                if (manager.isRequestPinAppWidgetSupported) {
                    val requested = manager.requestPinAppWidget(provider, null, null)
                    if (!requested) {
                        Toast.makeText(context, "当前桌面暂不支持一键添加，请在桌面插件中手动添加", Toast.LENGTH_SHORT).show()
                    }
                    return
                }
            }
            Toast.makeText(context, "请在桌面长按空白处 → 插件 → 找到 VPForex 添加", Toast.LENGTH_SHORT).show()
        }

        private fun renderWidget(
            context: Context,
            manager: AppWidgetManager,
            appWidgetId: Int
        ) {
            val snapshot = ForexRepository(context).loadCachedSnapshot()
            val views = RemoteViews(context.packageName, R.layout.widget_forex)

            val baseInfo = CurrencyMeta.get(snapshot.baseCurrency)
            views.setTextViewText(
                R.id.widget_title,
                "${baseInfo.flag} ${snapshot.baseAmount.ifBlank { "100" }} ${snapshot.baseCurrency}"
            )
            views.setTextViewText(R.id.widget_updated, snapshot.updatedDate)

            // Bind scrollable GridView adapter
            val serviceIntent = Intent(context, ForexWidgetService::class.java).apply {
                putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
                data = Uri.parse(toUri(Intent.URI_INTENT_SCHEME))
            }
            @Suppress("DEPRECATION")
            views.setRemoteAdapter(R.id.widget_grid, serviceIntent)

            // Tap header/item -> open MainActivity on Forex tab
            val openIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                putExtra(MainActivity.EXTRA_INITIAL_TAB, 0)
            }
            val openPending = PendingIntent.getActivity(
                context,
                0,
                openIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_title, openPending)
            views.setPendingIntentTemplate(R.id.widget_grid, openPending)

            // Tap '+' -> open MainActivity and immediately show Add Currency sheet
            val addIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                putExtra(MainActivity.EXTRA_INITIAL_TAB, 0)
                putExtra(MainActivity.EXTRA_OPEN_ADD_CURRENCY, true)
            }
            val addPending = PendingIntent.getActivity(
                context,
                2,
                addIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_add, addPending)

            // Tap refresh -> background refresh
            val refreshIntent = Intent(context, ForexWidgetProvider::class.java).apply {
                action = ACTION_REFRESH
            }
            val refreshPending = PendingIntent.getBroadcast(
                context,
                1,
                refreshIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_refresh, refreshPending)

            manager.updateAppWidget(appWidgetId, views)
        }
    }
}
