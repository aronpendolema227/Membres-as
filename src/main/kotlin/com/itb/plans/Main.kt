package com.itb.plans

import com.itb.plans.model.Product
import com.itb.plans.model.Transaction
import com.itb.plans.model.User
import com.itb.plans.enums.MembershipLevel
import com.itb.plans.utils.roundTo
import com.itb.plans.model.Carrito

fun <T> procesarProductos(
    products: List<Product>,
    filtro: (Product) -> Boolean,
    transformacion: (Product) -> T
): List<T> {
    return products
        .filter(filtro)
        .map(transformacion)
}

fun mostrarMenuPrincipal() {
    println()
    println("=".repeat(50))
    println("      SIMULADOR DE LÓGICA DE NEGOCIO")
    println("=".repeat(50))
    println("1. Iniciar sesión")
    println("2. Ver catálogo de productos")
    println("3. Agregar producto al carrito")
    println("4. Generar recibo y calcular total")
    println("5. Salir")
    println("=".repeat(50))
    print("Seleccione una opción: ")
}

fun mostrarCatalogo(products: List<Product>) {
    println()
    println("-".repeat(65))
    println("CATÁLOGO DE PRODUCTOS DISPONIBLES")
    println("-".repeat(65))

    val hayProductosAgotados = products.any { producto ->
        producto.stock == 0
    }

    val productosDisponibles = procesarProductos(
        products = products,

        filtro = { producto ->
            producto.stock > 0
        },

        transformacion = { producto ->
            "${producto.id}: ${producto.name} - " +
                "$${String.format("%.2f", producto.price)} - " +
                "Stock: ${producto.stock}"
        }
    )

    productosDisponibles.forEach { linea ->
        println(linea)
    }

    if (hayProductosAgotados) {
        println()
        println(
            "Nota: los productos agotados no se muestran " +
                "en el catálogo."
        )
    }

    println("-".repeat(65))
}

fun autenticarUsuario(users: List<User>): User? {
    var intentosRealizados = 0
    val maximoIntentos = 3

    while (intentosRealizados < maximoIntentos) {
        println()
        println("--- INTENTO ${intentosRealizados + 1} DE $maximoIntentos ---")
        print("Ingrese su ID de usuario: ")

        val userId = readlnOrNull()?.trim().orEmpty()
        val usuarioEncontrado = users.find {
            it.id.equals(userId, ignoreCase = true)
        }

        if (usuarioEncontrado != null) {
            println(" ¡Bienvenido, ${usuarioEncontrado.name}!")
            println(
                "Membresía: " +
                    "${usuarioEncontrado.membershipLevel.displayName}"
            )

            return usuarioEncontrado
        }

        intentosRealizados++

        if (intentosRealizados < maximoIntentos) {
            println(" Usuario no encontrado. Intente nuevamente.")
        }
    }

    println(" Se alcanzó el máximo de intentos.")
    return null
}

fun agregarProductoAlCarrito(
    products: List<Product>,
    carrito: Carrito
) {
    println()
    print("Ingrese el ID del producto: ")

    val productId = readlnOrNull()
        ?.trim()
        .orEmpty()

    val productoEncontrado = products.find { producto ->
        producto.id.equals(productId, ignoreCase = true)
    }

    if (productoEncontrado == null) {
        println("Producto no encontrado.")
        return
    }

    var cantidad: Int? = null

    while (cantidad == null) {
        print("Ingrese la cantidad (número entero positivo): ")

        val cantidadIngresada = readlnOrNull()
            ?.trim()
            ?.toIntOrNull()

        when {
            cantidadIngresada == null || cantidadIngresada <= 0 -> {
                println(
                    "La cantidad debe ser un número entero mayor que 0."
                )
            }

            !productoEncontrado.tieneStock(cantidadIngresada) -> {
                println(
                    "Stock insuficiente. Disponibles: " +
                        "${productoEncontrado.stock}"
                )
            }

            else -> {
                cantidad = cantidadIngresada
            }
        }
    }

    val productoAgregado = carrito.agregarProducto(
        producto = productoEncontrado,
        cantidad = cantidad
    )

    if (productoAgregado) {
        println(
            "${cantidad}x ${productoEncontrado.name} " +
                "agregado al carrito."
        )

        println(
            "Stock restante: ${productoEncontrado.stock}"
        )
    } else {
        println("No fue posible agregar el producto.")
    }
}

fun generarTransaccion(
    carrito: Carrito
): Transaction {
    val usuario = carrito.usuario
    val subtotal = carrito.calcularSubtotal()

    val calcularDescuento: (Double, Int) -> Double =
        { monto, porcentaje ->
            monto * porcentaje / 100.0
        }

    val descuento = calcularDescuento(
        subtotal,
        usuario.membershipLevel.discountPercentage
    )

    val subtotalConDescuento = subtotal - descuento
    val iva = subtotalConDescuento * 0.15
    val total = subtotalConDescuento + iva

    return Transaction(
        user = usuario,
        items = carrito.obtenerElementos(),
        subtotal = subtotal.roundTo(2),
        discount = descuento.roundTo(2),
        subtotalWithDiscount = subtotalConDescuento.roundTo(2),
        iva = iva.roundTo(2),
        total = total.roundTo(2)
    )
}

fun main() {
    // 1. Configuración inicial
    val users = listOf(
        User("U001", "Emma Johnson", MembershipLevel.BASIC),
        User("U002", "Liam Anderson", MembershipLevel.SILVER),
        User("U003", "Sophie Williams", MembershipLevel.GOLD),
        User("U004", "Noah Thompson", MembershipLevel.BASIC),
        User("U005", "Olivia Brown", MembershipLevel.SILVER),
        User("U006", "Lucas Martin", MembershipLevel.GOLD)
    )

    val products = listOf(
        Product("P001", "Laptop", 1200.00, 5),
        Product("P002", "Mouse", 25.50, 20),
        Product("P003", "Teclado", 45.90, 15),
        Product("P004", "Monitor", 350.00, 8),
        Product("P005", "Audífonos", 89.99, 12),
        Product("P006", "Cámara Web HD", 65.00, 10),
        Product("P007", "Disco SSD 1 TB", 110.50, 7),
        Product("P008", "Memoria USB 128 GB", 28.75, 25),
        Product("P009", "Parlante Portátil", 55.90, 14),
        Product("P010", "Base Refrigerante", 32.40, 18)
    )

    println("=".repeat(50))
    println("   BIENVENIDO AL SIMULADOR DE MEMBRESÍAS")
    println("=".repeat(50))

    var usuarioActual: User? = null
    var carritoActual: Carrito? = null
    var programaActivo = true

    while (programaActivo) {
        mostrarMenuPrincipal()

        val opcion = readlnOrNull()
            ?.trim()
            ?.toIntOrNull()

        when (opcion) {
            1 -> {
                if (usuarioActual != null) {
                    println(
                        "Ya existe una sesión iniciada como " +
                            "${usuarioActual.name}."
                    )
                } else {
                    val usuarioAutenticado = autenticarUsuario(users)

                    if (usuarioAutenticado == null) {
                        println("No fue posible iniciar sesión.")
                    } else {
                        usuarioActual = usuarioAutenticado
                        carritoActual = Carrito(usuarioAutenticado)

                        println(
                            "Carrito creado para ${usuarioAutenticado.name}."
                        )
                    }
                }
            }

            2 -> {
                if (usuarioActual == null) {
                    println(" Primero debe iniciar sesión.")
                } else {
                    mostrarCatalogo(products)
                }
            }

            3 -> {
                val carritoUsuario = carritoActual

                if (usuarioActual == null || carritoUsuario == null) {
                    println("Primero debe iniciar sesión.")
                } else {
                    agregarProductoAlCarrito(
                        products = products,
                        carrito = carritoUsuario
                    )
                }
            }

            4 -> {
                val carritoUsuario = carritoActual

                if (usuarioActual == null || carritoUsuario == null) {
                    println("Primero debe iniciar sesión.")
                } else if (carritoUsuario.estaVacio()) {
                    println("El carrito está vacío.")
                } else {
                    val transaction = generarTransaccion(
                        carrito = carritoUsuario
                    )

                    println()
                    transaction.printReport()

                    println(
                        "Cantidad total de unidades: " +
                            carritoUsuario.cantidadDeProductos()
                    )
                }
            }

            5 -> {
                programaActivo = false
                println()
                println("Gracias por utilizar el simulador.")
                println("Programa finalizado correctamente.")
            }

            else -> {
                println(" Opción inválida. Seleccione una opción del 1 al 5.")
            }
        }
    }
}