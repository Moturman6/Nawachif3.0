package com.example.ui.screens

import android.content.Intent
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
import androidx.compose.material.icons.automirrored.rounded.Comment
import androidx.compose.material.icons.automirrored.rounded.Reply
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.data.model.BlockedUser
import com.example.data.model.CommunityPost
import com.example.data.model.FollowEdge
import com.example.data.model.NawashefHelpers
import com.example.data.model.PostComment
import com.example.data.model.PublicProfile
import com.example.ui.UiState
import com.example.ui.components.GlassActionButton
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassChip
import com.example.ui.components.GlassOutlinedButton
import com.example.ui.components.GlassSkeletonCard
import com.example.ui.components.GlassTextField
import com.example.ui.theme.LocalGlassColors
import com.example.ui.theme.LocalIsArabic
import com.example.ui.theme.PrimaryBlue
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SkyBlue
import kotlinx.coroutines.flow.Flow
import java.text.SimpleDateFormat
import java.util.Locale

enum class CommunityFeedFilter { ALL, FOLLOWING, TRENDING }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CommunityScreen(
    currentUserId: String,
    postsState: UiState<List<CommunityPost>>,
    publicProfilesState: UiState<List<PublicProfile>>,
    followsState: UiState<List<FollowEdge>>,
    blockedUsersState: UiState<List<BlockedUser>>,
    likedPostIds: Set<String>,
    shortcutSignal: Pair<Long, com.example.ui.components.NavShortcutAction>? = null,
    onRefreshLikes: (List<CommunityPost>) -> Unit,
    onCreatePost: (String, Bitmap?, Int?, List<String>) -> Unit,
    onEditPost: (String, String, List<String>) -> Unit,
    onDeletePost: (String) -> Unit,
    onToggleLike: (String) -> Unit,
    observeComments: (String) -> Flow<List<PostComment>>,
    onAddComment: (String, String, String?) -> Unit,
    onToggleFollow: (String, Boolean) -> Unit,
    onBlockUser: (String) -> Unit,
    onSubmitReport: (String, String, String?, String) -> Unit,
    onRepostPost: (CommunityPost) -> Unit = {}
) {
    val glass = LocalGlassColors.current
    val isArabic = LocalIsArabic.current

    var feedFilter by remember { mutableStateOf(CommunityFeedFilter.ALL) }
    var showCreateDialog by remember { mutableStateOf(false) }
    var editingPost by remember { mutableStateOf<CommunityPost?>(null) }
    var commentsPost by remember { mutableStateOf<CommunityPost?>(null) }
    var selectedProfileUserId by remember { mutableStateOf<String?>(null) }
    var reportTarget by remember { mutableStateOf<Triple<String, String, String?>?>(null) }

    LaunchedEffect(shortcutSignal) {
        when (shortcutSignal?.second) {
            com.example.ui.components.NavShortcutAction.COMMUNITY_CREATE -> showCreateDialog = true
            com.example.ui.components.NavShortcutAction.COMMUNITY_FOLLOWING -> feedFilter = CommunityFeedFilter.FOLLOWING
            com.example.ui.components.NavShortcutAction.COMMUNITY_TRENDING -> feedFilter = CommunityFeedFilter.TRENDING
            else -> Unit
        }
    }

    val allPosts = (postsState as? UiState.Success)?.data.orEmpty()
    val publicProfiles = (publicProfilesState as? UiState.Success)?.data.orEmpty()
    val publicProfilesMap = remember(publicProfiles) { publicProfiles.associateBy { it.userId } }
    val follows = (followsState as? UiState.Success)?.data.orEmpty()
    val blockedIds = (blockedUsersState as? UiState.Success)?.data?.map { it.blockedUserId }?.toSet().orEmpty()
    val followingIds = remember(follows, currentUserId) {
        follows.filter { it.followerId == currentUserId }.map { it.targetId }.toSet()
    }

    LaunchedEffect(allPosts.size) {
        if (allPosts.isNotEmpty()) onRefreshLikes(allPosts)
    }

    val visiblePosts = remember(allPosts, blockedIds, feedFilter, followingIds, currentUserId) {
        val unblocked = allPosts.filter { it.authorId !in blockedIds }
        when (feedFilter) {
            CommunityFeedFilter.ALL -> unblocked
            CommunityFeedFilter.FOLLOWING -> unblocked.filter { it.authorId in followingIds || it.authorId == currentUserId }
            CommunityFeedFilter.TRENDING -> unblocked.sortedByDescending { it.likesCount * 2 + it.commentsCount * 3 }
        }
    }
    val showFollowingOnly = feedFilter == CommunityFeedFilter.FOLLOWING

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 132.dp),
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
                            text = if (isArabic) "مجتمع nawachif" else "nawachif Community",
                            style = MaterialTheme.typography.titleLarge,
                            color = glass.textPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isArabic) "شارك وجباتك وتجاربك الصحية" else "Share meals & wellness tips",
                            style = MaterialTheme.typography.bodyMedium,
                            color = glass.textSecondary
                        )
                    }
                    GlassActionButton(
                        text = if (isArabic) "منشور" else "Post",
                        icon = Icons.Rounded.Add,
                        onClick = { showCreateDialog = true },
                        testTag = "community_new_post_button"
                    )
                }
                Spacer(Modifier.height(12.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        GlassChip(
                            label = if (isArabic) "الأكثر رواجاً" else "Trending",
                            selected = feedFilter == CommunityFeedFilter.TRENDING,
                            onClick = { feedFilter = CommunityFeedFilter.TRENDING },
                            modifier = Modifier.testTag("community_trending_chip")
                        )
                    }
                    item {
                        GlassChip(
                            label = if (isArabic) "أحدث المنشورات" else "Latest Posts",
                            selected = feedFilter == CommunityFeedFilter.ALL,
                            onClick = { feedFilter = CommunityFeedFilter.ALL },
                            modifier = Modifier.testTag("community_all_posts_chip")
                        )
                    }
                    item {
                        GlassChip(
                            label = if (isArabic) "متابَعيني (${followingIds.size})" else "Following (${followingIds.size})",
                            selected = feedFilter == CommunityFeedFilter.FOLLOWING,
                            onClick = { feedFilter = CommunityFeedFilter.FOLLOWING },
                            modifier = Modifier.testTag("community_following_chip")
                        )
                    }
                }
            }
        }

        when (postsState) {
            is UiState.Loading -> {
                items(3) { GlassSkeletonCard(height = 140.dp) }
            }
            is UiState.Error -> {
                item {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Text(postsState.message, color = glass.error)
                    }
                }
            }
            is UiState.Success -> {
                if (visiblePosts.isEmpty()) {
                    item {
                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 20.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.Groups,
                                    contentDescription = null,
                                    tint = glass.accent,
                                    modifier = Modifier.size(44.dp)
                                )
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = if (showFollowingOnly) {
                                        if (isArabic) "لا توجد منشورات لمن تتابعهم حالياً." else "No posts from people you follow yet."
                                    } else {
                                        if (isArabic) "لا توجد منشورات بعد. كن أول من يشارك وجبته!" else "No posts yet. Be the first to share a meal!"
                                    },
                                    color = glass.textSecondary,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                if (showFollowingOnly) {
                                    Spacer(Modifier.height(10.dp))
                                    GlassOutlinedButton(
                                        text = if (isArabic) "عرض كل المنشورات" else "Show All Posts",
                                        onClick = { feedFilter = CommunityFeedFilter.ALL },
                                        testTag = "community_reset_filter_button"
                                    )
                                }
                            }
                        }
                    }
                } else {
                    items(visiblePosts, key = { it.id }) { post ->
                        val isAuthorVerified = publicProfilesMap[post.authorId]?.subscriptionTier in listOf("MONTHLY", "YEARLY")
                        CommunityPostCard(
                            post = post,
                            isOwnPost = post.authorId == currentUserId,
                            isAuthorVerified = isAuthorVerified,
                            isLiked = post.id in likedPostIds,
                            isFollowing = post.authorId in followingIds,
                            isArabic = isArabic,
                            onAuthorClick = { selectedProfileUserId = post.authorId },
                            onLikeClick = { onToggleLike(post.id) },
                            onCommentsClick = { commentsPost = post },
                            onRepostClick = { onRepostPost(post) },
                            onFollowClick = { onToggleFollow(post.authorId, post.authorId in followingIds) },
                            onEditClick = { editingPost = post },
                            onDeleteClick = { onDeletePost(post.id) },
                            onReportClick = { reportTarget = Triple("POST", post.id, null) },
                            onBlockClick = { onBlockUser(post.authorId) }
                        )
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        PostEditorDialog(
            initialContent = "",
            initialTags = emptyList(),
            isEdit = false,
            isArabic = isArabic,
            onDismiss = { showCreateDialog = false },
            onSubmit = { content, bmp, cals, tags ->
                onCreatePost(content, bmp, cals, tags)
                showCreateDialog = false
            }
        )
    }

    editingPost?.let { post ->
        PostEditorDialog(
            initialContent = post.content,
            initialTags = post.tags,
            isEdit = true,
            isArabic = isArabic,
            onDismiss = { editingPost = null },
            onSubmit = { content, _, _, tags ->
                onEditPost(post.id, content, tags)
                editingPost = null
            }
        )
    }

    commentsPost?.let { post ->
        CommentsBottomSheet(
            post = post,
            isArabic = isArabic,
            commentsFlow = observeComments(post.id),
            onDismiss = { commentsPost = null },
            onSendComment = { text, parentId -> onAddComment(post.id, text, parentId) },
            onReportComment = { commentId -> reportTarget = Triple("COMMENT", commentId, post.id) }
        )
    }

    selectedProfileUserId?.let { targetUid ->
        val profile = publicProfiles.firstOrNull { it.userId == targetUid }
        val followersCount = follows.count { it.targetId == targetUid }
        val followingCount = follows.count { it.followerId == targetUid }
        val postsCount = allPosts.count { it.authorId == targetUid }
        val isFollowing = targetUid in followingIds

        ModalBottomSheet(onDismissRequest = { selectedProfileUserId = null }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (profile != null && profile.avatarUrl.isNotBlank()) {
                    AsyncImage(
                        model = profile.avatarUrl,
                        contentDescription = profile.displayName,
                        modifier = Modifier
                            .size(72.dp)
                            .clip(CircleShape),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .background(PrimaryBlue.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.Person, contentDescription = null, tint = glass.accent, modifier = Modifier.size(36.dp))
                    }
                }
                Spacer(Modifier.height(10.dp))
                val sheetAuthorVerified = profile?.subscriptionTier in listOf("MONTHLY", "YEARLY")
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = profile?.displayName ?: if (isArabic) "عضو nawachif" else "nawachif Member",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    if (sheetAuthorVerified) {
                        Icon(
                            imageVector = Icons.Rounded.Verified,
                            contentDescription = if (isArabic) "عضو موثق" else "Verified member",
                            tint = SkyBlue,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                if (profile != null && profile.bio.isNotBlank()) {
                    Text(profile.bio, style = MaterialTheme.typography.bodyMedium, color = glass.textSecondary)
                }
                Spacer(Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    ProfileStatMini(if (isArabic) "منشور" else "Posts", postsCount)
                    ProfileStatMini(if (isArabic) "متابِع" else "Followers", followersCount)
                    ProfileStatMini(if (isArabic) "متابَعة" else "Following", followingCount)
                }
                Spacer(Modifier.height(16.dp))
                if (targetUid != currentUserId) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        GlassActionButton(
                            text = if (isFollowing) (if (isArabic) "إلغاء المتابعة" else "Unfollow")
                            else (if (isArabic) "متابعة" else "Follow"),
                            onClick = { onToggleFollow(targetUid, isFollowing) },
                            modifier = Modifier.weight(1f)
                        )
                        GlassOutlinedButton(
                            text = if (isArabic) "حظر" else "Block",
                            icon = Icons.Rounded.Block,
                            onClick = {
                                onBlockUser(targetUid)
                                selectedProfileUserId = null
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }

    reportTarget?.let { (type, targetId, postId) ->
        var reason by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { reportTarget = null },
            title = { Text(if (isArabic) "إبلاغ عن محتوى" else "Report Content") },
            text = {
                GlassTextField(
                    value = reason,
                    onValueChange = { reason = it },
                    label = if (isArabic) "سبب البلاغ" else "Reason",
                    singleLine = false,
                    maxLines = 3
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onSubmitReport(type, targetId, postId, reason.ifBlank { "Inappropriate content" })
                        reportTarget = null
                    }
                ) {
                    Text(if (isArabic) "إرسال البلاغ" else "Submit")
                }
            },
            dismissButton = {
                TextButton(onClick = { reportTarget = null }) {
                    Text(if (isArabic) "إلغاء" else "Cancel")
                }
            }
        )
    }
}

@Composable
private fun ProfileStatMini(label: String, count: Int) {
    val glass = LocalGlassColors.current
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(count.toString(), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Text(label, style = MaterialTheme.typography.labelSmall, color = glass.textSecondary)
    }
}

@Composable
private fun CommunityPostCard(
    post: CommunityPost,
    isOwnPost: Boolean,
    isAuthorVerified: Boolean,
    isLiked: Boolean,
    isFollowing: Boolean,
    isArabic: Boolean,
    onAuthorClick: () -> Unit,
    onLikeClick: () -> Unit,
    onCommentsClick: () -> Unit,
    onRepostClick: () -> Unit = {},
    onFollowClick: () -> Unit,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit,
    onReportClick: () -> Unit,
    onBlockClick: () -> Unit
) {
    val glass = LocalGlassColors.current
    var menuExpanded by remember { mutableStateOf(false) }
    val dateLabel = remember(post.createdAt) {
        post.createdAt?.toDate()?.let {
            SimpleDateFormat("dd MMM • HH:mm", Locale.getDefault()).format(it)
        } ?: ""
    }

    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .weight(1f)
                    .clickable(onClick = onAuthorClick)
            ) {
                if (post.authorAvatarUrl.isNotBlank()) {
                    AsyncImage(
                        model = post.authorAvatarUrl,
                        contentDescription = post.authorName,
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .border(1.dp, SkyBlue.copy(alpha = 0.5f), CircleShape),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(PrimaryBlue.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.Person, contentDescription = null, tint = glass.accent)
                    }
                }
                Spacer(Modifier.width(10.dp))
                Column {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = post.authorName,
                            style = MaterialTheme.typography.titleMedium,
                            color = glass.textPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        if (isAuthorVerified) {
                            Icon(
                                imageVector = Icons.Rounded.Verified,
                                contentDescription = if (isArabic) "عضو موثق" else "Verified member",
                                tint = SkyBlue,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                    Text(
                        text = dateLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = glass.textSecondary
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                if (!isOwnPost) {
                    TextButton(onClick = onFollowClick) {
                        Text(
                            text = if (isFollowing) (if (isArabic) "متابَع" else "Following")
                            else (if (isArabic) "متابعة" else "Follow"),
                            color = glass.accent,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
                Box {
                    IconButton(onClick = { menuExpanded = true }) {
                        Icon(Icons.Rounded.MoreVert, contentDescription = "Post menu", tint = glass.textSecondary)
                    }
                    DropdownMenu(expanded = menuExpanded, onDismissRequest = { menuExpanded = false }) {
                        if (isOwnPost) {
                            DropdownMenuItem(
                                text = { Text(if (isArabic) "تعديل" else "Edit") },
                                leadingIcon = { Icon(Icons.Rounded.Edit, contentDescription = null) },
                                onClick = { menuExpanded = false; onEditClick() }
                            )
                            DropdownMenuItem(
                                text = { Text(if (isArabic) "حذف" else "Delete") },
                                leadingIcon = { Icon(Icons.Rounded.DeleteOutline, contentDescription = null) },
                                onClick = { menuExpanded = false; onDeleteClick() }
                            )
                        } else {
                            DropdownMenuItem(
                                text = { Text(if (isArabic) "إبلاغ عن المنشور" else "Report post") },
                                leadingIcon = { Icon(Icons.Rounded.Flag, contentDescription = null) },
                                onClick = { menuExpanded = false; onReportClick() }
                            )
                            DropdownMenuItem(
                                text = { Text(if (isArabic) "حظر المستخدم" else "Block user") },
                                leadingIcon = { Icon(Icons.Rounded.Block, contentDescription = null) },
                                onClick = { menuExpanded = false; onBlockClick() }
                            )
                        }
                    }
                }
            }
        }

        if (post.repostOfPostId.isNotBlank() && post.repostOriginalAuthorName.isNotBlank()) {
            Spacer(Modifier.height(8.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(glass.accentSoft.copy(alpha = 0.55f))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Icon(Icons.Rounded.Repeat, contentDescription = null, tint = glass.accent, modifier = Modifier.size(14.dp))
                Text(
                    text = if (isArabic) "أعاد النشر من ${post.repostOriginalAuthorName}" else "Reposted from ${post.repostOriginalAuthorName}",
                    style = MaterialTheme.typography.labelSmall,
                    color = glass.accent,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        Spacer(Modifier.height(10.dp))
        Text(
            text = post.content,
            style = MaterialTheme.typography.bodyLarge,
            color = glass.textPrimary
        )

        if (post.imageUrl.isNotBlank()) {
            Spacer(Modifier.height(10.dp))
            AsyncImage(
                model = post.imageUrl,
                contentDescription = "Post photo",
                modifier = Modifier
                    .fillMaxWidth()
                    .height(190.dp)
                    .clip(RoundedCornerShape(16.dp)),
                contentScale = ContentScale.Crop
            )
        }

        if (post.mealCalories != null || post.tags.isNotEmpty()) {
            Spacer(Modifier.height(10.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                if (post.mealCalories != null) {
                    item {
                        GlassChip(
                            label = "${post.mealCalories} kcal",
                            selected = true,
                            onClick = {}
                        )
                    }
                }
                items(post.tags) { tag ->
                    GlassChip(label = "#$tag", selected = false, onClick = {})
                }
            }
        }

        Spacer(Modifier.height(10.dp))
        val context = LocalContext.current
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onLikeClick)
                        .padding(horizontal = 8.dp, vertical = 6.dp)
                        .testTag("community_like_${post.id}")
                ) {
                    Icon(
                        imageVector = if (isLiked) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                        contentDescription = "Like",
                        tint = if (isLiked) glass.error else glass.textSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(5.dp))
                    Text("${post.likesCount}", color = glass.textPrimary, style = MaterialTheme.typography.labelLarge)
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onCommentsClick)
                        .padding(horizontal = 8.dp, vertical = 6.dp)
                        .testTag("community_comments_${post.id}")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Comment,
                        contentDescription = "Comments",
                        tint = glass.accent,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(5.dp))
                    Text("${post.commentsCount}", color = glass.textPrimary, style = MaterialTheme.typography.labelLarge)
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(glass.accentSoft.copy(alpha = 0.45f))
                        .clickable(onClick = onRepostClick)
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                        .testTag("community_repost_${post.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Repeat,
                        contentDescription = if (isArabic) "إعادة النشر" else "Repost",
                        tint = glass.accent,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = if (post.repostsCount > 0) "${post.repostsCount}" else if (isArabic) "إعادة النشر" else "Repost",
                        color = glass.textPrimary,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            IconButton(
                onClick = {
                    val shareText = "${post.authorName}: ${post.content}"
                    val intent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, shareText)
                    }
                    context.startActivity(Intent.createChooser(intent, if (isArabic) "مشاركة المنشور" else "Share Post"))
                },
                modifier = Modifier.testTag("community_share_${post.id}")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Share,
                    contentDescription = if (isArabic) "مشاركة" else "Share",
                    tint = glass.textSecondary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
private fun PostEditorDialog(
    initialContent: String,
    initialTags: List<String>,
    isEdit: Boolean,
    isArabic: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (String, Bitmap?, Int?, List<String>) -> Unit
) {
    val context = LocalContext.current
    var content by remember { mutableStateOf(initialContent) }
    var caloriesText by remember { mutableStateOf("") }
    var tagsText by remember { mutableStateOf(initialTags.joinToString(", ")) }
    var pickedBitmap by remember { mutableStateOf<Bitmap?>(null) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            pickedBitmap = try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    ImageDecoder.decodeBitmap(ImageDecoder.createSource(context.contentResolver, uri))
                } else {
                    @Suppress("DEPRECATION")
                    MediaStore.Images.Media.getBitmap(context.contentResolver, uri)
                }
            } catch (_: Exception) { null }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                if (isEdit) (if (isArabic) "تعديل المنشور" else "Edit Post")
                else (if (isArabic) "منشور جديد" else "New Post")
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                GlassTextField(
                    value = content,
                    onValueChange = { content = it },
                    label = if (isArabic) "شارك وجبتك أو نصيحتك" else "Share your meal or tip",
                    singleLine = false,
                    maxLines = 4
                )
                if (!isEdit) {
                    GlassTextField(
                        value = caloriesText,
                        onValueChange = { caloriesText = com.example.data.model.NawashefHelpers.sanitizeIntegerInput(it, 5) },
                        label = if (isArabic) "سعرات الوجبة (اختياري)" else "Meal calories (optional)",
                        keyboardOptions = KeyboardOptions(
                            keyboardType = androidx.compose.ui.text.input.KeyboardType.Number,
                            imeAction = androidx.compose.ui.text.input.ImeAction.Next
                        )
                    )
                    GlassOutlinedButton(
                        text = if (pickedBitmap != null) (if (isArabic) "تم اختيار صورة" else "Photo selected")
                        else (if (isArabic) "إرفاق صورة (اختياري)" else "Attach photo (optional)"),
                        icon = Icons.Rounded.Image,
                        onClick = {
                            picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (pickedBitmap != null) {
                        Image(
                            bitmap = pickedBitmap!!.asImageBitmap(),
                            contentDescription = null,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(100.dp)
                                .clip(RoundedCornerShape(12.dp)),
                            contentScale = ContentScale.Crop
                        )
                    }
                }
                GlassTextField(
                    value = tagsText,
                    onValueChange = { tagsText = it },
                    label = if (isArabic) "وسوم مفصولة بفاصلة" else "Comma-separated tags"
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (content.isNotBlank()) {
                        val tags = tagsText.split(",").map { it.trim() }.filter { it.isNotBlank() }.take(10)
                        onSubmit(content.trim(), pickedBitmap, NawashefHelpers.parseNormalizedInt(caloriesText), tags)
                    }
                }
            ) {
                Text(if (isEdit) (if (isArabic) "حفظ" else "Save") else (if (isArabic) "نشر" else "Publish"))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(if (isArabic) "إلغاء" else "Cancel")
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CommentsBottomSheet(
    post: CommunityPost,
    isArabic: Boolean,
    commentsFlow: Flow<List<PostComment>>,
    onDismiss: () -> Unit,
    onSendComment: (String, String?) -> Unit,
    onReportComment: (String) -> Unit
) {
    val glass = LocalGlassColors.current
    val comments by commentsFlow.collectAsStateWithLifecycle(initialValue = emptyList())
    var commentText by remember { mutableStateOf("") }
    var replyingTo by remember { mutableStateOf<PostComment?>(null) }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            Text(
                text = if (isArabic) "التعليقات (${comments.size})" else "Comments (${comments.size})",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(10.dp))

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(260.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(comments, key = { it.id }) { comment ->
                    val isReply = comment.parentCommentId.isNotBlank()
                    GlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = if (isReply) 20.dp else 0.dp),
                        contentPadding = PaddingValues(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = comment.authorName,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = glass.textPrimary
                            )
                            Row {
                                IconButton(onClick = { replyingTo = comment }, modifier = Modifier.size(32.dp)) {
                                    Icon(Icons.AutoMirrored.Rounded.Reply, contentDescription = "Reply", tint = glass.accent, modifier = Modifier.size(16.dp))
                                }
                                IconButton(onClick = { onReportComment(comment.id) }, modifier = Modifier.size(32.dp)) {
                                    Icon(Icons.Rounded.Flag, contentDescription = "Report", tint = glass.textSecondary, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                        Text(comment.text, style = MaterialTheme.typography.bodyMedium, color = glass.textPrimary)
                    }
                }
            }

            if (replyingTo != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = (if (isArabic) "رد على " else "Replying to ") + replyingTo!!.authorName,
                        color = glass.accent,
                        style = MaterialTheme.typography.labelSmall
                    )
                    TextButton(onClick = { replyingTo = null }) {
                        Text(if (isArabic) "إلغاء" else "Cancel")
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                GlassTextField(
                    value = commentText,
                    onValueChange = { commentText = it },
                    label = if (isArabic) "أضف تعليقاً..." else "Add a comment...",
                    modifier = Modifier.weight(1f)
                )
                IconButton(
                    onClick = {
                        if (commentText.isNotBlank()) {
                            onSendComment(commentText.trim(), replyingTo?.id)
                            commentText = ""
                            replyingTo = null
                        }
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(PrimaryBlue)
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Send comment", tint = PureWhite)
                }
            }
        }
    }
}
