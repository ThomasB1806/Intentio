package com.tom.intentio.ui.icons

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CategoryIconCatalogTest {
    @Test
    fun keysAreUniqueAndDefaultIsAvailable() {
        val keys = CategoryIconCatalog.options.map { it.key }

        assertEquals(keys.size, keys.toSet().size)
        assertTrue(keys.size > 1)
        assertNotNull(CategoryIconCatalog.find(CategoryIconCatalog.DEFAULT_KEY).image)
    }

    @Test
    fun unknownKeyResolvesToDefaultIcon() {
        assertEquals(
            CategoryIconCatalog.find(CategoryIconCatalog.DEFAULT_KEY),
            CategoryIconCatalog.find("unrecognized-icon")
        )
    }
}