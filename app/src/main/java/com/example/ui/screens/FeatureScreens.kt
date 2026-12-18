package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DirectionsBike
import androidx.compose.material.icons.automirrored.filled.DirectionsWalk
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AltRoute
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Emergency
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.LocalParking
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.ShareLocation
import androidx.compose.material.icons.filled.TwoWheeler
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.PlaceItem
import com.example.data.model.RoutePreference
import com.example.data.model.TravelMode
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.GlassPanel
import com.example.ui.components.SheruGuidanceIconButton
import com.example.ui.components.SheruGuidanceModalSheet
import com.example.ui.components.TaMapsBadge
import com.example.ui.components.TaMapsDangerButton
import com.example.ui.components.TaMapsGoldButton
import com.example.ui.components.TaMapsPrimaryButton
import com.example.ui.components.TaMapsSecondaryButton
import com.example.ui.components.TaMapsTopBar
import com.example.ui.components.safeStartActivity
import com.example.ui.components.taBackdropBrush
import com.example.ui.components.taPrimaryTextColor
import com.example.ui.components.taSecondaryTextColor
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.MidnightBlue
import com.example.ui.theme.NeonBlue
import com.example.ui.theme.NeonCardBorder
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.TaMapsRadii
import com.example.ui.theme.TaMapsSpacing
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TextWhite
import com.example.ui.theme.WarningAmber
import com.example.ui.viewmodel.AppViewModel
import kotlinx.coroutines.launch
import java.text.DateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RoutePlanningScreen(
    appViewModel: AppViewModel,
    onBack: () -> Unit,
    onPickDestination: () -> Unit,
    onStartNavigation: () -> Unit,
    onOpenSheruGuide: () -> Unit,
) {
    val destination by appViewModel.navDestination.collectAsStateWithLifecycle()
    val waypoints by appViewModel.waypoints.collectAsStateWithLifecycle()
    val routeOptions by appViewModel.routeOptions.collectAsStateWithLifecycle()
    val selectedRouteIndex by appViewModel.selectedRouteIndex.collectAsStateWithLifecycle()
    val travelMode by appViewModel.travelMode.collectAsStateWithLifecycle()
    val routePref by appViewModel.routePreference.collectAsStateWithLifecycle()
    val searchResults by appViewModel.searchResults.collectAsStateWithLifecycle()
    val gps by appViewModel.gpsReading.collectAsStateWithLifecycle()
    val settings by appViewModel.settings.collectAsStateWithLifecycle()

    var showAddStopSheet by remember { mutableStateOf(false) }
    var showGuidanceSheet by remember { mutableStateOf(false) }
    val guidance = remember { appViewModel.getContextualGuidance("RoutePlanning") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(taBackdropBrush()),
    ) {
        TaMapsTopBar(
            title = "Multi-Stop Route Planner",
            subtitle = "Compare recommended & shortcut routes across Pakistan",
            onBack = onBack,
            actions = { SheruGuidanceIconButton(onClick = { showGuidanceSheet = true }) },
        )

        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp)
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .verticalScroll(rememberScrollState())
                    .padding(TaMapsSpacing.md),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // Journey Chain Card
                GlassPanel(modifier = Modifier.fillMaxWidth(), borderColor = NeonCardBorder) {
                    Text("Trip Stops", style = MaterialTheme.typography.titleMedium, color = GoldAccent)
                    Spacer(Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Icon(Icons.Default.MyLocation, contentDescription = null, tint = NeonBlue, modifier = Modifier.size(20.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Start: Current GPS Location", style = MaterialTheme.typography.titleSmall, color = taPrimaryTextColor())
                            Text(
                                text = String.format(Locale.US, "%.4f° N, %.4f° E", gps.latitude, gps.longitude),
                                style = MaterialTheme.typography.labelSmall,
                                color = taSecondaryTextColor(),
                            )
                        }
                    }

                    waypoints.forEachIndexed { idx, stop ->
                        Spacer(Modifier.height(8.dp))
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = DeepNavy.copy(alpha = 0.7f),
                            border = BorderStroke(1.dp, GlassBorder),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text("Stop ${idx + 1}: ", style = MaterialTheme.typography.labelMedium, color = GoldAccent)
                                Text(stop.name, style = MaterialTheme.typography.bodyMedium, color = TextWhite, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                if (idx > 0) {
                                    IconButton(onClick = { appViewModel.moveWaypointUp(idx) }) {
                                        Icon(Icons.Default.ArrowUpward, contentDescription = "Move stop up", tint = NeonBlue)
                                    }
                                }
                                IconButton(onClick = { appViewModel.removeWaypoint(idx) }) {
                                    Icon(Icons.Default.Close, contentDescription = "Remove stop", tint = ErrorRed)
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Icon(Icons.Default.Flag, contentDescription = null, tint = ErrorRed, modifier = Modifier.size(20.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = destination?.name ?: "No final destination chosen",
                                style = MaterialTheme.typography.titleSmall,
                                color = taPrimaryTextColor(),
                            )
                            destination?.let {
                                Text(it.address, style = MaterialTheme.typography.labelSmall, color = taSecondaryTextColor(), maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }

                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        TaMapsSecondaryButton(
                            text = "Add Stop",
                            icon = Icons.Default.Add,
                            onClick = { showAddStopSheet = true },
                            modifier = Modifier.weight(1f).testTag("planner_add_stop_button"),
                        )
                        TaMapsPrimaryButton(
                            text = if (destination == null) "Pick Destination" else "Change Dest",
                            icon = Icons.Default.Search,
                            onClick = onPickDestination,
                            modifier = Modifier.weight(1f).testTag("planner_pick_dest_button"),
                        )
                    }
                }

                // Travel Mode + Route Preference
                GlassPanel(modifier = Modifier.fillMaxWidth(), borderColor = NeonCardBorder) {
                    Text("Travel Mode & Preference", style = MaterialTheme.typography.titleMedium, color = GoldAccent)
                    Spacer(Modifier.height(8.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        TravelMode.entries.forEach { mode ->
                            val selected = travelMode == mode
                            val icon = when (mode) {
                                TravelMode.DRIVING -> Icons.Default.DirectionsCar
                                TravelMode.MOTORCYCLE -> Icons.Default.TwoWheeler
                                TravelMode.CYCLING -> Icons.AutoMirrored.Filled.DirectionsBike
                                TravelMode.WALKING -> Icons.AutoMirrored.Filled.DirectionsWalk
                            }
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 52.dp)
                                    .clickable { appViewModel.setTravelMode(mode) },
                                shape = RoundedCornerShape(12.dp),
                                color = if (selected) ElectricBlue else DeepNavy,
                                border = BorderStroke(1.2.dp, if (selected) GoldAccent else GlassBorder),
                            ) {
                                Column(
                                    modifier = Modifier.padding(6.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center,
                                ) {
                                    Icon(icon, contentDescription = mode.label, tint = if (selected) GoldAccent else TextSecondary, modifier = Modifier.size(18.dp))
                                    Text(mode.label, style = MaterialTheme.typography.labelSmall, color = TextWhite, maxLines = 1)
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        RoutePreference.entries.forEach { pref ->
                            FilterChip(
                                selected = routePref == pref,
                                onClick = { appViewModel.setRoutePreference(pref) },
                                label = { Text(pref.label) },
                            )
                        }
                    }
                }

                // Route Comparison Cards
                if (destination == null) {
                    EmptyStateCard(
                        icon = Icons.Default.AltRoute,
                        title = "Choose a Destination",
                        message = "Select a destination to compare Blue recommended routes and Green verified shortcuts.",
                        actionLabel = "Search Pakistan Places",
                        onAction = onPickDestination,
                    )
                } else if (routeOptions.isNotEmpty()) {
                    Text("Available Routes", style = MaterialTheme.typography.titleMedium, color = GoldAccent)
                    routeOptions.forEachIndexed { idx, opt ->
                        val selected = idx == selectedRouteIndex
                        val border = if (selected) GoldAccent else if (opt.isShortcut) SuccessGreen else ElectricBlue
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { appViewModel.selectRouteOption(idx) },
                            shape = RoundedCornerShape(TaMapsRadii.medium),
                            color = if (selected) border.copy(alpha = 0.2f) else MidnightBlue,
                            border = BorderStroke(1.3.dp, border),
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Icon(Icons.Default.AltRoute, contentDescription = null, tint = if (opt.isShortcut) SuccessGreen else NeonBlue)
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text(opt.label, style = MaterialTheme.typography.titleSmall, color = TextWhite)
                                        if (opt.isShortcut) {
                                            Icon(Icons.Default.Check, contentDescription = "Verified shortcut tick", tint = NeonBlue, modifier = Modifier.size(16.dp))
                                            TaMapsBadge(text = "Green Shortcut", color = SuccessGreen)
                                        } else if (opt.isRecommended) {
                                            TaMapsBadge(text = "Blue Recommended", color = ElectricBlue)
                                        }
                                    }
                                    val mins = (opt.durationSeconds / 60.0).toInt().coerceAtLeast(1)
                                    val distLabel = if (settings.units == "imperial") String.format(Locale.US, "%.1f mi", opt.distanceMeters / 1609.34)
                                    else String.format(Locale.US, "%.1f km", opt.distanceMeters / 1000.0)
                                    Text("$mins min • $distLabel • ${opt.steps.size} turns", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                }
                                if (selected) {
                                    Icon(Icons.Default.CheckCircle, contentDescription = "Selected", tint = GoldAccent)
                                }
                            }
                        }
                    }

                    TaMapsGoldButton(
                        text = "Start Turn-by-Turn Navigation",
                        icon = Icons.Default.Navigation,
                        onClick = {
                            appViewModel.startActiveNavigation()
                            onStartNavigation()
                        },
                        modifier = Modifier.fillMaxWidth().testTag("planner_start_nav_button"),
                    )
                }
            }
        }
    }

    if (showAddStopSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showAddStopSheet = false },
            sheetState = sheetState,
            containerColor = MidnightBlue,
            contentColor = TextWhite,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = TaMapsSpacing.lg, vertical = TaMapsSpacing.xs)
                    .padding(bottom = TaMapsSpacing.xl),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text("Add Stop / Waypoint", style = MaterialTheme.typography.titleLarge, color = GoldAccent)
                searchResults.take(10).forEach { place ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = DeepNavy,
                        border = BorderStroke(1.dp, GlassBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                if (destination == null) {
                                    appViewModel.calculateRoutesTo(place)
                                } else {
                                    appViewModel.addWaypoint(place)
                                }
                                showAddStopSheet = false
                            },
                    ) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(place.name, style = MaterialTheme.typography.titleSmall, color = TextWhite)
                                Text("${place.category} • ${place.province}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            }
                            Icon(Icons.Default.Add, contentDescription = "Add stop", tint = GoldAccent)
                        }
                    }
                }
            }
        }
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
fun LocationSharingScreen(
    appViewModel: AppViewModel,
    onBack: () -> Unit,
    onNavigateToParking: (PlaceItem) -> Unit,
    onOpenSheruGuide: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val settings by appViewModel.settings.collectAsStateWithLifecycle()
    val gps by appViewModel.gpsReading.collectAsStateWithLifecycle()
    val savedParking by appViewModel.savedParkingSpot.collectAsStateWithLifecycle()
    val trustedContacts by appViewModel.trustedContacts.collectAsStateWithLifecycle()

    var showAddContactDialog by remember { mutableStateOf(false) }
    var showSosDialog by remember { mutableStateOf(false) }
    var showGuidanceSheet by remember { mutableStateOf(false) }
    var contactName by remember { mutableStateOf("") }
    var contactPhone by remember { mutableStateOf("") }

    val guidance = remember { appViewModel.getContextualGuidance("LocationSharing") }
    val shareLinkText = remember(gps) {
        String.format(
            Locale.US,
            "Live Location from TA MAPS: %.5f, %.5f\nhttps://www.openstreetmap.org/?mlat=%.5f&mlon=%.5f#map=16/%.5f/%.5f",
            gps.latitude, gps.longitude, gps.latitude, gps.longitude, gps.latitude, gps.longitude
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(taBackdropBrush()),
    ) {
        TaMapsTopBar(
            title = "Location Sharing, SOS & Parking",
            subtitle = "Share live GPS coordinates, save parked car & emergency help",
            onBack = onBack,
            actions = { SheruGuidanceIconButton(onClick = { showGuidanceSheet = true }) },
        )

        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp)
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .verticalScroll(rememberScrollState())
                    .padding(TaMapsSpacing.md),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // 1. Privacy-First Live Location Sharing Card
                GlassPanel(modifier = Modifier.fillMaxWidth(), borderColor = NeonCardBorder) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                            Text("Consent-Based Location Sharing", style = MaterialTheme.typography.titleMedium, color = GoldAccent)
                            Text(
                                text = if (settings.locationSharingEnabled) "Active • Only shared when you send via chooser" else "Disabled • Your GPS stays private on this device",
                                style = MaterialTheme.typography.bodySmall,
                                color = taSecondaryTextColor(),
                            )
                        }
                        Switch(
                            checked = settings.locationSharingEnabled,
                            onCheckedChange = { scope.launch { appViewModel.prefsStore.setLocationSharing(it) } },
                            colors = SwitchDefaults.colors(checkedThumbColor = DeepNavy, checkedTrackColor = SuccessGreen),
                        )
                    }

                    Spacer(Modifier.height(10.dp))
                    Text("Sharing Duration Limit", style = MaterialTheme.typography.labelMedium, color = NeonBlue)
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(15 to "15 min", 60 to "1 hour", 0 to "Until Stopped").forEach { (mins, label) ->
                            FilterChip(
                                selected = settings.locationShareMinutes == mins,
                                onClick = { scope.launch { appViewModel.prefsStore.setLocationSharing(settings.locationSharingEnabled, mins) } },
                                label = { Text(label) },
                            )
                        }
                    }

                    Spacer(Modifier.height(10.dp))
                    TaMapsPrimaryButton(
                        text = "Share Current Coordinates",
                        icon = Icons.Default.ShareLocation,
                        onClick = {
                            val intent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, shareLinkText)
                            }
                            safeStartActivity(context, intent, chooserTitle = "Share Location via TA MAPS")
                        },
                        modifier = Modifier.fillMaxWidth().testTag("share_live_coords_button"),
                    )
                }

                // 2. Emergency SOS Card (Pakistan Emergency Numbers)
                GlassPanel(modifier = Modifier.fillMaxWidth(), borderColor = ErrorRed.copy(alpha = 0.7f)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Box(
                            modifier = Modifier.size(44.dp).clip(CircleShape).background(ErrorRed.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.Default.Emergency, contentDescription = null, tint = ErrorRed)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Emergency SOS (Pakistan)", style = MaterialTheme.typography.titleMedium, color = ErrorRed, fontWeight = FontWeight.Bold)
                            Text("Quick dial Police (15), Rescue (1122), or send GPS SOS coordinates.", style = MaterialTheme.typography.bodySmall, color = taSecondaryTextColor())
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    TaMapsDangerButton(
                        text = "Open Emergency SOS Options",
                        icon = Icons.Default.Emergency,
                        onClick = { showSosDialog = true },
                        modifier = Modifier.fillMaxWidth().testTag("sos_open_button"),
                    )
                }

                // 3. Parking Assistance Card
                GlassPanel(modifier = Modifier.fillMaxWidth(), borderColor = GoldAccent.copy(alpha = 0.7f)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Box(
                            modifier = Modifier.size(44.dp).clip(CircleShape).background(GoldAccent.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.Default.LocalParking, contentDescription = null, tint = GoldAccent)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Parking Assistance", style = MaterialTheme.typography.titleMedium, color = GoldAccent)
                            if (savedParking != null) {
                                val spot = savedParking!!
                                val timeStr = DateFormat.getTimeInstance(DateFormat.SHORT).format(Date(spot.savedAtMillis))
                                Text(
                                    text = String.format(Locale.US, "Saved at %.5f, %.5f (%s)", spot.latitude, spot.longitude, timeStr),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = taPrimaryTextColor(),
                                )
                            } else {
                                Text("Pin your current vehicle location so you can easily navigate back.", style = MaterialTheme.typography.bodySmall, color = taSecondaryTextColor())
                            }
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    if (savedParking == null) {
                        TaMapsGoldButton(
                            text = "Save Parked Car Location",
                            icon = Icons.Default.DirectionsCar,
                            onClick = { appViewModel.saveCurrentParking() },
                            modifier = Modifier.fillMaxWidth().testTag("parking_save_button"),
                        )
                    } else {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            TaMapsGoldButton(
                                text = "Navigate to Car",
                                icon = Icons.Default.Navigation,
                                onClick = { onNavigateToParking(appViewModel.buildParkedCarPlace(savedParking!!)) },
                                modifier = Modifier.weight(1.2f).testTag("parking_navigate_button"),
                            )
                            TaMapsSecondaryButton(
                                text = "Clear Pin",
                                icon = Icons.Default.DeleteOutline,
                                onClick = { appViewModel.clearSavedParking() },
                                modifier = Modifier.weight(0.9f),
                            )
                        }
                    }
                }

                // 4. Trusted Contacts List
                GlassPanel(modifier = Modifier.fillMaxWidth(), borderColor = NeonCardBorder) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("Trusted Contacts", style = MaterialTheme.typography.titleMedium, color = GoldAccent)
                        TextButton(onClick = { showAddContactDialog = true }) {
                            Icon(Icons.Default.PersonAdd, contentDescription = null, tint = NeonBlue, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Add", color = NeonBlue)
                        }
                    }
                    if (trustedContacts.isEmpty()) {
                        Text("Add family or friends to quickly send them your live GPS coordinates.", style = MaterialTheme.typography.bodySmall, color = taSecondaryTextColor())
                    } else {
                        Spacer(Modifier.height(6.dp))
                        trustedContacts.forEach { contact ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = DeepNavy.copy(alpha = 0.7f),
                                border = BorderStroke(1.dp, GlassBorder),
                                modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(contact.name, style = MaterialTheme.typography.titleSmall, color = TextWhite)
                                        Text(contact.phone, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                    }
                                    IconButton(onClick = {
                                        val smsIntent = Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:${contact.phone}")).apply {
                                            putExtra("sms_body", shareLinkText)
                                        }
                                        safeStartActivity(
                                            context,
                                            smsIntent,
                                            unavailableMessage = "No SMS messaging app found on this device.",
                                        )
                                    }) {
                                        Icon(Icons.Default.Share, contentDescription = "Send location SMS", tint = NeonBlue)
                                    }
                                    IconButton(onClick = { appViewModel.removeTrustedContact(contact.id) }) {
                                        Icon(Icons.Default.DeleteOutline, contentDescription = "Remove contact", tint = ErrorRed)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddContactDialog) {
        AlertDialog(
            onDismissRequest = { showAddContactDialog = false },
            containerColor = MidnightBlue,
            titleContentColor = GoldAccent,
            textContentColor = TextWhite,
            title = { Text("Add Trusted Contact") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = contactName,
                        onValueChange = { contactName = it },
                        label = { Text("Name") },
                        singleLine = true,
                        colors = taTextFieldColors(),
                    )
                    OutlinedTextField(
                        value = contactPhone,
                        onValueChange = { contactPhone = it },
                        label = { Text("Phone Number") },
                        singleLine = true,
                        colors = taTextFieldColors(),
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    appViewModel.addTrustedContact(contactName, contactPhone)
                    contactName = ""
                    contactPhone = ""
                    showAddContactDialog = false
                }) {
                    Text("Save", color = GoldAccent)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddContactDialog = false }) {
                    Text("Cancel", color = TextSecondary)
                }
            },
        )
    }

    if (showSosDialog) {
        AlertDialog(
            onDismissRequest = { showSosDialog = false },
            containerColor = MidnightBlue,
            titleContentColor = ErrorRed,
            textContentColor = TextWhite,
            title = { Text("Pakistan Emergency SOS") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Choose an emergency hotline to open in your phone dialer or broadcast your current GPS location:", style = MaterialTheme.typography.bodySmall)
                    EmergencyDialRow("Police Emergency (15)", "15") {
                        safeStartActivity(context, Intent(Intent.ACTION_DIAL, Uri.parse("tel:15")), unavailableMessage = "Phone dialer not available.")
                    }
                    EmergencyDialRow("Rescue 1122 (Ambulance/Fire)", "1122") {
                        safeStartActivity(context, Intent(Intent.ACTION_DIAL, Uri.parse("tel:1122")), unavailableMessage = "Phone dialer not available.")
                    }
                    EmergencyDialRow("Edhi Ambulance (115)", "115") {
                        safeStartActivity(context, Intent(Intent.ACTION_DIAL, Uri.parse("tel:115")), unavailableMessage = "Phone dialer not available.")
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val sosIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, "EMERGENCY SOS — I need help!\n$shareLinkText")
                    }
                    safeStartActivity(context, sosIntent, chooserTitle = "Send SOS Location")
                    showSosDialog = false
                }) {
                    Text("Share SOS Location", color = WarningAmber)
                }
            },
            dismissButton = {
                TextButton(onClick = { showSosDialog = false }) {
                    Text("Close", color = TextSecondary)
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
private fun EmergencyDialRow(label: String, number: String, onDial: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = DeepNavy,
        border = BorderStroke(1.dp, ErrorRed.copy(alpha = 0.55f)),
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 48.dp)
            .clickable(onClick = onDial),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Icons.Default.Phone, contentDescription = null, tint = ErrorRed, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(10.dp))
            Text(label, style = MaterialTheme.typography.titleSmall, color = TextWhite, modifier = Modifier.weight(1f))
            TaMapsBadge(text = number, color = ErrorRed)
        }
    }
}
