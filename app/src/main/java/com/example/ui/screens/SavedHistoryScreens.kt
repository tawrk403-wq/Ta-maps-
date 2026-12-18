package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddLocationAlt
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.CommunitySubmission
import com.example.data.model.LocationHistoryEntry
import com.example.data.model.PakistanProvince
import com.example.data.model.PlaceItem
import com.example.data.model.SavedPlace
import com.example.data.model.UiState
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ErrorStateCard
import com.example.ui.components.GlassPanel
import com.example.ui.components.SheruGuidanceIconButton
import com.example.ui.components.SheruGuidanceModalSheet
import com.example.ui.components.SheruGuidanceSpeechCard
import com.example.ui.components.TaMapsBadge
import com.example.ui.components.TaMapsDangerButton
import com.example.ui.components.TaMapsGoldButton
import com.example.ui.components.TaMapsPrimaryButton
import com.example.ui.components.TaMapsSecondaryButton
import com.example.ui.components.TaMapsTopBar
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.MidnightBlue
import com.example.ui.theme.NeonBlue
import com.example.ui.theme.NeonCardBorder
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.TaMapsGradients
import com.example.ui.theme.TaMapsSpacing
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TextWhite
import com.example.ui.theme.WarningAmber
import com.example.ui.viewmodel.AppViewModel
import com.example.ui.viewmodel.CloudUserViewModel
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun SavedPlacesScreen(
    appViewModel: AppViewModel,
    cloudViewModel: CloudUserViewModel,
    onBack: (() -> Unit)?,
    onOpenPlaceDetails: (PlaceItem) -> Unit,
    onDirections: (PlaceItem) -> Unit,
    onExploreSearch: () -> Unit,
    onOpenSheruGuide: () -> Unit,
) {
    val savedState by cloudViewModel.savedPlaces.collectAsStateWithLifecycle()
    var selectedList by remember { mutableStateOf("All") }
    var showGuidanceSheet by remember { mutableStateOf(false) }
    var pendingDelete by remember { mutableStateOf<SavedPlace?>(null) }

    val guidance = remember { appViewModel.getContextualGuidance("SavedPlaces") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(TaMapsGradients.navyBackdrop)
            .then(if (onBack != null) Modifier.windowInsetsPadding(WindowInsets.navigationBars) else Modifier),
    ) {
        TaMapsTopBar(
            title = "Saved Places",
            subtitle = "Favourites, Home, Travel & custom lists",
            onBack = onBack,
            actions = { SheruGuidanceIconButton(onClick = { showGuidanceSheet = true }) },
        )

        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            when (savedState) {
                is UiState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = GoldAccent)
                }
                is UiState.Error -> Box(Modifier.padding(TaMapsSpacing.md)) {
                    ErrorStateCard(message = (savedState as UiState.Error).message)
                }
                is UiState.Success -> {
                    val items = (savedState as UiState.Success<List<SavedPlace>>).data
                    val lists = remember(items) { listOf("All") + items.map { it.listName }.distinct() }
                    val filtered = remember(items, selectedList) {
                        if (selectedList == "All") items else items.filter { it.listName == selectedList }
                    }

                    LazyColumn(
                        modifier = Modifier.fillMaxWidth().widthIn(max = 680.dp),
                        contentPadding = PaddingValues(TaMapsSpacing.md),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        item {
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                lists.forEach { listName ->
                                    val selected = selectedList == listName
                                    FilterChip(
                                        selected = selected,
                                        onClick = { selectedList = listName },
                                        label = {
                                            Text(
                                                text = listName,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = ElectricBlue,
                                            selectedLabelColor = TextWhite,
                                            containerColor = MidnightBlue.copy(alpha = 0.85f),
                                            labelColor = TextSecondary,
                                        ),
                                        border = FilterChipDefaults.filterChipBorder(
                                            enabled = true,
                                            selected = selected,
                                            borderColor = NeonCardBorder.copy(alpha = 0.45f),
                                            selectedBorderColor = NeonBlue,
                                        ),
                                    )
                                }
                            }
                        }

                        if (filtered.isEmpty()) {
                            item {
                                EmptyStateCard(
                                    icon = Icons.Default.Bookmark,
                                    title = "No Saved Places Yet",
                                    message = "Search for any spot in Pakistan and tap Save to keep it in your personal lists.",
                                    actionLabel = "Search Places",
                                    onAction = onExploreSearch,
                                )
                            }
                        } else {
                            items(filtered, key = { it.id }) { saved ->
                                val placeItem = PlaceItem(
                                    id = saved.id,
                                    name = saved.name,
                                    address = saved.address,
                                    category = saved.category,
                                    province = saved.province,
                                    latitude = saved.latitude,
                                    longitude = saved.longitude,
                                    description = saved.notes.orEmpty(),
                                )
                                val (catIcon, catTint) = poiCategoryVisual(saved.category)
                                GlassPanel(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onOpenPlaceDetails(placeItem) },
                                    borderColor = NeonCardBorder,
                                    contentPadding = 14.dp,
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    ) {
                                        Surface(
                                            modifier = Modifier.size(48.dp),
                                            shape = RoundedCornerShape(14.dp),
                                            color = catTint.copy(alpha = 0.16f),
                                            border = BorderStroke(1.dp, catTint.copy(alpha = 0.5f)),
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(catIcon, contentDescription = null, tint = catTint, modifier = Modifier.size(24.dp))
                                            }
                                        }
                                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            ) {
                                                Text(
                                                    text = saved.name,
                                                    style = MaterialTheme.typography.titleMedium,
                                                    color = TextWhite,
                                                    fontWeight = FontWeight.SemiBold,
                                                    maxLines = 2,
                                                    overflow = TextOverflow.Ellipsis,
                                                    modifier = Modifier.weight(1f, fill = false),
                                                )
                                                TaMapsBadge(text = saved.listName, color = GoldAccent)
                                            }
                                            Text(
                                                text = saved.address,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = TextSecondary,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                            saved.notes?.takeIf { it.isNotBlank() }?.let {
                                                Text(
                                                    text = "Note: $it",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = NeonBlue,
                                                    maxLines = 2,
                                                    overflow = TextOverflow.Ellipsis,
                                                )
                                            }
                                        }
                                        Icon(
                                            imageVector = Icons.Default.Favorite,
                                            contentDescription = "Saved",
                                            tint = ErrorRed,
                                            modifier = Modifier.size(20.dp),
                                        )
                                    }
                                    Spacer(Modifier.height(10.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        TaMapsSecondaryButton(
                                            text = "Details",
                                            onClick = { onOpenPlaceDetails(placeItem) },
                                            modifier = Modifier.weight(1f),
                                        )
                                        TaMapsPrimaryButton(
                                            text = "Directions",
                                            icon = Icons.Default.Navigation,
                                            onClick = { onDirections(placeItem) },
                                            modifier = Modifier.weight(1.1f),
                                        )
                                        IconButton(onClick = { pendingDelete = saved }) {
                                            Icon(Icons.Default.DeleteOutline, contentDescription = "Remove saved place", tint = ErrorRed)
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

    pendingDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            containerColor = MidnightBlue,
            titleContentColor = TextWhite,
            textContentColor = TextSecondary,
            title = { Text("Remove Saved Place?") },
            text = { Text("Remove \"${target.name}\" from your ${target.listName} list?") },
            confirmButton = {
                TaMapsDangerButton(
                    text = "Remove",
                    icon = Icons.Default.DeleteOutline,
                    onClick = {
                        cloudViewModel.deleteSavedPlace(target.id)
                        pendingDelete = null
                    },
                )
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) {
                    Text("Cancel", color = TextSecondary)
                }
            },
        )
    }

    if (showGuidanceSheet) {
        SheruGuidanceModalSheet(
            guidance = guidance,
            onDismiss = { showGuidanceSheet = false },
            onSpeakSummary = { appViewModel.speakMessage(it) },
            onOpenFullGuide = onOpenSheruGuide,
        )
    }
}

@Composable
fun LocationHistoryScreen(
    appViewModel: AppViewModel,
    cloudViewModel: CloudUserViewModel,
    onBack: () -> Unit,
    onSelectPlace: (PlaceItem) -> Unit,
    onOpenSheruGuide: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    val historyState by cloudViewModel.locationHistory.collectAsStateWithLifecycle()
    val settings by appViewModel.settings.collectAsStateWithLifecycle()
    var showClearConfirm by remember { mutableStateOf(false) }
    var showGuidanceSheet by remember { mutableStateOf(false) }

    val guidance = remember { appViewModel.getContextualGuidance("LocationHistory") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(TaMapsGradients.navyBackdrop)
            .windowInsetsPadding(WindowInsets.navigationBars),
    ) {
        TaMapsTopBar(
            title = "Location History",
            subtitle = "Private search & navigation timeline",
            onBack = onBack,
            actions = {
                TextButton(onClick = { showClearConfirm = true }) {
                    Text("Clear All", color = ErrorRed)
                }
                SheruGuidanceIconButton(onClick = { showGuidanceSheet = true })
            },
        )

        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            LazyColumn(
                modifier = Modifier.fillMaxWidth().widthIn(max = 680.dp),
                contentPadding = PaddingValues(TaMapsSpacing.md),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item {
                    GlassPanel(modifier = Modifier.fillMaxWidth(), borderColor = NeonCardBorder) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                                Text("History Recording", style = MaterialTheme.typography.titleMedium, color = TextWhite)
                                Text(
                                    text = if (settings.historyRecordingEnabled) "Saving searched and navigated places" else "Paused — no new entries recorded",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary,
                                )
                            }
                            Switch(
                                checked = settings.historyRecordingEnabled,
                                onCheckedChange = { enabled ->
                                    scope.launch {
                                        appViewModel.prefsStore.setHistoryRecordingEnabled(enabled)
                                        cloudViewModel.updateProfile(historyRecordingEnabled = enabled)
                                    }
                                },
                                colors = SwitchDefaults.colors(checkedThumbColor = DeepNavy, checkedTrackColor = GoldAccent),
                                modifier = Modifier.testTag("history_recording_switch"),
                            )
                        }
                    }
                }

                when (historyState) {
                    is UiState.Loading -> item {
                        Box(Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = GoldAccent)
                        }
                    }
                    is UiState.Error -> item { ErrorStateCard(message = (historyState as UiState.Error).message) }
                    is UiState.Success -> {
                        val entries = (historyState as UiState.Success<List<LocationHistoryEntry>>).data
                        if (entries.isEmpty()) {
                            item {
                                EmptyStateCard(
                                    icon = Icons.Default.History,
                                    title = "History is Clear",
                                    message = "Searched or navigated places appear here when History Recording is active.",
                                )
                            }
                        } else {
                            items(entries, key = { it.id }) { entry ->
                                val dateText = entry.createdAt?.toDate()?.let {
                                    SimpleDateFormat("MMM d • HH:mm", Locale.US).format(it)
                                } ?: "Recent"
                                val (catIcon, catTint) = poiCategoryVisual(entry.category)
                                GlassPanel(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            onSelectPlace(
                                                PlaceItem(
                                                    id = entry.id,
                                                    name = entry.placeName,
                                                    address = entry.address,
                                                    category = entry.category,
                                                    province = "Pakistan",
                                                    latitude = entry.latitude,
                                                    longitude = entry.longitude,
                                                )
                                            )
                                        },
                                    borderColor = NeonCardBorder,
                                    contentPadding = 14.dp,
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    ) {
                                        Surface(
                                            modifier = Modifier.size(44.dp),
                                            shape = CircleShape,
                                            color = catTint.copy(alpha = 0.16f),
                                            border = BorderStroke(1.dp, catTint.copy(alpha = 0.5f)),
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(catIcon, contentDescription = null, tint = catTint, modifier = Modifier.size(22.dp))
                                            }
                                        }
                                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            ) {
                                                Text(
                                                    text = entry.placeName,
                                                    style = MaterialTheme.typography.titleMedium,
                                                    color = TextWhite,
                                                    maxLines = 2,
                                                    overflow = TextOverflow.Ellipsis,
                                                    modifier = Modifier.weight(1f, fill = false),
                                                )
                                                TaMapsBadge(text = entry.actionType, color = NeonBlue)
                                            }
                                            Text(
                                                text = entry.address,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = TextSecondary,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                            Text(dateText, style = MaterialTheme.typography.labelSmall, color = GoldAccent)
                                        }
                                        IconButton(onClick = { cloudViewModel.deleteHistoryEntry(entry.id) }) {
                                            Icon(Icons.Default.DeleteOutline, contentDescription = "Delete entry", tint = ErrorRed)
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

    if (showClearConfirm) {
        AlertDialog(
            onDismissRequest = { showClearConfirm = false },
            containerColor = MidnightBlue,
            titleContentColor = TextWhite,
            textContentColor = TextSecondary,
            title = { Text("Clear All Location History?") },
            text = { Text("This permanently deletes all recorded searches and visited places from your account.") },
            confirmButton = {
                TaMapsDangerButton(
                    text = "Clear All",
                    icon = Icons.Default.DeleteOutline,
                    onClick = {
                        cloudViewModel.clearHistory()
                        showClearConfirm = false
                    },
                )
            },
            dismissButton = {
                TextButton(onClick = { showClearConfirm = false }) {
                    Text("Cancel", color = TextSecondary)
                }
            },
        )
    }

    if (showGuidanceSheet) {
        SheruGuidanceModalSheet(
            guidance = guidance,
            onDismiss = { showGuidanceSheet = false },
            onSpeakSummary = { appViewModel.speakMessage(it) },
            onOpenFullGuide = onOpenSheruGuide,
        )
    }
}

@Composable
fun CommunityContributionScreen(
    appViewModel: AppViewModel,
    cloudViewModel: CloudUserViewModel,
    onBack: () -> Unit,
    onOpenSheruGuide: () -> Unit,
) {
    val profileState by cloudViewModel.userProfile.collectAsStateWithLifecycle()
    val submissionsState by cloudViewModel.userSubmissions.collectAsStateWithLifecycle()
    val camera by appViewModel.mapCamera.collectAsStateWithLifecycle()
    val settings by appViewModel.settings.collectAsStateWithLifecycle()
    val dismissedScreens by appViewModel.sessionDismissedScreens.collectAsStateWithLifecycle()

    var submissionType by remember { mutableStateOf("missing_place") }
    var title by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Landmark") }
    var province by remember { mutableStateOf(PakistanProvince.PUNJAB.displayName) }
    var description by remember { mutableStateOf("") }
    var showGuidanceSheet by remember { mutableStateOf(false) }

    val profile = (profileState as? UiState.Success)?.data
    val showAutoGuidance = appViewModel.shouldAutoShowGuidance("Community", settings, dismissedScreens)
    val guidance = remember { appViewModel.getContextualGuidance("Community") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(TaMapsGradients.navyBackdrop)
            .windowInsetsPadding(WindowInsets.navigationBars),
    ) {
        TaMapsTopBar(
            title = "Community Contributions",
            subtitle = "Add missing places or report corrections",
            onBack = onBack,
            actions = { SheruGuidanceIconButton(onClick = { showGuidanceSheet = true }) },
        )

        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            LazyColumn(
                modifier = Modifier.fillMaxWidth().widthIn(max = 680.dp),
                contentPadding = PaddingValues(TaMapsSpacing.md),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (showAutoGuidance) {
                    item {
                        SheruGuidanceSpeechCard(
                            guidance = guidance,
                            onMoreHelp = {
                                appViewModel.dismissGuidance("Community")
                                showGuidanceSheet = true
                            },
                            onDismiss = { appViewModel.dismissGuidance("Community") },
                        )
                    }
                }

                item {
                    GlassPanel(modifier = Modifier.fillMaxWidth(), borderColor = NeonCardBorder) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(Icons.Default.Place, contentDescription = null, tint = GoldAccent)
                            Column {
                                Text("Submit Update at Map Center", style = MaterialTheme.typography.titleMedium, color = TextWhite)
                                Text(
                                    text = String.format(Locale.US, "Target: %.4f° N, %.4f° E", camera.latitude, camera.longitude),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = NeonBlue,
                                )
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            listOf(
                                "missing_place" to "Missing Place",
                                "place_details" to "Place Info",
                                "correction" to "Correction",
                                "road_closure" to "Road Closure",
                            ).forEach { (key, label) ->
                                val selected = submissionType == key
                                FilterChip(
                                    selected = selected,
                                    onClick = { submissionType = key },
                                    label = { Text(label) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = ElectricBlue,
                                        selectedLabelColor = TextWhite,
                                        containerColor = DeepNavy.copy(alpha = 0.7f),
                                        labelColor = TextSecondary,
                                    ),
                                )
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(
                            value = title,
                            onValueChange = { title = it },
                            label = { Text("Place / Road Name") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("community_title_input"),
                            colors = taTextFieldColors(),
                        )
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(
                            value = category,
                            onValueChange = { category = it },
                            label = { Text("Category (e.g. Mosque, Hospital, Road)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            colors = taTextFieldColors(),
                        )
                        Spacer(Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            PakistanProvince.entries.filter { it != PakistanProvince.ALL }.forEach { prov ->
                                val selected = province == prov.displayName
                                FilterChip(
                                    selected = selected,
                                    onClick = { province = prov.displayName },
                                    label = { Text(prov.displayName, style = MaterialTheme.typography.labelSmall) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = GoldAccent,
                                        selectedLabelColor = DeepNavy,
                                        containerColor = DeepNavy.copy(alpha = 0.7f),
                                        labelColor = TextSecondary,
                                    ),
                                )
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(
                            value = description,
                            onValueChange = { description = it },
                            label = { Text("Details & Landmarks") },
                            modifier = Modifier.fillMaxWidth().testTag("community_description_input"),
                            colors = taTextFieldColors(),
                        )
                        Spacer(Modifier.height(14.dp))
                        TaMapsGoldButton(
                            text = "Submit Contribution",
                            icon = Icons.Default.AddLocationAlt,
                            enabled = title.trim().length >= 2 && description.trim().length >= 4,
                            onClick = {
                                cloudViewModel.submitContribution(
                                    authorName = profile?.fullName ?: "Explorer",
                                    submissionType = submissionType,
                                    title = title,
                                    description = description,
                                    category = category,
                                    province = province,
                                    latitude = camera.latitude,
                                    longitude = camera.longitude,
                                )
                                title = ""
                                description = ""
                            },
                            modifier = Modifier.fillMaxWidth().testTag("community_submit_button"),
                        )
                    }
                }

                item {
                    Text("Your Submissions", style = MaterialTheme.typography.titleMedium, color = GoldAccent)
                }

                when (submissionsState) {
                    is UiState.Loading -> item {
                        Box(Modifier.fillMaxWidth().padding(18.dp), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = GoldAccent)
                        }
                    }
                    is UiState.Error -> item { ErrorStateCard(message = (submissionsState as UiState.Error).message) }
                    is UiState.Success -> {
                        val list = (submissionsState as UiState.Success<List<CommunitySubmission>>).data
                        if (list.isEmpty()) {
                            item {
                                EmptyStateCard(
                                    icon = Icons.Default.AddLocationAlt,
                                    title = "No Contributions Yet",
                                    message = "Help improve TA MAPS across Pakistan by adding places or reporting updates above.",
                                )
                            }
                        } else {
                            items(list, key = { it.id }) { sub ->
                                val statusColor = when (sub.status) {
                                    "approved", "auto_approved" -> SuccessGreen
                                    "rejected" -> ErrorRed
                                    else -> WarningAmber
                                }
                                GlassPanel(
                                    modifier = Modifier.fillMaxWidth(),
                                    borderColor = NeonCardBorder,
                                    contentPadding = 14.dp,
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text(
                                            text = sub.title,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = TextWhite,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f).padding(end = 8.dp),
                                        )
                                        TaMapsBadge(text = sub.status.replace('_', ' '), color = statusColor)
                                    }
                                    Spacer(Modifier.height(4.dp))
                                    Text("${sub.category} • ${sub.province}", style = MaterialTheme.typography.labelSmall, color = NeonBlue)
                                    Text(sub.description, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                    sub.moderatorNote?.takeIf { it.isNotBlank() }?.let {
                                        Spacer(Modifier.height(4.dp))
                                        Text("Review note: $it", style = MaterialTheme.typography.labelSmall, color = GoldAccent)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showGuidanceSheet) {
        SheruGuidanceModalSheet(
            guidance = guidance,
            onDismiss = {
                appViewModel.dismissGuidance("Community")
                showGuidanceSheet = false
            },
            onSpeakSummary = { appViewModel.speakMessage(it) },
            onOpenFullGuide = onOpenSheruGuide,
        )
    }
}

