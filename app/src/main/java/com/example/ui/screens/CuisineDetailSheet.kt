package com.example.ui.screens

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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.RestaurantMenu
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.DiscoveryRecipe
import com.example.data.model.GlobalCuisine
import com.example.data.model.GlobalRecipeSearchEngine
import com.example.data.model.RecipeSearchFilter
import com.example.data.model.UserAccount
import com.example.ui.components.GlassActionButton
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassChip
import com.example.ui.theme.LocalGlassColors
import com.example.ui.theme.PrimaryBlue
import kotlin.math.roundToInt

private enum class CuisineDishFilter(val arLabel: String, val enLabel: String) {
    ALL("الكل", "All"),
    HIGH_PROTEIN("عالي البروتين", "High Protein"),
    QUICK("سريع ≤20 د", "Quick ≤20m"),
    LIGHT("خفيف ≤380", "Light ≤380")
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CuisineDetailSheet(
    cuisine: GlobalCuisine,
    account: UserAccount?,
    isArabic: Boolean,
    onSelectRecipe: (DiscoveryRecipe) -> Unit,
    onAskShifoAboutCuisine: ((GlobalCuisine) -> Unit)? = null,
    onDismiss: () -> Unit
) {
    val glass = LocalGlassColors.current
    var dishFilter by remember(cuisine.id) { mutableStateOf(CuisineDishFilter.ALL) }

    val baseRecipes = remember(cuisine.id, account, isArabic) {
        GlobalRecipeSearchEngine.search(
            filter = RecipeSearchFilter(cuisineId = cuisine.id),
            account = account,
            isArabic = isArabic
        )
    }

    val displayedRecipes = remember(baseRecipes, dishFilter) {
        when (dishFilter) {
            CuisineDishFilter.ALL -> baseRecipes
            CuisineDishFilter.HIGH_PROTEIN -> baseRecipes.filter { it.proteinG >= 25.0 }
            CuisineDishFilter.QUICK -> baseRecipes.filter { it.prepMinutes <= 20 }
            CuisineDishFilter.LIGHT -> baseRecipes.filter { it.calories <= 380 }
        }
    }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 10.dp)
                .testTag("cuisine_detail_sheet_${cuisine.id}"),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header Banner
            GlassCard(
                elevated = true,
                selectedGlow = true,
                contentPadding = PaddingValues(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = cuisine.flagEmoji,
                        fontSize = 40.sp
                    )
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = if (isArabic) "المطبخ ${cuisine.nameAr}" else "${cuisine.nameEn} Cuisine",
                            style = MaterialTheme.typography.titleLarge,
                            color = glass.textPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Rounded.Public, contentDescription = null, tint = glass.accent, modifier = Modifier.size(16.dp))
                            Text(
                                text = "${if (isArabic) cuisine.worldRegion.arLabel else cuisine.worldRegion.enLabel} • ${cuisine.nativeName} (${cuisine.countryCode})",
                                style = MaterialTheme.typography.labelLarge,
                                color = glass.accent
                            )
                        }
                    }
                }
            }

            Text(
                text = cuisine.overview(isArabic),
                style = MaterialTheme.typography.bodyMedium,
                color = glass.textPrimary
            )

            if (cuisine.culture(isArabic).isNotBlank()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(glass.glassSurface)
                        .border(1.dp, glass.glassBorderTop.copy(alpha = 0.6f), RoundedCornerShape(14.dp))
                        .padding(12.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = if (isArabic) "التراث الغذائي" else "Culinary Heritage",
                            style = MaterialTheme.typography.labelLarge,
                            color = glass.accent,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = cuisine.culture(isArabic),
                            style = MaterialTheme.typography.bodySmall,
                            color = glass.textSecondary
                        )
                    }
                }
            }

            val staples = cuisine.staples(isArabic)
            if (staples.isNotEmpty()) {
                Text(
                    text = if (isArabic) "المكونات التراثية الأساسية" else "Signature Healthy Staples",
                    style = MaterialTheme.typography.titleSmall,
                    color = glass.textPrimary,
                    fontWeight = FontWeight.Bold
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    staples.forEach { staple ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .background(glass.accentSoft.copy(alpha = 0.55f))
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(staple, style = MaterialTheme.typography.labelMedium, color = glass.textPrimary)
                        }
                    }
                }
            }

            HorizontalDivider(color = glass.glassBorderBottom.copy(alpha = 0.45f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isArabic) "أطباق آمنة لحساسيتك (${displayedRecipes.size})" else "Allergy-Safe Dishes (${displayedRecipes.size})",
                    style = MaterialTheme.typography.titleMedium,
                    color = glass.textPrimary,
                    fontWeight = FontWeight.Bold
                )
            }

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(CuisineDishFilter.entries) { f ->
                    GlassChip(
                        label = if (isArabic) f.arLabel else f.enLabel,
                        selected = dishFilter == f,
                        onClick = { dishFilter = f }
                    )
                }
            }

            if (displayedRecipes.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(glass.glassSurface)
                        .padding(16.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = if (isArabic) {
                                "لا توجد أطباق مطابقة لهذا الفلتر أو لحساسيتك في هذا المطبخ حالياً."
                            } else {
                                "No matching allergy-safe dishes for this filter yet."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = glass.textSecondary
                        )
                        Text(
                            text = if (isArabic) {
                                "يمكنك سؤال شيفو لتصميم وصفة مخصصة من المطبخ ${cuisine.nameAr} آمنة تماماً لك."
                            } else {
                                "Ask Shifo to create a custom allergy-safe ${cuisine.nameEn} recipe tailored to your macros."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = glass.accent
                        )
                    }
                }
            } else {
                displayedRecipes.forEach { rec ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(glass.glassSurfaceElevated)
                            .border(1.dp, glass.glassBorderTop.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                            .clickable { onSelectRecipe(rec) }
                            .padding(12.dp)
                            .testTag("cuisine_recipe_card_${rec.id}"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(
                            painter = painterResource(id = rec.imageResId),
                            contentDescription = rec.title(isArabic),
                            modifier = Modifier
                                .size(62.dp)
                                .clip(RoundedCornerShape(12.dp)),
                            contentScale = ContentScale.Crop
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(
                                text = rec.title(isArabic),
                                style = MaterialTheme.typography.titleSmall,
                                color = glass.textPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${rec.calories} kcal • ${rec.proteinG.roundToInt()}g P • ${rec.fiberG.roundToInt()}g ${if (isArabic) "ألياف" else "fiber"} • ${rec.prepMinutes}m",
                                style = MaterialTheme.typography.labelMedium,
                                color = glass.accent
                            )
                        }
                        Icon(
                            imageVector = Icons.Rounded.RestaurantMenu,
                            contentDescription = null,
                            tint = glass.textSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            if (onAskShifoAboutCuisine != null) {
                GlassActionButton(
                    text = if (isArabic) "اسأل شيفو عن المطبخ ${cuisine.nameAr}" else "Ask Shifo About ${cuisine.nameEn} Cuisine",
                    icon = Icons.Rounded.AutoAwesome,
                    containerColor = PrimaryBlue,
                    onClick = { onAskShifoAboutCuisine(cuisine) },
                    testTag = "cuisine_ask_shifo_btn",
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}
