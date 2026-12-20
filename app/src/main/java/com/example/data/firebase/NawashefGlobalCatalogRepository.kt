package com.example.data.firebase

import android.util.Log
import com.example.data.model.BulkRecipeImportResult
import com.example.data.model.DiscoveryRecipe
import com.example.data.model.GlobalCuisine
import com.example.data.model.GlobalCuisinesCatalog
import com.example.data.model.GlobalRecipeDoc
import com.example.data.model.GlobalRecipeSearchEngine
import com.example.data.model.NawashefDiscoveryCatalog
import com.example.data.model.ReliabilityGrade
import com.example.data.model.VerificationStatus
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.SetOptions
import com.google.firebase.firestore.firestore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

private const val TAG = "NawashefGlobalCatalog"

class NawashefGlobalCatalogRepository {
    private val db get() = Firebase.firestore
    private val auth get() = Firebase.auth

    private fun currentUid(): String = auth.currentUser?.uid.orEmpty()

    fun observeGlobalCuisines(): Flow<List<GlobalCuisine>> = callbackFlow {
        val uid = currentUid()
        if (uid.isBlank()) {
            trySend(emptyList())
            close()
            return@callbackFlow
        }
        val reg = db.collection("globalCuisines")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.w(TAG, "observeGlobalCuisines listener error", error)
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                val list = snapshot?.documents?.mapNotNull { doc ->
                    doc.toObject(GlobalCuisine::class.java)?.let { parsed ->
                        if (parsed.id.isBlank()) parsed.copy(id = doc.id) else parsed
                    }
                }.orEmpty()
                GlobalCuisinesCatalog.updateDynamicCuisines(list)
                trySend(list)
            }
        awaitClose { reg.remove() }
    }

    fun observeGlobalRecipes(): Flow<List<GlobalRecipeDoc>> = callbackFlow {
        val uid = currentUid()
        if (uid.isBlank()) {
            trySend(emptyList())
            close()
            return@callbackFlow
        }
        val reg = db.collection("globalRecipes")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.w(TAG, "observeGlobalRecipes listener error", error)
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                val list = snapshot?.documents?.mapNotNull { doc ->
                    doc.toObject(GlobalRecipeDoc::class.java)?.let { parsed ->
                        if (parsed.id.isBlank()) parsed.copy(id = doc.id) else parsed
                    }
                }.orEmpty()
                NawashefDiscoveryCatalog.updateRemoteRecipes(list)
                trySend(list)
            }
        awaitClose { reg.remove() }
    }

    suspend fun upsertCuisine(cuisine: GlobalCuisine): Result<Unit> {
        return try {
            val uid = currentUid()
            if (uid.isBlank()) return Result.failure(IllegalStateException("Sign in required"))
            val docId = cuisine.id.trim().lowercase().replace(Regex("[^a-z0-9_-]"), "_")
            if (docId.isBlank()) return Result.failure(IllegalArgumentException("Cuisine ID required"))
            val payload = hashMapOf(
                "id" to docId,
                "nameAr" to cuisine.nameAr.trim(),
                "nameEn" to cuisine.nameEn.trim(),
                "nativeName" to cuisine.nativeName.trim(),
                "countryCode" to cuisine.countryCode.trim().uppercase().take(4),
                "flagEmoji" to cuisine.flagEmoji.ifBlank { "🍽️" },
                "region" to cuisine.region,
                "overviewAr" to cuisine.overviewAr.trim(),
                "overviewEn" to cuisine.overviewEn.trim(),
                "cultureAr" to cuisine.cultureAr.trim(),
                "cultureEn" to cuisine.cultureEn.trim(),
                "signatureStaplesAr" to cuisine.signatureStaplesAr,
                "signatureStaplesEn" to cuisine.signatureStaplesEn,
                "popularityRank" to cuisine.popularityRank.coerceIn(1, 500),
                "updatedBy" to uid,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("globalCuisines").document(docId).set(payload, SetOptions.merge()).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "upsertCuisine failed", e)
            Result.failure(e)
        }
    }

    suspend fun upsertRecipe(recipe: GlobalRecipeDoc): Result<Unit> {
        return try {
            val uid = currentUid()
            if (uid.isBlank()) return Result.failure(IllegalStateException("Sign in required"))
            val docId = recipe.id.trim().lowercase().replace(Regex("[^a-z0-9_-]"), "_")
            if (docId.isBlank()) return Result.failure(IllegalArgumentException("Recipe ID required"))
            val payload = hashMapOf(
                "id" to docId,
                "titleAr" to recipe.titleAr.trim(),
                "titleEn" to recipe.titleEn.trim(),
                "nativeName" to recipe.nativeName.trim(),
                "summaryAr" to recipe.summaryAr.trim(),
                "summaryEn" to recipe.summaryEn.trim(),
                "cuisineId" to recipe.cuisineId.trim(),
                "cuisineAr" to recipe.cuisineAr.trim(),
                "cuisineEn" to recipe.cuisineEn.trim(),
                "worldRegion" to recipe.worldRegion,
                "countryCode" to recipe.countryCode.trim(),
                "category" to recipe.category,
                "calories" to recipe.calories.coerceIn(20, 4000),
                "proteinG" to recipe.proteinG.coerceIn(0.0, 250.0),
                "carbsG" to recipe.carbsG.coerceIn(0.0, 400.0),
                "fatG" to recipe.fatG.coerceIn(0.0, 200.0),
                "fiberG" to recipe.fiberG.coerceIn(0.0, 100.0),
                "prepMinutes" to recipe.prepMinutes.coerceIn(1, 300),
                "cookMinutes" to recipe.cookMinutes.coerceIn(0, 300),
                "servings" to recipe.servings.coerceIn(1, 24),
                "ingredientsAr" to recipe.ingredientsAr,
                "ingredientsEn" to recipe.ingredientsEn,
                "stepsAr" to recipe.stepsAr,
                "stepsEn" to recipe.stepsEn,
                "allergens" to recipe.allergens,
                "dietaryTags" to recipe.dietaryTags,
                "cookingMethods" to recipe.cookingMethods,
                "toolsAr" to recipe.toolsAr,
                "toolsEn" to recipe.toolsEn,
                "substitutionsAr" to recipe.substitutionsAr,
                "substitutionsEn" to recipe.substitutionsEn,
                "veganOptionAr" to recipe.veganOptionAr,
                "veganOptionEn" to recipe.veganOptionEn,
                "glutenFreeOptionAr" to recipe.glutenFreeOptionAr,
                "glutenFreeOptionEn" to recipe.glutenFreeOptionEn,
                "reliabilityGrade" to recipe.reliabilityGrade,
                "verificationStatus" to recipe.verificationStatus,
                "recipeSource" to recipe.recipeSource.ifBlank { "Nawashef Admin Editorial" },
                "nutritionSource" to recipe.nutritionSource.ifBlank { "USDA FoodData Central" },
                "updatedBy" to uid,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("globalRecipes").document(docId).set(payload, SetOptions.merge()).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "upsertRecipe failed", e)
            Result.failure(e)
        }
    }

    suspend fun deleteRecipe(recipeId: String): Result<Unit> {
        return try {
            val uid = currentUid()
            if (uid.isBlank()) return Result.failure(IllegalStateException("Sign in required"))
            db.collection("globalRecipes").document(recipeId.trim()).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "deleteRecipe failed", e)
            Result.failure(e)
        }
    }

    suspend fun updateVerificationStatus(
        recipeId: String,
        status: VerificationStatus,
        grade: ReliabilityGrade
    ): Result<Unit> {
        return try {
            val uid = currentUid()
            if (uid.isBlank()) return Result.failure(IllegalStateException("Sign in required"))
            db.collection("globalRecipes").document(recipeId.trim())
                .set(
                    mapOf(
                        "verificationStatus" to status.name,
                        "reliabilityGrade" to grade.name,
                        "updatedBy" to uid,
                        "updatedAt" to FieldValue.serverTimestamp()
                    ),
                    SetOptions.merge()
                )
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "updateVerificationStatus failed", e)
            Result.failure(e)
        }
    }

    suspend fun bulkImportRecipes(
        jsonText: String,
        existingRecipes: List<DiscoveryRecipe> = NawashefDiscoveryCatalog.allRecipes
    ): Result<BulkRecipeImportResult> {
        val uid = currentUid()
        if (uid.isBlank()) return Result.failure(IllegalStateException("Sign in required"))
        val parsed = GlobalRecipeSearchEngine.parseRecipesBulkJson(
            jsonText = jsonText,
            updatedBy = uid,
            existingRecipes = existingRecipes
        )
        if (parsed.readyToImport.isEmpty()) {
            return Result.success(parsed)
        }
        val extraErrors = parsed.errors.toMutableList()
        val imported = mutableListOf<GlobalRecipeDoc>()
        for (doc in parsed.readyToImport) {
            val writeRes = upsertRecipe(doc)
            if (writeRes.isSuccess) {
                imported += doc
            } else {
                extraErrors += "Failed ${doc.id}: ${writeRes.exceptionOrNull()?.localizedMessage ?: "error"}"
            }
        }
        return Result.success(
            BulkRecipeImportResult(
                readyToImport = imported,
                skippedDuplicateIds = parsed.skippedDuplicateIds,
                errors = extraErrors
            )
        )
    }
}
