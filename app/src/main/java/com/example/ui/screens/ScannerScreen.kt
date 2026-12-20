package com.example.ui.screens

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DocumentScanner
import androidx.compose.material.icons.rounded.FlashOn
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.example.data.model.FoodScanResult
import com.example.data.model.IngredientDetectionResult
import com.example.data.model.IngredientRecipeMatch
import com.example.data.model.MealSource
import com.example.data.model.MealType
import com.example.data.model.NawashefHelpers
import com.example.data.model.SavedRecipe
import com.example.data.model.ScannerQuotaStatus
import com.example.ui.UiState
import com.example.ui.components.GlassActionButton
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassChip
import com.example.ui.components.GlassMacroBar
import com.example.ui.components.GlassOutlinedButton
import com.example.ui.components.GlassTextField
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.GoldPremium
import com.example.ui.theme.LocalGlassColors
import com.example.ui.theme.LocalIsArabic
import com.example.ui.theme.NavyBlue
import com.example.ui.theme.PrimaryBlue
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.WarningAmber
import java.io.File

enum class ScannerScanMode { FOOD, INGREDIENTS, LABEL }

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ScannerScreen(
    scannerState: UiState<FoodScanResult>?,
    scannerQuota: ScannerQuotaStatus = ScannerQuotaStatus(),
    ingredientDetectionState: UiState<IngredientDetectionResult>? = null,
    confirmedIngredients: List<String> = emptyList(),
    ingredientRecipesState: UiState<IngredientRecipeMatch>? = null,
    shortcutSignal: Pair<Long, com.example.ui.components.NavShortcutAction>? = null,
    onAnalyzeBitmap: (Bitmap, Boolean) -> Unit,
    onAnalyzeIngredients: (Bitmap) -> Unit = {},
    onToggleConfirmedIngredient: (String) -> Unit = {},
    onAddConfirmedIngredient: (String) -> Unit = {},
    onMatchIngredientsToRecipes: () -> Unit = {},
    onSaveMatchedRecipe: (SavedRecipe) -> Unit = {},
    onCookMatchedRecipe: (SavedRecipe) -> Unit = {},
    onSaveScannedMeal: (
        title: String,
        mealType: MealType,
        servingSize: String,
        calories: Int,
        proteinG: Double,
        carbsG: Double,
        fatG: Double,
        source: MealSource,
        confidence: Int,
        ingredients: List<String>,
        warnings: List<String>
    ) -> Unit,
    onClearResult: () -> Unit,
    onCloseScanner: () -> Unit = {}
) {
    val context = LocalContext.current
    val glass = LocalGlassColors.current
    val isArabic = LocalIsArabic.current

    var scanMode by remember { mutableStateOf(ScannerScanMode.FOOD) }
    val isLabelMode = scanMode == ScannerScanMode.LABEL
    var customIngredientText by remember { mutableStateOf("") }

    LaunchedEffect(shortcutSignal) {
        when (shortcutSignal?.second) {
            com.example.ui.components.NavShortcutAction.SCANNER_FOOD -> scanMode = ScannerScanMode.FOOD
            com.example.ui.components.NavShortcutAction.SCANNER_INGREDIENTS -> scanMode = ScannerScanMode.INGREDIENTS
            com.example.ui.components.NavShortcutAction.SCANNER_LABEL -> scanMode = ScannerScanMode.LABEL
            else -> Unit
        }
    }
    var selectedBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var pendingCameraUri by remember { mutableStateOf<Uri?>(null) }
    var permissionMessage by remember { mutableStateOf<String?>(null) }

    fun dispatchBitmap(bmp: Bitmap) {
        selectedBitmap = bmp
        if (scanMode == ScannerScanMode.INGREDIENTS) {
            onAnalyzeIngredients(bmp)
        } else {
            onAnalyzeBitmap(bmp, isLabelMode)
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val bmp = decodeBitmapFromUri(context, uri)
            if (bmp != null) {
                permissionMessage = null
                dispatchBitmap(bmp)
            } else {
                permissionMessage = if (isArabic) {
                    "تعذر قراءة الصورة المختارة. جرّب صورة أخرى."
                } else {
                    "Could not decode the selected image. Please try another photo."
                }
            }
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        val uri = pendingCameraUri
        if (success && uri != null) {
            val bmp = decodeBitmapFromUri(context, uri)
            if (bmp != null) {
                permissionMessage = null
                dispatchBitmap(bmp)
            } else {
                permissionMessage = if (isArabic) {
                    "تعذر قراءة الصورة الملتقطة. حاول التصوير مرة أخرى."
                } else {
                    "Could not decode captured photo. Please try taking the photo again."
                }
            }
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            permissionMessage = null
            val uri = createTempImageUri(context)
            pendingCameraUri = uri
            cameraLauncher.launch(uri)
        } else {
            permissionMessage = if (isArabic) {
                "تم رفض إذن الكاميرا. يمكنك اختيار صورة من المعرض أو منح الإذن من الإعدادات."
            } else {
                "Camera permission denied. You can still pick a photo from gallery."
            }
        }
    }

    fun launchCameraFlow() {
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED
        if (granted) {
            val uri = createTempImageUri(context)
            pendingCameraUri = uri
            cameraLauncher.launch(uri)
        } else {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    val isLoadingAny = scannerState is UiState.Loading ||
        ingredientDetectionState is UiState.Loading ||
        ingredientRecipesState is UiState.Loading

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("scanner_screen_list"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 132.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Dark Camera Viewfinder Hero Card matching Mockup #8
        item {
            Surface(
                shape = RoundedCornerShape(26.dp),
                color = Color(0xFF0A1622),
                shadowElevation = 10.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.2.dp, SkyBlue.copy(alpha = 0.35f), RoundedCornerShape(26.dp))
                    .testTag("scanner_viewfinder_card")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Mockup #8 Top Bar: Close + Title + Mode Cycle
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = {
                                if (selectedBitmap != null || scannerState != null || ingredientDetectionState != null) {
                                    selectedBitmap = null
                                    onClearResult()
                                } else {
                                    onCloseScanner()
                                }
                            },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(CircleShape)
                                .background(PureWhite.copy(alpha = 0.1f))
                        ) {
                            Icon(Icons.Rounded.Close, contentDescription = if (isArabic) "إغلاق" else "Close", tint = PureWhite)
                        }
                        Text(
                            text = if (isArabic) "الماسح الغذائي" else "Nutrition Scanner",
                            style = MaterialTheme.typography.titleLarge,
                            color = PureWhite,
                            fontWeight = FontWeight.Bold
                        )
                        IconButton(
                            onClick = {
                                scanMode = when (scanMode) {
                                    ScannerScanMode.FOOD -> ScannerScanMode.INGREDIENTS
                                    ScannerScanMode.INGREDIENTS -> ScannerScanMode.LABEL
                                    ScannerScanMode.LABEL -> ScannerScanMode.FOOD
                                }
                            },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(CircleShape)
                                .background(PureWhite.copy(alpha = 0.1f))
                        ) {
                            Icon(Icons.Rounded.FlashOn, contentDescription = "Switch mode", tint = GoldPremium)
                        }
                    }

                    // 3 Scan Mode Chips
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            GlassChip(
                                label = if (isArabic) "تحليل الطعام" else "Food Analysis",
                                selected = scanMode == ScannerScanMode.FOOD,
                                onClick = { scanMode = ScannerScanMode.FOOD },
                                modifier = Modifier.testTag("scanner_food_mode_chip")
                            )
                        }
                        item {
                            GlassChip(
                                label = if (isArabic) "مسح المكونات" else "Ingredients",
                                selected = scanMode == ScannerScanMode.INGREDIENTS,
                                onClick = { scanMode = ScannerScanMode.INGREDIENTS },
                                modifier = Modifier.testTag("scanner_ingredients_mode_chip")
                            )
                        }
                        item {
                            GlassChip(
                                label = if (isArabic) "قراءة الملصق (OCR)" else "Nutrition Label",
                                selected = scanMode == ScannerScanMode.LABEL,
                                onClick = { scanMode = ScannerScanMode.LABEL },
                                modifier = Modifier.testTag("scanner_label_mode_chip")
                            )
                        }
                    }

                    // Viewfinder Box with Mockup #8 Crisp White Corner Brackets
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(226.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(Color(0xFF102538)),
                        contentAlignment = Alignment.Center
                    ) {
                        if (selectedBitmap != null) {
                            Image(
                                bitmap = selectedBitmap!!.asImageBitmap(),
                                contentDescription = "Scanned Image",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.padding(24.dp)
                            ) {
                                Icon(
                                    imageVector = when (scanMode) {
                                        ScannerScanMode.LABEL -> Icons.Rounded.DocumentScanner
                                        ScannerScanMode.INGREDIENTS -> Icons.Rounded.AutoAwesome
                                        ScannerScanMode.FOOD -> Icons.Rounded.Restaurant
                                    },
                                    contentDescription = null,
                                    tint = SkyBlue,
                                    modifier = Modifier.size(48.dp)
                                )
                                Spacer(Modifier.height(10.dp))
                                Text(
                                    text = when (scanMode) {
                                        ScannerScanMode.FOOD -> if (isArabic) {
                                            "قم بمسح الوجبة لمعرفة قيمتها الغذائية وسعراتها"
                                        } else {
                                            "Scan your meal to estimate calories & macros"
                                        }
                                        ScannerScanMode.INGREDIENTS -> if (isArabic) {
                                            "قم بمسح المكونات لاقتراح وصفات مناسبة لملفك"
                                        } else {
                                            "Scan ingredients to confirm & generate tailored recipes"
                                        }
                                        ScannerScanMode.LABEL -> if (isArabic) {
                                            "التقط صورة واضحة لجدول القيم الغذائية (OCR)"
                                        } else {
                                            "Capture a clear nutrition facts label for OCR"
                                        }
                                    },
                                    color = PureWhite.copy(alpha = 0.88f),
                                    style = MaterialTheme.typography.bodyMedium,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }

                        // Scanning Corner Brackets Overlay
                        Canvas(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(20.dp)
                        ) {
                            val arm = 28.dp.toPx()
                            val stroke = 3.2.dp.toPx()
                            val bracketColor = PureWhite.copy(alpha = 0.92f)
                            // Top-left
                            drawLine(bracketColor, Offset(0f, 0f), Offset(arm, 0f), stroke, StrokeCap.Round)
                            drawLine(bracketColor, Offset(0f, 0f), Offset(0f, arm), stroke, StrokeCap.Round)
                            // Top-right
                            drawLine(bracketColor, Offset(size.width - arm, 0f), Offset(size.width, 0f), stroke, StrokeCap.Round)
                            drawLine(bracketColor, Offset(size.width, 0f), Offset(size.width, arm), stroke, StrokeCap.Round)
                            // Bottom-left
                            drawLine(bracketColor, Offset(0f, size.height - arm), Offset(0f, size.height), stroke, StrokeCap.Round)
                            drawLine(bracketColor, Offset(0f, size.height), Offset(arm, size.height), stroke, StrokeCap.Round)
                            // Bottom-right
                            drawLine(bracketColor, Offset(size.width, size.height - arm), Offset(size.width, size.height), stroke, StrokeCap.Round)
                            drawLine(bracketColor, Offset(size.width - arm, size.height), Offset(size.width, size.height), stroke, StrokeCap.Round)
                        }

                        if (isLoadingAny) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(DeepNavy.copy(alpha = 0.78f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    CircularProgressIndicator(color = SkyBlue)
                                    Spacer(Modifier.height(10.dp))
                                    Text(
                                        text = if (isArabic) "جاري التحليل بالذكاء الاصطناعي..." else "Analyzing with Nawashef AI...",
                                        color = PureWhite,
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                }
                            }
                        }
                    }

                    // Quota Banner matching Mockup #8 ("استخدام مجاني واحد كل 24 ساعة")
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(50))
                            .background(Color(0xFF142A3E))
                            .border(1.dp, GoldPremium.copy(alpha = 0.45f), RoundedCornerShape(50))
                            .padding(horizontal = 14.dp, vertical = 9.dp)
                            .testTag("scanner_quota_banner"),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.WorkspacePremium,
                            contentDescription = null,
                            tint = GoldPremium,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = when {
                                scannerQuota.isPremiumUnlimited -> if (isArabic) "مسح غير محدود • nawachif Premium" else "Unlimited Scans • nawachif Premium"
                                scannerQuota.canScan -> if (isArabic) "استخدام مجاني واحد كل 24 ساعة (متاح الآن)" else "1 Free Scan Every 24 Hours (Available)"
                                else -> if (isArabic) "تم استهلاك المسح المجاني اليوم • اشترك للمزيد" else "Daily free scan used • Upgrade for unlimited"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = PureWhite,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    // Mockup #8 Circular Shutter + Gallery + Testable Action Pills
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        GlassOutlinedButton(
                            text = if (isArabic) "المعرض" else "Gallery",
                            icon = Icons.Rounded.PhotoLibrary,
                            onClick = {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            testTag = "scanner_gallery_button",
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(Modifier.width(14.dp))
                        // Circular Camera Shutter Button matching Mockup #8
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(68.dp)
                                .clip(CircleShape)
                                .background(PureWhite)
                                .border(4.dp, SkyBlue.copy(alpha = 0.65f), CircleShape)
                                .clickable { launchCameraFlow() }
                                .testTag("scanner_camera_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CameraAlt,
                                contentDescription = if (isArabic) "تصوير" else "Camera",
                                tint = NavyBlue,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                        Spacer(Modifier.width(14.dp))
                        GlassActionButton(
                            text = if (isArabic) "تصوير" else "Camera",
                            icon = Icons.Rounded.CameraAlt,
                            onClick = { launchCameraFlow() },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    if (!permissionMessage.isNullOrBlank()) {
                        Text(
                            text = permissionMessage!!,
                            color = WarningAmber,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }

        // 2. Mode A: Ingredient Detection & Editable Confirmation + Recipe Matching
        if (scanMode == ScannerScanMode.INGREDIENTS) {
            when (ingredientDetectionState) {
                is UiState.Error -> {
                    item {
                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text(ingredientDetectionState.message, color = glass.error, style = MaterialTheme.typography.bodyMedium)
                                if (selectedBitmap != null) {
                                    GlassActionButton(
                                        text = if (isArabic) "إعادة التحليل بالذكاء الاصطناعي" else "Retry AI Analysis",
                                        icon = Icons.Rounded.AutoAwesome,
                                        testTag = "scanner_error_retry_button",
                                        onClick = { dispatchBitmap(selectedBitmap!!) },
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                                GlassOutlinedButton(
                                    text = if (isArabic) "مسح ومحاولة جديدة" else "Clear & Try Again",
                                    icon = Icons.Rounded.Refresh,
                                    testTag = "scanner_error_clear_button",
                                    onClick = {
                                        selectedBitmap = null
                                        onClearResult()
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }
                is UiState.Success -> {
                    val detected = ingredientDetectionState.data
                    item {
                        GlassCard(
                            elevated = true,
                            selectedGlow = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("scanner_ingredients_confirm_card")
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = if (isArabic) "تأكيد المكونات المكتشفة" else "Confirm Detected Ingredients",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = glass.textPrimary,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text("${detected.confidencePercent}%", color = glass.accent, fontWeight = FontWeight.Bold)
                                }
                                if (detected.summaryNote.isNotBlank()) {
                                    Text(detected.summaryNote, style = MaterialTheme.typography.bodySmall, color = glass.textSecondary)
                                }
                                val allDisplayIngredients = (detected.detectedIngredients + confirmedIngredients).distinct()
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    allDisplayIngredients.forEachIndexed { idx, ing ->
                                        val isSelected = confirmedIngredients.any { it.equals(ing, ignoreCase = true) }
                                        FilterChip(
                                            selected = isSelected,
                                            onClick = { onToggleConfirmedIngredient(ing) },
                                            label = { Text(ing) },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = PrimaryBlue,
                                                selectedLabelColor = PureWhite
                                            ),
                                            modifier = Modifier.testTag("ingredient_confirm_chip_$idx")
                                        )
                                    }
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    GlassTextField(
                                        value = customIngredientText,
                                        onValueChange = { customIngredientText = it },
                                        label = if (isArabic) "أضف مكوناً يدوياً" else "Add ingredient",
                                        modifier = Modifier.weight(1f),
                                        testTag = "scanner_add_ingredient_input"
                                    )
                                    IconButton(
                                        onClick = {
                                            if (customIngredientText.isNotBlank()) {
                                                onAddConfirmedIngredient(customIngredientText)
                                                customIngredientText = ""
                                            }
                                        },
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .clip(CircleShape)
                                            .background(PrimaryBlue)
                                            .testTag("scanner_add_ingredient_btn")
                                    ) {
                                        Icon(Icons.Rounded.Add, contentDescription = "Add", tint = PureWhite)
                                    }
                                }
                                GlassActionButton(
                                    text = if (isArabic) "اقتراح وصفات من المكونات المؤكدة (${confirmedIngredients.size})" else "Find Recipes from Confirmed (${confirmedIngredients.size})",
                                    icon = Icons.Rounded.AutoAwesome,
                                    enabled = confirmedIngredients.isNotEmpty(),
                                    onClick = onMatchIngredientsToRecipes,
                                    testTag = "scanner_match_recipes_btn",
                                    modifier = Modifier.fillMaxWidth()
                                )
                                GlassOutlinedButton(
                                    text = if (isArabic) "مسح النتيجة" else "Clear Result",
                                    icon = Icons.Rounded.Refresh,
                                    testTag = "scanner_clear_button",
                                    onClick = {
                                        selectedBitmap = null
                                        onClearResult()
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }
                else -> Unit
            }

            when (ingredientRecipesState) {
                is UiState.Error -> {
                    item {
                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            Text(ingredientRecipesState.message, color = glass.error)
                        }
                    }
                }
                is UiState.Success -> {
                    val match = ingredientRecipesState.data
                    item {
                        GlassCard(
                            elevated = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("scanner_matched_recipes_card")
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text(
                                    text = if (isArabic) "وصفات مخصصة من مكوناتك" else "Tailored Recipes from Your Ingredients",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = glass.textPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                                if (match.conflictWarnings.isNotEmpty()) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(WarningAmber.copy(alpha = 0.14f))
                                            .padding(10.dp),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Rounded.WarningAmber, contentDescription = null, tint = WarningAmber)
                                        Text(match.conflictWarnings.joinToString(" • "), style = MaterialTheme.typography.bodySmall, color = glass.textPrimary)
                                    }
                                }
                                if (match.nutritionNote.isNotBlank()) {
                                    Text(match.nutritionNote, style = MaterialTheme.typography.bodySmall, color = glass.accent)
                                }
                                match.recipes.forEach { rec ->
                                    GlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(12.dp)) {
                                        Text(rec.title, style = MaterialTheme.typography.titleSmall, color = glass.textPrimary, fontWeight = FontWeight.Bold)
                                        Text(
                                            text = "${rec.calories} kcal • P ${rec.proteinG.toInt()}g • C ${rec.carbsG.toInt()}g • F ${rec.fatG.toInt()}g",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = glass.accent
                                        )
                                        if (rec.ingredients.isNotEmpty()) {
                                            Text(rec.ingredients.joinToString(" • "), style = MaterialTheme.typography.bodySmall, color = glass.textSecondary)
                                        }
                                        Spacer(Modifier.height(6.dp))
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            GlassOutlinedButton(
                                                text = if (isArabic) "حفظ" else "Save",
                                                onClick = { onSaveMatchedRecipe(rec) },
                                                modifier = Modifier.weight(1f)
                                            )
                                            GlassActionButton(
                                                text = if (isArabic) "بدء الطهي" else "Cook",
                                                icon = Icons.Rounded.PlayArrow,
                                                onClick = { onCookMatchedRecipe(rec) },
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                else -> Unit
            }
        } else {
            // 3. Mode B/C: Food & Nutrition Label Results
            when (scannerState) {
                is UiState.Error -> {
                    item {
                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text(
                                    text = scannerState.message,
                                    color = glass.error,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                if (selectedBitmap != null) {
                                    GlassActionButton(
                                        text = if (isArabic) "إعادة التحليل بالذكاء الاصطناعي" else "Retry AI Analysis",
                                        icon = Icons.Rounded.AutoAwesome,
                                        testTag = "scanner_error_retry_button",
                                        onClick = { dispatchBitmap(selectedBitmap!!) },
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                                GlassOutlinedButton(
                                    text = if (isArabic) "مسح ومحاولة جديدة" else "Clear & Try Again",
                                    icon = Icons.Rounded.Refresh,
                                    testTag = "scanner_error_clear_button",
                                    onClick = {
                                        selectedBitmap = null
                                        onClearResult()
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }
                is UiState.Success -> {
                    item {
                        EditableScanResultCard(
                            result = scannerState.data,
                            isArabic = isArabic,
                            onClearScan = {
                                selectedBitmap = null
                                onClearResult()
                            },
                            onSaveMeal = { title, type, serving, cal, pro, carbs, fat ->
                                onSaveScannedMeal(
                                    title,
                                    type,
                                    serving,
                                    cal,
                                    pro,
                                    carbs,
                                    fat,
                                    if (scannerState.data.isLabelScan) MealSource.SCANNER_LABEL else MealSource.SCANNER_FOOD,
                                    scannerState.data.confidencePercent,
                                    scannerState.data.ingredients,
                                    scannerState.data.allergenWarnings
                                )
                                selectedBitmap = null
                                onClearResult()
                            }
                        )
                    }
                }
                else -> Unit
            }
        }
    }
}

@Composable
private fun EditableScanResultCard(
    result: FoodScanResult,
    isArabic: Boolean,
    onClearScan: () -> Unit,
    onSaveMeal: (String, MealType, String, Int, Double, Double, Double) -> Unit
) {
    val glass = LocalGlassColors.current
    var foodName by remember(result) { mutableStateOf(result.foodName) }
    var servingSize by remember(result) { mutableStateOf(result.servingSize) }
    var caloriesText by remember(result) { mutableStateOf(result.calories.toString()) }
    var proteinText by remember(result) { mutableStateOf(result.proteinG.toInt().toString()) }
    var carbsText by remember(result) { mutableStateOf(result.carbsG.toInt().toString()) }
    var fatText by remember(result) { mutableStateOf(result.fatG.toInt().toString()) }
    var selectedMealType by remember { mutableStateOf(MealType.LUNCH) }

    LaunchedEffect(result) {
        foodName = result.foodName
        servingSize = result.servingSize
    }

    GlassCard(elevated = true, selectedGlow = true, modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = SuccessGreen)
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (isArabic) "نتيجة التحليل (قابلة للتعديل)" else "Analysis Result (Editable)",
                    style = MaterialTheme.typography.titleMedium,
                    color = glass.textPrimary,
                    fontWeight = FontWeight.Bold
                )
            }
            Text(
                text = "${result.confidencePercent}%",
                color = glass.accent,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(Modifier.height(8.dp))
        GlassMacroBar(
            label = if (isArabic) "درجة الثقة في التقدير" else "Confidence Level",
            current = result.confidencePercent.toDouble(),
            target = 100,
            unit = "%",
            color = if (result.confidencePercent < 60) glass.warning else SuccessGreen
        )

        if (result.confidencePercent < 60) {
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(glass.warning.copy(alpha = 0.14f))
                    .padding(10.dp)
                    .testTag("scanner_low_confidence_banner"),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Rounded.WarningAmber, contentDescription = null, tint = glass.warning)
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (isArabic) {
                        "دقة التقدير منخفضة (${result.confidencePercent}%). يرجى مراجعة السعرات والمغذيات وتعديلها قبل الحفظ."
                    } else {
                        "Low estimation confidence (${result.confidencePercent}%). Please review and adjust calories and macros before saving."
                    },
                    color = glass.warning,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        if (result.allergenWarnings.isNotEmpty()) {
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(glass.error.copy(alpha = 0.14f))
                    .padding(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Rounded.WarningAmber, contentDescription = null, tint = glass.error)
                Spacer(Modifier.width(8.dp))
                Text(
                    text = (if (isArabic) "تنبيه حساسية/تعارض: " else "Allergen/Profile Conflict: ") +
                        result.allergenWarnings.joinToString(", "),
                    color = glass.error,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        Spacer(Modifier.height(10.dp))
        GlassTextField(
            value = foodName,
            onValueChange = { foodName = it },
            label = if (isArabic) "نوع الطعام" else "Food Name"
        )
        Spacer(Modifier.height(8.dp))
        GlassTextField(
            value = servingSize,
            onValueChange = { servingSize = it },
            label = if (isArabic) "حجم الحصة" else "Serving Size"
        )
        Spacer(Modifier.height(8.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(MealType.entries) { type ->
                GlassChip(
                    label = if (isArabic) type.arLabel else type.enLabel,
                    selected = selectedMealType == type,
                    onClick = { selectedMealType = type }
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            GlassTextField(
                value = caloriesText,
                onValueChange = { caloriesText = NawashefHelpers.sanitizeIntegerInput(it, 5) },
                label = if (isArabic) "السعرات" else "Calories",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Next),
                modifier = Modifier.weight(1f)
            )
            GlassTextField(
                value = proteinText,
                onValueChange = { proteinText = NawashefHelpers.sanitizeDecimalInput(it, 6) },
                label = if (isArabic) "بروتين (g)" else "Protein (g)",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Next),
                modifier = Modifier.weight(1f)
            )
        }
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            GlassTextField(
                value = carbsText,
                onValueChange = { carbsText = NawashefHelpers.sanitizeDecimalInput(it, 6) },
                label = if (isArabic) "كارب (g)" else "Carbs (g)",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Next),
                modifier = Modifier.weight(1f)
            )
            GlassTextField(
                value = fatText,
                onValueChange = { fatText = NawashefHelpers.sanitizeDecimalInput(it, 6) },
                label = if (isArabic) "دهون (g)" else "Fat (g)",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
                modifier = Modifier.weight(1f)
            )
        }

        if (result.ingredients.isNotEmpty()) {
            Spacer(Modifier.height(10.dp))
            Text(
                text = (if (isArabic) "المكونات المقدّرة: " else "Detected ingredients: ") +
                    result.ingredients.joinToString(" • "),
                color = glass.textSecondary,
                style = MaterialTheme.typography.bodyMedium
            )
        }

        if (result.extractedLabelText.isNotBlank()) {
            Spacer(Modifier.height(8.dp))
            Text(
                text = (if (isArabic) "نص الملصق المقروء: " else "OCR Label Text: ") + result.extractedLabelText,
                color = glass.textSecondary,
                style = MaterialTheme.typography.bodyMedium
            )
        }

        if (result.nutritionTip.isNotBlank()) {
            Spacer(Modifier.height(8.dp))
            Text(
                text = result.nutritionTip,
                color = glass.accent,
                style = MaterialTheme.typography.bodyMedium
            )
        }

        Spacer(Modifier.height(8.dp))
        Text(
            text = if (isArabic) {
                "ملاحظة: هذه القيم تقديرية لأغراض التوعية الغذائية وليست قياساً طبياً أو تشخيصاً."
            } else {
                "Note: Values are nutritional estimates, not lab measurements or medical diagnosis."
            },
            color = glass.textSecondary,
            style = MaterialTheme.typography.labelSmall
        )

        Spacer(Modifier.height(12.dp))
        GlassActionButton(
            text = if (isArabic) "إضافة إلى وجبات اليوم" else "Add to Today's Meals",
            containerColor = PrimaryBlue,
            testTag = "scanner_save_meal_button",
            modifier = Modifier.fillMaxWidth(),
            onClick = {
                onSaveMeal(
                    foodName.trim().ifBlank { result.foodName },
                    selectedMealType,
                    servingSize.trim().ifBlank { result.servingSize },
                    NawashefHelpers.parseNormalizedInt(caloriesText) ?: result.calories,
                    NawashefHelpers.parseNormalizedDouble(proteinText) ?: result.proteinG,
                    NawashefHelpers.parseNormalizedDouble(carbsText) ?: result.carbsG,
                    NawashefHelpers.parseNormalizedDouble(fatText) ?: result.fatG
                )
            }
        )
        Spacer(Modifier.height(8.dp))
        GlassOutlinedButton(
            text = if (isArabic) "إعادة التصوير / مسح النتيجة" else "Retake / Clear Result",
            icon = Icons.Rounded.Refresh,
            testTag = "scanner_clear_button",
            modifier = Modifier.fillMaxWidth(),
            onClick = onClearScan
        )
    }
}

private fun createTempImageUri(context: Context): Uri {
    val dir = File(context.cacheDir, "camera_images").apply { mkdirs() }
    val file = File(dir, "scan_${System.currentTimeMillis()}.jpg")
    return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
}

private fun decodeBitmapFromUri(context: Context, uri: Uri): Bitmap? = try {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
        val source = ImageDecoder.createSource(context.contentResolver, uri)
        ImageDecoder.decodeBitmap(source) { decoder, _, _ ->
            decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
        }
    } else {
        @Suppress("DEPRECATION")
        MediaStore.Images.Media.getBitmap(context.contentResolver, uri)
    }
} catch (_: Exception) {
    null
}
