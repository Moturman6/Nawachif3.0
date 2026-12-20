package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.AdminRole
import com.example.data.model.BulkRecipeImportResult
import com.example.data.model.FoodCategoryFilter
import com.example.data.model.GlobalCuisine
import com.example.data.model.GlobalCuisinesCatalog
import com.example.data.model.GlobalRecipeDoc
import com.example.data.model.GlobalRecipeSearchEngine
import com.example.data.model.NawashefDiscoveryCatalog
import com.example.data.model.ReliabilityGrade
import com.example.data.model.VerificationStatus
import com.example.data.model.WorldRegion
import com.example.ui.components.GlassActionButton
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassChip
import com.example.ui.components.GlassOutlinedButton
import com.example.ui.components.GlassTextField
import com.example.ui.theme.ErrorCoral
import com.example.ui.theme.LocalGlassColors
import com.example.ui.theme.PrimaryBlue
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.WarningAmber

@Composable
fun AdminRecipesTab(
    adminRole: AdminRole,
    remoteRecipes: List<GlobalRecipeDoc>,
    remoteCuisines: List<GlobalCuisine>,
    lastBulkImportResult: BulkRecipeImportResult? = null,
    isArabic: Boolean,
    onUpsertRecipe: (GlobalRecipeDoc) -> Unit,
    onDeleteRecipe: (String) -> Unit,
    onApproveRecipe: (String) -> Unit,
    onUpsertCuisine: (GlobalCuisine) -> Unit,
    onBulkImportJson: (String) -> Unit
) {
    val glass = LocalGlassColors.current
    var searchQuery by remember { mutableStateOf("") }
    var selectedRegion by remember { mutableStateOf<WorldRegion?>(null) }
    var showAddRecipeDialog by remember { mutableStateOf(false) }
    var showAddCuisineDialog by remember { mutableStateOf(false) }
    var showBulkImportDialog by remember { mutableStateOf(false) }

    val allCuisines = remember(remoteCuisines) { GlobalCuisinesCatalog.allCuisines }
    val allRecipes = remember(remoteRecipes) { NawashefDiscoveryCatalog.allRecipes }
    val coverage = remember(allCuisines, allRecipes) {
        GlobalRecipeSearchEngine.computeCuisineCoverage(allCuisines, allRecipes)
    }
    val lowCoverageCuisines = remember(coverage) { coverage.filter { it.isLowCoverage } }
    val reviewQueue = remember(remoteRecipes) {
        remoteRecipes.filter { it.verificationStatus == VerificationStatus.AI_SUGGESTED.name }
    }
    val remoteIds = remember(remoteRecipes) { remoteRecipes.map { it.id }.toSet() }

    val filteredRecipes = remember(allRecipes, searchQuery, selectedRegion) {
        val q = searchQuery.trim().lowercase()
        allRecipes.filter { r ->
            val regOk = selectedRegion == null || r.worldRegion == selectedRegion
            val qOk = q.isEmpty() || r.titleAr.lowercase().contains(q) || r.titleEn.lowercase().contains(q) ||
                r.cuisineAr.lowercase().contains(q) || r.cuisineEn.lowercase().contains(q)
            regOk && qOk
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("admin_recipes_tab"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            GlassCard(elevated = true, contentPadding = PaddingValues(14.dp), modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = if (isArabic) "إدارة المكتبة العالمية للوصفات" else "Global Recipe & Cuisine Library",
                                style = MaterialTheme.typography.titleMedium,
                                color = glass.textPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (isArabic) {
                                    "${allCuisines.size} مطبخاً • ${allRecipes.size} وصفة • ${remoteRecipes.size} مضافة سحابياً"
                                } else {
                                    "${allCuisines.size} cuisines • ${allRecipes.size} recipes • ${remoteRecipes.size} cloud overrides"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = glass.accent
                            )
                        }
                        Icon(Icons.Rounded.Public, contentDescription = null, tint = glass.accent)
                    }

                    if (lowCoverageCuisines.isNotEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(WarningAmber.copy(alpha = 0.14f))
                                .padding(10.dp)
                        ) {
                            Text(
                                text = if (isArabic) {
                                    "تنبيه التغطية: ${lowCoverageCuisines.size} مطابخ تحتوي أقل من وصفتين (${lowCoverageCuisines.take(4).joinToString("، ") { it.cuisine.nameAr }}...)"
                                } else {
                                    "Coverage gap: ${lowCoverageCuisines.size} cuisines have < 2 dishes (${lowCoverageCuisines.take(4).joinToString(", ") { it.cuisine.nameEn }}...)"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = glass.textPrimary
                            )
                        }
                    }

                    if (adminRole.canManageOperations) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            GlassActionButton(
                                text = if (isArabic) "إضافة وصفة" else "Add Recipe",
                                icon = Icons.Rounded.Add,
                                containerColor = PrimaryBlue,
                                onClick = { showAddRecipeDialog = true },
                                testTag = "admin_add_recipe_btn",
                                modifier = Modifier.weight(1f)
                            )
                            GlassOutlinedButton(
                                text = if (isArabic) "مطبخ" else "Cuisine",
                                icon = Icons.Rounded.Public,
                                onClick = { showAddCuisineDialog = true },
                                testTag = "admin_add_cuisine_btn",
                                modifier = Modifier.weight(0.8f)
                            )
                        }
                        GlassOutlinedButton(
                            text = if (isArabic) "استيراد جماعي بصيغة JSON" else "Bulk Import Recipes (JSON)",
                            icon = Icons.Rounded.UploadFile,
                            onClick = { showBulkImportDialog = true },
                            testTag = "admin_bulk_import_btn",
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }

        if (lastBulkImportResult != null) {
            item {
                GlassCard(elevated = false, contentPadding = PaddingValues(12.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = if (isArabic) {
                                "نتيجة الاستيراد: أُضيف ${lastBulkImportResult.readyToImport.size} • مكرر متخطى ${lastBulkImportResult.skippedDuplicateIds.size}"
                            } else {
                                "Import Result: Imported ${lastBulkImportResult.readyToImport.size} • Duplicates skipped ${lastBulkImportResult.skippedDuplicateIds.size}"
                            },
                            style = MaterialTheme.typography.labelLarge,
                            color = SuccessGreen,
                            fontWeight = FontWeight.Bold
                        )
                        if (lastBulkImportResult.errors.isNotEmpty()) {
                            Text(
                                text = lastBulkImportResult.errors.joinToString("\n"),
                                style = MaterialTheme.typography.bodySmall,
                                color = ErrorCoral
                            )
                        }
                    }
                }
            }
        }

        if (reviewQueue.isNotEmpty() && adminRole.canManageOperations) {
            item {
                Text(
                    text = if (isArabic) "قائمة مراجعة الذكاء (${reviewQueue.size})" else "AI Review Queue (${reviewQueue.size})",
                    style = MaterialTheme.typography.titleSmall,
                    color = WarningAmber,
                    fontWeight = FontWeight.Bold
                )
            }
            items(reviewQueue, key = { "rq_${it.id}" }) { doc ->
                GlassCard(elevated = true, contentPadding = PaddingValues(12.dp), modifier = Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(if (isArabic) doc.titleAr else doc.titleEn, style = MaterialTheme.typography.titleSmall, color = glass.textPrimary, fontWeight = FontWeight.Bold)
                            Text("${doc.calories} kcal • ${doc.cuisineEn}", style = MaterialTheme.typography.labelSmall, color = glass.textSecondary)
                        }
                        IconButton(
                            onClick = { onApproveRecipe(doc.id) },
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = "Approve", tint = SuccessGreen)
                        }
                    }
                }
            }
        }

        item {
            GlassTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                label = if (isArabic) "ابحث في الوصفات أو الدول..." else "Search global recipes or cuisines...",
                testTag = "admin_recipes_search"
            )
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                GlassChip(
                    label = if (isArabic) "الكل (${allRecipes.size})" else "All (${allRecipes.size})",
                    selected = selectedRegion == null,
                    onClick = { selectedRegion = null }
                )
                WorldRegion.entries.filter { it != WorldRegion.OTHER }.forEach { region ->
                    GlassChip(
                        label = "${region.emoji} ${if (isArabic) region.arLabel else region.enLabel}",
                        selected = selectedRegion == region,
                        onClick = { selectedRegion = region }
                    )
                }
            }
        }

        items(filteredRecipes.take(40), key = { it.id }) { rec ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(glass.glassSurface)
                    .border(1.dp, glass.glassBorderTop.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(rec.title(isArabic), style = MaterialTheme.typography.titleSmall, color = glass.textPrimary, fontWeight = FontWeight.Bold)
                    Text(
                        text = "${rec.cuisine(isArabic)} • ${rec.calories} kcal • ${rec.proteinG.toInt()}g P • ${if (isArabic) rec.reliabilityGrade.arLabel else rec.reliabilityGrade.enLabel}",
                        style = MaterialTheme.typography.labelSmall,
                        color = glass.accent
                    )
                }
                if (adminRole.canManageOperations && rec.id in remoteIds) {
                    IconButton(
                        onClick = { onDeleteRecipe(rec.id) },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("admin_delete_recipe_${rec.id}")
                    ) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete", tint = ErrorCoral)
                    }
                }
            }
        }
    }

    if (showAddRecipeDialog) {
        AdminAddRecipeDialog(
            isArabic = isArabic,
            onDismiss = { showAddRecipeDialog = false },
            onSave = { doc ->
                onUpsertRecipe(doc)
                showAddRecipeDialog = false
            }
        )
    }

    if (showAddCuisineDialog) {
        AdminAddCuisineDialog(
            isArabic = isArabic,
            onDismiss = { showAddCuisineDialog = false },
            onSave = { cuisine ->
                onUpsertCuisine(cuisine)
                showAddCuisineDialog = false
            }
        )
    }

    if (showBulkImportDialog) {
        AdminBulkImportDialog(
            isArabic = isArabic,
            onDismiss = { showBulkImportDialog = false },
            onImport = { json ->
                onBulkImportJson(json)
                showBulkImportDialog = false
            }
        )
    }
}

@Composable
private fun AdminAddRecipeDialog(
    isArabic: Boolean,
    onDismiss: () -> Unit,
    onSave: (GlobalRecipeDoc) -> Unit
) {
    var id by remember { mutableStateOf("global_custom_${System.currentTimeMillis() % 100000}") }
    var titleAr by remember { mutableStateOf("") }
    var titleEn by remember { mutableStateOf("") }
    var cuisineId by remember { mutableStateOf("jordanian") }
    var calories by remember { mutableStateOf("380") }
    var protein by remember { mutableStateOf("30") }
    var carbs by remember { mutableStateOf("35") }
    var fat by remember { mutableStateOf("10") }
    var fiber by remember { mutableStateOf("6") }
    var ingredientsText by remember { mutableStateOf("") }
    var stepsText by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (isArabic) "إضافة وصفة عالمية" else "Add Global Recipe") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(value = id, onValueChange = { id = it }, label = { Text("ID") }, singleLine = true)
                OutlinedTextField(value = titleAr, onValueChange = { titleAr = it }, label = { Text(if (isArabic) "العنوان بالعربية" else "Title (AR)") }, singleLine = true)
                OutlinedTextField(value = titleEn, onValueChange = { titleEn = it }, label = { Text(if (isArabic) "العنوان بالإنجليزية" else "Title (EN)") }, singleLine = true)
                OutlinedTextField(value = cuisineId, onValueChange = { cuisineId = it }, label = { Text("Cuisine ID (e.g. japanese, jordanian)") }, singleLine = true)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(value = calories, onValueChange = { calories = it }, label = { Text("Kcal") }, modifier = Modifier.weight(1f), singleLine = true)
                    OutlinedTextField(value = protein, onValueChange = { protein = it }, label = { Text("P(g)") }, modifier = Modifier.weight(1f), singleLine = true)
                    OutlinedTextField(value = fiber, onValueChange = { fiber = it }, label = { Text("Fib(g)") }, modifier = Modifier.weight(1f), singleLine = true)
                }
                OutlinedTextField(value = ingredientsText, onValueChange = { ingredientsText = it }, label = { Text(if (isArabic) "المكونات (سطر لكل مكون)" else "Ingredients (one per line)") }, maxLines = 3)
                OutlinedTextField(value = stepsText, onValueChange = { stepsText = it }, label = { Text(if (isArabic) "الخطوات (سطر لكل خطوة)" else "Steps (one per line)") }, maxLines = 3)
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val matched = GlobalCuisinesCatalog.findByIdOrName(cuisineId)
                    val ings = ingredientsText.lines().map { it.trim() }.filter { it.isNotEmpty() }.ifEmpty { listOf("Fresh ingredients") }
                    val stps = stepsText.lines().map { it.trim() }.filter { it.isNotEmpty() }.ifEmpty { listOf("Prepare and serve healthy.") }
                    if (titleAr.isNotBlank() || titleEn.isNotBlank()) {
                        onSave(
                            GlobalRecipeDoc(
                                id = id.trim(),
                                titleAr = titleAr.ifBlank { titleEn }.trim(),
                                titleEn = titleEn.ifBlank { titleAr }.trim(),
                                cuisineId = matched?.id ?: cuisineId.trim(),
                                cuisineAr = matched?.nameAr ?: cuisineId.trim(),
                                cuisineEn = matched?.nameEn ?: cuisineId.trim(),
                                worldRegion = matched?.region ?: WorldRegion.OTHER.name,
                                countryCode = matched?.countryCode.orEmpty(),
                                category = FoodCategoryFilter.LUNCH.name,
                                calories = calories.toIntOrNull() ?: 350,
                                proteinG = protein.toDoubleOrNull() ?: 25.0,
                                carbsG = carbs.toDoubleOrNull() ?: 35.0,
                                fatG = fat.toDoubleOrNull() ?: 10.0,
                                fiberG = fiber.toDoubleOrNull() ?: 5.0,
                                ingredientsAr = ings,
                                ingredientsEn = ings,
                                stepsAr = stps,
                                stepsEn = stps,
                                reliabilityGrade = ReliabilityGrade.VERIFIED.name,
                                verificationStatus = VerificationStatus.REVIEWED.name
                            )
                        )
                    }
                }
            ) {
                Text(if (isArabic) "حفظ" else "Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(if (isArabic) "إلغاء" else "Cancel") }
        }
    )
}

@Composable
private fun AdminAddCuisineDialog(
    isArabic: Boolean,
    onDismiss: () -> Unit,
    onSave: (GlobalCuisine) -> Unit
) {
    var id by remember { mutableStateOf("") }
    var nameAr by remember { mutableStateOf("") }
    var nameEn by remember { mutableStateOf("") }
    var flag by remember { mutableStateOf("🍽️") }
    var overview by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (isArabic) "إضافة مطبخ عالمي" else "Add World Cuisine") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = id, onValueChange = { id = it }, label = { Text("ID (e.g. omani)") }, singleLine = true)
                OutlinedTextField(value = nameAr, onValueChange = { nameAr = it }, label = { Text("Name (AR)") }, singleLine = true)
                OutlinedTextField(value = nameEn, onValueChange = { nameEn = it }, label = { Text("Name (EN)") }, singleLine = true)
                OutlinedTextField(value = flag, onValueChange = { flag = it }, label = { Text("Flag Emoji") }, singleLine = true)
                OutlinedTextField(value = overview, onValueChange = { overview = it }, label = { Text("Overview") }, maxLines = 3)
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (id.isNotBlank() && (nameAr.isNotBlank() || nameEn.isNotBlank())) {
                        onSave(
                            GlobalCuisine(
                                id = id.trim(),
                                nameAr = nameAr.ifBlank { nameEn }.trim(),
                                nameEn = nameEn.ifBlank { nameAr }.trim(),
                                flagEmoji = flag.ifBlank { "🍽️" },
                                region = WorldRegion.OTHER.name,
                                overviewAr = overview.trim(),
                                overviewEn = overview.trim()
                            )
                        )
                    }
                }
            ) { Text(if (isArabic) "حفظ" else "Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(if (isArabic) "إلغاء" else "Cancel") }
        }
    )
}

@Composable
private fun AdminBulkImportDialog(
    isArabic: Boolean,
    onDismiss: () -> Unit,
    onImport: (String) -> Unit
) {
    var jsonText by remember {
        mutableStateOf(
            """[{"id":"global_om_shuwa_light","titleAr":"سمك عماني مشوي بالبهار","titleEn":"Omani Spiced Grilled Kingfish","cuisineId":"gulf","calories":360,"proteinG":34,"carbsG":28,"fatG":11,"fiberG":4,"ingredientsAr":["فيليه كنعد مشوي","أرز بالليمون"],"ingredientsEn":["Grilled kingfish","Lemon rice"],"stepsAr":["يتبل ويشوى"],"stepsEn":["Season and grill"]}]"""
        )
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (isArabic) "استيراد جماعي JSON" else "Bulk Import JSON") },
        text = {
            OutlinedTextField(
                value = jsonText,
                onValueChange = { jsonText = it },
                label = { Text("JSON Array of Recipes") },
                minLines = 5,
                maxLines = 10
            )
        },
        confirmButton = {
            TextButton(onClick = { if (jsonText.isNotBlank()) onImport(jsonText) }) {
                Text(if (isArabic) "استيراد" else "Import")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(if (isArabic) "إلغاء" else "Cancel") }
        }
    )
}
