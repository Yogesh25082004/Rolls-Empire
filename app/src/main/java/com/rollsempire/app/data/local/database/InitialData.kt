package com.rollsempire.app.data.local.database

import com.rollsempire.app.data.local.entity.FoodEntity

object InitialData {
    val initialMenuItems = listOf(
        // BASIC ROLLS
        FoodEntity(
            name = "Mix Veg Roll",
            category = "Basic Rolls",
            description = "Crispy mixed vegetable patty with fresh veggies and signature sauces",
            price = 55.0,
            imageResName = "ic_mix_veg_roll",
            isVeg = true
        ),
        FoodEntity(
            name = "Aloo Tikki Roll",
            category = "Basic Rolls",
            description = "Spiced potato tikki served with mint chutney and crisp onions",
            price = 55.0,
            imageResName = "ic_aloo_tikki_roll",
            isVeg = true
        ),
        FoodEntity(
            name = "Aloo Tikki Creamy Roll",
            category = "Basic Rolls",
            description = "Golden aloo tikki dripping with rich garlic mayonnaise cream",
            price = 65.0,
            imageResName = "ic_aloo_creamy_roll",
            isVeg = true
        ),
        FoodEntity(
            name = "Noodle Roll",
            category = "Basic Rolls",
            description = "Wok-tossed Hakka noodles wrapped inside a soft buttered paratha",
            price = 65.0,
            imageResName = "ic_noodle_roll",
            isVeg = true
        ),
        FoodEntity(
            name = "Maggi Roll",
            category = "Basic Rolls",
            description = "Indian classic street style masala Maggi stuffed in a warm roll",
            price = 65.0,
            imageResName = "ic_maggi_roll",
            isVeg = true
        ),

        // CHAAP ROLLS
        FoodEntity(
            name = "Malai Chaap Roll",
            category = "Chaap Rolls",
            description = "Tender soya chaap marinated in rich cashew cream and spices",
            price = 65.0,
            imageResName = "ic_malai_chaap_roll",
            isVeg = true
        ),
        FoodEntity(
            name = "Afghani Chaap Roll",
            category = "Chaap Rolls",
            description = "Richly seasoned Afghani spiced soya chaap grilled over charcoal",
            price = 75.0,
            imageResName = "ic_afghani_chaap_roll",
            isVeg = true
        ),
        FoodEntity(
            name = "Chilli Chaap Roll",
            category = "Chaap Rolls",
            description = "Indo-Chinese style chilli soya chaap tossed with capsicum",
            price = 75.0,
            imageResName = "ic_chilli_chaap_roll",
            isVeg = true
        ),
        FoodEntity(
            name = "Achari Chaap Roll",
            category = "Chaap Rolls",
            description = "Zesty pickling spice achari soya chaap with pickled onions",
            price = 85.0,
            imageResName = "ic_achari_chaap_roll",
            isVeg = true
        ),

        // PANEER ROLLS
        FoodEntity(
            name = "Paneer Tikka Roll",
            category = "Paneer Rolls",
            description = "Charcoal grilled paneer cubes infused with tandoori spices",
            price = 85.0,
            imageResName = "ic_paneer_tikka_roll",
            isVeg = true
        ),
        FoodEntity(
            name = "Paneer Bhurji Roll",
            category = "Paneer Rolls",
            description = "Scrambled cottage cheese cooked with caramelised onions & tomatoes",
            price = 95.0,
            imageResName = "ic_paneer_bhurji_roll",
            isVeg = true
        ),
        FoodEntity(
            name = "Paneer Malai Roll",
            category = "Paneer Rolls",
            description = "Soft paneer cubes drenched in silky cream and mild white pepper",
            price = 95.0,
            imageResName = "ic_paneer_malai_roll",
            isVeg = true
        ),
        FoodEntity(
            name = "Chilli Paneer Roll",
            category = "Paneer Rolls",
            description = "Crispy cottage cheese tossed in fiery soy garlic chilli sauce",
            price = 105.0,
            imageResName = "ic_chilli_paneer_roll",
            isVeg = true
        ),
        FoodEntity(
            name = "Achari Paneer Roll",
            category = "Paneer Rolls",
            description = "Tangy Indian achari masala marinated fresh paneer roll",
            price = 105.0,
            imageResName = "ic_achari_paneer_roll",
            isVeg = true
        ),
        FoodEntity(
            name = "Tandoori Paneer Roll",
            category = "Paneer Rolls",
            description = "Classic clay-oven roasted tandoori paneer wrapped in flaky laccha",
            price = 105.0,
            imageResName = "ic_tandoori_paneer_roll",
            isVeg = true
        ),
        FoodEntity(
            name = "Cheese Paneer Roll",
            category = "Paneer Rolls",
            description = "Paneer roll overflowing with melted mozarella and cheddar cheese",
            price = 105.0,
            imageResName = "ic_cheese_paneer_roll",
            isVeg = true
        ),

        // MUSHROOM ROLLS
        FoodEntity(
            name = "Mushroom Roll",
            category = "Mushroom Rolls",
            description = "Fresh button mushrooms sautéed with herbs and garlic butter",
            price = 75.0,
            imageResName = "ic_mushroom_roll",
            isVeg = true
        ),
        FoodEntity(
            name = "Chilli Mushroom Roll",
            category = "Mushroom Rolls",
            description = "Crunchy button mushrooms tossed in spicy chilli garlic sauce",
            price = 85.0,
            imageResName = "ic_chilli_mushroom_roll",
            isVeg = true
        ),
        FoodEntity(
            name = "Spicy Mushroom Roll",
            category = "Mushroom Rolls",
            description = "Fiery red chilli spiced sautéed mushroom roll",
            price = 85.0,
            imageResName = "ic_spicy_mushroom_roll",
            isVeg = true
        ),
        FoodEntity(
            name = "Mushroom Tikka Roll",
            category = "Mushroom Rolls",
            description = "Tandoori roasted mushrooms layered with mint chutney and rings",
            price = 95.0,
            imageResName = "ic_mushroom_tikka_roll",
            isVeg = true
        ),

        // CUSTOMISED ROLL
        FoodEntity(
            name = "Any Customised Roll",
            category = "Customised Rolls",
            description = "Create your own customized master roll with favorite bases, fillings, and sauces",
            price = 115.0,
            imageResName = "ic_customised_roll",
            isVeg = true
        ),

        // ADDITIONAL CHAAP OPTIONS
        FoodEntity(
            name = "Malai Chaap",
            category = "Additional Chaap",
            description = "Classic creamy malai soya chaap served with mint chutney",
            price = 80.0, // Full price by default
            imageResName = "ic_malai_chaap_dish",
            isVeg = true,
            halfPrice = 40.0,
            fullPrice = 80.0
        ),
        FoodEntity(
            name = "Spicy Malai Chaap",
            category = "Additional Chaap",
            description = "Spicy variant of cream marinated soya chaap grilled over flames",
            price = 80.0,
            imageResName = "ic_spicy_malai_chaap_dish",
            isVeg = true,
            halfPrice = 50.0,
            fullPrice = 80.0
        ),
        FoodEntity(
            name = "Afghani Chaap",
            category = "Additional Chaap",
            description = "Afghani spiced soya chaap cooked with crushed pepper and cream",
            price = 80.0,
            imageResName = "ic_afghani_chaap_dish",
            isVeg = true,
            halfPrice = 50.0,
            fullPrice = 80.0
        )
    )
}
