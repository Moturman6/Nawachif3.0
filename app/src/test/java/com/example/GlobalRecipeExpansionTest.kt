package com.example

import com.example.data.model.AdminCenterTab
import com.example.data.model.AdminRole
import com.example.data.model.CookingMethod
import com.example.data.model.GlobalCuisinesCatalog
import com.example.data.model.GlobalRecipeSearchEngine
import com.example.data.model.NawashefDiscoveryCatalog
import com.example.data.model.RecipeSearchFilter
import com.example.data.model.StructuredIngredient
import com.example.data.model.UserAccount
import com.example.data.model.WorldRegion
import com.example.data.model.calculateIngredientNutritionTotals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class GlobalRecipeExpansionTest {

    @Test
    fun `global cuisines cover all 6 world regions with 55 countries`() {
        val cuisines = GlobalCuisinesCatalog.allCuisines
        assertTrue(cuisines.size >= 55)
        WorldRegion.entries.filter { it != WorldRegion.OTHER }.forEach { region ->
            assertTrue(
                "Missing cuisines for $region",
                cuisines.any { it.worldRegion == region }
            )
        }
        assertEquals(14, GlobalCuisinesCatalog.cuisinesByRegion(WorldRegion.ARAB).size)
    }

    @Test
    fun `global recipes cover all 6 world regions and sum structured ingredients accurately`() {
        val recipes = NawashefDiscoveryCatalog.allRecipes
        assertTrue(recipes.size >= 60)
        WorldRegion.entries.filter { it != WorldRegion.OTHER }.forEach { region ->
            assertTrue(
                "Missing recipes for $region",
                recipes.any { it.worldRegion == region }
            )
        }

        val worldWithIngredients = recipes.filter { it.structuredIngredients.isNotEmpty() }
        assertTrue(worldWithIngredients.size >= 40)
        worldWithIngredients.forEach { rec ->
            val totals = calculateIngredientNutritionTotals(rec.structuredIngredients)
            assertEquals("Calories mismatch on ${rec.id}", totals.calories, rec.calories)
            assertEquals("Protein mismatch on ${rec.id}", totals.proteinG, rec.proteinG, 0.05)
            assertEquals("Carbs mismatch on ${rec.id}", totals.carbsG, rec.carbsG, 0.05)
            assertEquals("Fat mismatch on ${rec.id}", totals.fatG, rec.fatG, 0.05)
            assertEquals("Fiber mismatch on ${rec.id}", totals.fiberG, rec.fiberG, 0.05)
        }

        val custom = calculateIngredientNutritionTotals(
            listOf(
                StructuredIngredient(nameEn = "A", calories = 120, proteinG = 12.2, carbsG = 8.4, fatG = 3.1, fiberG = 2.5),
                StructuredIngredient(nameEn = "B", calories = 80, proteinG = 3.3, carbsG = 10.1, fatG = 1.4, fiberG = 1.5)
            )
        )
        assertEquals(200, custom.calories)
        assertEquals(15.5, custom.proteinG, 0.01)
        assertEquals(4.0, custom.fiberG, 0.01)
    }

    @Test
    fun `multi-criteria search honors region macros cooking method and zero-tolerance allergies`() {
        val fishAllergyUser = UserAccount(
            userId = "u_safe",
            allergies = listOf("Fish", "Shellfish")
        )
        val asianHighProtein = GlobalRecipeSearchEngine.search(
            filter = RecipeSearchFilter(
                worldRegion = WorldRegion.ASIAN,
                minProteinG = 25.0,
                maxCalories = 480
            ),
            account = fishAllergyUser,
            isArabic = false
        )
        assertTrue(asianHighProtein.isNotEmpty())
        assertTrue(asianHighProtein.all { it.worldRegion == WorldRegion.ASIAN })
        assertTrue(asianHighProtein.all { it.proteinG >= 25.0 && it.calories <= 480 })
        assertTrue(asianHighProtein.none { "Fish" in it.allergens || "Shellfish" in it.allergens })

        val grilledArab = GlobalRecipeSearchEngine.search(
            filter = RecipeSearchFilter(
                worldRegion = WorldRegion.ARAB,
                cookingMethod = CookingMethod.GRILLED
            ),
            account = fishAllergyUser,
            isArabic = true
        )
        assertTrue(grilledArab.isNotEmpty())
        assertTrue(grilledArab.all { CookingMethod.GRILLED in it.cookingMethods })
    }

    @Test
    fun `shifo grounding retrieval respects allergies and matches requested cuisine`() {
        val user = UserAccount(userId = "u_ground", allergies = listOf("Fish"))
        val japaneseMatches = GlobalRecipeSearchEngine.retrieveGroundingRecipes(
            query = "I want a Japanese dinner",
            account = user,
            isArabic = false,
            limit = 4
        )
        assertTrue(japaneseMatches.none { "Fish" in it.allergens })

        val arabMatches = GlobalRecipeSearchEngine.retrieveGroundingRecipes(
            query = "اقترح لي وجبة من المطبخ الأردني",
            account = user,
            isArabic = true,
            limit = 4
        )
        assertTrue(arabMatches.any { it.resolvedCuisineId() == "jordanian" })
    }

    @Test
    fun `bulk JSON importer parses new recipes and blocks duplicate IDs or titles`() {
        val json = """
            [
              {
                "id": "disc_salmon_quinoa",
                "titleAr": "مكرر",
                "titleEn": "Duplicate ID",
                "cuisineId": "japanese"
              },
              {
                "id": "global_test_new_dish_1",
                "titleAr": "طبق عالمي جديد",
                "titleEn": "New Healthy Kenyan Tilapia Stew",
                "cuisineId": "kenyan",
                "calories": 355,
                "proteinG": 34.0,
                "carbsG": 24.0,
                "fatG": 11.0,
                "fiberG": 6.0,
                "ingredientsAr": ["سمك بلطي", "كرنب سوكوما ويكي"],
                "ingredientsEn": ["Grilled tilapia", "Sukuma wiki greens"],
                "stepsAr": ["يشوى ويقدم"],
                "stepsEn": ["Grill and serve"]
              },
              {
                "id": "global_test_dup_in_batch",
                "titleAr": "طبق عالمي جديد",
                "titleEn": "New Healthy Kenyan Tilapia Stew",
                "cuisineId": "kenyan"
              }
            ]
        """.trimIndent()

        val result = GlobalRecipeSearchEngine.parseRecipesBulkJson(
            jsonText = json,
            updatedBy = "admin_uid"
        )
        assertEquals(1, result.readyToImport.size)
        assertEquals("global_test_new_dish_1", result.readyToImport.first().id)
        assertEquals(2, result.skippedDuplicateIds.size)
        assertTrue(result.errors.isEmpty())
    }

    @Test
    fun `admin recipes tab is restricted to operational admins`() {
        assertTrue(AdminCenterTab.RECIPES.isVisibleFor(AdminRole.SUPER_ADMIN))
        assertTrue(AdminCenterTab.RECIPES.isVisibleFor(AdminRole.ADMIN))
        assertFalse(AdminCenterTab.RECIPES.isVisibleFor(AdminRole.MODERATOR))
        assertFalse(AdminCenterTab.RECIPES.isVisibleFor(AdminRole.ANALYST))
        assertFalse(AdminCenterTab.RECIPES.isVisibleFor(AdminRole.MEMBER))
    }
}
