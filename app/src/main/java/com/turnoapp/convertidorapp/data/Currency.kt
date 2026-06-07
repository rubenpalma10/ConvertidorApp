package com.turnoapp.convertidorapp.data

// Monedas destino disponibles en la app
enum class Currency(val code: String, val label: String, val symbol: String) {
    GTQ("GTQ", "Quetzal guatemalteco", "Q"),
    HNL("HNL", "Lempira hondureño", "L"),
    NIO("NIO", "Córdoba nicaragüense", "C$"),
    MXN("MXN", "Peso mexicano", "$")
}
