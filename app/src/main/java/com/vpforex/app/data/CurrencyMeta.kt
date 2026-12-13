package com.vpforex.app.data

data class CurrencyInfo(
    val code: String,
    val name: String,
    val symbol: String,
    val flag: String
)

object CurrencyMeta {
    private val map = mapOf(
        "CNY" to CurrencyInfo("CNY", "人民币", "¥", "🇨🇳"),
        "USD" to CurrencyInfo("USD", "美元", "$", "🇺🇸"),
        "HKD" to CurrencyInfo("HKD", "港币", "HK$", "🇭🇰"),
        "EUR" to CurrencyInfo("EUR", "欧元", "€", "🇪🇺"),
        "JPY" to CurrencyInfo("JPY", "日元", "¥", "🇯🇵"),
        "GBP" to CurrencyInfo("GBP", "英镑", "£", "🇬🇧"),
        "KRW" to CurrencyInfo("KRW", "韩元", "₩", "🇰🇷"),
        "TWD" to CurrencyInfo("TWD", "新台币", "NT$", "🇹🇼"),
        "SGD" to CurrencyInfo("SGD", "新加坡元", "S$", "🇸🇬"),
        "AUD" to CurrencyInfo("AUD", "澳元", "A$", "🇦🇺"),
        "CAD" to CurrencyInfo("CAD", "加元", "C$", "🇨🇦"),
        "CHF" to CurrencyInfo("CHF", "瑞士法郎", "CHF", "🇨🇭"),
        "NZD" to CurrencyInfo("NZD", "新西兰元", "NZ$", "🇳🇿"),
        "THB" to CurrencyInfo("THB", "泰铢", "฿", "🇹🇭"),
        "MYR" to CurrencyInfo("MYR", "马来西亚林吉特", "RM", "🇲🇾"),
        "MOP" to CurrencyInfo("MOP", "澳门元", "MOP$", "🇲🇴"),
        "RUB" to CurrencyInfo("RUB", "俄罗斯卢布", "₽", "🇷🇺"),
        "INR" to CurrencyInfo("INR", "印度卢比", "₹", "🇮🇳"),
        "VND" to CurrencyInfo("VND", "越南盾", "₫", "🇻🇳"),
        "PHP" to CurrencyInfo("PHP", "菲律宾比索", "₱", "🇵🇭"),
        "IDR" to CurrencyInfo("IDR", "印尼盾", "Rp", "🇮🇩"),
        "BRL" to CurrencyInfo("BRL", "巴西雷亚尔", "R$", "🇧🇷"),
        "MXN" to CurrencyInfo("MXN", "墨西哥比索", "Mex$", "🇲🇽"),
        "SEK" to CurrencyInfo("SEK", "瑞典克朗", "kr", "🇸🇪"),
        "NOK" to CurrencyInfo("NOK", "挪威克朗", "kr", "🇳🇴"),
        "DKK" to CurrencyInfo("DKK", "丹麦克朗", "kr", "🇩🇰"),
        "PLN" to CurrencyInfo("PLN", "波兰兹罗提", "zł", "🇵🇱"),
        "TRY" to CurrencyInfo("TRY", "土耳其里拉", "₺", "🇹🇷"),
        "ZAR" to CurrencyInfo("ZAR", "南非兰特", "R", "🇿🇦"),
        "AED" to CurrencyInfo("AED", "阿联酋迪拉姆", "د.إ", "🇦🇪"),
        "SAR" to CurrencyInfo("SAR", "沙特里亚尔", "﷼", "🇸🇦")
    )

    val defaultCurrencies = listOf("CNY", "HKD", "USD", "JPY", "EUR")

    val integerCurrencies = setOf("JPY", "KRW", "VND", "IDR")

    fun get(code: String): CurrencyInfo {
        return map[code] ?: CurrencyInfo(code, code, code, "💱")
    }

    fun formatAmount(code: String, value: Double): String {
        return if (code in integerCurrencies) {
            String.format("%,.0f", value)
        } else {
            String.format("%,.2f", value)
        }
    }
}
