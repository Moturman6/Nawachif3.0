package com.example

import com.example.data.model.CommunityPost
import com.example.data.model.DiscoverGoalFilter
import com.example.data.model.FoodCategoryFilter
import com.example.data.model.MealEntry
import com.example.data.model.MealType
import com.example.data.model.NawashefFoodCatalog
import com.example.data.model.NutritionGoal
import com.example.data.model.PublicProfile
import com.example.data.model.SavedRecipe
import com.example.data.model.SearchCategory
import com.example.data.model.UserAccount
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NawashefFoodCatalogTest {

    @Test
    fun `isAllergyConflict detects bilingual and domain-mapped allergens accurately`() {
        assertTrue(NawashefFoodCatalog.isAllergyConflict(listOf("Fish"), listOf("سمك")))
        assertTrue(NawashefFoodCatalog.isAllergyConflict(listOf("Dairy"), listOf("حليب")))
        assertTrue(NawashefFoodCatalog.isAllergyConflict(listOf("Dairy"), listOf("milk allergy")))
        assertTrue(NawashefFoodCatalog.isAllergyConflict(listOf("Sesame"), listOf("السمسم")))
        assertFalse(NawashefFoodCatalog.isAllergyConflict(listOf("Fish"), listOf("Peanuts")))
        assertFalse(NawashefFoodCatalog.isAllergyConflict(emptyList(), listOf("Dairy")))
    }

    @Test
    fun `safeRecipesForAccount excludes user allergens and honors filters`() {
        val fishAllergyUser = UserAccount(
            userId = "u1",
            nutritionGoal = NutritionGoal.GAIN_MUSCLE.name,
            allergies = listOf("Fish"),
            favoriteFoods = listOf("Chicken")
        )
        val safe = NawashefFoodCatalog.safeRecipesForAccount(
            account = fishAllergyUser,
            goalFilter = DiscoverGoalFilter.ALL,
            categoryFilter = FoodCategoryFilter.ALL,
            isArabic = false
        )
        assertTrue(safe.isNotEmpty())
        assertTrue(safe.none { it.id == "disc_salmon_quinoa" })
        assertTrue(safe.any { it.id == "disc_chicken_quinoa" })
        assertEquals("disc_light_herb_steak_dinner", safe.first().id)

        val dairyAllergyUser = UserAccount(userId = "u2", allergies = listOf("Dairy"))
        val dairyFree = NawashefFoodCatalog.safeRecipesForAccount(
            account = dairyAllergyUser,
            goalFilter = DiscoverGoalFilter.ALL,
            categoryFilter = FoodCategoryFilter.ALL,
            isArabic = true
        )
        assertTrue(dairyFree.none { it.allergens.any { a -> a.equals("Dairy", ignoreCase = true) } })
    }

    @Test
    fun `searchAll scopes categories respects allergies and matches posts and profiles`() {
        val user = UserAccount(userId = "u1", allergies = listOf("Fish"))
        val posts = listOf(
            CommunityPost(id = "p1", authorName = "Laila", content = "High protein quinoa dinner"),
            CommunityPost(id = "p2", authorName = "Hidden", content = "Hidden quinoa", hidden = true)
        )
        val profiles = listOf(
            PublicProfile(userId = "u2", displayName = "Tariq", bio = "Jordanian runner"),
            PublicProfile(userId = "u3", displayName = "Noor", bio = "Plant-based chef")
        )
        val saved = listOf(
            SavedRecipe(id = "s1", title = "Quinoa Mint Salad", cuisine = "Levantine", calories = 340)
        )

        val allRes = NawashefFoodCatalog.searchAll(
            query = "quinoa",
            category = SearchCategory.ALL,
            account = user,
            savedRecipes = saved,
            communityPosts = posts,
            publicProfiles = profiles,
            isArabic = false
        )
        assertTrue(allRes.foods.any { it.id == "ing_quinoa" })
        assertTrue(allRes.recipes.none { it.id == "disc_salmon_quinoa" })
        assertEquals(1, allRes.savedRecipes.size)
        assertEquals(1, allRes.posts.size)
        assertEquals("p1", allRes.posts.first().id)

        val userRes = NawashefFoodCatalog.searchAll(
            query = "tariq",
            category = SearchCategory.USERS,
            account = user,
            savedRecipes = saved,
            communityPosts = posts,
            publicProfiles = profiles,
            isArabic = false
        )
        assertTrue(userRes.foods.isEmpty())
        assertEquals(1, userRes.users.size)
        assertEquals("Tariq", userRes.users.first().displayName)

        val emptyRes = NawashefFoodCatalog.searchAll(
            query = "zzzznotafood123",
            category = SearchCategory.ALL,
            account = user,
            savedRecipes = saved,
            communityPosts = posts,
            publicProfiles = profiles,
            isArabic = false
        )
        assertTrue(emptyRes.isEmpty)
    }

    @Test
    fun `smartSearchSuggestions filters allergens and thumbnailForMeal resolves real drawables`() {
        val account = UserAccount(
            userId = "u1",
            nutritionGoal = NutritionGoal.GAIN_MUSCLE.name,
            allergies = listOf("Fish")
        )
        val suggestions = NawashefFoodCatalog.smartSearchSuggestions(account, isArabic = false)
        assertTrue(suggestions.none { it.contains("salmon", ignoreCase = true) })
        assertTrue(suggestions.contains("Chicken"))

        val chickenThumb = NawashefFoodCatalog.thumbnailForMeal(
            MealEntry(title = "Grilled Chicken Bowl", mealType = MealType.LUNCH.name)
        )
        val labnehThumb = NawashefFoodCatalog.thumbnailForMeal(
            MealEntry(title = "Za'atar Labneh", mealType = MealType.BREAKFAST.name)
        )
        assertTrue(chickenThumb != 0)
        assertTrue(labnehThumb != 0)
        assertTrue(chickenThumb != labnehThumb)
    }
}
