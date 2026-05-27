package com.example

object FitTrackOfflineFoodDB {
    val FOODS = listOf(
        MealItem("f1", "Huevos Enteros (2 unidades)", 143, 13, 1, 10, "proteina", "2 uds"),
        MealItem("f2", "Pechuga de Pollo Asada", 165, 31, 0, 3, "proteina", "100g"),
        MealItem("f3", "Atún en Agua Enlatado", 116, 26, 0, 1, "proteina", "100g"),
        MealItem("f4", "Carne de Res Molida (Magra)", 250, 26, 0, 15, "proteina", "100g"),
        MealItem("f5", "Salmón a la Plancha", 206, 22, 0, 12, "proteina", "100g"),
        MealItem("f6", "Proteína de Suero (Whey Gold)", 120, 24, 3, 1, "proteina", "1 scoop (30g)"),
        MealItem("f7", "Yogur Griego Natural", 59, 10, 3, 0, "lacteo", "100g"),
        MealItem("f8", "Leche Semidescremada", 122, 9, 12, 4, "lacteo", "1 vaso (240ml)"),
        MealItem("f9", "Queso Blanco Campesino", 240, 18, 2, 17, "lacteo", "100g"),
        MealItem("f10", "Arroz Blanco Cocido", 130, 2, 28, 0, "carbohidrato", "100g"),
        MealItem("f11", "Arroz Integral Cocido", 111, 2, 23, 1, "carbohidrato", "100g"),
        MealItem("f12", "Pan Integral Cortado", 80, 4, 15, 1, "carbohidrato", "1 tajada"),
        MealItem("f13", "Pasta de sémola Cocida", 131, 5, 25, 1, "carbohidrato", "100g"),
        MealItem("f14", "Avena en Hojuelas", 150, 5, 27, 2, "carbohidrato", "40g"),
        MealItem("f15", "Papa Cocida Sancochada", 77, 2, 17, 0, "carbohidrato", "100g"),
        MealItem("f16", "Yuca Cocida (Mandioca)", 160, 1, 38, 0, "carbohidrato", "100g"),
        MealItem("f17", "Arepa de Maíz Blanco", 150, 3, 31, 1, "carbohidrato", "1 unidad mid (75g)"),
        MealItem("f18", "Plátano Maduro Cocido", 122, 1, 32, 0, "carbohidrato", "100g"),
        MealItem("f19", "Plátano Verde Frito (Patacón)", 220, 1, 30, 10, "carbohidrato", "1 unidad grande"),
        MealItem("f20", "Manzana Roja", 52, 0, 14, 0, "fruta", "1 unidad mediana"),
        MealItem("f21", "Naranja de Mesa", 47, 1, 12, 0, "fruta", "1 unidad mediana"),
        MealItem("f22", "Mango Dulce", 60, 1, 15, 0, "fruta", "100g"),
        MealItem("f23", "Fresas Frescas", 32, 0, 8, 0, "fruta", "100g"),
        MealItem("f24", "Aguacate Hass", 160, 2, 9, 15, "grasa", "100g"),
        MealItem("f25", "Mantequilla de Maní", 188, 8, 6, 16, "grasa", "1 cucharada (32g)"),
        MealItem("f26", "Nueces Mixtas u Almendras", 164, 5, 5, 14, "grasa", "1 puñado (28g)"),
        MealItem("f27", "Aceite de Oliva Extra Virgen", 119, 0, 0, 14, "grasa", "1 cucharada (13ml)"),
        MealItem("f28", "Arroz con Pollo Criollo", 350, 18, 48, 10, "otro", "1 plato (250g)"),
        MealItem("f29", "Sancocho Trifásico Tradicional", 420, 24, 55, 12, "otro", "1 taza de sancocho"),
        MealItem("f30", "Ensalada Verde de Aguacate", 110, 1, 6, 9, "verdura", "1 porción grande"),
        MealItem("f31", "Desayuno Típico (Huevo/Arepa)", 380, 15, 45, 16, "otro", "1 porción de mesa"),
        MealItem("f32", "Almuerzo Ejecutivo Regular", 650, 30, 85, 20, "otro", "1 plato estándar"),
        MealItem("f33", "Cena Ligera de Pechuga", 310, 32, 25, 5, "otro", "1 porción de mesa")
    )

    fun searchFoodOffline(query: String): MealItem? {
        val cleanQuery = query.lowercase().trim()
        // Try exact match first
        val exact = FOODS.firstOrNull { cleanQuery.contains(it.name.lowercase().split("(")[0].trim()) }
        if (exact != null) return exact
        // Try substring contains
        val matched = FOODS.firstOrNull { 
            cleanQuery.contains(it.name.lowercase()) || 
            it.name.lowercase().contains(cleanQuery) ||
            cleanQuery.split(" ").any { word -> word.length > 3 && it.name.lowercase().contains(word) }
        }
        return matched
    }
}
