package com.example.radio

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Radio
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.CalligraphyFontFamily
import com.example.ui.theme.DarkGoldText
import com.example.ui.theme.IslamicTurquoiseLight
import com.example.ui.theme.SoftGold
import com.example.radio.livetracking.LiveTrackingCard
import com.example.radio.livetracking.LiveTrackingSettings
import com.example.radio.livetracking.LiveTrackingUiState
import com.example.util.ArabicTextUtils

@Composable
fun RadioScreen(
    radioViewModel: RadioViewModel,
    onBack: () -> Unit,
    onBeforeStartPlayback: () -> Unit = {},
    onOpenAyahInMushaf: (surahNumber: Int, ayahNumber: Int) -> Unit = { _, _ -> },
    onStartLiveFollowInMushaf: () -> Unit = {}
) {
    val uiState by radioViewModel.uiState.collectAsStateWithLifecycle()
    val liveTrackingState by radioViewModel.liveTrackingState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var pendingStationToPlay by remember { mutableStateOf<RadioStation?>(null) }

    LaunchedEffect(Unit) {
        radioViewModel.ensureControllerConnected()
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { _ ->
        pendingStationToPlay?.let { station ->
            radioViewModel.playStation(station, onBeforeStartPlayback)
        }
        pendingStationToPlay = null
    }

    fun handleStationPlayClick(station: RadioStation) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            pendingStationToPlay = station
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            radioViewModel.playStation(station, onBeforeStartPlayback)
        }
    }

    RadioScreenContent(
        uiState = uiState,
        onBack = onBack,
        onRefreshCatalog = { radioViewModel.refreshCatalog(forceRefresh = true) },
        onSearchQueryChange = radioViewModel::updateSearchQuery,
        onSelectTab = radioViewModel::selectTab,
        onSelectCountryFilter = radioViewModel::selectCountryFilter,
        onStationPlayClick = ::handleStationPlayClick,
        onToggleFavorite = radioViewModel::toggleFavorite,
        onToggleMiniPlayer = radioViewModel::togglePlayPause,
        onReconnectStream = radioViewModel::reconnectCurrentStation,
        liveTrackingState = liveTrackingState,
        onOpenAyahInMushaf = onOpenAyahInMushaf,
        onStartLiveFollow = {
            radioViewModel.setLiveFollowModeActive(true)
            onStartLiveFollowInMushaf()
        },
        onToggleFollowMode = { radioViewModel.toggleLiveFollowMode() },
        onUpdateLiveTrackingSettings = radioViewModel::updateLiveTrackingSettings,
        onRetryLiveTracking = radioViewModel::retryLiveTracking
    )
}

@Composable
internal fun RadioScreenContent(
    uiState: RadioUiState,
    onBack: () -> Unit,
    onRefreshCatalog: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onSelectTab: (RadioCategory) -> Unit,
    onSelectCountryFilter: (String?) -> Unit,
    onStationPlayClick: (RadioStation) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onToggleMiniPlayer: () -> Unit,
    onReconnectStream: () -> Unit,
    liveTrackingState: LiveTrackingUiState? = null,
    onOpenAyahInMushaf: (surahNumber: Int, ayahNumber: Int) -> Unit = { _, _ -> },
    onStartLiveFollow: () -> Unit = {},
    onToggleFollowMode: () -> Unit = {},
    onUpdateLiveTrackingSettings: ((LiveTrackingSettings) -> LiveTrackingSettings) -> Unit = {},
    onRetryLiveTracking: () -> Unit = {}
) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
        ) {
            // Top Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("radio_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = "رجوع",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "الإذاعات القرآنية",
                        fontFamily = CalligraphyFontFamily,
                        fontSize = 24.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = if (uiState.isFromRemoteApi) {
                            "بث مباشر ٢٤ ساعة • ${ArabicTextUtils.toArabicDigits(uiState.allStations.size)} إذاعة"
                        } else {
                            "بث مباشر للقرآن الكريم"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                IconButton(
                    onClick = onRefreshCatalog,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("radio_refresh_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Refresh,
                        contentDescription = "تحديث الإذاعات",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }

            // Search Bar
            OutlinedTextField(
                value = uiState.searchQuery,
                onValueChange = onSearchQueryChange,
                placeholder = {
                    Text(
                        text = "ابحث عن دولة أو قارئ أو رواية...",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Filled.Search,
                        contentDescription = "بحث في الإذاعات",
                        tint = AntiqueGold
                    )
                },
                trailingIcon = {
                    if (uiState.searchQuery.isNotEmpty()) {
                        IconButton(
                            onClick = { onSearchQueryChange("") },
                            modifier = Modifier.testTag("radio_search_clear")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = "مسح البحث"
                            )
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = AntiqueGold,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .testTag("radio_search_field")
            )

            Spacer(Modifier.height(10.dp))

            // Category Tabs
            val tabs = RadioCategory.entries
            val selectedTabIndex = tabs.indexOf(uiState.selectedTab).coerceAtLeast(0)
            TabRow(
                selectedTabIndex = selectedTabIndex,
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.primary,
                indicator = { tabPositions ->
                    if (selectedTabIndex < tabPositions.size) {
                        TabRowDefaults.SecondaryIndicator(
                            modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTabIndex]),
                            color = AntiqueGold
                        )
                    }
                }
            ) {
                tabs.forEach { category ->
                    val label = when (category) {
                        RadioCategory.FAVORITES -> "${category.title} (${ArabicTextUtils.toArabicDigits(uiState.favoriteIds.size)})"
                        else -> category.title
                    }
                    Tab(
                        selected = uiState.selectedTab == category,
                        onClick = { onSelectTab(category) },
                        text = {
                            Text(
                                text = label,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                fontWeight = if (uiState.selectedTab == category) FontWeight.Bold else FontWeight.Medium
                            )
                        },
                        modifier = Modifier.testTag("radio_tab_${category.name}")
                    )
                }
            }

            // Country quick filter chips on Countries tab
            AnimatedVisibility(
                visible = uiState.selectedTab == RadioCategory.COUNTRIES && uiState.availableCountries.isNotEmpty()
            ) {
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        FilterChip(
                            selected = uiState.selectedCountryFilter == null,
                            onClick = { onSelectCountryFilter(null) },
                            label = { Text("جميع الدول") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = AntiqueGold.copy(alpha = 0.2f),
                                selectedLabelColor = AntiqueGold
                            ),
                            modifier = Modifier.testTag("radio_country_chip_all")
                        )
                    }
                    items(uiState.availableCountries, key = { it }) { country ->
                        FilterChip(
                            selected = uiState.selectedCountryFilter == country,
                            onClick = {
                                onSelectCountryFilter(
                                    if (uiState.selectedCountryFilter == country) null else country
                                )
                            },
                            label = { Text(country) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = AntiqueGold.copy(alpha = 0.2f),
                                selectedLabelColor = AntiqueGold
                            ),
                            modifier = Modifier.testTag("radio_country_chip_$country")
                        )
                    }
                }
            }

            // API Error Banner + Retry Button
            AnimatedVisibility(visible = !uiState.catalogErrorMessage.isNullOrBlank()) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.28f),
                    border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.65f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Warning,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = uiState.catalogErrorMessage.orEmpty(),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        TextButton(
                            onClick = onRefreshCatalog,
                            modifier = Modifier.testTag("radio_api_retry_button")
                        ) {
                            Text("إعادة المحاولة", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Station List
            val displayed = uiState.displayedStations
            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                when {
                    uiState.isLoadingCatalog && uiState.allStations.isEmpty() -> {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            CircularProgressIndicator(color = AntiqueGold)
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = "جاري تحميل قائمة الإذاعات القرآنية...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    displayed.isEmpty() -> {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(24.dp),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = if (uiState.selectedTab == RadioCategory.FAVORITES) Icons.Outlined.StarOutline else Icons.Filled.Radio,
                                contentDescription = null,
                                tint = AntiqueGold.copy(alpha = 0.7f),
                                modifier = Modifier.size(48.dp)
                            )
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = when {
                                    uiState.selectedTab == RadioCategory.FAVORITES && uiState.searchQuery.isBlank() ->
                                        "لا توجد إذاعات مفضلة بعد.\nاضغط على أيقونة النجمة ⭐ بجانب أي إذاعة لإضافتها هنا."
                                    else -> "لا توجد إذاعات مطابقة لبحثك."
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                            if (uiState.searchQuery.isNotBlank() || uiState.selectedCountryFilter != null) {
                                Spacer(Modifier.height(8.dp))
                                TextButton(onClick = {
                                    onSearchQueryChange("")
                                    onSelectCountryFilter(null)
                                }) {
                                    Text("إظهار جميع الإذاعات")
                                }
                            }
                        }
                    }
                    else -> {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxSize()
                                .testTag("radio_station_list"),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(displayed, key = { it.id }) { station ->
                                val isCurrent = uiState.currentStation?.id == station.id
                                val isFavorite = station.id in uiState.favoriteIds
                                RadioStationCard(
                                    station = station,
                                    isCurrent = isCurrent,
                                    playbackStatus = if (isCurrent) uiState.playbackStatus else RadioPlaybackStatus.IDLE,
                                    isFavorite = isFavorite,
                                    onPlayClick = { onStationPlayClick(station) },
                                    onFavoriteClick = { onToggleFavorite(station.id) }
                                )
                            }
                        }
                    }
                }
            }

            // Docked Active Radio Player Bar + Smart Live Tracking Card directly underneath
            uiState.currentStation?.let { activeStation ->
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                RadioMiniPlayerDock(
                    station = activeStation,
                    status = uiState.playbackStatus,
                    streamErrorMessage = uiState.streamErrorMessage,
                    statusHint = uiState.statusHint,
                    isFavorite = activeStation.id in uiState.favoriteIds,
                    onTogglePlayPause = onToggleMiniPlayer,
                    onReconnect = onReconnectStream,
                    onToggleFavorite = { onToggleFavorite(activeStation.id) }
                )
                liveTrackingState?.let { tracking ->
                    LiveTrackingCard(
                        state = tracking,
                        isRadioPlaying = uiState.playbackStatus == RadioPlaybackStatus.PLAYING,
                        onOpenAyahInMushaf = onOpenAyahInMushaf,
                        onStartLiveFollow = onStartLiveFollow,
                        onToggleFollowMode = onToggleFollowMode,
                        onUpdateSettings = onUpdateLiveTrackingSettings,
                        onRetry = onRetryLiveTracking,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun RadioStationCard(
    station: RadioStation,
    isCurrent: Boolean,
    playbackStatus: RadioPlaybackStatus,
    isFavorite: Boolean,
    onPlayClick: () -> Unit,
    onFavoriteClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 68.dp)
            .clickable(onClick = onPlayClick)
            .testTag("radio_card_${station.id}"),
        shape = RoundedCornerShape(16.dp),
        color = if (isCurrent) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
        } else {
            MaterialTheme.colorScheme.surface
        },
        border = BorderStroke(
            width = if (isCurrent) 1.2.dp else 0.8.dp,
            color = if (isCurrent) AntiqueGold else MaterialTheme.colorScheme.outline
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Artwork or Radio Icon Badge
            Surface(
                modifier = Modifier.size(48.dp),
                shape = RoundedCornerShape(12.dp),
                color = AntiqueGold.copy(alpha = 0.16f),
                border = BorderStroke(0.7.dp, AntiqueGold.copy(alpha = 0.45f))
            ) {
                Box(contentAlignment = Alignment.Center) {
                    if (!station.imageUrl.isNullOrBlank()) {
                        AsyncImage(
                            model = station.imageUrl,
                            contentDescription = station.name,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(12.dp))
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Filled.Radio,
                            contentDescription = null,
                            tint = AntiqueGold,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = station.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = station.displaySubtitle(),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (isCurrent) {
                        LiveStatusBadge(status = playbackStatus)
                    }
                }
            }

            // Favorite Star Button
            IconButton(
                onClick = onFavoriteClick,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("radio_fav_${station.id}")
            ) {
                Icon(
                    imageVector = if (isFavorite) Icons.Filled.Star else Icons.Outlined.StarOutline,
                    contentDescription = if (isFavorite) "إزالة من المفضلة" else "إضافة للمفضلة",
                    tint = if (isFavorite) AntiqueGold else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Play / Pause Button
            Surface(
                shape = CircleShape,
                color = if (isCurrent) AntiqueGold else MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.size(44.dp)
            ) {
                IconButton(
                    onClick = onPlayClick,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("radio_play_${station.id}")
                ) {
                    when {
                        isCurrent && playbackStatus == RadioPlaybackStatus.LOADING -> {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp,
                                color = DarkGoldText
                            )
                        }
                        isCurrent && playbackStatus == RadioPlaybackStatus.PLAYING -> {
                            Icon(
                                imageVector = Icons.Filled.Pause,
                                contentDescription = "إيقاف مؤقت",
                                tint = DarkGoldText
                            )
                        }
                        else -> {
                            Icon(
                                imageVector = Icons.Filled.PlayArrow,
                                contentDescription = "تشغيل الإذاعة",
                                tint = if (isCurrent) DarkGoldText else MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LiveStatusBadge(status: RadioPlaybackStatus) {
    val dotColor = when (status) {
        RadioPlaybackStatus.PLAYING -> IslamicTurquoiseLight
        RadioPlaybackStatus.LOADING -> AntiqueGold
        RadioPlaybackStatus.ERROR -> MaterialTheme.colorScheme.error
        RadioPlaybackStatus.PAUSED, RadioPlaybackStatus.IDLE -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = dotColor.copy(alpha = 0.16f),
        border = BorderStroke(0.6.dp, dotColor.copy(alpha = 0.5f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .background(dotColor, CircleShape)
            )
            Text(
                text = status.arabicLabel,
                style = MaterialTheme.typography.labelSmall,
                color = dotColor,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun RadioMiniPlayerDock(
    station: RadioStation,
    status: RadioPlaybackStatus,
    streamErrorMessage: String?,
    statusHint: String?,
    isFavorite: Boolean,
    onTogglePlayPause: () -> Unit,
    onReconnect: () -> Unit,
    onToggleFavorite: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("radio_mini_player_dock"),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 4.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = station.name,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = SoftGold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        LiveStatusBadge(status = status)
                    }
                    Text(
                        text = station.displaySubtitle(),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onToggleFavorite,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Filled.Star else Icons.Outlined.StarOutline,
                            contentDescription = if (isFavorite) "إزالة من المفضلة" else "إضافة للمفضلة",
                            tint = if (isFavorite) AntiqueGold else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(
                        onClick = onReconnect,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("radio_player_reconnect_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Refresh,
                            contentDescription = "إعادة الاتصال بالبث",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    Surface(
                        shape = CircleShape,
                        color = AntiqueGold,
                        modifier = Modifier.size(44.dp)
                    ) {
                        IconButton(
                            onClick = onTogglePlayPause,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("radio_player_toggle_button")
                        ) {
                            when (status) {
                                RadioPlaybackStatus.LOADING -> {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(20.dp),
                                        strokeWidth = 2.dp,
                                        color = DarkGoldText
                                    )
                                }
                                RadioPlaybackStatus.PLAYING -> {
                                    Icon(
                                        imageVector = Icons.Filled.Pause,
                                        contentDescription = "إيقاف البث",
                                        tint = DarkGoldText
                                    )
                                }
                                else -> {
                                    Icon(
                                        imageVector = Icons.Filled.PlayArrow,
                                        contentDescription = "تشغيل البث",
                                        tint = DarkGoldText
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (status == RadioPlaybackStatus.LOADING && !statusHint.isNullOrBlank()) {
                Text(
                    text = statusHint,
                    style = MaterialTheme.typography.labelSmall,
                    color = AntiqueGold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.testTag("radio_stream_failover_hint")
                )
            }

            if (!streamErrorMessage.isNullOrBlank()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = streamErrorMessage,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(8.dp))
                    Button(
                        onClick = onReconnect,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AntiqueGold,
                            contentColor = DarkGoldText
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                        modifier = Modifier
                            .heightIn(min = 36.dp)
                            .testTag("radio_stream_retry_button")
                    ) {
                        Text("إعادة المحاولة", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
