package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.EditLocationAlt
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.PakistanProvince
import com.example.data.model.PlaceItem
import com.example.data.model.PoiCategory
import com.example.ui.components.CircleQuickActionTile
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.GlassPanel
import com.example.ui.components.SheruGuidanceIconButton
import com.example.ui.components.SheruGuidanceModalSheet
import com.example.ui.components.SheruGuidanceSpeechCard
import com.example.ui.components.TaMapsBadge
import com.example.ui.components.TaMapsGoldButton
import com.example.ui.components.TaMapsPrimaryButton
import com.example.ui.components.TaMapsSecondaryButton
import com.example.ui.components.TaMapsTopBar
import com.example.ui.components.safeStartActivity
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.MidnightBlue
import com.example.ui.theme.NeonBlue
import com.example.ui.theme.NeonCardBorder
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.TaMapsGradients
import com.example.ui.theme.TaMapsRadii
import com.example.ui.theme.TaMapsSpacing
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TextWhite
import com.example.ui.theme.WarningAmber
import com.example.ui.viewmodel.AppViewModel
import com.example.ui.viewmodel.CloudUserViewModel
import com.example.ui.viewmodel.haversineMeters
import java.util.Locale

@Composable
fun SearchScreen(
    appViewModel: AppViewModel,
    cloudViewModel: CloudUserViewModel,
    onBack: () -> Unit,
    onSelectPlace: (PlaceItem) -> Unit,
    onDirections: (PlaceItem) -> Unit,
    onOpenSheru: () -> Unit,
) {
    val query by appViewModel.searchQuery.collectAsStateWithLifecycle()
    val results by appViewModel.searchResults.collectAsStateWithLifecycle()
    val isSearching by appViewModel.isSearching.collectAsStateWithLifecycle()
    val statusNote by appViewModel.searchStatusNote.collectAsStateWithLifecycle()
    val recentSearches by appViewModel.recentSearches.collectAsStateWithLifecycle()
    val selectedProvince by appViewModel.selectedProvince.collectAsStateWithLifecycle()
    val settings by appViewModel.settings.collectAsStateWithLifecycle()
    val gps by appViewModel.gpsReading.collectAsStateWithLifecycle()
    val dismissedScreens by appViewModel.sessionDismissedScreens.collectAsStateWithLifecycle()

    var offlineOnlySearch by remember(settings.offlineModeOnly) { mutableStateOf(settings.offlineModeOnly) }
    var activeFilterTab by remember { mutableStateOf("All") }
    var showGuidanceSheet by remember { mutableStateOf(false) }

    val showAutoGuidance = appViewModel.shouldAutoShowGuidance("Search", settings, dismissedScreens)
    val searchGuidance = remember(settings.offlineModeOnly) {
        appViewModel.getContextualGuidance("Search")
    }

    val displayedResults = remember(results, activeFilterTab) {
        when (activeFilterTab) {
            "Cities" -> results.filter { it.category.contains("City", ignoreCase = true) || it.category.contains("Capital", ignoreCase = true) }
            "Landmarks" -> results.filter {
                it.category.contains("Fort", ignoreCase = true) ||
                    it.category.contains("Mosque", ignoreCase = true) ||
                    it.category.contains("Historical", ignoreCase = true) ||
                    it.category.contains("Monument", ignoreCase = true) ||
                    it.category.contains("Attraction", ignoreCase = true)
            }
            else -> results
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(TaMapsGradients.navyBackdrop),
    ) {
        TaMapsTopBar(
            title = "Search Results",
            subtitle = "Cities, forts, mosques, hospitals & roads across Pakistan",
            onBack = onBack,
            actions = {
                SheruGuidanceIconButton(onClick = { showGuidanceSheet = true })
            },
        )

        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp)
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(horizontal = TaMapsSpacing.md, vertical = TaMapsSpacing.sm),
            ) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { appViewModel.updateSearchQuery(it) },
                    placeholder = { Text("Search Islamabad, Lahore Fort, K2, hospitals…") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = GoldAccent) },
                    trailingIcon = {
                        if (query.isNotEmpty()) {
                            IconButton(
                                onClick = { appViewModel.clearSearch() },
                                modifier = Modifier.testTag("search_clear_button"),
                            ) {
                                Icon(Icons.Default.Close, contentDescription = "Clear search", tint = TextSecondary)
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(TaMapsRadii.pill),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = {
                        appViewModel.executeSearch(query, offlineOnlySearch)
                    }),
                    modifier = Modifier.fillMaxWidth().testTag("search_input_field"),
                    colors = taTextFieldColors(),
                )

                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    TaMapsGoldButton(
                        text = if (isSearching) "Searching…" else "Search",
                        onClick = { appViewModel.executeSearch(query, offlineOnlySearch) },
                        enabled = !isSearching,
                        modifier = Modifier.weight(1f).testTag("search_execute_button"),
                    )
                    FilterChip(
                        selected = offlineOnlySearch,
                        onClick = {
                            offlineOnlySearch = !offlineOnlySearch
                            appViewModel.executeSearch(query, offlineOnlySearch)
                        },
                        label = { Text("Offline Only") },
                        leadingIcon = { Icon(Icons.Default.CloudOff, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = WarningAmber.copy(alpha = 0.25f),
                            selectedLabelColor = WarningAmber,
                            containerColor = MidnightBlue,
                            labelColor = TextSecondary,
                        ),
                    )
                }

                Spacer(Modifier.height(8.dp))
                // Filter Tabs matching mockup (All / Places / Cities / Landmarks)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    listOf("All", "Cities", "Landmarks").forEach { tab ->
                        val selected = activeFilterTab == tab
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 40.dp)
                                .clickable { activeFilterTab = tab },
                            shape = RoundedCornerShape(TaMapsRadii.pill),
                            color = if (selected) ElectricBlue else MidnightBlue,
                            border = BorderStroke(1.dp, if (selected) NeonBlue else GlassBorder),
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp)) {
                                Text(
                                    text = tab,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (selected) TextWhite else TextSecondary,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    PakistanProvince.entries.forEach { prov ->
                        FilterChip(
                            selected = selectedProvince == prov,
                            onClick = {
                                appViewModel.selectProvince(prov)
                                appViewModel.executeSearch(query, offlineOnlySearch)
                            },
                            label = { Text(prov.displayName, style = MaterialTheme.typography.labelSmall) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ElectricBlue,
                                selectedLabelColor = TextWhite,
                                containerColor = MidnightBlue,
                                labelColor = TextSecondary,
                            ),
                        )
                    }
                }

                Spacer(Modifier.height(4.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    PoiCategory.entries.take(8).forEach { cat ->
                        Surface(
                            modifier = Modifier.clickable {
                                appViewModel.executeSearch(cat.label, offlineOnlySearch)
                            },
                            shape = RoundedCornerShape(TaMapsRadii.pill),
                            color = MidnightBlue,
                            border = BorderStroke(1.dp, GlassBorder),
                        ) {
                            Text(
                                text = cat.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = NeonBlue,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            )
                        }
                    }
                }

                if (!statusNote.isNullOrBlank()) {
                    Spacer(Modifier.height(6.dp))
                    Text(statusNote!!, style = MaterialTheme.typography.labelSmall, color = GoldAccent)
                }

                Spacer(Modifier.height(8.dp))
                if (isSearching) {
                    Box(Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = GoldAccent)
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(bottom = 24.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        if (query.isBlank() && recentSearches.isNotEmpty()) {
                            item {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text("Recent Searches", style = MaterialTheme.typography.titleSmall, color = TextWhite)
                                    TextButton(onClick = { appViewModel.clearRecentSearches() }) {
                                        Text("Clear", color = GoldAccent)
                                    }
                                }
                            }
                            items(recentSearches, key = { it.query }) { rec ->
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { appViewModel.executeSearch(rec.query, offlineOnlySearch) },
                                    shape = RoundedCornerShape(TaMapsRadii.medium),
                                    color = MidnightBlue,
                                    border = BorderStroke(1.dp, GlassBorder),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Icon(Icons.Default.History, contentDescription = null, tint = NeonBlue, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(10.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(rec.query, color = TextWhite, style = MaterialTheme.typography.bodyMedium)
                                            Text(rec.provinceFilter, color = TextSecondary, style = MaterialTheme.typography.labelSmall)
                                        }
                                        IconButton(onClick = { appViewModel.deleteRecentSearch(rec.query) }) {
                                            Icon(Icons.Default.DeleteOutline, contentDescription = "Remove recent search", tint = TextSecondary)
                                        }
                                    }
                                }
                            }
                        }

                        if (displayedResults.isEmpty()) {
                            item {
                                EmptyStateCard(
                                    icon = Icons.Default.Search,
                                    title = "No matching places found",
                                    message = "Try searching a Pakistani city, district, mosque, hospital, or switch filter tabs.",
                                )
                            }
                        } else {
                            items(displayedResults, key = { it.id }) { place ->
                                val distKm = haversineMeters(gps.latitude, gps.longitude, place.latitude, place.longitude) / 1000.0
                                GlassPanel(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            cloudViewModel.recordHistoryIfEnabled(place, "searched", settings.historyRecordingEnabled)
                                            onSelectPlace(place)
                                        },
                                    borderColor = NeonCardBorder,
                                    contentPadding = 12.dp,
                                ) {
                                    Row(verticalAlignment = Alignment.Top) {
                                        if (!place.photoUrl.isNullOrBlank()) {
                                            AsyncImage(
                                                model = place.photoUrl,
                                                contentDescription = place.name,
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier
                                                    .size(56.dp)
                                                    .clip(RoundedCornerShape(12.dp)),
                                            )
                                        } else {
                                            Box(
                                                modifier = Modifier
                                                    .size(56.dp)
                                                    .clip(RoundedCornerShape(12.dp))
                                                    .background(ElectricBlue.copy(alpha = 0.22f))
                                                    .border(1.dp, NeonBlue.copy(alpha = 0.45f), RoundedCornerShape(12.dp)),
                                                contentAlignment = Alignment.Center,
                                            ) {
                                                Icon(Icons.Default.LocationOn, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(26.dp))
                                            }
                                        }
                                        Spacer(Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(place.name, style = MaterialTheme.typography.titleMedium, color = TextWhite)
                                            Text(
                                                place.address,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = TextSecondary,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                            Spacer(Modifier.height(6.dp))
                                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                TaMapsBadge(text = place.category, color = NeonBlue)
                                                TaMapsBadge(text = String.format(Locale.US, "%.1f km", distKm), color = GoldAccent)
                                            }
                                        }
                                    }
                                    Spacer(Modifier.height(10.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    ) {
                                        TaMapsSecondaryButton(
                                            text = "Details",
                                            icon = Icons.Default.Info,
                                            onClick = {
                                                cloudViewModel.recordHistoryIfEnabled(place, "searched", settings.historyRecordingEnabled)
                                                onSelectPlace(place)
                                            },
                                            modifier = Modifier.weight(1f),
                                        )
                                        TaMapsPrimaryButton(
                                            text = "Directions",
                                            icon = Icons.Default.Navigation,
                                            onClick = {
                                                cloudViewModel.recordHistoryIfEnabled(place, "navigated", settings.historyRecordingEnabled)
                                                onDirections(place)
                                            },
                                            modifier = Modifier.weight(1f),
                                        )
                                    }
                                }
                            }
                        }

                        if (showAutoGuidance) {
                            item {
                                SheruGuidanceSpeechCard(
                                    guidance = searchGuidance,
                                    onMoreHelp = {
                                        appViewModel.dismissGuidance("Search")
                                        showGuidanceSheet = true
                                    },
                                    onDismiss = { appViewModel.dismissGuidance("Search") },
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showGuidanceSheet) {
        SheruGuidanceModalSheet(
            guidance = searchGuidance,
            onDismiss = {
                appViewModel.dismissGuidance("Search")
                showGuidanceSheet = false
            },
            onSpeakSummary = { appViewModel.speakMessage(it) },
            onOpenFullGuide = onOpenSheru,
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PlaceDetailsScreen(
    place: PlaceItem,
    appViewModel: AppViewModel,
    cloudViewModel: CloudUserViewModel,
    onBack: () -> Unit,
    onDirections: (PlaceItem) -> Unit,
    onOpenNearby: () -> Unit,
    onSuggestEdit: () -> Unit,
) {
    val context = LocalContext.current
    val nearbyList by appViewModel.nearbyPlaces.collectAsStateWithLifecycle()
    val settings by appViewModel.settings.collectAsStateWithLifecycle()
    val gps by appViewModel.gpsReading.collectAsStateWithLifecycle()

    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Overview, 1 = Nearby, 2 = Info
    var showSaveDialog by remember { mutableStateOf(false) }
    var customListName by remember { mutableStateOf("Favourites") }
    var customNotes by remember { mutableStateOf("") }
    var showGuidanceSheet by remember { mutableStateOf(false) }
    var previewNearbyPlace by remember { mutableStateOf<PlaceItem?>(null) }

    val guidance = remember { appViewModel.getContextualGuidance("PlaceDetails") }
    val distKm = haversineMeters(gps.latitude, gps.longitude, place.latitude, place.longitude) / 1000.0

    fun sharePlace() {
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(
                Intent.EXTRA_TEXT,
                "${place.name} (${place.category}) — ${place.address}\nCoordinates: ${place.latitude}, ${place.longitude}\nShared via TA MAPS by Taha Ali Brothers"
            )
        }
        safeStartActivity(context, shareIntent, chooserTitle = "Share Location")
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(TaMapsGradients.navyBackdrop),
    ) {
        TaMapsTopBar(
            title = place.name,
            subtitle = "${place.category} • ${place.province}",
            onBack = onBack,
            actions = {
                SheruGuidanceIconButton(onClick = { showGuidanceSheet = true })
                IconButton(
                    onClick = ::sharePlace,
                    modifier = Modifier.testTag("place_share_button"),
                ) {
                    Icon(Icons.Default.Share, contentDescription = "Share location", tint = TextWhite)
                }
            },
        )

        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp)
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .verticalScroll(rememberScrollState())
                    .padding(TaMapsSpacing.md),
                verticalArrangement = Arrangement.spacedBy(TaMapsSpacing.md),
            ) {
                // Hero Visual Header (Verified Photo OR Authentic Coordinate Scenic Banner)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(190.dp)
                        .clip(RoundedCornerShape(TaMapsRadii.large))
                        .border(1.2.dp, NeonCardBorder, RoundedCornerShape(TaMapsRadii.large)),
                ) {
                    if (!place.photoUrl.isNullOrBlank()) {
                        AsyncImage(
                            model = place.photoUrl,
                            contentDescription = place.name,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                    } else {
                        Image(
                            painter = painterResource(id = R.drawable.img_pakistan_hero),
                            contentDescription = "Pakistan landmark backdrop",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize().alpha(0.5f),
                        )
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color.Transparent, DeepNavy.copy(alpha = 0.72f), DeepNavy)
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(16.dp),
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            TaMapsBadge(text = place.category, color = GoldAccent)
                            TaMapsBadge(
                                text = if (place.isOfflineVerified) "Offline Verified" else "OpenStreetMap",
                                color = if (place.isOfflineVerified) SuccessGreen else NeonBlue,
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(place.name, style = MaterialTheme.typography.headlineMedium, color = TextWhite)
                        Text(place.address, style = MaterialTheme.typography.bodySmall, color = TextSecondary, maxLines = 2)
                    }
                }

                // 4 Spacious Circular Quick Action Buttons (Directions / Save / Share / Nearby)
                GlassPanel(
                    modifier = Modifier.fillMaxWidth(),
                    borderColor = NeonCardBorder,
                    contentPadding = 10.dp,
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        CircleQuickActionTile(
                            icon = Icons.Default.Navigation,
                            label = "Directions",
                            tint = DeepNavy,
                            containerColor = GoldAccent,
                            onClick = {
                                cloudViewModel.recordHistoryIfEnabled(place, "visited", settings.historyRecordingEnabled)
                                onDirections(place)
                            },
                            modifier = Modifier.weight(1f),
                            testTag = "place_directions_button",
                        )
                        CircleQuickActionTile(
                            icon = Icons.Default.BookmarkAdd,
                            label = "Save",
                            tint = NeonBlue,
                            onClick = { showSaveDialog = true },
                            modifier = Modifier.weight(1f),
                            testTag = "place_save_button",
                        )
                        CircleQuickActionTile(
                            icon = Icons.Default.Share,
                            label = "Share",
                            tint = GoldAccent,
                            onClick = ::sharePlace,
                            modifier = Modifier.weight(1f),
                        )
                        CircleQuickActionTile(
                            icon = Icons.Default.Place,
                            label = "Nearby",
                            tint = SuccessGreen,
                            onClick = { selectedTab = 1 },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }

                // Inner Details Tabs (Overview / Nearby / Info)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    listOf("Overview", "Nearby", "Info").forEachIndexed { idx, label ->
                        val selected = selectedTab == idx
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 44.dp)
                                .clickable { selectedTab = idx },
                            shape = RoundedCornerShape(14.dp),
                            color = if (selected) ElectricBlue else MidnightBlue,
                            border = BorderStroke(1.dp, if (selected) NeonBlue else GlassBorder),
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp)) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) TextWhite else TextSecondary,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                )
                            }
                        }
                    }
                }

                when (selectedTab) {
                    0 -> {
                        GlassPanel(modifier = Modifier.fillMaxWidth(), borderColor = NeonCardBorder) {
                            Text("About This Place", style = MaterialTheme.typography.titleMedium, color = GoldAccent)
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = place.description.ifBlank {
                                    "${place.name} is located in ${place.province}, Pakistan. Tap Directions above for turn-by-turn routes."
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextWhite,
                            )
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = String.format(Locale.US, "Distance from you: %.1f km", distKm),
                                style = MaterialTheme.typography.labelMedium,
                                color = NeonBlue,
                            )
                        }

                        if (!place.openingHours.isNullOrBlank() || !place.contactPhone.isNullOrBlank()) {
                            GlassPanel(modifier = Modifier.fillMaxWidth(), borderColor = NeonCardBorder) {
                                Text("Verified Hours & Contact", style = MaterialTheme.typography.titleMedium, color = GoldAccent)
                                Spacer(Modifier.height(8.dp))
                                place.openingHours?.let { hours ->
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.Schedule, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(8.dp))
                                        Text("Hours: $hours", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                                    }
                                    Spacer(Modifier.height(6.dp))
                                }
                                place.contactPhone?.let { phone ->
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.Phone, contentDescription = null, tint = NeonBlue, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(8.dp))
                                        Text("Contact: $phone", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                                    }
                                }
                            }
                        }

                        TaMapsSecondaryButton(
                            text = "Suggest Correction or Add Info",
                            icon = Icons.Default.EditLocationAlt,
                            onClick = onSuggestEdit,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }

                    1 -> {
                        GlassPanel(modifier = Modifier.fillMaxWidth(), borderColor = NeonCardBorder) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text("Nearby Places", style = MaterialTheme.typography.titleMedium, color = GoldAccent)
                                TextButton(onClick = onOpenNearby) {
                                    Text("Explore All", color = NeonBlue)
                                }
                            }
                            if (nearbyList.isEmpty()) {
                                Text("Explore Nearby categories to discover places around here.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            } else {
                                nearbyList.take(5).forEach { near ->
                                    val nearDistKm = haversineMeters(place.latitude, place.longitude, near.latitude, near.longitude) / 1000.0
                                    Surface(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 4.dp)
                                            .clickable { previewNearbyPlace = near },
                                        shape = RoundedCornerShape(12.dp),
                                        color = DeepNavy,
                                        border = BorderStroke(1.dp, GlassBorder),
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Icon(Icons.Default.LocationOn, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(20.dp))
                                            Spacer(Modifier.width(10.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(near.name, style = MaterialTheme.typography.titleSmall, color = TextWhite)
                                                Text(near.category, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                            }
                                            TaMapsBadge(text = String.format(Locale.US, "%.1f km", nearDistKm), color = NeonBlue)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    else -> {
                        GlassPanel(modifier = Modifier.fillMaxWidth(), borderColor = NeonCardBorder) {
                            Text("Location Information", style = MaterialTheme.typography.titleMedium, color = GoldAccent)
                            Spacer(Modifier.height(8.dp))
                            Text("Province / Region: ${place.province}", style = MaterialTheme.typography.bodyMedium, color = TextWhite)
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = String.format(Locale.US, "Latitude: %.5f° N\nLongitude: %.5f° E", place.latitude, place.longitude),
                                style = MaterialTheme.typography.bodyMedium,
                                color = NeonBlue,
                            )
                            Spacer(Modifier.height(8.dp))
                            Text("Data Source: ${place.sourceAttribution}", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                            Spacer(Modifier.height(12.dp))
                            TaMapsSecondaryButton(
                                text = "Share Exact Coordinates",
                                icon = Icons.Default.Share,
                                onClick = ::sharePlace,
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }
                }
            }
        }
    }

    previewNearbyPlace?.let { near ->
        AlertDialog(
            onDismissRequest = { previewNearbyPlace = null },
            containerColor = MidnightBlue,
            titleContentColor = GoldAccent,
            textContentColor = TextWhite,
            title = { Text(near.name) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("${near.category} • ${near.province}", color = NeonBlue)
                    Text(near.address, color = TextSecondary)
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    previewNearbyPlace = null
                    onDirections(near)
                }) {
                    Text("Directions", color = GoldAccent)
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    appViewModel.selectPlace(near)
                    previewNearbyPlace = null
                }) {
                    Text("View Place", color = NeonBlue)
                }
            },
        )
    }

    if (showSaveDialog) {
        AlertDialog(
            onDismissRequest = { showSaveDialog = false },
            containerColor = MidnightBlue,
            titleContentColor = TextWhite,
            textContentColor = TextSecondary,
            title = { Text("Save to List") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Favourites", "Home", "Travel", "Work").forEach { listOpt ->
                            FilterChip(
                                selected = customListName == listOpt,
                                onClick = { customListName = listOpt },
                                label = { Text(listOpt, style = MaterialTheme.typography.labelSmall) },
                            )
                        }
                    }
                    OutlinedTextField(
                        value = customListName,
                        onValueChange = { customListName = it },
                        label = { Text("List Name") },
                        singleLine = true,
                        colors = taTextFieldColors(),
                    )
                    OutlinedTextField(
                        value = customNotes,
                        onValueChange = { customNotes = it },
                        label = { Text("Optional Note") },
                        colors = taTextFieldColors(),
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    cloudViewModel.savePlace(place, customListName.ifBlank { "Favourites" }, customNotes.ifBlank { null })
                    showSaveDialog = false
                }) {
                    Text("Save Place", color = GoldAccent)
                }
            },
            dismissButton = {
                TextButton(onClick = { showSaveDialog = false }) {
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
        )
    }
}
