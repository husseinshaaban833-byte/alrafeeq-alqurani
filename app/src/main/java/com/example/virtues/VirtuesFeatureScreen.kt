package com.example.virtues

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.ProvideSectionSidebarSettings
import com.example.ui.components.rememberSectionSidebarSettings

@Composable
fun VirtuesFeatureScreen(
    virtuesViewModel: VirtuesViewModel,
    initialTargetVirtueId: String? = null,
    onConsumeTargetVirtueId: () -> Unit = {},
    onBack: () -> Unit,
    onOpenSurahAyah: (surahNumber: Int, ayahNumber: Int?) -> Unit
) {
    val uiState by virtuesViewModel.uiState.collectAsStateWithLifecycle()
    val palette = rememberVirtuesPalette()
    val context = LocalContext.current
    @Suppress("DEPRECATION")
    val clipboard = LocalClipboardManager.current
    val snackbarHostState = remember { SnackbarHostState() }
    val sidebarSettings = rememberSectionSidebarSettings()

    var shareSheetItem by remember { mutableStateOf<VirtueItem?>(null) }
    var reminderSheetItem by remember { mutableStateOf<VirtueItem?>(null) }
    var showRemindersManager by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }
    var pendingReminderSave by remember { mutableStateOf<Triple<VirtueItem, VirtueReminderSchedule, Pair<Int, Int>>?>(null) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        val pending = pendingReminderSave
        pendingReminderSave = null
        if (pending != null) {
            if (granted) {
                virtuesViewModel.createReminder(
                    virtue = pending.first,
                    schedule = pending.second,
                    hour = pending.third.first,
                    minute = pending.third.second
                )
            } else {
                virtuesViewModel.notifyMessage("يرجى السماح بالإشعارات لتفعيل التذكير")
            }
        }
    }

    LaunchedEffect(initialTargetVirtueId, uiState.allItems.size) {
        if (!initialTargetVirtueId.isNullOrBlank() && uiState.allItems.isNotEmpty()) {
            virtuesViewModel.completeOnboarding()
            virtuesViewModel.openDetail(initialTargetVirtueId)
            onConsumeTargetVirtueId()
        }
    }

    LaunchedEffect(uiState.feedbackMessage) {
        val msg = uiState.feedbackMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            virtuesViewModel.clearFeedbackMessage()
        }
    }

    fun launchAndroidShare(title: String, text: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, title)
            putExtra(Intent.EXTRA_TEXT, text)
        }
        context.startActivity(Intent.createChooser(intent, "مشاركة عبر"))
    }

    fun copyVirtueText(item: VirtueItem) {
        clipboard.setText(AnnotatedString(formatVirtueFullText(item)))
        virtuesViewModel.notifyMessage("تم نسخ نص الفضيلة")
    }

    fun saveReminderWithPermissionCheck(
        item: VirtueItem,
        schedule: VirtueReminderSchedule,
        hour: Int,
        minute: Int
    ) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                pendingReminderSave = Triple(item, schedule, hour to minute)
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                return
            }
        }
        virtuesViewModel.createReminder(item, schedule, hour, minute)
    }

    BackHandler {
        if (uiState.showOnboarding) {
            onBack()
        } else if (!virtuesViewModel.navigateBack()) {
            onBack()
        }
    }

    Scaffold(
        containerColor = palette.background,
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (uiState.showOnboarding) {
                VirtuesOnboardingScreen(
                    palette = palette,
                    onFinish = { virtuesViewModel.completeOnboarding() }
                )
            } else {
                ProvideSectionSidebarSettings(sidebarSettings) {
                when (uiState.currentRoute) {
                    VirtuesSubRoute.HOME -> {
                        VirtuesHomeScreen(
                            uiState = uiState,
                            palette = palette,
                            onBack = onBack,
                            onOpenSearchScreen = { virtuesViewModel.openSearch() },
                            onOpenFavoritesScreen = { virtuesViewModel.openFavorites() },
                            onOpenRemindersManager = { showRemindersManager = true },
                            onShareApp = {
                                launchAndroidShare(
                                    title = "فضائل القرآن الكريم",
                                    text = "اكتشف فضائل سور القرآن الكريم والآيات والأوراد المأثورة في تطبيق رفيق القرآن الكريم."
                                )
                            },
                            onRefreshContent = { virtuesViewModel.loadCatalog(forceRefresh = true) },
                            onShowAboutDialog = { showAboutDialog = true },
                            onSearchQueryChange = { virtuesViewModel.updateSearchQuery(it) },
                            onSelectQuickSection = { virtuesViewModel.selectQuickSection(it) },
                            onSelectTab = { virtuesViewModel.selectTab(it) },
                            onOpenSmartGroup = { virtuesViewModel.openSmartGroup(it) },
                            onOpenDetail = { virtuesViewModel.openDetail(it) },
                            onOpenInMushaf = onOpenSurahAyah,
                            onToggleFavorite = { virtuesViewModel.toggleFavorite(it) },
                            onShareVirtue = { shareSheetItem = it },
                            onLoadMore = { virtuesViewModel.loadMoreHomeItems() }
                        )
                    }

                    VirtuesSubRoute.GROUP_DETAIL -> {
                        val group = uiState.selectedSmartGroup ?: VirtueSmartGroup.BEFORE_SLEEP
                        VirtuesGroupScreen(
                            group = group,
                            items = uiState.smartGroupItems,
                            palette = palette,
                            onBack = { virtuesViewModel.navigateBack() },
                            onOpenDetail = { virtuesViewModel.openDetail(it) },
                            onToggleFavorite = { virtuesViewModel.toggleFavorite(it) },
                            onShareVirtue = { shareSheetItem = it }
                        )
                    }

                    VirtuesSubRoute.DETAIL -> {
                        val item = uiState.selectedVirtue
                        if (item != null) {
                            VirtueDetailScreen(
                                item = item,
                                relatedItems = uiState.relatedVirtues,
                                palette = palette,
                                onBack = { virtuesViewModel.navigateBack() },
                                onToggleFavorite = { virtuesViewModel.toggleFavorite(item.id) },
                                onCopyText = { copyVirtueText(item) },
                                onShareClick = { shareSheetItem = item },
                                onCreateReminderClick = { reminderSheetItem = item },
                                onOpenSurahAyah = onOpenSurahAyah,
                                onOpenRelated = { virtuesViewModel.openDetail(it) }
                            )
                        } else {
                            virtuesViewModel.resetToHome()
                        }
                    }

                    VirtuesSubRoute.SEARCH -> {
                        VirtuesSearchScreen(
                            uiState = uiState,
                            palette = palette,
                            onBack = { virtuesViewModel.navigateBack() },
                            onQueryChange = { virtuesViewModel.updateSearchQuery(it) },
                            onSubmitSearch = { virtuesViewModel.submitSearchQuery(it) },
                            onClearRecentSearches = { virtuesViewModel.clearRecentSearches() },
                            onUpdateFilters = { virtuesViewModel.updateFilters(it) },
                            onResetFilters = { virtuesViewModel.resetFilters() },
                            onOpenDetail = { virtuesViewModel.openDetail(it) },
                            onToggleFavorite = { virtuesViewModel.toggleFavorite(it) },
                            onShareVirtue = { shareSheetItem = it }
                        )
                    }

                    VirtuesSubRoute.FAVORITES -> {
                        VirtuesFavoritesScreen(
                            favoriteItems = uiState.favoriteItems,
                            palette = palette,
                            onBack = { virtuesViewModel.navigateBack() },
                            onOpenDetail = { virtuesViewModel.openDetail(it) },
                            onToggleFavorite = { virtuesViewModel.toggleFavorite(it) },
                            onShareVirtue = { shareSheetItem = it }
                        )
                    }
                }
                }
            }
        }
    }

    shareSheetItem?.let { item ->
        VirtueShareBottomSheet(
            item = item,
            palette = palette,
            onDismiss = { shareSheetItem = null },
            onShareFullText = { launchAndroidShare(it.title, formatVirtueFullText(it)) },
            onShareShortText = { launchAndroidShare(it.title, formatVirtueShortText(it)) },
            onCopyFormatted = { copyVirtueText(it) }
        )
    }

    reminderSheetItem?.let { item ->
        VirtueReminderBottomSheet(
            item = item,
            palette = palette,
            onDismiss = { reminderSheetItem = null },
            onSaveReminder = { schedule, hour, minute ->
                saveReminderWithPermissionCheck(item, schedule, hour, minute)
            }
        )
    }

    if (showRemindersManager) {
        VirtuesRemindersManagerSheet(
            reminders = uiState.reminders,
            palette = palette,
            onDismiss = { showRemindersManager = false },
            onToggleReminder = { virtuesViewModel.toggleReminder(it) },
            onDeleteReminder = { virtuesViewModel.deleteReminder(it) }
        )
    }

    if (showAboutDialog) {
        VirtuesAboutDialog(
            totalCount = uiState.allItems.size,
            palette = palette,
            onDismiss = { showAboutDialog = false }
        )
    }
}
