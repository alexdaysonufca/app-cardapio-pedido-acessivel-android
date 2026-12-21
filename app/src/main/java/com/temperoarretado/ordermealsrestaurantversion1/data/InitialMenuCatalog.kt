package com.temperoarretado.ordermealsrestaurantversion1.data

import com.temperoarretado.ordermealsrestaurantversion1.R
import com.temperoarretado.ordermealsrestaurantversion1.model.Product
import com.temperoarretado.ordermealsrestaurantversion1.model.ProductCategory

/**
 * Catálogo inicial de pratos típicos do Ceará e do Nordeste.
 * Todas as URLs de imagem são hospedadas no Wikimedia Commons (licença livre / Creative Commons).
 */
object InitialMenuCatalog {

    val products: List<Product> = listOf(
        // Entradas
        Product(
            id = "starter_01",
            name = "Casquinha de Caranguejo Cearense",
            description = "Clássico da tradicional quinta do caranguejo em Fortaleza: carne de caranguejo refogada no leite de coco, cheiro-verde e pimentões, gratinada com farofa crocante.",
            preparationTimeMinutes = 25,
            priceInCents = 1800,
            category = ProductCategory.STARTER,
            imageRes = R.drawable.meals1,
            imageUrl = "https://commons.wikimedia.org/wiki/Special:FilePath/Casquinha_de_siri.jpg?width=600",
            imageAudioDescription = "Casquinha de caranguejo servida em concha natural, recheada com carne de caranguejo cremosa ao leite de coco e coberta por farofa dourada crocante com fatia de limão ao lado."
        ),
        Product(
            id = "starter_02",
            name = "Tapioca à Moda Cearense",
            description = "Massa fina e crocante feita com goma de mandioca, recheada com queijo coalho, carne de sol e leite de coco.",
            preparationTimeMinutes = 20,
            priceInCents = 1000,
            category = ProductCategory.STARTER,
            imageRes = R.drawable.meals1,
            imageUrl = "https://commons.wikimedia.org/wiki/Special:FilePath/A_plate_of_Tapioca.jpg?width=600",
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
            imageUrl = "https://commons.wikimedia.org/wiki/Special:FilePath/Brazilian_pastel.jpg?width=600",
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
            imageUrl = "https://commons.wikimedia.org/wiki/Special:FilePath/Por%C3%A7%C3%A3o_de_Camar%C3%A3o_servida_no_Quiosque_37-38_-_panoramio.jpg?width=600",
            imageAudioDescription = "Porção generosa de camarões dourados temperados, servidos bem quentes com molho cremoso e toque tropical de abacaxi."
        ),

        // Pratos Principais
        Product(
            id = "main_01",
            name = "Baião de Dois com Carne de Sol",
            description = "Clássico cearense de arroz e feijão verde cremoso com queijo coalho, nata fresca e carne de sol acebolada na manteiga da terra.",
            preparationTimeMinutes = 35,
            priceInCents = 4200,
            category = ProductCategory.MAIN_COURSE,
            imageRes = R.drawable.meals1,
            imageUrl = "https://commons.wikimedia.org/wiki/Special:FilePath/Bai%C3%A3o_de_dois.jpg?width=600",
            imageAudioDescription = "Prato farto de baião de dois cearense com arroz, feijão verde e cubos de queijo coalho, acompanhado por tiras de carne de sol acebolada."
        ),
        Product(
            id = "main_02",
            name = "Peixada Cearense / Moqueca Arretada",
            description = "Postas de peixe cozidas no leite de coco, legumes frescos, pimentões e coentro. Acompanha arroz branco e pirão.",
            preparationTimeMinutes = 40,
            priceInCents = 5400,
            category = ProductCategory.MAIN_COURSE,
            imageRes = R.drawable.meals1,
            imageUrl = "https://commons.wikimedia.org/wiki/Special:FilePath/Moqueca.jpg?width=600",
            imageAudioDescription = "Panela de barro com postas de peixe em molho aromático de leite de coco, pimentões coloridos e coentro fresco, servida com arroz branco e pirão."
        ),
        Product(
            id = "main_03",
            name = "Escondidinho de Camarão Cearense",
            description = "Purê cremoso de macaxeira recheado com camarões refogados na manteiga da terra e gratinado com queijo coalho.",
            preparationTimeMinutes = 30,
            priceInCents = 4400,
            category = ProductCategory.MAIN_COURSE,
            imageRes = R.drawable.meals1,
            imageUrl = "https://commons.wikimedia.org/wiki/Special:FilePath/Escondidinho_de_camar%C3%A3o.jpg?width=600",
            imageAudioDescription = "Travessa individual com purê de macaxeira coberto por camada de queijo coalho gratinado dourado, revelando camarões refogados no interior."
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
            imageUrl = "https://commons.wikimedia.org/wiki/Special:FilePath/CajA-DSC7161.jpg?width=600",
            imageAudioDescription = "Frutas frescas de cajá amarelo-dourado usadas no preparo do suco natural gelado, com aroma cítrico característico do Nordeste."
        ),
        Product(
            id = "drink_02",
            name = "Água de Coco Gelada",
            description = "Água de coco verde do litoral cearense servida bem gelada (400 ml).",
            preparationTimeMinutes = 5,
            priceInCents = 800,
            category = ProductCategory.DRINKS,
            imageRes = R.drawable.meals1,
            imageUrl = "https://commons.wikimedia.org/wiki/Special:FilePath/Fresh_coconut_water.jpg?width=600",
            imageAudioDescription = "Coco verde fresco aberto com água de coco cristalina bem gelada, servida com canudo."
        ),
        Product(
            id = "drink_03",
            name = "Cajuína Tradicional",
            description = "Bebida nordestina clarificada de caju, gelada (350 ml).",
            preparationTimeMinutes = 5,
            priceInCents = 1000,
            category = ProductCategory.DRINKS,
            imageRes = R.drawable.meals1,
            imageUrl = "https://commons.wikimedia.org/wiki/Special:FilePath/Cajuina.jpg?width=600",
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
            imageUrl = "https://commons.wikimedia.org/wiki/Special:FilePath/10-2025_Cartola.jpg?width=600",
            imageAudioDescription = "Fatias de banana douradas cobertas por queijo manteiga derretido e polvilhadas generosamente com açúcar e canela em prato branco."
        ),
        Product(
            id = "dessert_02",
            name = "Cocada Branca Cremosa",
            description = "Cocada artesanal de coco fresco com leite condensado, servida morna.",
            preparationTimeMinutes = 10,
            priceInCents = 1400,
            category = ProductCategory.DESSERTS,
            imageRes = R.drawable.meals1,
            imageUrl = "https://commons.wikimedia.org/wiki/Special:FilePath/Cocada_branca_-_iguaria_brasileira_(1).jpg?width=600",
            imageAudioDescription = "Porção de cocada branca artesanal feita com fios de coco fresco ralado, textura macia e brilho suave."
        ),
        Product(
            id = "dessert_03",
            name = "Pudim de Nata Cearense",
            description = "Pudim cremoso de nata fresca com calda caramelizada.",
            preparationTimeMinutes = 10,
            priceInCents = 1500,
            category = ProductCategory.DESSERTS,
            imageRes = R.drawable.meals1,
            imageUrl = "https://commons.wikimedia.org/wiki/Special:FilePath/Pudim_de_nata.jpg?width=600",
            imageAudioDescription = "Fatia de pudim cremoso de nata com textura aveludada, regada com calda brilhante de caramelo."
        )
    )
}
