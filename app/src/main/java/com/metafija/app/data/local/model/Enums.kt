package com.metafija.app.data.local.model

enum class CurrencyType(val code: String, val symbol: String) {
    USD("USD", "$"),
    USDT("USDT", "USDT "),
    BCV("BCV", "Bs. ");

    companion object {
        fun fromCode(code: String): CurrencyType =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: USD
    }
}

enum class GoalCategory(val label: String, val defaultIconKey: String) {
    ELECTRONICA("Electrónica", "devices"),
    INFORMATICA("Informática", "laptop"),
    CARRO("Carro", "car"),
    CASA("Casa", "home"),
    OTROS("Otros", "category");

    companion object {
        fun fromLabel(label: String): GoalCategory =
            entries.firstOrNull { it.label.equals(label, ignoreCase = true) } ?: OTROS
    }
}

enum class GoalPriority(val label: String, val sortOrder: Int) {
    ALTA("Alta", 0),
    MEDIA("Media", 1),
    BAJA("Baja", 2);

    companion object {
        fun fromLabel(label: String): GoalPriority =
            entries.firstOrNull { it.label.equals(label, ignoreCase = true) } ?: MEDIA
    }
}
