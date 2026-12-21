package com.temperoarretado.ordermealsrestaurantversion1.data

import com.temperoarretado.ordermealsrestaurantversion1.R
import com.temperoarretado.ordermealsrestaurantversion1.model.Product
import com.temperoarretado.ordermealsrestaurantversion1.model.ProductCategory

object InitialMenuCatalog {

    val products: List<Product> = listOf(
        // Entradas
        Product(
            id = "starter_01",
            name = "Acarajé",
            description = "Bolinho frito de massa de feijão-fradinho recheado com vatapá, camarão seco, caruru e salada.",
            preparationTimeMinutes = 30,
            priceInCents = 1400,
            category = ProductCategory.STARTER,
            imageRes = R.drawable.meals1,
            imageAudioDescription = "Acarajé dourado e crocante servido aberto, recheado com vatapá cremoso alaranjado, camarões secos por cima e salada fresca de tomate e cebola."
        ),
        Product(
            id = "starter_02",
            name = "Tapioca à Moda Cearense",
            description = "Massa fina e crocante feita com goma de mandioca, recheada com queijo coalho, carne de sol e leite de coco.",
            preparationTimeMinutes = 20,
            priceInCents = 1000,
            category = ProductCategory.STARTER,
            imageRes = R.drawable.meals1,
            imageAudioDescription = "Tapioca branca dobrada ao meio em prato rústico, deixando à mostra o recheio de carne de sol desfiada e queijo coalho derretido."
        ),
        Product(
            id = "starter_03",
            name = "Pastel de Arraia",
            description = "Pastel frito de massa fina e crocante, recheado com carne de arraia desfiada, cebola, alho, coentro e pimenta.",
            preparationTimeMinutes = 35,
            priceInCents = 1600,
            category = ProductCategory.STARTER,
            imageRes = R.drawable.meals1,
            imageAudioDescription = "Porção de pastéis dourados e sequinhos servidos sobre papel pardo com fatias de limão e molho de pimenta ao lado."
        ),
        Product(
            id = "starter_04",
            name = "Camarão no Abacaxi",
            description = "Camarões cozidos ao creme de leite, queijo ralado e temperos, servidos e gratinados na casca do abacaxi.",
            preparationTimeMinutes = 35,
            priceInCents = 1800,
            category = ProductCategory.STARTER,
            imageRes = R.drawable.meals1,
            imageAudioDescription = "Metade de um abacaxi servindo como tigela, recheada com camarões ao molho cremoso e cobertura de queijo gratinado dourado."
        ),

        // Pratos Principais
        Product(
            id = "main_01",
            name = "Baião de Dois com Carne de Sol",
            description = "Arroz e feijão verde cremoso com queijo coalho, nata fresca e carne de sol acebolada na manteiga da terra.",
            preparationTimeMinutes = 35,
            priceInCents = 4200,
            category = ProductCategory.MAIN_COURSE,
            imageRes = R.drawable.meals1,
            imageAudioDescription = "Prato farto de baião de dois com arroz, feijão verde e cubos de queijo coalho, acompanhado por tiras de carne de sol acebolada."
        ),
        Product(
            id = "main_02",
            name = "Moqueca de Peixe Arretada",
            description = "Postas de peixe cozidas no leite de coco, azeite de dendê, pimentões e coentro. Acompanha arroz branco e pirão.",
            preparationTimeMinutes = 40,
            priceInCents = 5400,
            category = ProductCategory.MAIN_COURSE,
            imageRes = R.drawable.meals1,
            imageAudioDescription = "Panela de barro com moqueca de peixe em molho vibrante de dendê, pimentões coloridos e coentro fresco, servida com arroz branco e pirão."
        ),
        Product(
            id = "main_03",
            name = "Escondidinho de Carne de Sol",
            description = "Purê cremoso de macaxeira recheado com carne de sol desfiada e gratinado com queijo coalho.",
            preparationTimeMinutes = 30,
            priceInCents = 3800,
            category = ProductCategory.MAIN_COURSE,
            imageRes = R.drawable.meals1,
            imageAudioDescription = "Travessa individual com purê de macaxeira coberto por camada de queijo gratinado dourado, revelando carne de sol desfiada no interior."
        ),

        // Bebidas
        Product(
            id = "drink_01",
            name = "Suco de Cajá Natural",
            description = "Suco natural da polpa de cajá gelado (400 ml).",
            preparationTimeMinutes = 5,
            priceInCents = 900,
            category = ProductCategory.DRINKS,
            imageRes = R.drawable.meals1,
            imageAudioDescription = "Copo alto de vidro transparente com suco de cajá amarelo vibrante, gelo e gotículas de condensação na superfície."
        ),
        Product(
            id = "drink_02",
            name = "Água de Coco Gelada",
            description = "Água de coco verde servida bem gelada (400 ml).",
            preparationTimeMinutes = 5,
            priceInCents = 800,
            category = ProductCategory.DRINKS,
            imageRes = R.drawable.meals1,
            imageAudioDescription = "Copo gelado de água de coco cristalina com cubos de gelo ao lado de um coco verde fresco."
        ),
        Product(
            id = "drink_03",
            name = "Cajuína Tradicional",
            description = "Bebida nordestina clarificada de caju, gelada (350 ml).",
            preparationTimeMinutes = 5,
            priceInCents = 1000,
            category = ProductCategory.DRINKS,
            imageRes = R.drawable.meals1,
            imageAudioDescription = "Garrafa de vidro e copo com cajuína de tom âmbar dourado e translúcido, servida bem gelada."
        ),

        // Sobremesas
        Product(
            id = "dessert_01",
            name = "Cartola Nordestina",
            description = "Banana frita na manteiga da terra coberta com queijo manteiga derretido, açúcar e canela.",
            preparationTimeMinutes = 15,
            priceInCents = 1800,
            category = ProductCategory.DESSERTS,
            imageRes = R.drawable.meals1,
            imageAudioDescription = "Fatias de banana douradas cobertas por queijo manteiga derretido e polvilhadas generosamente com açúcar e canela em prato branco."
        ),
        Product(
            id = "dessert_02",
            name = "Cocada Cremosa de Colher",
            description = "Cocada artesanal de coco fresco com leite condensado, servida morna.",
            preparationTimeMinutes = 10,
            priceInCents = 1400,
            category = ProductCategory.DESSERTS,
            imageRes = R.drawable.meals1,
            imageAudioDescription = "Tigela pequena com cocada cremosa de cor clara e fios de coco fresco ralado, servida com uma colher de sobremesa."
        ),
        Product(
            id = "dessert_03",
            name = "Pudim de Tapioca",
            description = "Pudim cremoso de tapioca granulada com calda caramelizada e coco ralado.",
            preparationTimeMinutes = 10,
            priceInCents = 1500,
            category = ProductCategory.DESSERTS,
            imageRes = R.drawable.meals1,
            imageAudioDescription = "Fatia de pudim branco de tapioca com textura delicada, regada com calda brilhante de caramelo e coco ralado por cima."
        )
    )
}
