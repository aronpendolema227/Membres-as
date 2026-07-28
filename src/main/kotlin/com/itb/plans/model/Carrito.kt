package com.itb.plans.model

class Carrito(
    val usuario: User
) {
    // La lista queda protegida dentro de la clase.
    private val elementos = mutableListOf<TransactionItem>()

    fun agregarProducto(
        producto: Product,
        cantidad: Int
    ): Boolean {
        // Product se encarga de validar y descontar el stock.
        if (!producto.descontarStock(cantidad)) {
            return false
        }

        // Busca si el producto ya fue agregado anteriormente.
        val indiceExistente = elementos.indexOfFirst { item ->
            item.product.id.equals(
                producto.id,
                ignoreCase = true
            )
        }

        if (indiceExistente >= 0) {
            val itemActual = elementos[indiceExistente]

            elementos[indiceExistente] = itemActual.copy(
                quantity = itemActual.quantity + cantidad
            )
        } else {
            elementos.add(
                TransactionItem(
                    product = producto,
                    quantity = cantidad
                )
            )
        }

        return true
    }

    fun estaVacio(): Boolean {
        return elementos.isEmpty()
    }

    fun obtenerElementos(): List<TransactionItem> {
        // Devuelve una copia para proteger la lista original.
        return elementos.toList()
    }

    fun calcularSubtotal(): Double {
        return elementos.sumOf { item ->
            item.product.price * item.quantity
        }
    }

    fun cantidadDeProductos(): Int {
        return elementos.sumOf { item ->
            item.quantity
        }
    }
}