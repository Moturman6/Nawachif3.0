package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.AddCircleOutline
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.CalendarViewWeek
import androidx.compose.material.icons.rounded.DocumentScanner
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.RestaurantMenu
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.Whatshot
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.ui.theme.LocalGlassColors
import com.example.ui.theme.LocalIsArabic
import com.example.ui.theme.LocalReducedMotion
import com.example.ui.theme.NavyBlue
import com.example.ui.theme.PrimaryBlue
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SuccessGreen
import kotlin.math.roundToInt

enum class NavShortcutAction(
    val parentTab: MainNavTab,
    val arLabel: String,
    val enLabel: String,
    val icon: ImageVector
) {
    HOME_SEARCH(MainNavTab.HOME, "البحث الشامل", "Smart Search", Icons.Rounded.Search),
    HOME_RECIPES(MainNavTab.HOME, "الوصفات المخصصة", "Curated Recipes", Icons.Rounded.RestaurantMenu),
    HOME_WATER(MainNavTab.HOME, "تتبع الترطيب", "Hydration Tracker", Icons.Rounded.WaterDrop),

    PROFILE_EDIT(MainNavTab.PROFILE, "تعديل الملف الشخصي", "Edit profile", Icons.Rounded.Edit),
    PROFILE_PREFERENCES(MainNavTab.PROFILE, "التفضيلات الغذائية", "Dietary preferences", Icons.Rounded.Tune),
    PROFILE_SUBSCRIPTION(MainNavTab.PROFILE, "الاشتراك والباقة", "Subscription", Icons.Rounded.WorkspacePremium),

    COMMUNITY_CREATE(MainNavTab.COMMUNITY, "إنشاء منشور", "Create post", Icons.Rounded.AddCircleOutline),
    COMMUNITY_FOLLOWING(MainNavTab.COMMUNITY, "المتابَعون", "Following", Icons.Rounded.Groups),
    COMMUNITY_TRENDING(MainNavTab.COMMUNITY, "الأكثر تفاعلاً", "Trending", Icons.Rounded.Whatshot),

    SCANNER_FOOD(MainNavTab.SCANNER, "مسح طعام", "Scan food", Icons.Rounded.QrCodeScanner),
    SCANNER_INGREDIENTS(MainNavTab.SCANNER, "مسح المكونات", "Scan ingredients", Icons.Rounded.RestaurantMenu),
    SCANNER_LABEL(MainNavTab.SCANNER, "مسح الملصق الغذائي", "Scan nutrition label", Icons.Rounded.DocumentScanner),

    PERF_DAILY(MainNavTab.PERFORMANCE, "الأداء اليومي", "Daily performance", Icons.Rounded.CalendarToday),
    PERF_WEEKLY(MainNavTab.PERFORMANCE, "الأداء الأسبوعي", "Weekly performance", Icons.Rounded.CalendarViewWeek),
    PERF_MONTHLY(MainNavTab.PERFORMANCE, "الأداء الشهري", "Monthly performance", Icons.Rounded.CalendarMonth);

    companion object {
        fun forTab(tab: MainNavTab): List<NavShortcutAction> = entries.filter { it.parentTab == tab }
    }
}

@Stable
class NawashefBottomNavScrollBehavior {
    var isCollapsed by mutableStateOf(false)
        private set

    fun expand() {
        isCollapsed = false
    }

    fun collapse() {
        isCollapsed = true
    }

    val nestedScrollConnection = object : NestedScrollConnection {
        override fun onPostScroll(
            consumed: Offset,
            available: Offset,
            source: NestedScrollSource
        ): Offset {
            if (consumed.y < -12f) {
                isCollapsed = true
            } else if (consumed.y > 10f) {
                isCollapsed = false
            }
            return Offset.Zero
        }
    }
}

@Composable
fun rememberNawashefBottomNavScrollBehavior(): NawashefBottomNavScrollBehavior =
    remember { NawashefBottomNavScrollBehavior() }

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ShrinkingFloatingPillNav(
    selectedTab: MainNavTab?,
    pagerPosition: Float? = null,
    scrollBehavior: NawashefBottomNavScrollBehavior? = null,
    onTabSelected: (MainNavTab) -> Unit,
    onShortcutSelected: (NavShortcutAction) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val glass = LocalGlassColors.current
    val isArabic = LocalIsArabic.current
    val reducedMotion = LocalReducedMotion.current
    val haptics = LocalHapticFeedback.current

    val collapsed = scrollBehavior?.isCollapsed == true
    val barHeight by animateDpAsState(
        targetValue = if (collapsed) 52.dp else 72.dp,
        animationSpec = if (reducedMotion) tween(0) else spring(
            dampingRatio = 0.82f,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "floatingPillNavHeight"
    )
    val barShape = RoundedCornerShape(30.dp)
    var menuTab by remember { mutableStateOf<MainNavTab?>(null) }

    val activeIndexFloat: Float? = when {
        pagerPosition != null -> pagerPosition.coerceIn(0f, (MainNavTab.entries.size - 1).toFloat())
        selectedTab != null -> MainNavTab.entries.indexOf(selectedTab).toFloat()
        else -> null
    }
    val smoothIndicatorPos by animateFloatAsState(
        targetValue = activeIndexFloat ?: -1f,
        animationSpec = if (reducedMotion) tween(0) else spring(
            dampingRatio = 0.78f,
            stiffness = Spring.StiffnessMedium
        ),
        label = "floatingPillIndicator"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(start = 10.dp, end = 10.dp, bottom = 12.dp, top = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .widthIn(max = 760.dp)
                .fillMaxWidth()
                .height(barHeight)
                .shadow(
                    elevation = if (glass.isDark) 10.dp else 8.dp,
                    shape = barShape,
                    ambientColor = NavyBlue.copy(alpha = 0.14f),
                    spotColor = PrimaryBlue.copy(alpha = 0.16f)
                )
                .clip(barShape)
                .border(
                    width = 1.dp,
                    brush = Brush.linearGradient(listOf(glass.glassBorderTop, glass.glassBorderBottom)),
                    shape = barShape
                )
                .testTag("floating_pill_nav")
        ) {
            GlassBackdropLayer(
                shape = barShape,
                surfaceColor = glass.navBarBackground,
                isElevated = true,
                modifier = Modifier.matchParentSize()
            )

            // Gliding spring-animated indicator capsule + glowing bottom cyan bar behind active tab
            if (activeIndexFloat != null && smoothIndicatorPos >= 0f) {
                val tabCount = MainNavTab.entries.size
                val innerWidth = (maxWidth - 16.dp).coerceAtLeast(1.dp)
                val slotWidth = innerWidth / tabCount
                Box(
                    modifier = Modifier
                        .padding(horizontal = 8.dp, vertical = 5.dp)
                        .offset {
                            IntOffset(
                                x = (slotWidth.toPx() * smoothIndicatorPos).roundToInt(),
                                y = 0
                            )
                        }
                        .width(slotWidth)
                        .fillMaxHeight()
                        .testTag("floating_pill_indicator")
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(24.dp))
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        PrimaryBlue.copy(alpha = if (glass.isDark) 0.42f else 0.16f),
                                        SkyBlue.copy(alpha = if (glass.isDark) 0.22f else 0.08f)
                                    )
                                )
                            )
                            .border(
                                1.dp,
                                SkyBlue.copy(alpha = if (glass.isDark) 0.34f else 0.28f),
                                RoundedCornerShape(24.dp)
                            )
                    )
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 1.dp)
                            .width(44.dp)
                            .height(3.5.dp)
                            .clip(RoundedCornerShape(50))
                            .background(
                                Brush.horizontalGradient(
                                    listOf(SkyBlue, Color(0xFF5AE2FF), SkyBlue)
                                )
                            )
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                MainNavTab.entries.forEach { tab ->
                    val isSelected = selectedTab == tab
                    val bounceScale by animateFloatAsState(
                        targetValue = if (!reducedMotion && isSelected) 1.08f else 1f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMediumLow
                        ),
                        label = "tabBounce_${tab.route}"
                    )

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                            modifier = Modifier
                                .fillMaxSize()
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(22.dp))
                                .combinedClickable(
                                    role = Role.Tab,
                                    onClick = {
                                        scrollBehavior?.expand()
                                        onTabSelected(tab)
                                    },
                                    onLongClick = {
                                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                        menuTab = tab
                                    }
                                )
                                .testTag("nav_tab_${tab.route}")
                        ) {
                            AnimatedContent(
                                targetState = isSelected,
                                transitionSpec = {
                                    (fadeIn(tween(if (reducedMotion) 0 else 280)) +
                                        scaleIn(initialScale = 0.86f, animationSpec = tween(if (reducedMotion) 0 else 280))) togetherWith
                                        (fadeOut(tween(if (reducedMotion) 0 else 180)) +
                                            scaleOut(targetScale = 0.9f, animationSpec = tween(if (reducedMotion) 0 else 180)))
                                },
                                label = "tabIconMorph_${tab.route}"
                            ) { active ->
                                Icon(
                                    imageVector = if (active) tab.selectedIcon else tab.unselectedIcon,
                                    contentDescription = if (isArabic) tab.arLabel else tab.enLabel,
                                    tint = if (active) (if (glass.isDark) PureWhite else glass.accent) else glass.textSecondary,
                                    modifier = Modifier
                                        .size(if (collapsed) 23.dp else 22.dp)
                                        .scale(bounceScale)
                                )
                            }

                            AnimatedVisibility(visible = !collapsed) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        text = if (isArabic) tab.arLabel else tab.enLabel,
                                        color = if (isSelected) (if (glass.isDark) PureWhite else glass.accent) else glass.textSecondary,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }

                        DropdownMenu(
                            expanded = menuTab == tab,
                            onDismissRequest = { menuTab = null },
                            modifier = Modifier.testTag("nav_longpress_menu_${tab.route}")
                        ) {
                            NavShortcutAction.forTab(tab).forEach { action ->
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = if (isArabic) action.arLabel else action.enLabel,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Medium
                                        )
                                    },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = action.icon,
                                            contentDescription = null,
                                            tint = PrimaryBlue
                                        )
                                    },
                                    onClick = {
                                        menuTab = null
                                        scrollBehavior?.expand()
                                        onShortcutSelected(action)
                                    },
                                    modifier = Modifier.testTag("nav_shortcut_${action.name.lowercase()}")
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
