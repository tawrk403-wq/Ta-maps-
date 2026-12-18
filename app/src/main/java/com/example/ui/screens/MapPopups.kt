package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AddLocationAlt
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.AltRoute
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Hotel
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.LocalAtm
import androidx.compose.material.icons.filled.LocalGasStation
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.LocalPharmacy
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.Park
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.SatelliteAlt
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.ShareLocation
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.Terrain
import androidx.compose.material.icons.filled.Traffic
import androidx.compose.material.icons.filled.ViewInAr
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.MapLayerMode
import com.example.data.model.PlaceItem
import com.example.data.model.PoiCategory
import com.example.data.model.RoadReport
import com.example.data.model.SheruState
import com.example.data.model.WeatherData
import com.example.data.provider.GpsReading
import com.example.ui.components.GlassPanel
import com.example.ui.components.SheruBhaiAvatar
import com.example.ui.components.TaMapsBadge
import com.example.ui.components.TaMapsGoldButton
import com.example.ui.components.TaMapsPrimaryButton
import com.example.ui.components.TaMapsSecondaryButton
import com.example.ui.components.checkDeviceLocationState
import com.example.ui.components.openAppLocationPermissionSettings
import com.example.ui.components.openDeviceLocationSourceSettings
import com.example.ui.components.safeStartActivity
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
import java.util.Locale

enum class MainMapPopupType {
    NONE,
    MY_LOCATION,
    LAYERS,
    NEARBY_CATEGORIES,
    QUICK_ROUTE,
    WEATHER,
    TRAFFIC,
    QUICK_SAVE_PLACE,
}

fun poiCategoryVisual(category: PoiCategory): Pair<ImageVector, Color> = when (category) {
    PoiCategory.RESTAURANT -> Icons.Default.Restaurant to Color(0xFFFF8A34)
    PoiCategory.HOTEL -> Icons.Default.Hotel to ElectricBlue
    PoiCategory.HOSPITAL -> Icons.Default.LocalHospital to ErrorRed
    PoiCategory.MOSQUE -> Icons.Default.Mosque to SuccessGreen
    PoiCategory.SCHOOL -> Icons.Default.School to Color(0xFF9E7BFF)
    PoiCategory.PETROL -> Icons.Default.LocalGasStation to WarningAmber
    PoiCategory.SHOPPING -> Icons.Default.ShoppingBag to Color(0xFFFF5FA2)
    PoiCategory.ATM -> Icons.Default.LocalAtm to NeonBlue
    PoiCategory.PHARMACY -> Icons.Default.LocalPharmacy to Color(0xFF2CD4B0)
    PoiCategory.UNIVERSITY -> Icons.Default.AccountBalance to Color(0xFF7B9CFF)
    PoiCategory.PARK -> Icons.Default.Park to SuccessGreen
    PoiCategory.ATTRACTION -> Icons.Default.Explore to GoldAccent
    PoiCategory.GOVT_OFFICE -> Icons.Default.AccountBalance to Color(0xFF38BDF8)
}

fun poiCategoryVisual(categoryName: String): Pair<ImageVector, Color> {
    val normalized = categoryName.trim().lowercase(Locale.US)
    val matched = PoiCategory.entries.firstOrNull {
        normalized.contains(it.id.lowercase(Locale.US)) ||
            normalized.contains(it.label.lowercase(Locale.US)) ||
            normalized.contains(it.osmTag.lowercase(Locale.US))
    }
    return matched?.let { poiCategoryVisual(it) } ?: (Icons.Default.LocationOn to NeonBlue)
}

@Composable
fun TaMapsSideDrawerContent(
    userName: String,
    userEmail: String,
    onCloseDrawer: () -> Unit,
    onHomeClick: () -> Unit,
    onMyLocationClick: () -> Unit,
    onSearchClick: () -> Unit,
    onSavedPlacesClick: () -> Unit,
    onOfflineMapsClick: () -> Unit,
    onMapManagerClick: () -> Unit,
    onTrafficClick: () -> Unit,
    onWeatherClick: () -> Unit,
    onHistoryClick: () -> Unit,
    onCommunityClick: () -> Unit,
    onLocationSharingClick: () -> Unit = {},
    onProfileClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onHelpClick: () -> Unit,
    onAboutClick: () -> Unit,
    onSignOutClick: () -> Unit,
) {
    ModalDrawerSheet(
        drawerContainerColor = DeepNavy,
        drawerContentColor = TextWhite,
        modifier = Modifier.widthIn(max = 320.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .background(Brush.verticalGradient(listOf(Color(0xFF0A203B), DeepNavy)))
                .windowInsetsPadding(WindowInsets.statusBars)
                .windowInsetsPadding(WindowInsets.navigationBars),
        ) {
            // Drawer Brand Header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MidnightBlue)
                    .padding(horizontal = 16.dp, vertical = 14.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    SheruBhaiAvatar(state = SheruState.WAVING, size = 56.dp)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = buildAnnotatedString {
                                withStyle(SpanStyle(color = TextWhite, fontWeight = FontWeight.Bold)) { append("TA ") }
                                withStyle(SpanStyle(color = GoldAccent, fontWeight = FontWeight.Bold)) { append("MAPS") }
                            },
                            style = MaterialTheme.typography.titleLarge,
                        )
                        Text(
                            text = userName.ifBlank { "Explore More. Discover Everything." },
                            style = MaterialTheme.typography.bodySmall,
                            color = NeonBlue,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (userEmail.isNotBlank()) {
                            Text(
                                text = userEmail,
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                    IconButton(
                        onClick = onCloseDrawer,
                        modifier = Modifier.testTag("drawer_close_button"),
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Close drawer", tint = TextWhite)
                    }
                }
            }

            // Highlighted Active Home Row + Scrollable Destinations
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = GoldAccent,
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp)
                        .clickable {
                            onCloseDrawer()
                            onHomeClick()
                        },
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Default.Home, contentDescription = null, tint = DeepNavy, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(12.dp))
                        Text("Home Map", style = MaterialTheme.typography.titleSmall, color = DeepNavy, fontWeight = FontWeight.Bold)
                    }
                }

                DrawerNavRow("My Location", Icons.Default.MyLocation, NeonBlue) { onCloseDrawer(); onMyLocationClick() }
                DrawerNavRow("Search Places", Icons.Default.Search, GoldAccent) { onCloseDrawer(); onSearchClick() }
                DrawerNavRow("Saved Places", Icons.Default.Bookmark, NeonBlue) { onCloseDrawer(); onSavedPlacesClick() }
                DrawerNavRow("Download Maps", Icons.Default.CloudDownload, SuccessGreen) { onCloseDrawer(); onOfflineMapsClick() }
                DrawerNavRow("Map Manager", Icons.Default.Storage, ElectricBlue) { onCloseDrawer(); onMapManagerClick() }
                DrawerNavRow("Traffic", Icons.Default.Traffic, WarningAmber) { onCloseDrawer(); onTrafficClick() }
                DrawerNavRow("Weather", Icons.Default.WbSunny, GoldAccent) { onCloseDrawer(); onWeatherClick() }
                DrawerNavRow("Location History", Icons.Default.History, NeonBlue) { onCloseDrawer(); onHistoryClick() }
                DrawerNavRow("Contribute to Map", Icons.Default.AddLocationAlt, SuccessGreen) { onCloseDrawer(); onCommunityClick() }
                DrawerNavRow("Share Location & SOS", Icons.Default.ShareLocation, ErrorRed) { onCloseDrawer(); onLocationSharingClick() }
                DrawerNavRow("My Profile", Icons.Default.Person, GoldAccent) { onCloseDrawer(); onProfileClick() }
                DrawerNavRow("Settings", Icons.Default.Settings, TextWhite) { onCloseDrawer(); onSettingsClick() }
                DrawerNavRow("Help & Support", Icons.AutoMirrored.Filled.HelpOutline, NeonBlue) { onCloseDrawer(); onHelpClick() }
                DrawerNavRow("About TA MAPS", Icons.Default.Info, GoldAccent) { onCloseDrawer(); onAboutClick() }
            }

            // Scenic Brand Footer + Sign Out Pill
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MidnightBlue.copy(alpha = 0.9f))
                    .padding(12.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .clip(RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_pakistan_hero),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxWidth().alpha(0.35f),
                        )
                        Text(
                            text = "TA MAPS • By Taha Ali Brothers",
                            style = MaterialTheme.typography.labelMedium,
                            color = GoldAccent,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = ErrorRed.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, ErrorRed.copy(alpha = 0.55f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("drawer_signout_button")
                            .clickable {
                                onCloseDrawer()
                                onSignOutClick()
                            },
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, tint = ErrorRed, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Sign Out", style = MaterialTheme.typography.labelLarge, color = ErrorRed, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DrawerNavRow(
    label: String,
    icon: ImageVector,
    tint: Color,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 48.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(14.dp))
        Text(label, style = MaterialTheme.typography.bodyMedium, color = TextWhite)
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun MainMapActionPopupSheet(
    popupType: MainMapPopupType,
    gps: GpsReading,
    activeLayer: MapLayerMode,
    weather: WeatherData?,
    roadReports: List<RoadReport>,
    quickRoutePlaces: List<PlaceItem>,
    selectedPlace: PlaceItem?,
    onDismiss: () -> Unit,
    onCenterGps: () -> Unit,
    onSelectLayer: (MapLayerMode) -> Unit,
    onOpenExploreScreen: () -> Unit,
    onSelectNearbyCategory: (PoiCategory) -> Unit,
    onOpenNearbyAll: () -> Unit,
    onStartRouteTo: (PlaceItem) -> Unit,
    onOpenSearch: () -> Unit,
    onOpenWeatherFull: () -> Unit,
    onOpenTrafficFull: () -> Unit,
    onSavePlaceConfirm: (PlaceItem, String, String?) -> Unit,
) {
    if (popupType == MainMapPopupType.NONE) return

    val context = LocalContext.current

    if (popupType == MainMapPopupType.QUICK_SAVE_PLACE && selectedPlace != null) {
        var listName by remember { mutableStateOf("Favourites") }
        var note by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = onDismiss,
            containerColor = MidnightBlue,
            titleContentColor = TextWhite,
            textContentColor = TextSecondary,
            title = { Text("Save ${selectedPlace.name}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Favourites", "Home", "Travel", "Work").forEach { opt ->
                            FilterChip(
                                selected = listName == opt,
                                onClick = { listName = opt },
                                label = { Text(opt) },
                            )
                        }
                    }
                    OutlinedTextField(
                        value = listName,
                        onValueChange = { listName = it },
                        label = { Text("List Name") },
                        singleLine = true,
                        colors = taTextFieldColors(),
                    )
                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it },
                        label = { Text("Optional Note") },
                        colors = taTextFieldColors(),
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    onSavePlaceConfirm(selectedPlace, listName.ifBlank { "Favourites" }, note.ifBlank { null })
                    onDismiss()
                }) {
                    Text("Save", color = GoldAccent)
                }
            },
            dismissButton = {
                TextButton(onClick = onDismiss) {
                    Text("Cancel", color = TextSecondary)
                }
            },
        )
        return
    }

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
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
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            when (popupType) {
                MainMapPopupType.MY_LOCATION -> {
                    val locState = checkDeviceLocationState(context)
                    val gpsIconTint = when {
                        !locState.hasAnyPermission || !locState.isGpsEnabled -> WarningAmber
                        gps.isLiveGps -> SuccessGreen
                        else -> NeonBlue
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(gpsIconTint.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.Default.GpsFixed, contentDescription = null, tint = gpsIconTint)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text("My Live Location", style = MaterialTheme.typography.titleLarge, color = TextWhite)
                            val statusText = when {
                                !locState.hasAnyPermission -> "Location Permission Required"
                                !locState.isGpsEnabled -> "Device GPS Disabled"
                                gps.isLiveGps && locState.hasPrecisePermission -> "Live Precise GPS Signal Active"
                                gps.isLiveGps -> "Live Approximate Location Active"
                                else -> gps.providerName
                            }
                            Text(
                                text = statusText,
                                style = MaterialTheme.typography.bodySmall,
                                color = if (gps.isLiveGps && locState.hasAnyPermission && locState.isGpsEnabled) SuccessGreen else GoldAccent,
                            )
                        }
                    }
                    GlassPanel(modifier = Modifier.fillMaxWidth(), borderColor = NeonCardBorder) {
                        Text(
                            text = if (gps.isLiveGps) {
                                String.format(Locale.US, "%.5f° N, %.5f° E", gps.latitude, gps.longitude)
                            } else {
                                "Awaiting real device GPS fix…"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            color = NeonBlue,
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = String.format(Locale.US, "Accuracy: ±%.0f meters • Speed: %.1f km/h", gps.accuracyMeters, gps.speedMps * 3.6f),
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                        )
                        if (!locState.hasAnyPermission) {
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "Location permission is required to read your device GPS coordinates.",
                                style = MaterialTheme.typography.labelSmall,
                                color = WarningAmber,
                            )
                        } else if (!locState.isGpsEnabled) {
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "Device Location / GPS is turned off in Android settings.",
                                style = MaterialTheme.typography.labelSmall,
                                color = WarningAmber,
                            )
                        } else if (gps.isLiveGps && !locState.hasPrecisePermission) {
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "Approximate location mode is enabled. Switch to Precise in App Settings for turn-by-turn accuracy.",
                                style = MaterialTheme.typography.labelSmall,
                                color = GoldAccent,
                            )
                        } else if (gps.isLiveGps && gps.accuracyMeters > 55f) {
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "Weak GPS accuracy detected (±${gps.accuracyMeters.toInt()} m). Move outdoors for sharper signal.",
                                style = MaterialTheme.typography.labelSmall,
                                color = WarningAmber,
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        when {
                            !locState.hasAnyPermission -> {
                                TaMapsGoldButton(
                                    text = "App Settings",
                                    icon = Icons.Default.Settings,
                                    onClick = {
                                        onDismiss()
                                        openAppLocationPermissionSettings(context)
                                    },
                                    modifier = Modifier.weight(1f),
                                )
                            }
                            !locState.isGpsEnabled -> {
                                TaMapsGoldButton(
                                    text = "Enable GPS",
                                    icon = Icons.Default.MyLocation,
                                    onClick = {
                                        onDismiss()
                                        openDeviceLocationSourceSettings(context)
                                    },
                                    modifier = Modifier.weight(1f),
                                )
                            }
                            else -> {
                                TaMapsGoldButton(
                                    text = "Center Map",
                                    icon = Icons.Default.MyLocation,
                                    onClick = {
                                        onCenterGps()
                                        onDismiss()
                                    },
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                        TaMapsSecondaryButton(
                            text = "Share Coords",
                            icon = Icons.Default.Share,
                            onClick = {
                                val intent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(
                                        Intent.EXTRA_TEXT,
                                        String.format(Locale.US, "My Location on TA MAPS: %.5f, %.5f", gps.latitude, gps.longitude)
                                    )
                                }
                                safeStartActivity(context, intent, chooserTitle = "Share Coordinates")
                            },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }

                MainMapPopupType.LAYERS -> {
                    Text("Choose Map Layer", style = MaterialTheme.typography.titleLarge, color = GoldAccent)
                    MapLayerMode.entries.forEach { mode ->
                        val selected = activeLayer == mode
                        val icon = when (mode) {
                            MapLayerMode.STANDARD -> Icons.Default.Map
                            MapLayerMode.SATELLITE -> Icons.Default.SatelliteAlt
                            MapLayerMode.HYBRID -> Icons.Default.Layers
                            MapLayerMode.TERRAIN -> Icons.Default.Terrain
                            MapLayerMode.MAP_3D -> Icons.Default.ViewInAr
                        }
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onSelectLayer(mode)
                                    onDismiss()
                                },
                            shape = RoundedCornerShape(14.dp),
                            color = if (selected) ElectricBlue.copy(alpha = 0.25f) else DeepNavy,
                            border = BorderStroke(1.2.dp, if (selected) GoldAccent else GlassBorder),
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Icon(icon, contentDescription = null, tint = if (selected) GoldAccent else NeonBlue)
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(mode.label, style = MaterialTheme.typography.titleSmall, color = TextWhite)
                                    Text(mode.subtitle, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                }
                                if (selected) {
                                    Icon(Icons.Default.CheckCircle, contentDescription = "Active", tint = SuccessGreen)
                                }
                            }
                        }
                    }
                    TaMapsPrimaryButton(
                        text = "Open Full Explore & Layers",
                        icon = Icons.Default.Layers,
                        onClick = {
                            onDismiss()
                            onOpenExploreScreen()
                        },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }

                MainMapPopupType.NEARBY_CATEGORIES -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("Explore Nearby Categories", style = MaterialTheme.typography.titleLarge, color = GoldAccent)
                        TextButton(onClick = {
                            onDismiss()
                            onOpenNearbyAll()
                        }) {
                            Text("See All", color = NeonBlue)
                        }
                    }
                    val rows = PoiCategory.entries.chunked(3)
                    rows.forEach { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            rowItems.forEach { cat ->
                                val (icon, tint) = poiCategoryVisual(cat)
                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .defaultMinSize(minHeight = 84.dp)
                                        .clickable {
                                            onDismiss()
                                            onSelectNearbyCategory(cat)
                                        },
                                    shape = RoundedCornerShape(16.dp),
                                    color = DeepNavy,
                                    border = BorderStroke(1.dp, tint.copy(alpha = 0.5f)),
                                ) {
                                    Column(
                                        modifier = Modifier.padding(8.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center,
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(40.dp)
                                                .clip(CircleShape)
                                                .background(tint.copy(alpha = 0.2f)),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Icon(icon, contentDescription = cat.label, tint = tint, modifier = Modifier.size(22.dp))
                                        }
                                        Spacer(Modifier.height(6.dp))
                                        Text(
                                            text = cat.label,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = TextWhite,
                                            textAlign = TextAlign.Center,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }
                            }
                            repeat(3 - rowItems.size) {
                                Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                }

                MainMapPopupType.QUICK_ROUTE -> {
                    Text("Quick Route Planner", style = MaterialTheme.typography.titleLarge, color = GoldAccent)
                    Text("Pick a popular place in Pakistan or search any destination:", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    quickRoutePlaces.take(5).forEach { dest ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onDismiss()
                                    onStartRouteTo(dest)
                                },
                            shape = RoundedCornerShape(14.dp),
                            color = DeepNavy,
                            border = BorderStroke(1.dp, GlassBorder),
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(Icons.Default.LocationOn, contentDescription = null, tint = GoldAccent)
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(dest.name, style = MaterialTheme.typography.titleSmall, color = TextWhite)
                                    Text("${dest.category} • ${dest.province}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                }
                                Icon(Icons.Default.AltRoute, contentDescription = "Start route", tint = NeonBlue)
                            }
                        }
                    }
                    TaMapsGoldButton(
                        text = "Search Another Destination",
                        icon = Icons.Default.Search,
                        onClick = {
                            onDismiss()
                            onOpenSearch()
                        },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }

                MainMapPopupType.WEATHER -> {
                    Text("Live Weather Snapshot", style = MaterialTheme.typography.titleLarge, color = GoldAccent)
                    if (weather != null) {
                        GlassPanel(modifier = Modifier.fillMaxWidth(), borderColor = NeonCardBorder) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column {
                                    Text(weather.locationName, style = MaterialTheme.typography.titleLarge, color = TextWhite)
                                    Text(weather.conditionLabel, style = MaterialTheme.typography.bodyMedium, color = NeonBlue)
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = if (weather.weatherCode <= 2) Icons.Default.WbSunny else Icons.Default.Cloud,
                                        contentDescription = null,
                                        tint = GoldAccent,
                                        modifier = Modifier.size(34.dp),
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text("${weather.temperatureC.toInt()}°C", style = MaterialTheme.typography.headlineLarge, color = TextWhite, fontWeight = FontWeight.Bold)
                                }
                            }
                            Spacer(Modifier.height(10.dp))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.WaterDrop, contentDescription = null, tint = NeonBlue, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Humidity ${weather.humidityPercent}%", style = MaterialTheme.typography.labelMedium, color = TextWhite)
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Air, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Wind ${weather.windSpeedKmh.toInt()} km/h", style = MaterialTheme.typography.labelMedium, color = TextWhite)
                                }
                            }
                        }
                    } else {
                        Text("Weather data is loading or cached.", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                    }
                    TaMapsPrimaryButton(
                        text = "Open 5-Day Forecast & Cities",
                        icon = Icons.Default.WbSunny,
                        onClick = {
                            onDismiss()
                            onOpenWeatherFull()
                        },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }

                MainMapPopupType.TRAFFIC -> {
                    val activeReports = roadReports.filter { it.active }
                    Text("Traffic & Road Status", style = MaterialTheme.typography.titleLarge, color = GoldAccent)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                        TaMapsBadge(text = "Smooth: ${activeReports.count { it.severity == "smooth" }}", color = SuccessGreen)
                        TaMapsBadge(text = "Moderate: ${activeReports.count { it.severity == "moderate" }}", color = WarningAmber)
                        TaMapsBadge(text = "Heavy: ${activeReports.count { it.severity == "heavy" || it.severity == "closure" }}", color = ErrorRed)
                    }
                    if (activeReports.isEmpty()) {
                        GlassPanel(modifier = Modifier.fillMaxWidth()) {
                            Text("No active community traffic incidents reported right now.", style = MaterialTheme.typography.bodyMedium, color = TextWhite)
                        }
                    } else {
                        activeReports.take(3).forEach { rep ->
                            GlassPanel(modifier = Modifier.fillMaxWidth(), contentPadding = 12.dp) {
                                Text(rep.title.ifBlank { rep.roadName }, style = MaterialTheme.typography.titleSmall, color = TextWhite)
                                Text("${rep.roadName} • ${rep.city}, ${rep.province} (${rep.severity.uppercase()})", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            }
                        }
                    }
                    TaMapsGoldButton(
                        text = "Open Full Traffic & Report Road",
                        icon = Icons.Default.Traffic,
                        onClick = {
                            onDismiss()
                            onOpenTrafficFull()
                        },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }

                else -> Unit
            }
        }
    }
}
