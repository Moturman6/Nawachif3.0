package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.LocalDrink
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsNone
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.UserNotification
import com.example.ui.UiState
import com.example.ui.components.GlassActionButton
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassSkeletonCard
import com.example.ui.theme.LocalGlassColors
import com.example.ui.theme.LocalIsArabic
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun NotificationsScreen(
    notificationsState: UiState<List<UserNotification>>,
    onMarkRead: (String) -> Unit,
    onSendTestWaterReminder: () -> Unit
) {
    val glass = LocalGlassColors.current
    val isArabic = LocalIsArabic.current

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            GlassCard(elevated = true, modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isArabic) "مركز الإشعارات والتذكيرات" else "Notifications & Reminders",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isArabic) "تذكيرات الماء والوجبات وتفاعلات المجتمع" else "Hydration, meals & community alerts",
                            style = MaterialTheme.typography.bodyMedium,
                            color = glass.textSecondary
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                GlassActionButton(
                    text = if (isArabic) "إرسال تذكير ماء الآن" else "Trigger Water Reminder",
                    icon = Icons.Rounded.LocalDrink,
                    testTag = "notifications_trigger_water_button",
                    onClick = onSendTestWaterReminder,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        when (notificationsState) {
            is UiState.Loading -> {
                items(3) { GlassSkeletonCard(height = 80.dp) }
            }
            is UiState.Error -> {
                item {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Text(notificationsState.message, color = glass.error)
                    }
                }
            }
            is UiState.Success -> {
                val list = notificationsState.data
                if (list.isEmpty()) {
                    item {
                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 20.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.NotificationsNone,
                                    contentDescription = null,
                                    tint = glass.accent,
                                    modifier = Modifier.size(42.dp)
                                )
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = if (isArabic) "لا توجد إشعارات حالياً." else "No notifications yet.",
                                    color = glass.textSecondary
                                )
                            }
                        }
                    }
                } else {
                    items(list, key = { it.id }) { item ->
                        val dateText = item.createdAt?.toDate()?.let {
                            SimpleDateFormat("dd MMM • HH:mm", Locale.getDefault()).format(it)
                        } ?: ""
                        GlassCard(
                            selectedGlow = !item.readFlag,
                            onClick = if (!item.readFlag) ({ onMarkRead(item.id) }) else null,
                            modifier = Modifier.fillMaxWidth(),
                            contentPadding = PaddingValues(14.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(glass.accent.copy(alpha = 0.14f))
                                ) {
                                    Icon(
                                        imageVector = notificationIconFor(item.type),
                                        contentDescription = item.type,
                                        tint = glass.accent,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            item.title,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.weight(1f)
                                        )
                                        if (!item.readFlag) {
                                            TextButton(
                                                onClick = { onMarkRead(item.id) },
                                                modifier = Modifier.testTag("notification_mark_read_${item.id}")
                                            ) {
                                                Icon(Icons.Rounded.DoneAll, contentDescription = null, modifier = Modifier.size(16.dp))
                                                Spacer(Modifier.width(4.dp))
                                                Text(if (isArabic) "مقروء" else "Read")
                                            }
                                        }
                                    }
                                    Text(item.body, style = MaterialTheme.typography.bodyMedium, color = glass.textPrimary)
                                    if (dateText.isNotBlank()) {
                                        Spacer(Modifier.height(4.dp))
                                        Text(dateText, style = MaterialTheme.typography.labelSmall, color = glass.textSecondary)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun notificationIconFor(category: String): ImageVector = when (category.uppercase(Locale.US)) {
    "WATER" -> Icons.Rounded.LocalDrink
    "MEAL" -> Icons.Rounded.Restaurant
    "SUBSCRIPTION" -> Icons.Rounded.WorkspacePremium
    else -> Icons.Rounded.NotificationsActive
}

