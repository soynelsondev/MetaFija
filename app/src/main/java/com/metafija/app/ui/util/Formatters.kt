package com.metafija.app.ui.util

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.DesktopWindows
import androidx.compose.material.icons.rounded.Devices
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.LaptopMac
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.ui.graphics.vector.ImageVector
import com.metafija.app.data.local.model.CurrencyType
import java.text.NumberFormat
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import java.util.Locale

data class DeadlineStatus(
    val label: String,
    val isUrgent: Boolean
)

data class MinimalIconOption(
    val key: String,
    val label: String,
    val icon: ImageVector
)

object Formatters {
    private val localeEsVe = Locale("es", "VE")

    val iconOptions: List<MinimalIconOption> = listOf(
        MinimalIconOption("laptop", "Laptop", Icons.Rounded.LaptopMac),
        MinimalIconOption("monitor", "Monitor", Icons.Rounded.DesktopWindows),
        MinimalIconOption("keyboard", "Teclado", Icons.Rounded.Keyboard),
        MinimalIconOption("devices", "Electrónica", Icons.Rounded.Devices),
        MinimalIconOption("phone", "Teléfono", Icons.Rounded.Smartphone),
        MinimalIconOption("audio", "Audio", Icons.Rounded.Headphones),
        MinimalIconOption("car", "Carro", Icons.Rounded.DirectionsCar),
        MinimalIconOption("home", "Casa", Icons.Rounded.Home),
        MinimalIconOption("tools", "Herramientas", Icons.Rounded.Build),
        MinimalIconOption("category", "Otro", Icons.Rounded.Category)
    )

    fun iconForKey(key: String): ImageVector =
        iconOptions.firstOrNull { it.key == key }?.icon ?: Icons.Rounded.Category

    fun formatNumber(value: Double): String {
        val formatter = NumberFormat.getNumberInstance(localeEsVe).apply {
            minimumFractionDigits = 2
            maximumFractionDigits = 2
        }
        return formatter.format(value)
    }

    fun formatMoney(amount: Double, currency: CurrencyType): String {
        return "${currency.symbol}${formatNumber(amount)}"
    }

    fun toUsdEquivalent(amount: Double, currency: CurrencyType, bcvRate: Double): Double {
        return when (currency) {
            CurrencyType.USD, CurrencyType.USDT -> amount
            CurrencyType.BCV -> if (bcvRate > 0.0) amount / bcvRate else 0.0
        }
    }

    fun toBcvEquivalent(amount: Double, currency: CurrencyType, bcvRate: Double): Double {
        return when (currency) {
            CurrencyType.BCV -> amount
            CurrencyType.USD, CurrencyType.USDT -> amount * bcvRate
        }
    }

    fun deadlineStatus(
        deadlineEpochDay: Long?,
        today: LocalDate = LocalDate.now()
    ): DeadlineStatus {
        if (deadlineEpochDay == null) {
            return DeadlineStatus(label = "Sin límite", isUrgent = false)
        }
        val targetDate = LocalDate.ofEpochDay(deadlineEpochDay)
        val days = ChronoUnit.DAYS.between(today, targetDate)
        return when {
            days < 0 -> DeadlineStatus(label = "Vencida (${-days}d)", isUrgent = true)
            days == 0L -> DeadlineStatus(label = "Vence hoy", isUrgent = true)
            days <= 14 -> DeadlineStatus(label = "Faltan ${days}d", isUrgent = true)
            else -> DeadlineStatus(label = "Faltan ${days}d", isUrgent = false)
        }
    }
}
