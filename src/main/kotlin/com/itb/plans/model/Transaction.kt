package com.itb.plans.model

import com.itb.plans.enums.MembershipLevel

data class TransactionItem(
    val product: Product,
    val quantity: Int
)

data class Transaction(
    val user: User,
    val items: List<TransactionItem>,
    val subtotal: Double,
    val discount: Double,
    val subtotalWithDiscount: Double,
    val iva: Double,
    val total: Double
) {
    fun printReport() {
        println("=".repeat(50))
        println("          REPORTE DE TRANSACCIÓN")
        println("=".repeat(50))
        println("Usuario: ${user.name} (ID: ${user.id})")
        println("Membresía: ${user.membershipLevel.displayName}")
        println("Descuento: ${user.membershipLevel.discountPercentage}%")
        println("-".repeat(50))
        println("DETALLE DE PRODUCTOS:")
        items.forEachIndexed { index, item ->
            println("${index + 1}. ${item.product.name} x${item.quantity} = " +
                    "$${String.format("%.2f", item.product.price * item.quantity)}")
        }
        println("-".repeat(50))
        println("Subtotal: $${String.format("%.2f", subtotal)}")
        println("Descuento: -$${String.format("%.2f", discount)}")
        println("Subtotal con descuento: $${String.format("%.2f", subtotalWithDiscount)}")
        println("IVA (15%): $${String.format("%.2f", iva)}")
        println("=".repeat(50))
        println("TOTAL FINAL: $${String.format("%.2f", total)}")
        println("=".repeat(50))
    }
}