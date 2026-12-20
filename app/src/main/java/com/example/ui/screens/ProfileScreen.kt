package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.os.Build
import android.provider.MediaStore
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.firebase.AdminDashboardStats
import com.example.data.firebase.PayTabsCheckoutResponse
import com.example.data.model.AdminRole
import com.example.data.model.AppLanguage
import com.example.data.model.AuditLog
import com.example.data.model.CommunityPost
import com.example.data.model.DietaryStyleOption
import com.example.data.model.DiscoveryRecipe
import com.example.data.model.FavoritesAnalysisSummary
import com.example.data.model.FollowEdge
import com.example.data.model.MealEntry
import com.example.data.model.ModerationReport
import com.example.data.model.NawashefHelpers
import com.example.data.model.NutritionGoal
import com.example.data.model.PaymentTransaction
import com.example.data.model.RecipeCookingHelp
import com.example.data.model.SavedRecipe
import com.example.data.model.SubscriptionRecord
import com.example.data.model.ThemeMode
import com.example.data.model.UserAccount
import com.example.data.model.toDiscoveryRecipe
import com.example.ui.UiState
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassChip
import com.example.ui.components.GlassOutlinedButton
import com.example.ui.components.GlassSkeletonCard
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.LocalGlassColors
import com.example.ui.theme.LocalIsArabic
import com.example.ui.theme.NavyBlue
import com.example.ui.theme.PrimaryBlue
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SkyBlue

@Composable
fun ProfileScreen(
    currentUserId: String,
    userState: UiState<UserAccount?>,
    mealsState: UiState<List<MealEntry>> = UiState.Success(emptyList()),
    savedRecipesState: UiState<List<SavedRecipe>> = UiState.Success(emptyList()),
    followsState: UiState<List<FollowEdge>>,
    postsState: UiState<List<CommunityPost>>,
    subscriptionState: UiState<SubscriptionRecord?>,
    paymentTransactionsState: UiState<List<PaymentTransaction>> = UiState.Success(emptyList()),
    favoritesAnalysisState: UiState<FavoritesAnalysisSummary>? = null,
    themeMode: ThemeMode,
    language: AppLanguage,
    reducedMotion: Boolean,
    isAdmin: Boolean,
    adminStats: AdminDashboardStats?,
    adminReports: List<ModerationReport>,
    adminAuditLogs: List<AuditLog>,
    adminTransactions: List<PaymentTransaction>,
    payTabsCheckout: PayTabsCheckoutResponse? = null,
    exportedJson: String?,
    shortcutSignal: Pair<Long, com.example.ui.components.NavShortcutAction>? = null,
    onThemeChange: (ThemeMode) -> Unit,
    onLanguageChange: (AppLanguage) -> Unit,
    onReducedMotionChange: (Boolean) -> Unit,
    onSaveProfile: (UserAccount) -> Unit,
    onUploadProfileImage: (Bitmap, Boolean, UserAccount) -> Unit,
    onDeleteSavedRecipe: (String) -> Unit = {},
    onLogRecipeAsMeal: (SavedRecipe) -> Unit = {},
    onRunFavoritesAnalysis: (UserAccount, List<SavedRecipe>) -> Unit = { _, _ -> },
    onOpenFavoritesAnalysis: () -> Unit = {},
    onOpenSubscriptionScreen: () -> Unit = {},
    onOpenPerformance: () -> Unit = {},
    onOpenEditPreferences: () -> Unit = {},
    onOpenDrawer: () -> Unit = {},
    onOpenSettings: () -> Unit = {},
    onOpenCommunity: () -> Unit = {},
    onExportData: () -> Unit,
    onClearExport: () -> Unit,
    onDeleteAccount: () -> Unit,
    onStartCheckout: (String) -> Unit = {},
    onVerifyPayment: (String) -> Unit = {},
    onCancelSubscription: () -> Unit = {},
    onClearCheckout: () -> Unit = {},
    onLoadAdminPanel: () -> Unit,
    onResolveReport: (ModerationReport, Boolean, String) -> Unit,
    adminRole: AdminRole = if (isAdmin) AdminRole.ADMIN else AdminRole.MEMBER,
    onOpenAdminCenter: () -> Unit = {},
    recipeHelpState: UiState<RecipeCookingHelp>? = null,
    onLoadRecipeHelp: (DiscoveryRecipe) -> Unit = {},
    onClearRecipeHelp: () -> Unit = {},
    onAskShifoAboutRecipe: ((DiscoveryRecipe) -> Unit)? = null
) {
    val context = LocalContext.current
    val glass = LocalGlassColors.current
    val isArabic = LocalIsArabic.current

    val account = (userState as? UiState.Success)?.data
    val subscription = (subscriptionState as? UiState.Success)?.data
    val follows = (followsState as? UiState.Success)?.data.orEmpty()
    val posts = (postsState as? UiState.Success)?.data.orEmpty()
    val meals = (mealsState as? UiState.Success)?.data.orEmpty()
    val savedRecipes = (savedRecipesState as? UiState.Success)?.data.orEmpty()

    val followersCount = follows.count { it.targetId == currentUserId }
    val followingCount = follows.count { it.followerId == currentUserId }
    val myPosts = remember(posts, currentUserId) { posts.filter { it.authorId == currentUserId } }
    val myPhotoPosts = remember(myPosts) { myPosts.filter { it.imageUrl.isNotBlank() } }
    val myPostsCount = myPosts.size
    val savedRecipesCount = savedRecipes.size
    val sharedRecipesMetric = myPostsCount + savedRecipesCount

    var selectedProfileTab by remember { mutableIntStateOf(0) } // 0 = Posts, 1 = Photos
    var showEditProfileDialog by remember { mutableStateOf(false) }
    var showSavedRecipesSheet by remember { mutableStateOf(false) }
    var showMealHistorySheet by remember { mutableStateOf(false) }
    var showLegalSheet by remember { mutableStateOf(false) }
    var showAdminSheet by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var pendingUploadIsCover by remember { mutableStateOf(false) }
    var pendingPreviewUpload by remember { mutableStateOf<Pair<Bitmap, Boolean>?>(null) }
    var selectedSavedRecipeForSheet by remember { mutableStateOf<SavedRecipe?>(null) }

    androidx.compose.runtime.LaunchedEffect(shortcutSignal) {
        when (shortcutSignal?.second) {
            com.example.ui.components.NavShortcutAction.PROFILE_EDIT -> showEditProfileDialog = true
            com.example.ui.components.NavShortcutAction.PROFILE_PREFERENCES -> onOpenEditPreferences()
            com.example.ui.components.NavShortcutAction.PROFILE_SUBSCRIPTION -> onOpenSubscriptionScreen()
            else -> Unit
        }
    }

    val imagePicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            val bmp = try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    ImageDecoder.decodeBitmap(ImageDecoder.createSource(context.contentResolver, uri))
                } else {
                    @Suppress("DEPRECATION")
                    MediaStore.Images.Media.getBitmap(context.contentResolver, uri)
                }
            } catch (_: Exception) { null }
            if (bmp != null) {
                pendingPreviewUpload = bmp to pendingUploadIsCover
            }
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("profile_screen_list"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 132.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (userState is UiState.Loading) {
            item { GlassSkeletonCard(height = 220.dp) }
        } else if (account != null) {
            val isPremium = (subscription?.status ?: account.subscriptionStatus) == "ACTIVE"
            val handle = NawashefHelpers.formatHandle(account.email, account.displayName)
            val goal = NutritionGoal.fromRaw(account.nutritionGoal)
            val dietStyle = DietaryStyleOption.fromRaw(account.dietaryStyle)

            // 1. Mockup #5 Cover + Top Settings Gear + Overlapping Avatar + Verified Badge + 3 Stats + Edit Profile Pill
            item {
                GlassCard(
                    elevated = true,
                    selectedGlow = isPremium,
                    contentPadding = PaddingValues(0.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(112.dp)
                                .background(Brush.horizontalGradient(listOf(DeepNavy, NavyBlue, PrimaryBlue)))
                        ) {
                            if (account.coverUrl.isNotBlank()) {
                                AsyncImage(
                                    model = account.coverUrl,
                                    contentDescription = "Cover photo",
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(DeepNavy.copy(alpha = 0.25f))
                            )
                            Row(
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .padding(8.dp),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                IconButton(
                                    onClick = onOpenSettings,
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clip(CircleShape)
                                        .background(DeepNavy.copy(alpha = 0.72f))
                                        .testTag("profile_settings_button")
                                ) {
                                    Icon(
                                        Icons.Rounded.Settings,
                                        contentDescription = if (isArabic) "الإعدادات" else "Settings",
                                        tint = PureWhite,
                                        modifier = Modifier.size(19.dp)
                                    )
                                }
                                IconButton(
                                    onClick = onOpenDrawer,
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clip(CircleShape)
                                        .background(DeepNavy.copy(alpha = 0.72f))
                                        .testTag("profile_open_drawer_button")
                                ) {
                                    Icon(
                                        Icons.Rounded.Tune,
                                        contentDescription = if (isArabic) "القائمة الجانبية" else "Open Drawer",
                                        tint = PureWhite,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                            IconButton(
                                onClick = {
                                    pendingUploadIsCover = true
                                    imagePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                },
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(8.dp)
                                    .minimumInteractiveComponentSize()
                                    .clip(CircleShape)
                                    .background(DeepNavy.copy(alpha = 0.72f))
                                    .testTag("change_cover_button")
                            ) {
                                Icon(
                                    Icons.Rounded.CameraAlt,
                                    contentDescription = "Change cover",
                                    tint = PureWhite,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 64.dp, start = 16.dp, end = 16.dp, bottom = 16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(90.dp)
                                    .clip(CircleShape)
                                    .background(glass.glassSurfaceElevated)
                                    .border(3.dp, PureWhite, CircleShape)
                                    .clickable {
                                        pendingUploadIsCover = false
                                        imagePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                    }
                                    .testTag("change_avatar_button"),
                                contentAlignment = Alignment.Center
                            ) {
                                if (account.photoUrl.isNotBlank()) {
                                    AsyncImage(
                                        model = account.photoUrl,
                                        contentDescription = account.displayName,
                                        modifier = Modifier.fillMaxSize(),
                                        contentScale = ContentScale.Crop
                                    )
                                } else {
                                    Icon(Icons.Rounded.Person, contentDescription = null, tint = glass.accent, modifier = Modifier.size(42.dp))
                                }
                            }

                            Spacer(Modifier.height(8.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = account.displayName,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = glass.textPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                                if (isPremium) {
                                    Spacer(Modifier.width(6.dp))
                                    Icon(
                                        imageVector = Icons.Rounded.Verified,
                                        contentDescription = if (isArabic) "عضو مميز موثق" else "Verified Premium Member",
                                        tint = SkyBlue,
                                        modifier = Modifier
                                            .size(20.dp)
                                            .testTag("profile_verified_badge")
                                    )
                                }
                            }
                            Text(handle, style = MaterialTheme.typography.labelLarge, color = glass.accent)

                            Spacer(Modifier.height(8.dp))
                            GlassChip(
                                label = if (isPremium) {
                                    "nawachif Premium 👑"
                                } else {
                                    if (isArabic) "الباقة المجانية • ترقية لبريميوم" else "Free Plan • Upgrade to Premium"
                                },
                                selected = isPremium,
                                onClick = onOpenSubscriptionScreen,
                                modifier = Modifier.testTag("profile_subscription_chip")
                            )

                            Spacer(Modifier.height(14.dp))
                            // 3 Stats matching Mockup #5
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                ProfileMetric(if (isArabic) "متابَع" else "Following", followingCount)
                                ProfileMetric(if (isArabic) "متابِع" else "Followers", followersCount)
                                ProfileMetric(if (isArabic) "وصفة مشاركة" else "Recipes & Posts", sharedRecipesMetric)
                            }

                            Spacer(Modifier.height(14.dp))
                            GlassOutlinedButton(
                                text = if (isArabic) "تعديل الملف الشخصي" else "Edit Profile",
                                icon = Icons.Rounded.Edit,
                                onClick = { showEditProfileDialog = true },
                                testTag = "edit_profile_button",
                                modifier = Modifier.fillMaxWidth(0.76f)
                            )
                        }
                    }
                }
            }

            // 2. Mockup #5 Posts / Photos Two-Tab Showcase
            item {
                GlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        ProfileShowcaseTabButton(
                            label = if (isArabic) "المنشورات" else "Posts",
                            selected = selectedProfileTab == 0,
                            onClick = { selectedProfileTab = 0 },
                            testTag = "profile_tab_posts",
                            modifier = Modifier.weight(1f)
                        )
                        ProfileShowcaseTabButton(
                            label = if (isArabic) "الصور" else "Photos",
                            selected = selectedProfileTab == 1,
                            onClick = { selectedProfileTab = 1 },
                            testTag = "profile_tab_photos",
                            modifier = Modifier.weight(1f)
                        )
                    }
                    HorizontalDivider(color = glass.glassBorderBottom.copy(alpha = 0.4f))
                    Spacer(Modifier.height(12.dp))

                    if (selectedProfileTab == 0) {
                        if (myPosts.isEmpty() && savedRecipes.isEmpty()) {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 14.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Rounded.Restaurant, contentDescription = null, tint = glass.accent, modifier = Modifier.size(32.dp))
                                Text(
                                    text = if (isArabic) "لم تشارك منشورات أو تحفظ وصفات بعد" else "No shared posts or saved recipes yet",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = glass.textSecondary
                                )
                                GlassOutlinedButton(
                                    text = if (isArabic) "استكشاف المجتمع" else "Explore Community",
                                    onClick = onOpenCommunity
                                )
                            }
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                val entries = myPosts.map { Triple(it.content.take(48), it.imageUrl, "${it.likesCount} ♥") to (null as SavedRecipe?) } +
                                    savedRecipes.map { Triple(it.title, "", "${it.calories} kcal") to it }
                                entries.take(6).chunked(2).forEach { pair ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        pair.forEach { (display, savedRec) ->
                                            val (title, imageUrl, meta) = display
                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(112.dp)
                                                    .clip(RoundedCornerShape(16.dp))
                                                    .background(glass.accentSoft.copy(alpha = 0.5f))
                                                    .border(1.dp, glass.glassBorderBottom, RoundedCornerShape(16.dp))
                                                    .clickable {
                                                        if (savedRec != null) {
                                                            selectedSavedRecipeForSheet = savedRec
                                                        } else {
                                                            onOpenCommunity()
                                                        }
                                                    }
                                            ) {
                                                if (imageUrl.isNotBlank()) {
                                                    AsyncImage(
                                                        model = imageUrl,
                                                        contentDescription = title,
                                                        modifier = Modifier.fillMaxSize(),
                                                        contentScale = ContentScale.Crop
                                                    )
                                                    Box(
                                                        modifier = Modifier
                                                            .fillMaxSize()
                                                            .background(DeepNavy.copy(alpha = 0.42f))
                                                    )
                                                }
                                                Column(
                                                    modifier = Modifier
                                                        .align(Alignment.BottomStart)
                                                        .padding(10.dp)
                                                ) {
                                                    Text(
                                                        text = title,
                                                        style = MaterialTheme.typography.labelLarge,
                                                        color = if (imageUrl.isNotBlank()) PureWhite else glass.textPrimary,
                                                        fontWeight = FontWeight.Bold,
                                                        maxLines = 2,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                    Text(
                                                        text = meta,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = if (imageUrl.isNotBlank()) SkyBlue else glass.accent
                                                    )
                                                }
                                            }
                                        }
                                        if (pair.size == 1) {
                                            Spacer(Modifier.weight(1f))
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        if (myPhotoPosts.isEmpty()) {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 14.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, tint = glass.accent, modifier = Modifier.size(32.dp))
                                Text(
                                    text = if (isArabic) "لا توجد صور وجبات منشورة بعد" else "No uploaded meal photos yet",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = glass.textSecondary
                                )
                            }
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                myPhotoPosts.take(6).chunked(2).forEach { pair ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        pair.forEach { post ->
                                            AsyncImage(
                                                model = post.imageUrl,
                                                contentDescription = post.content.take(40),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(124.dp)
                                                    .clip(RoundedCornerShape(16.dp)),
                                                contentScale = ContentScale.Crop
                                            )
                                        }
                                        if (pair.size == 1) Spacer(Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 3. Nutrition & Health Profile Summary Card
            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isArabic) "ملفي الغذائي والصحي" else "Nutrition & Health Profile",
                            style = MaterialTheme.typography.titleMedium,
                            color = glass.textPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        TextButton(onClick = onOpenEditPreferences) {
                            Text(if (isArabic) "تعديل التفضيلات" else "Edit Preferences", color = glass.accent)
                        }
                    }
                    val notSet = if (isArabic) "غير محدد" else "Not set"
                    val ageText = account.age?.toString() ?: notSet
                    val heightText = account.heightCm?.let { "${it.toInt()} ${if (isArabic) "سم" else "cm"}" } ?: notSet
                    val weightText = account.weightKg?.let { "$it ${if (isArabic) "كغ" else "kg"}" } ?: notSet
                    Text(
                        text = if (isArabic) {
                            "الهدف: ${goal.arLabel} • النظام: ${dietStyle.arLabel} • السعرات: ${account.dailyCalorieTarget} سعرة\n" +
                                "العمر: $ageText • الطول: $heightText • الوزن: $weightText\n" +
                                "الحساسية: ${account.allergies.joinToString().ifBlank { "لا يوجد" }}\n" +
                                "المفضلات: ${account.favoriteFoods.joinToString().ifBlank { "غير مسجل" }}"
                        } else {
                            "Goal: ${goal.enLabel} • Style: ${dietStyle.enLabel} • Target: ${account.dailyCalorieTarget} kcal\n" +
                                "Age: $ageText • Height: $heightText • Weight: $weightText\n" +
                                "Allergies: ${account.allergies.joinToString().ifBlank { "None" }}\n" +
                                "Favorites: ${account.favoriteFoods.joinToString().ifBlank { "Not set" }}"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = glass.textSecondary
                    )
                }
            }

            // 4. Organized Library & Quick Links + Settings Link
            item {
                GlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(12.dp)) {
                    Text(
                        text = if (isArabic) "أدواتي وسجلاتي" else "Library & Tools",
                        style = MaterialTheme.typography.titleMedium,
                        color = glass.textPrimary,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp)
                    )
                    ProfileHubRow(
                        icon = Icons.Rounded.Bookmark,
                        title = if (isArabic) "الوصفات المحفوظة" else "Saved Recipes",
                        subtitle = if (isArabic) "$savedRecipesCount وصفة محفوظة" else "$savedRecipesCount saved recipes",
                        testTag = "profile_saved_recipes_row",
                        onClick = { showSavedRecipesSheet = true }
                    )
                    ProfileHubRow(
                        icon = Icons.Rounded.History,
                        title = if (isArabic) "سجل الوجبات" else "Meal History",
                        subtitle = if (isArabic) "${meals.size} وجبة مسجلة" else "${meals.size} logged meals",
                        testTag = "profile_meal_history_row",
                        onClick = { showMealHistorySheet = true }
                    )
                    ProfileHubRow(
                        icon = Icons.Rounded.AutoAwesome,
                        title = if (isArabic) "تحليل المفضلات والتخصيص" else "Favorites Analysis",
                        subtitle = if (favoritesAnalysisState is UiState.Success) {
                            favoritesAnalysisState.data.preferenceSummary.take(46)
                        } else {
                            if (isArabic) "رسوم التفضيلات والمطابخ وتنبيهات الحساسية" else "View visual food taste breakdown & suggestions"
                        },
                        testTag = "profile_favorites_row",
                        onClick = {
                            if (favoritesAnalysisState == null) {
                                onRunFavoritesAnalysis(account, savedRecipes)
                            }
                            onOpenFavoritesAnalysis()
                        }
                    )
                    ProfileHubRow(
                        icon = Icons.AutoMirrored.Rounded.TrendingUp,
                        title = if (isArabic) "أدائي وتقدمي" else "My Performance",
                        subtitle = if (isArabic) "السعرات والوزن والنشاط (7 أيام / شهر)" else "Calories, weight, activity & 7D/30D history",
                        testTag = "profile_analytics_row",
                        onClick = onOpenPerformance
                    )
                    ProfileHubRow(
                        icon = Icons.Rounded.WorkspacePremium,
                        title = "nawachif Premium (Google Play & PayTabs)",
                        subtitle = if (isPremium) {
                            val planName = subscription?.plan ?: account.subscriptionPlan
                            if (isArabic) "اشتراك مفعّل ($planName)" else "Active Premium Plan ($planName)"
                        } else {
                            if (isArabic) "1.5 JOD شهرياً أو 16 JOD سنوياً" else "1.5 JOD/mo or 16 JOD/yr"
                        },
                        testTag = "profile_billing_row",
                        onClick = onOpenSubscriptionScreen
                    )
                    ProfileHubRow(
                        icon = Icons.Rounded.Settings,
                        title = if (isArabic) "الإعدادات والخصوصية وتسجيل الخروج" else "Settings, Privacy & Sign Out",
                        subtitle = if (isArabic) "الحساب، المظهر، التصدير وحذف الحساب" else "Account, theme, export & account controls",
                        testTag = "profile_settings_row",
                        onClick = onOpenSettings
                    )
                    if (adminRole.canAccessAdminCenter) {
                        ProfileHubRow(
                            icon = Icons.Rounded.AdminPanelSettings,
                            title = if (isArabic) "مركز إدارة نواشف" else "Nawashef Admin Center",
                            subtitle = if (isArabic) adminRole.arLabel else adminRole.enLabel,
                            testTag = "profile_admin_center_row",
                            onClick = onOpenAdminCenter
                        )
                    }
                }
            }
        }
    }

    pendingPreviewUpload?.let { (bitmap, isCover) ->
        AlertDialog(
            onDismissRequest = { pendingPreviewUpload = null },
            title = {
                Text(
                    if (isCover) {
                        if (isArabic) "معاينة صورة الغلاف" else "Preview Cover Photo"
                    } else {
                        if (isArabic) "معاينة الصورة الشخصية" else "Preview Profile Avatar"
                    }
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Image(
                        bitmap = bitmap.asImageBitmap(),
                        contentDescription = "Upload Preview",
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(170.dp)
                            .clip(RoundedCornerShape(16.dp)),
                        contentScale = ContentScale.Crop
                    )
                    Text(
                        text = if (isArabic) {
                            "يتم التحقق من الصورة وإزالة بيانات الموقع (EXIF) على الخادم قبل الحفظ."
                        } else {
                            "Image dimensions are validated and EXIF metadata is stripped server-side before saving."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = glass.textSecondary
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (account != null) {
                            onUploadProfileImage(bitmap, isCover, account)
                        }
                        pendingPreviewUpload = null
                    }
                ) {
                    Text(if (isArabic) "رفع وحفظ" else "Confirm Upload")
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingPreviewUpload = null }) {
                    Text(if (isArabic) "إلغاء" else "Cancel")
                }
            }
        )
    }

    if (showEditProfileDialog && account != null) {
        EditProfileDialog(
            account = account,
            isArabic = isArabic,
            onDismiss = { showEditProfileDialog = false },
            onSave = { updated ->
                onSaveProfile(updated)
                showEditProfileDialog = false
            }
        )
    }

    if (showSavedRecipesSheet) {
        SavedRecipesBottomSheet(
            recipes = savedRecipes,
            isArabic = isArabic,
            onLogRecipeAsMeal = { recipe ->
                onLogRecipeAsMeal(recipe)
                showSavedRecipesSheet = false
            },
            onDeleteRecipe = onDeleteSavedRecipe,
            onSelectRecipe = { recipe ->
                showSavedRecipesSheet = false
                selectedSavedRecipeForSheet = recipe
            },
            onDismiss = { showSavedRecipesSheet = false }
        )
    }

    selectedSavedRecipeForSheet?.let { saved ->
        RecipeDetailsBottomSheet(
            recipe = saved.toDiscoveryRecipe(isArabic),
            userAllergies = account?.allergies.orEmpty(),
            recipeHelpState = recipeHelpState,
            isArabic = isArabic,
            isGuest = account == null,
            isSaved = true,
            onSave = {
                onClearRecipeHelp()
                selectedSavedRecipeForSheet = null
            },
            onLogAsMeal = {
                onLogRecipeAsMeal(saved)
                onClearRecipeHelp()
                selectedSavedRecipeForSheet = null
            },
            onLoadRecipeHelp = onLoadRecipeHelp,
            onAskShifoAboutRecipe = if (onAskShifoAboutRecipe != null) {
                { rec ->
                    onClearRecipeHelp()
                    selectedSavedRecipeForSheet = null
                    onAskShifoAboutRecipe(rec)
                }
            } else null,
            onDismiss = {
                onClearRecipeHelp()
                selectedSavedRecipeForSheet = null
            }
        )
    }

    if (showMealHistorySheet) {
        MealHistoryBottomSheet(
            meals = meals,
            isArabic = isArabic,
            onDismiss = { showMealHistorySheet = false }
        )
    }

    if (showLegalSheet) {
        LegalAndPrivacyBottomSheet(isArabic = isArabic, onDismiss = { showLegalSheet = false })
    }

    if (showAdminSheet && isAdmin) {
        AdminDashboardSheet(
            isArabic = isArabic,
            stats = adminStats,
            reports = adminReports,
            auditLogs = adminAuditLogs,
            transactions = adminTransactions,
            onLoadData = onLoadAdminPanel,
            onResolveReport = onResolveReport,
            onDismiss = { showAdminSheet = false }
        )
    }

    if (!exportedJson.isNullOrBlank()) {
        ExportedDataDialog(jsonText = exportedJson, isArabic = isArabic, onDismiss = onClearExport)
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text(if (isArabic) "تأكيد حذف الحساب" else "Confirm Account Deletion") },
            text = {
                Text(
                    if (isArabic) {
                        "سيتم حذف ملفك الشخصي ووجباتك وسجلاتك ووصفاتك ومنشوراتك بشكل دائم عبر الخادم."
                    } else {
                        "Your profile, meals, hydration logs, recipes, and posts will be permanently deleted server-side."
                    }
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteConfirm = false
                        onDeleteAccount()
                    }
                ) {
                    Text(if (isArabic) "حذف نهائي" else "Delete", color = glass.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text(if (isArabic) "إلغاء" else "Cancel")
                }
            }
        )
    }
}

@Composable
private fun ProfileMetric(label: String, value: Int) {
    val glass = LocalGlassColors.current
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value.toString(), style = MaterialTheme.typography.titleLarge, color = glass.textPrimary, fontWeight = FontWeight.Bold)
        Text(label, style = MaterialTheme.typography.labelSmall, color = glass.textSecondary)
    }
}

@Composable
private fun ProfileHubRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    testTag: String,
    onClick: () -> Unit
) {
    val glass = LocalGlassColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 10.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(glass.accentSoft.copy(alpha = 0.7f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = glass.accent, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column {
                Text(title, style = MaterialTheme.typography.titleSmall, color = glass.textPrimary, fontWeight = FontWeight.Bold)
                Text(subtitle, style = MaterialTheme.typography.labelSmall, color = glass.textSecondary, maxLines = 1)
            }
        }
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = glass.textSecondary
        )
    }
}

@Composable
private fun ProfileShowcaseTabButton(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    val glass = LocalGlassColors.current
    Column(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp)
            .testTag(testTag),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleSmall,
            color = if (selected) glass.textPrimary else glass.textSecondary,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
        )
        Box(
            modifier = Modifier
                .fillMaxWidth(0.55f)
                .height(3.dp)
                .clip(RoundedCornerShape(50))
                .background(if (selected) PrimaryBlue else androidx.compose.ui.graphics.Color.Transparent)
        )
    }
}

