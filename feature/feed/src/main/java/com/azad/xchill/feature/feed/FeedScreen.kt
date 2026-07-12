package com.azad.xchill.feature.feed

import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.annotation.OptIn
import androidx.compose.animation.*
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Comment as OutlinedCommentIcon
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.zIndex
import androidx.media3.common.util.UnstableApi
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import coil.compose.AsyncImage
import com.azad.xchill.core.common.UiState
import com.azad.xchill.core.domain.model.Comment
import com.azad.xchill.core.domain.model.Episode

@OptIn(UnstableApi::class)
@Composable
fun FeedScreen(
    seriesId: String,
    viewModel: FeedViewModel,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    val currentEpisode by viewModel.currentEpisode.collectAsState()
    val player = viewModel.playerManager.getPlayer()
    val playerPosition by viewModel.playerManager.currentPosition.collectAsState()
    val playerDuration by viewModel.playerManager.duration.collectAsState()

    // Interactive states
    val comments by viewModel.comments.collectAsState()
    val likedEpisodes by viewModel.likedEpisodes.collectAsState()
    val isBookmarked by viewModel.isBookmarked.collectAsState()
    val likeCounts by viewModel.likeCounts.collectAsState()
    val commentCounts by viewModel.commentCounts.collectAsState()

    var showCommentsSheet by remember { mutableStateOf(false) }

    LaunchedEffect(seriesId) {
        viewModel.loadEpisodes(seriesId)
    }

    // Save playback progress periodically when video playing
    LaunchedEffect(playerPosition) {
        if (playerPosition > 0 && playerDuration > 0) {
            viewModel.saveProgress(playerPosition / 1000, playerDuration / 1000)
        }
    }

    Box(modifier = modifier.fillMaxSize().background(Color.Black)) {
        when (val state = uiState) {
            is UiState.Loading -> {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center),
                    color = MaterialTheme.colorScheme.primary
                )
            }
            is UiState.Success -> {
                val episodes = state.data
                val pagerState = rememberPagerState(pageCount = { episodes.size })

                // Trigger play episode when swipe page changes
                LaunchedEffect(pagerState.currentPage) {
                    if (episodes.isNotEmpty()) {
                        viewModel.playEpisode(episodes[pagerState.currentPage])
                    }
                }

                VerticalPager(
                    state = pagerState,
                    modifier = Modifier.fillMaxSize()
                ) { pageIndex ->
                    val episode = episodes[pageIndex]
                    val isPageActive = pagerState.currentPage == pageIndex

                    Box(modifier = Modifier.fillMaxSize()) {
                        // 1. Video Player or Thumbnail
                        if (isPageActive) {
                            VideoPlayer(player = player)
                        } else {
                            AsyncImage(
                                model = episode.thumbnailUrl,
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }

                        // 2. Play/Pause Gestures & Double Tap to Like
                        var isPlaying by remember { mutableStateOf(true) }
                        var showHeartAnim by remember { mutableStateOf(false) }
                        val scaleAnim = remember { Animatable(0f) }
                        val alphaAnim = remember { Animatable(1f) }

                        LaunchedEffect(showHeartAnim) {
                            if (showHeartAnim) {
                                scaleAnim.snapTo(0f)
                                alphaAnim.snapTo(1f)
                                scaleAnim.animateTo(
                                    targetValue = 1.8f,
                                    animationSpec = spring(
                                        dampingRatio = Spring.DampingRatioMediumBouncy,
                                        stiffness = Spring.StiffnessLow
                                    )
                                )
                                alphaAnim.animateTo(
                                    targetValue = 0f,
                                    animationSpec = tween(durationMillis = 450)
                                )
                                showHeartAnim = false
                            }
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .pointerInput(Unit) {
                                    detectTapGestures(
                                        onDoubleTap = {
                                            showHeartAnim = true
                                            if (!likedEpisodes.contains(episode.episodeId)) {
                                                viewModel.toggleLike(episode)
                                            }
                                        },
                                        onTap = {
                                            if (isPlaying) {
                                                viewModel.playerManager.pause()
                                            } else {
                                                viewModel.playerManager.resume()
                                            }
                                            isPlaying = !isPlaying
                                        }
                                    )
                                }
                        )

                        // Play pause visual indicator overlay
                        if (!isPlaying) {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.PlayArrow,
                                    contentDescription = "Paused",
                                    tint = Color.White.copy(alpha = 0.7f),
                                    modifier = Modifier.size(80.dp)
                                )
                            }
                        }

                        // Pop-up heart animation
                        if (showHeartAnim) {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Favorite,
                                    contentDescription = null,
                                    tint = Color.Red,
                                    modifier = Modifier
                                        .size(110.dp)
                                        .graphicsLayer(
                                            scaleX = scaleAnim.value,
                                            scaleY = scaleAnim.value,
                                            alpha = alphaAnim.value
                                        )
                                )
                            }
                        }

                        // 3. Dark Shadow Bottom Overlay
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(220.dp)
                                .align(Alignment.BottomCenter)
                                .background(
                                    brush = Brush.verticalGradient(
                                        colors = listOf(
                                            Color.Transparent,
                                            Color.Black.copy(alpha = 0.8f)
                                        )
                                    )
                                )
                        )

                        // 4. Episode Info Details overlay (Bottom Left)
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(start = 16.dp, bottom = 24.dp, end = 80.dp)
                        ) {
                            Text(
                                text = "Ep ${episode.episodeNumber}: ${episode.title}",
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = episode.description,
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White.copy(alpha = 0.85f),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        // 5. Reels actions buttons panel (Bottom Right)
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(end = 16.dp, bottom = 24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            // Like action
                            val isLiked = likedEpisodes.contains(episode.episodeId)
                            val currentLikes = likeCounts[episode.episodeId] ?: episode.likes
                            IconButton(
                                onClick = { viewModel.toggleLike(episode) },
                                modifier = Modifier
                                    .size(48.dp)
                                    .background(Color.Black.copy(alpha = 0.4f), CircleShape)
                            ) {
                                Icon(
                                    imageVector = if (isLiked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                                    contentDescription = "Like",
                                    tint = if (isLiked) Color.Red else Color.White,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                            Text(
                                text = currentLikes.toString(),
                                color = Color.White,
                                style = MaterialTheme.typography.labelMedium,
                                modifier = Modifier.padding(top = 4.dp, bottom = 12.dp)
                            )

                            // Comment action
                            val currentComments = commentCounts[episode.episodeId] ?: episode.comments
                            IconButton(
                                onClick = { showCommentsSheet = true },
                                modifier = Modifier
                                    .size(48.dp)
                                    .background(Color.Black.copy(alpha = 0.4f), CircleShape)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.OutlinedCommentIcon,
                                    contentDescription = "Comments",
                                    tint = Color.White,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Text(
                                text = currentComments.toString(),
                                color = Color.White,
                                style = MaterialTheme.typography.labelMedium,
                                modifier = Modifier.padding(top = 4.dp, bottom = 12.dp)
                            )

                            // Bookmark action
                            IconButton(
                                onClick = { viewModel.toggleBookmark(episode.seriesId) },
                                modifier = Modifier
                                    .size(48.dp)
                                    .background(Color.Black.copy(alpha = 0.4f), CircleShape)
                            ) {
                                Icon(
                                    imageVector = if (isBookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                                    contentDescription = "Bookmark",
                                    tint = if (isBookmarked) MaterialTheme.colorScheme.primary else Color.White,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Text(
                                text = "Save",
                                color = Color.White,
                                style = MaterialTheme.typography.labelMedium,
                                modifier = Modifier.padding(top = 4.dp, bottom = 12.dp)
                            )

                            // Share action
                            IconButton(
                                onClick = { /* Share placeholder */ },
                                modifier = Modifier
                                    .size(48.dp)
                                    .background(Color.Black.copy(alpha = 0.4f), CircleShape)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Share,
                                    contentDescription = "Share",
                                    tint = Color.White,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Text(
                                text = "Share",
                                color = Color.White,
                                style = MaterialTheme.typography.labelMedium,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                    }
                }

                // 6. Sliding Comments Sheet Overlay
                AnimatedVisibility(
                    visible = showCommentsSheet,
                    enter = slideInVertically(initialOffsetY = { it }),
                    exit = slideOutVertically(targetOffsetY = { it }),
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter)
                        .zIndex(10f)
                ) {
                    currentEpisode?.let { ep ->
                        CommentsOverlaySheet(
                            episodeId = ep.episodeId,
                            comments = comments,
                            onClose = { showCommentsSheet = false },
                            onSubmitComment = { content ->
                                viewModel.addComment(ep.episodeId, content)
                            }
                        )
                    }
                }

                // 7. Float top-left back button
                IconButton(
                    onClick = onBackClick,
                    modifier = Modifier
                        .statusBarsPadding()
                        .padding(16.dp)
                        .align(Alignment.TopStart)
                        .background(Color.Black.copy(alpha = 0.4f), CircleShape)
                        .zIndex(5f)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = Color.White
                    )
                }
            }
            is UiState.Error -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(text = state.message, color = Color.White, style = MaterialTheme.typography.bodyLarge)
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(onClick = onBackClick) {
                            Text(text = "Go Back")
                        }
                    }
                }
            }
            is UiState.Empty -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(text = "No episodes found", color = Color.White, style = MaterialTheme.typography.bodyLarge)
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(onClick = onBackClick) {
                            Text(text = "Go Back")
                        }
                    }
                }
            }
        }
    }
}

@OptIn(UnstableApi::class)
@Composable
fun VideoPlayer(player: androidx.media3.common.Player) {
    val context = LocalContext.current
    AndroidView<PlayerView>(
        factory = { ctx ->
            PlayerView(ctx).apply {
                this.player = player
                useController = false // Reels UI doesn't use the standard control bar overlay
                resizeMode = AspectRatioFrameLayout.RESIZE_MODE_ZOOM // Reels is vertical full screen (zoom crop to fit)
                layoutParams = FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
            }
        },
        modifier = Modifier.fillMaxSize()
    )
}

@Composable
fun CommentsOverlaySheet(
    episodeId: String,
    comments: List<Comment>,
    onClose: () -> Unit,
    onSubmitComment: (String) -> Unit
) {
    var newCommentText by remember { mutableStateOf("") }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight(0.65f),
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.98f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Comments (${comments.size})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                IconButton(onClick = onClose) {
                    Icon(imageVector = Icons.Filled.Close, contentDescription = "Close")
                }
            }

            HorizontalDivider()

            // Comments List
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                if (comments.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 40.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "No comments yet. Be the first to comment!",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    items(comments) { comment ->
                        CommentItem(comment = comment)
                    }
                }
            }

            HorizontalDivider()

            // Comment input field
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextField(
                    value = newCommentText,
                    onValueChange = { newCommentText = it },
                    placeholder = { Text(text = "Add a comment...") },
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(24.dp)),
                    colors = TextFieldDefaults.colors(
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent
                    ),
                    maxLines = 3
                )
                Spacer(modifier = Modifier.width(8.dp))
                IconButton(
                    onClick = {
                        if (newCommentText.isNotBlank()) {
                            onSubmitComment(newCommentText)
                            newCommentText = ""
                        }
                    },
                    enabled = newCommentText.isNotBlank()
                ) {
                    Icon(
                        imageVector = Icons.Filled.Send,
                        contentDescription = "Send",
                        tint = if (newCommentText.isNotBlank()) MaterialTheme.colorScheme.primary else Color.Gray
                    )
                }
            }
        }
    }
}

@Composable
fun CommentItem(comment: Comment) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        // User initial avatar
        Box(
            modifier = Modifier
                .size(36.dp)
                .background(MaterialTheme.colorScheme.secondaryContainer, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            val letter = comment.userId.firstOrNull()?.toString()?.uppercase() ?: "U"
            Text(
                text = letter,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                val displayName = "User_" + comment.userId.take(5)
                Text(
                    text = displayName,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.width(8.dp))
                // Format relative time (approximate)
                val diff = System.currentTimeMillis() - comment.createdAt
                val relativeTime = when {
                    diff < 60_000 -> "Just now"
                    diff < 3600_000 -> "${diff / 60_000}m ago"
                    diff < 86400_000 -> "${diff / 3600_000}h ago"
                    else -> "${diff / 86400_000}d ago"
                }
                Text(
                    text = relativeTime,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = comment.comment,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}
