package com.temperoarretado.ordermealsrestaurantversion1.data

import com.temperoarretado.ordermealsrestaurantversion1.R
import com.temperoarretado.ordermealsrestaurantversion1.model.Product
import com.temperoarretado.ordermealsrestaurantversion1.model.ProductCategory

interface MenuRepository {
    fun getAllProducts(): List<Product>
    fun getProductsByCategory(category: ProductCategory?): List<Product>
}

class LocalMenuRepository : MenuRepository {

    private val products = listOf(
        // Entradas
        Product(
            id = "starter_01",
            name = "Acarajé",
            description = "Bolinho frito de massa de feijão-fradinho recheado com vatapá, camarão seco, caruru e salada.",
            preparationTimeMinutes = 30,
            priceInCents = 1400,
            category = ProductCategory.STARTER,
            imageRes = R.drawable.meals1
        ),
        Product(
            id = "starter_02",
            name = "Tapioca à Moda Cearense",
            description = "Massa fina e crocante feita com goma de mandioca, recheada com queijo coalho, carne de sol e leite de coco.",
            preparationTimeMinutes = 20,
            priceInCents = 1000,
            category = ProductCategory.STARTER,
            imageRes = R.drawable.meals1
        ),
        Product(
            id = "starter_03",
            name = "Pastel de Arraia",
            description = "Pastel frito de massa fina e crocante, recheado com carne de arraia desfiada, cebola, alho, coentro e pimenta.",
            preparationTimeMinutes = 35,
            priceInCents = 1600,
            category = ProductCategory.STARTER,
            imageRes = R.drawable.meals1
        ),
        Product(
            id = "starter_04",
            name = "Camarão no Abacaxi",
            description = "Camarões cozidos ao creme de leite, queijo ralado e temperos, servidos e gratinados na casca do abacaxi.",
            preparationTimeMinutes = 35,
            priceInCents = 1800,
            category = ProductCategory.STARTER,
            imageRes = R.drawable.meals1
        ),

        // Pratos Principais
        Product(
            id = "main_01",
            name = "Baião de Dois com Carne de Sol",
            description = "Arroz e feijão verde cremoso com queijo coalho, nata fresca e carne de sol acebolada na manteiga da terra.",
            preparationTimeMinutes = 35,
            priceInCents = 4200,
            category = ProductCategory.MAIN_COURSE,
            imageRes = R.drawable.meals1
        ),
        Product(
            id = "main_02",
            name = "Moqueca de Peixe Arretada",
            description = "Postas de peixe cozidas no leite de coco, azeite de dendê, pimentões e coentro. Acompanha arroz branco e pirão.",
            preparationTimeMinutes = 40,
            priceInCents = 5400,
            category = ProductCategory.MAIN_COURSE,
            imageRes = R.drawable.meals1
        ),
        Product(
            id = "main_03",
            name = "Escondidinho de Carne de Sol",
            description = "Purê cremoso de macaxeira recheado com carne de sol desfiada e gratinado com queijo coalho.",
            preparationTimeMinutes = 30,
            priceInCents = 3800,
            category = ProductCategory.MAIN_COURSE,
            imageRes = R.drawable.meals1
        ),

        // Bebidas
        Product(
            id = "drink_01",
            name = "Suco de Cajá Natural",
            description = "Suco natural da polpa de cajá gelado (400 ml).",
            preparationTimeMinutes = 5,
            priceInCents = 900,
            category = ProductCategory.DRINKS,
            imageRes = R.drawable.meals1
        ),
        Product(
            id = "drink_02",
            name = "Água de Coco Gelada",
            description = "Água de coco verde servida bem gelada (400 ml).",
            preparationTimeMinutes = 5,
            priceInCents = 800,
            category = ProductCategory.DRINKS,
            imageRes = R.drawable.meals1
        ),
        Product(
            id = "drink_03",
            name = "Cajuína Tradicional",
            description = "Bebida nordestina clarificada de caju, gelada (350 ml).",
            preparationTimeMinutes = 5,
            priceInCents = 1000,
            category = ProductCategory.DRINKS,
            imageRes = R.drawable.meals1
        ),

        // Sobremesas
        Product(
            id = "dessert_01",
            name = "Cartola Nordestina",
            description = "Banana frita na manteiga da terra coberta com queijo manteiga derretido, açúcar e canela.",
            preparationTimeMinutes = 15,
            priceInCents = 1800,
            category = ProductCategory.DESSERTS,
            imageRes = R.drawable.meals1
        ),
        Product(
            id = "dessert_02",
            name = "Cocada Cremosa de Colher",
            description = "Cocada artesanal de coco fresco com leite condensado, servida morna.",
            preparationTimeMinutes = 10,
            priceInCents = 1400,
            category = ProductCategory.DESSERTS,
            imageRes = R.drawable.meals1
        ),
        Product(
            id = "dessert_03",
            name = "Pudim de Tapioca",
            description = "Pudim cremoso de tapioca granulada com calda caramelizada e coco ralado.",
            preparationTimeMinutes = 10,
            priceInCents = 1500,
            category = ProductCategory.DESSERTS,
            imageRes = R.drawable.meals1
        )
    )

    override fun getAllProducts(): List<Product> = products

    override fun getProductsByCategory(category: ProductCategory?): List<Product> {
        if (category == null) return products
        return products.filter { it.category == category }
    }
}
