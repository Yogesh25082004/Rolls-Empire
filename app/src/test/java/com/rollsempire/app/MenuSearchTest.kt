package com.rollsempire.app

import com.rollsempire.app.data.local.database.InitialData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MenuSearchTest {

    @Test
    fun testInitialMenuItemsCountAndPrices() {
        val menu = InitialData.initialMenuItems

        assertTrue("Menu should contain items", menu.isNotEmpty())

        val paneerTikka = menu.find { it.name == "Paneer Tikka Roll" }
        assertEquals(85.0, paneerTikka?.price ?: 0.0, 0.001)

        val customisedRoll = menu.find { it.name == "Any Customised Roll" }
        assertEquals(115.0, customisedRoll?.price ?: 0.0, 0.001)
    }

    @Test
    fun testCategoryFiltering() {
        val menu = InitialData.initialMenuItems
        val paneerRolls = menu.filter { it.category == "Paneer Rolls" }

        assertEquals(7, paneerRolls.size)
        assertTrue(paneerRolls.all { it.isVeg })
    }
}
