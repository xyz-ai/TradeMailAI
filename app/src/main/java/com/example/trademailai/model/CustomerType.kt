package com.example.trademailai.model

enum class CustomerType(val displayName: String, val promptValue: String) {
    IMPORTER(displayName = "Importer", promptValue = "importer"),
    WHOLESALER(displayName = "Wholesaler", promptValue = "wholesaler"),
    RETAILER(displayName = "Retailer", promptValue = "retailer"),
}
