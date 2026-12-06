package com.example

import com.example.model.GameCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
  @Test
  fun catalog_contains_cars_and_bikes() {
    assertTrue(GameCatalog.vehicles.any { !it.isBike })
    assertTrue(GameCatalog.vehicles.any { it.isBike })
    assertEquals(4, GameCatalog.vehicles.size)
    assertEquals(4, GameCatalog.outfits.size)
    assertEquals(5, GameCatalog.districts.size)
  }
}
