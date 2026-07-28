package com.itb.plans.model

data class Product(
    val id: String,
    val name: String,
    val price: Double,
    private var stockDisponible: Int
) {
    val stock: Int
        get() = stockDisponible

    fun tieneStock(cantidad: Int): Boolean {
        return cantidad > 0 && cantidad <= stockDisponible
    }

    fun descontarStock(cantidad: Int): Boolean {
        if (!tieneStock(cantidad)) {
            return false
        }

        stockDisponible -= cantidad
        return true
    }
}