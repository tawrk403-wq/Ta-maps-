package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AddLocationAlt
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.AltRoute
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.SatelliteAlt
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ShareLocation
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.Traffic
import androidx.compose.material.icons.filled.ViewInAr
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.firebase.signOutUser
import com.example.data.local.DownloadQuality
import com.example.data.local.DownloadStatus
import com.example.data.model.MapLayerMode
import com.example.data.model.PakistanProvince
import com.example.data.model.SheruState
import com.example.data.model.UiState
import com.example.ui.components.GlassPanel
import com.example.ui.components.SheruBhaiAvatar
import com.example.ui.components.SheruGuidanceIconButton
import com.example.ui.components.SheruGuidanceModalSheet
import com.example.ui.components.TaMapsBadge
import com.example.ui.components.TaMapsDangerButton
import com.example.ui.components.TaMapsGoldButton
import com.example.ui.components.TaMapsPrimaryButton
import com.example.ui.components.TaMapsSecondaryButton
import com.example.ui.components.TaMapsTopBar
import com.example.ui.components.taBackdropBrush
import com.example.ui.components.taPrimaryTextColor
import com.example.ui.components.taSecondaryTextColor
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ErrorRed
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
import kotlinx.coroutines.launch

@Composable
fun MoreMenuScreen(
    cloudViewModel: CloudUserViewModel,
    onOpenOfflineMaps: () -> Unit,
    onOpenMapManager: () -> Unit,
    onOpenSatellite: () -> Unit,
    onOpen3D: () -> Unit,
    onOpenWeather: () -> Unit,
    onOpenTraffic: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenCommunity: () -> Unit,
    onOpenSheruGuide: () -> Unit,
    onOpenProfile: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenHelp: () -> Unit,
    onOpenAbout: () -> Unit,
    onOpenAdmin: () -> Unit,
    onOpenRoutePlanner: () -> Unit = {},
    onOpenLocationSharing: () -> Unit = {},
) {
    val isAdmin by cloudViewModel.isAdmin.collectAsStateWithLifecycle()
    val profileState by cloudViewModel.userProfile.collectAsStateWithLifecycle()
    val profile = (profileState as? UiState.Success)?.data

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(taBackdropBrush()),
    ) {
        TaMapsTopBar(
            title = "TA MAPS Menu",
            subtitle = "By Taha Ali Brothers • Explore Everything",
        )

        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(TaMapsSpacing.md),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                GlassPanel(
                    modifier = Modifier.fillMaxWidth().clickable(onClick = onOpenProfile),
                    borderColor = NeonCardBorder,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        SheruBhaiAvatar(state = SheruState.IDLE, size = 56.dp)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(profile?.fullName ?: "TA MAPS Explorer", style = MaterialTheme.typography.titleMedium, color = taPrimaryTextColor())
                            Text(profile?.email ?: "Signed in with Google", style = MaterialTheme.typography.bodySmall, color = taSecondaryTextColor())
                        }
                        TaMapsBadge(text = profile?.homeProvince ?: "Pakistan", color = GoldAccent)
                    }
                }

                MoreMenuItem("Multi-Stop Route Planner", "Fastest/shortest routes, waypoints & shortcuts", Icons.Default.AltRoute, NeonBlue, onOpenRoutePlanner, "more_route_planner")
                MoreMenuItem("Location Sharing, SOS & Parking", "Trusted contacts, parked car & Pakistan SOS", Icons.Default.ShareLocation, ErrorRed, onOpenLocationSharing, "more_location_sharing")
                MoreMenuItem("Sheru Guidance", "Step-by-step feature guides for TA MAPS", Icons.AutoMirrored.Filled.HelpOutline, GoldAccent, onOpenSheruGuide, "more_sheru_guidance")
                MoreMenuItem("Offline Maps", "Download Pakistani cities & provinces", Icons.Default.CloudDownload, NeonBlue, onOpenOfflineMaps, "more_offline_maps")
                MoreMenuItem("Map Manager", "Manage storage & downloaded packages", Icons.Default.Storage, ElectricBlue, onOpenMapManager, "more_map_manager")
                MoreMenuItem("Weather Forecast", "Live Open-Meteo conditions & cache", Icons.Default.WbSunny, GoldAccent, onOpenWeather, "more_weather")
                MoreMenuItem("Traffic & Road Reports", "Community road updates & closures", Icons.Default.Traffic, WarningAmber, onOpenTraffic, "more_traffic")
                MoreMenuItem("Satellite View", "High-resolution aerial imagery", Icons.Default.SatelliteAlt, NeonBlue, onOpenSatellite, "more_satellite")
                MoreMenuItem("3D Map View", "3D buildings, tilt & rotation controls", Icons.Default.ViewInAr, GoldAccent, onOpen3D, "more_3d")
                MoreMenuItem("Location History", "Manage recorded searches & trips", Icons.Default.History, NeonBlue, onOpenHistory, "more_history")
                MoreMenuItem("Community Contributions", "Add missing places or suggest updates", Icons.Default.AddLocationAlt, SuccessGreen, onOpenCommunity, "more_community")
                MoreMenuItem("Settings", "Theme, voice volume, units, GPS & offline", Icons.Default.Settings, taPrimaryTextColor(), onOpenSettings, "more_settings")
                MoreMenuItem("Help & Support", "Tutorials, FAQ & report a problem", Icons.AutoMirrored.Filled.HelpOutline, NeonBlue, onOpenHelp, "more_help")
                MoreMenuItem("About TA MAPS", "Taha Ali Brothers & map attributions", Icons.Default.Info, GoldAccent, onOpenAbout, "more_about")

                if (isAdmin) {
                    MoreMenuItem("Admin Dashboard", "Server-protected platform administration", Icons.Default.AdminPanelSettings, GoldAccent, onOpenAdmin, "more_admin")
                }
            }
        }
    }
}

@Composable
private fun MoreMenuItem(
    title: String,
    subtitle: String,
    icon: ImageVector,
    tint: androidx.compose.ui.graphics.Color,
    onClick: () -> Unit,
    tag: String,
) {
    GlassPanel(
        modifier = Modifier
            .fillMaxWidth()
            .testTag(tag)
            .clickable(onClick = onClick),
        borderColor = NeonCardBorder.copy(alpha = 0.45f),
        contentPadding = 12.dp,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(
                modifier = Modifier.size(42.dp).clip(CircleShape).background(tint.copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(22.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall, color = taPrimaryTextColor())
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = taSecondaryTextColor())
            }
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = taSecondaryTextColor())
        }
    }
}

@Composable
fun UserProfileScreen(
    appViewModel: AppViewModel,
    cloudViewModel: CloudUserViewModel,
    onBack: () -> Unit,
    onOpenAdmin: () -> Unit,
    onOpenSheruGuide: () -> Unit,
    onSignedOut: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val profileState by cloudViewModel.userProfile.collectAsStateWithLifecycle()
    val savedState by cloudViewModel.savedPlaces.collectAsStateWithLifecycle()
    val historyState by cloudViewModel.locationHistory.collectAsStateWithLifecycle()
    val offlinePacks by appViewModel.offlinePackages.collectAsStateWithLifecycle()
    val isAdmin by cloudViewModel.isAdmin.collectAsStateWithLifecycle()

    val profile = (profileState as? UiState.Success)?.data
    val savedCount = (savedState as? UiState.Success)?.data?.size ?: 0
    val historyCount = (historyState as? UiState.Success)?.data?.size ?: 0
    val downloadedCount = offlinePacks.count { it.status == DownloadStatus.COMPLETED.name }

    var showEditDialog by remember { mutableStateOf(false) }
    var showSignOutDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var showGuidanceSheet by remember { mutableStateOf(false) }
    var editName by remember(profile?.fullName) { mutableStateOf(profile?.fullName ?: "") }
    var editProvince by remember(profile?.homeProvince) { mutableStateOf(profile?.homeProvince ?: "Punjab") }

    val guidance = remember { appViewModel.getContextualGuidance("UserProfile") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(TaMapsGradients.navyBackdrop),
    ) {
        TaMapsTopBar(
            title = "My Profile",
            subtitle = "Account & synced TA MAPS explorer stats",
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
                GlassPanel(modifier = Modifier.fillMaxWidth(), borderColor = NeonCardBorder) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        SheruBhaiAvatar(state = SheruState.CELEBRATING, size = 82.dp)
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = profile?.fullName ?: "TA MAPS Explorer",
                            style = MaterialTheme.typography.headlineSmall,
                            color = TextWhite,
                            textAlign = TextAlign.Center,
                        )
                        Text(
                            text = profile?.email ?: "",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                        )
                        Spacer(Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            TaMapsBadge(text = profile?.homeProvince ?: "Pakistan", color = NeonBlue)
                            if (isAdmin) {
                                TaMapsBadge(text = "Verified Admin", color = GoldAccent)
                            }
                        }
                        Spacer(Modifier.height(16.dp))
                        // 3 Equal-Width Stat Pillars matching mockup
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            ProfileStatColumn("$savedCount", "Saved", Modifier.weight(1f))
                            ProfileStatColumn("$downloadedCount", "Offline Maps", Modifier.weight(1f))
                            ProfileStatColumn("$historyCount", "History", Modifier.weight(1f))
                        }
                        Spacer(Modifier.height(16.dp))
                        TaMapsGoldButton(
                            text = "Edit Profile",
                            icon = Icons.Default.Edit,
                            onClick = { showEditDialog = true },
                            modifier = Modifier.fillMaxWidth().testTag("profile_edit_button"),
                        )
                    }
                }

                if (isAdmin) {
                    TaMapsPrimaryButton(
                        text = "Open Admin Dashboard",
                        icon = Icons.Default.AdminPanelSettings,
                        onClick = onOpenAdmin,
                        modifier = Modifier.fillMaxWidth().testTag("profile_admin_button"),
                    )
                }

                TaMapsSecondaryButton(
                    text = "Sign Out",
                    icon = Icons.AutoMirrored.Filled.Logout,
                    onClick = { showSignOutDialog = true },
                    modifier = Modifier.fillMaxWidth().testTag("profile_signout_button"),
                )

                TaMapsDangerButton(
                    text = "Delete Account Data",
                    icon = Icons.Default.DeleteForever,
                    onClick = { showDeleteDialog = true },
                    modifier = Modifier.fillMaxWidth().testTag("profile_delete_data_button"),
                )

                // Scenic Brand Footer matching Profile screenshot
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(74.dp)
                        .clip(RoundedCornerShape(TaMapsRadii.large)),
                    contentAlignment = Alignment.Center,
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_pakistan_hero),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize().alpha(0.42f),
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Brush.verticalGradient(listOf(DeepNavy.copy(alpha = 0.45f), DeepNavy.copy(alpha = 0.85f))))
                    )
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("TA MAPS", style = MaterialTheme.typography.titleMedium, color = GoldAccent, fontWeight = FontWeight.Bold)
                        Text("Explore More. Discover Everything.", style = MaterialTheme.typography.labelSmall, color = TextWhite)
                    }
                }
            }
        }
    }

    if (showEditDialog) {
        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            containerColor = MidnightBlue,
            titleContentColor = GoldAccent,
            textContentColor = TextSecondary,
            title = { Text("Edit Profile") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = editName,
                        onValueChange = { editName = it },
                        label = { Text("Full Name") },
                        singleLine = true,
                        colors = taTextFieldColors(),
                    )
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        PakistanProvince.entries.filter { it != PakistanProvince.ALL }.forEach { prov ->
                            FilterChip(
                                selected = editProvince == prov.displayName,
                                onClick = { editProvince = prov.displayName },
                                label = { Text(prov.displayName, style = MaterialTheme.typography.labelSmall) },
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    cloudViewModel.updateProfile(fullName = editName, homeProvince = editProvince)
                    showEditDialog = false
                }) {
                    Text("Save", color = GoldAccent)
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditDialog = false }) {
                    Text("Cancel", color = TextSecondary)
                }
            },
        )
    }

    if (showSignOutDialog) {
        AlertDialog(
            onDismissRequest = { showSignOutDialog = false },
            containerColor = MidnightBlue,
            titleContentColor = GoldAccent,
            textContentColor = TextWhite,
            title = { Text("Sign Out?") },
            text = { Text("Your downloaded offline maps stay on this device. Sign back in anytime with Google.") },
            confirmButton = {
                TextButton(onClick = {
                    showSignOutDialog = false
                    signOutUser(credentialManager, scope) {
                        onSignedOut()
                    }
                }) {
                    Text("Sign Out", color = ErrorRed)
                }
            },
            dismissButton = {
                TextButton(onClick = { showSignOutDialog = false }) {
                    Text("Cancel", color = TextSecondary)
                }
            },
        )
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            containerColor = MidnightBlue,
            titleContentColor = ErrorRed,
            textContentColor = TextSecondary,
            title = { Text("Delete Account Data?") },
            text = { Text("This permanently deletes your TA MAPS cloud profile, saved places, and location history, then signs you out.") },
            confirmButton = {
                TextButton(onClick = {
                    showDeleteDialog = false
                    cloudViewModel.deleteAccountData {
                        signOutUser(credentialManager, scope) {
                            onSignedOut()
                        }
                    }
                }) {
                    Text("Delete & Sign Out", color = ErrorRed)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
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
private fun ProfileStatColumn(value: String, label: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = DeepNavy.copy(alpha = 0.72f),
        border = BorderStroke(1.dp, NeonCardBorder.copy(alpha = 0.45f)),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(value, style = MaterialTheme.typography.headlineSmall, color = GoldAccent, fontWeight = FontWeight.Bold)
            Text(label, style = MaterialTheme.typography.labelSmall, color = TextSecondary, textAlign = TextAlign.Center, maxLines = 1)
        }
    }
}

private enum class SettingsPickerDialog {
    NONE, THEME_MODE, MAP_TYPE, VOICE_LANGUAGE, UNITS, SPEED_UNITS, DOWNLOAD_QUALITY
}

@Composable
fun SettingsScreen(
    appViewModel: AppViewModel,
    cloudViewModel: CloudUserViewModel,
    onBack: () -> Unit,
    onOpenAbout: () -> Unit,
    onOpenSheruGuide: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    val settings by appViewModel.settings.collectAsStateWithLifecycle()
    var showGuidanceSheet by remember { mutableStateOf(false) }
    var activePicker by remember { mutableStateOf(SettingsPickerDialog.NONE) }

    val guidance = remember { appViewModel.getContextualGuidance("Settings") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(taBackdropBrush()),
    ) {
        TaMapsTopBar(
            title = "Settings",
            subtitle = "Theme, map, voice, GPS, offline & accessibility preferences",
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
                GlassPanel(modifier = Modifier.fillMaxWidth(), borderColor = NeonCardBorder) {
                    Text("Appearance & Map Settings", style = MaterialTheme.typography.titleMedium, color = GoldAccent)
                    Spacer(Modifier.height(6.dp))
                    SettingsPickerRow(
                        title = "App Theme Mode",
                        currentValue = when (settings.themeMode) {
                            "light" -> "Light Mode"
                            "auto" -> "Auto Night"
                            else -> "Dark Midnight"
                        },
                        onClick = { activePicker = SettingsPickerDialog.THEME_MODE },
                    )
                    SettingsPickerRow(
                        title = "Map Type",
                        currentValue = settings.mapType.label,
                        onClick = { activePicker = SettingsPickerDialog.MAP_TYPE },
                    )
                    SettingsToggleRow("Dark Map Styling", "Deep navy vector street map appearance", settings.darkMapAppearance) {
                        scope.launch { appViewModel.prefsStore.setDarkMapAppearance(it) }
                    }
                    SettingsToggleRow("3D Buildings", "Extrude city landmarks in 3D view", settings.buildings3DEnabled) {
                        scope.launch { appViewModel.prefsStore.setBuildings3DEnabled(it) }
                    }
                    SettingsToggleRow("Map Rotation", "Allow compass & heading map rotation", settings.mapRotationEnabled) {
                        scope.launch { appViewModel.prefsStore.setMapRotationEnabled(it) }
                    }
                    SettingsToggleRow("Map Tilt", "Enable perspective pitch during navigation", settings.mapTiltEnabled) {
                        scope.launch { appViewModel.prefsStore.setMapTiltEnabled(it) }
                    }
                }

                GlassPanel(modifier = Modifier.fillMaxWidth(), borderColor = NeonCardBorder) {
                    Text("Navigation, Voice & Alerts", style = MaterialTheme.typography.titleMedium, color = GoldAccent)
                    Spacer(Modifier.height(6.dp))
                    SettingsPickerRow(
                        title = "Voice Guidance Language",
                        currentValue = if (settings.voiceLanguage == "ur") "Urdu (اردو)" else "English",
                        onClick = { activePicker = SettingsPickerDialog.VOICE_LANGUAGE },
                    )
                    SettingsPickerRow(
                        title = "Distance Units",
                        currentValue = if (settings.units == "imperial") "Imperial (mi / ft)" else "Metric (km / m)",
                        onClick = { activePicker = SettingsPickerDialog.UNITS },
                    )
                    SettingsPickerRow(
                        title = "Speedometer Units",
                        currentValue = if (settings.speedUnits == "mph") "mph" else "km/h",
                        onClick = { activePicker = SettingsPickerDialog.SPEED_UNITS },
                    )
                    SettingsToggleRow("Voice Guidance", "Speak turn instructions aloud", settings.voiceGuidanceEnabled) {
                        scope.launch { appViewModel.prefsStore.setVoiceGuidanceEnabled(it) }
                    }
                    Text("Voice Volume: ${(settings.voiceVolume * 100).toInt()}%", style = MaterialTheme.typography.labelMedium, color = NeonBlue)
                    Slider(
                        value = settings.voiceVolume,
                        onValueChange = { vol -> scope.launch { appViewModel.prefsStore.setVoiceVolume(vol) } },
                        valueRange = 0f..1f,
                        colors = SliderDefaults.colors(thumbColor = GoldAccent, activeTrackColor = ElectricBlue),
                    )
                    SettingsToggleRow("Warning Buzzer Alerts", "Play short audible tone when off-route", settings.buzzerAlertsEnabled) {
                        scope.launch { appViewModel.prefsStore.setBuzzerAlertsEnabled(it) }
                    }
                    SettingsToggleRow("Shortcut Notifications", "Single blue-tick alert on verified shortcuts", settings.shortcutNotificationsEnabled) {
                        scope.launch { appViewModel.prefsStore.setShortcutNotificationsEnabled(it) }
                    }
                    SettingsToggleRow("10-Minute Path Confirmation", "Confirm every 10 min when staying on route", settings.correctRouteReminderEnabled) {
                        scope.launch { appViewModel.prefsStore.setCorrectRouteReminderEnabled(it) }
                    }
                    SettingsToggleRow("Auto-Reroute", "Recalculate automatically when off route", settings.autoRerouteEnabled) {
                        scope.launch { appViewModel.prefsStore.setAutoRerouteEnabled(it) }
                    }
                }

                GlassPanel(modifier = Modifier.fillMaxWidth(), borderColor = NeonCardBorder) {
                    Text("GPS & Compass Precision", style = MaterialTheme.typography.titleMedium, color = GoldAccent)
                    Spacer(Modifier.height(6.dp))
                    SettingsToggleRow("High-Accuracy GPS", "Faster satellite updates (uses more battery)", settings.highAccuracyGps) {
                        scope.launch { appViewModel.prefsStore.setHighAccuracyGps(it) }
                        appViewModel.restartGpsObserver(it)
                    }
                    SettingsToggleRow("Compass Heading Follow", "Rotate map with your live travel heading", settings.compassFollowHeading) {
                        scope.launch { appViewModel.prefsStore.setCompassFollowHeading(it) }
                    }
                }

                GlassPanel(modifier = Modifier.fillMaxWidth(), borderColor = NeonCardBorder) {
                    Text("Offline & Downloads", style = MaterialTheme.typography.titleMedium, color = GoldAccent)
                    Spacer(Modifier.height(6.dp))
                    SettingsPickerRow(
                        title = "Download Quality",
                        currentValue = settings.downloadQuality.label,
                        onClick = { activePicker = SettingsPickerDialog.DOWNLOAD_QUALITY },
                    )
                    SettingsToggleRow("Offline Mode Only", "Use only downloaded maps & local gazetteer", settings.offlineModeOnly) {
                        scope.launch { appViewModel.prefsStore.setOfflineModeOnly(it) }
                    }
                    SettingsToggleRow("Notifications", "Download, traffic & navigation status alerts", settings.notificationsEnabled) {
                        scope.launch { appViewModel.prefsStore.setNotificationsEnabled(it) }
                    }
                }

                GlassPanel(modifier = Modifier.fillMaxWidth(), borderColor = NeonCardBorder) {
                    Text("Sheru Guidance & Accessibility", style = MaterialTheme.typography.titleMedium, color = GoldAccent)
                    Spacer(Modifier.height(6.dp))
                    SettingsToggleRow("First-Time Screen Tips", "Show helpful Sheru Guidance tips on new screens", settings.guidanceAutoShowEnabled) {
                        appViewModel.setGuidanceAutoShow(it)
                    }
                    SettingsToggleRow("Location History Recording", "Record searched and navigated places", settings.historyRecordingEnabled) {
                        scope.launch { appViewModel.prefsStore.setHistoryRecordingEnabled(it) }
                        cloudViewModel.updateProfile(historyRecordingEnabled = it)
                    }
                    SettingsToggleRow("High Contrast Mode", "Increase border & label contrast", settings.highContrastMode) {
                        scope.launch { appViewModel.prefsStore.setHighContrastMode(it) }
                    }
                    SettingsToggleRow("Reduce Motion", "Minimize transitions and screen motion", settings.reduceMotion) {
                        scope.launch { appViewModel.prefsStore.setReduceMotion(it) }
                    }
                    Spacer(Modifier.height(8.dp))
                    TaMapsSecondaryButton(
                        text = "Reset Dismissed Guidance Tips",
                        onClick = { appViewModel.resetGuidanceTips() },
                        modifier = Modifier.fillMaxWidth().testTag("settings_reset_guidance_button"),
                    )
                }

                TaMapsPrimaryButton(
                    text = "About TA MAPS",
                    icon = Icons.Default.Info,
                    onClick = onOpenAbout,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }

    if (activePicker != SettingsPickerDialog.NONE) {
        val title = when (activePicker) {
            SettingsPickerDialog.THEME_MODE -> "Choose App Theme Mode"
            SettingsPickerDialog.MAP_TYPE -> "Choose Default Map Type"
            SettingsPickerDialog.VOICE_LANGUAGE -> "Choose Voice Guidance Language"
            SettingsPickerDialog.UNITS -> "Choose Distance Units"
            SettingsPickerDialog.SPEED_UNITS -> "Choose Speedometer Units"
            SettingsPickerDialog.DOWNLOAD_QUALITY -> "Choose Offline Download Quality"
            else -> ""
        }
        AlertDialog(
            onDismissRequest = { activePicker = SettingsPickerDialog.NONE },
            containerColor = MidnightBlue,
            titleContentColor = GoldAccent,
            textContentColor = TextWhite,
            title = { Text(title) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    when (activePicker) {
                        SettingsPickerDialog.THEME_MODE -> {
                            listOf("dark" to "Dark Midnight (Default)", "light" to "Light Mode", "auto" to "Auto Night (Follow System)").forEach { (key, label) ->
                                PickerOptionItem(label, settings.themeMode == key) {
                                    scope.launch { appViewModel.prefsStore.setThemeMode(key) }
                                    activePicker = SettingsPickerDialog.NONE
                                }
                            }
                        }
                        SettingsPickerDialog.MAP_TYPE -> {
                            MapLayerMode.entries.forEach { mode ->
                                PickerOptionItem(
                                    label = "${mode.label} — ${mode.subtitle}",
                                    selected = settings.mapType == mode,
                                    onClick = {
                                        appViewModel.setMapLayer(mode)
                                        cloudViewModel.updateProfile(preferredMapType = mode.key)
                                        activePicker = SettingsPickerDialog.NONE
                                    },
                                )
                            }
                        }
                        SettingsPickerDialog.VOICE_LANGUAGE -> {
                            PickerOptionItem("English", settings.voiceLanguage == "en") {
                                scope.launch { appViewModel.prefsStore.setVoiceLanguage("en") }
                                cloudViewModel.updateProfile(voiceLanguage = "en")
                                activePicker = SettingsPickerDialog.NONE
                            }
                            PickerOptionItem("Urdu (اردو)", settings.voiceLanguage == "ur") {
                                scope.launch { appViewModel.prefsStore.setVoiceLanguage("ur") }
                                cloudViewModel.updateProfile(voiceLanguage = "ur")
                                activePicker = SettingsPickerDialog.NONE
                            }
                        }
                        SettingsPickerDialog.UNITS -> {
                            PickerOptionItem("Metric (Kilometres & Metres)", settings.units == "metric") {
                                scope.launch { appViewModel.prefsStore.setUnits("metric") }
                                cloudViewModel.updateProfile(units = "metric")
                                activePicker = SettingsPickerDialog.NONE
                            }
                            PickerOptionItem("Imperial (Miles & Feet)", settings.units == "imperial") {
                                scope.launch { appViewModel.prefsStore.setUnits("imperial") }
                                cloudViewModel.updateProfile(units = "imperial")
                                activePicker = SettingsPickerDialog.NONE
                            }
                        }
                        SettingsPickerDialog.SPEED_UNITS -> {
                            PickerOptionItem("Kilometres per hour (km/h)", settings.speedUnits == "kmh") {
                                scope.launch { appViewModel.prefsStore.setSpeedUnits("kmh") }
                                activePicker = SettingsPickerDialog.NONE
                            }
                            PickerOptionItem("Miles per hour (mph)", settings.speedUnits == "mph") {
                                scope.launch { appViewModel.prefsStore.setSpeedUnits("mph") }
                                activePicker = SettingsPickerDialog.NONE
                            }
                        }
                        SettingsPickerDialog.DOWNLOAD_QUALITY -> {
                            DownloadQuality.entries.forEach { q ->
                                PickerOptionItem(q.label, settings.downloadQuality == q) {
                                    scope.launch { appViewModel.prefsStore.setDownloadQuality(q) }
                                    activePicker = SettingsPickerDialog.NONE
                                }
                            }
                        }
                        else -> Unit
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { activePicker = SettingsPickerDialog.NONE }) {
                    Text("Close", color = GoldAccent)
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
private fun PickerOptionItem(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 48.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        color = if (selected) ElectricBlue.copy(alpha = 0.25f) else DeepNavy,
        border = BorderStroke(1.dp, if (selected) GoldAccent else NeonCardBorder.copy(alpha = 0.3f)),
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(label, style = MaterialTheme.typography.bodyMedium, color = TextWhite, modifier = Modifier.weight(1f))
            if (selected) {
                Icon(Icons.Default.CheckCircle, contentDescription = "Selected", tint = GoldAccent)
            }
        }
    }
}

@Composable
private fun SettingsPickerRow(
    title: String,
    currentValue: String,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 48.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(title, style = MaterialTheme.typography.titleSmall, color = taPrimaryTextColor(), modifier = Modifier.weight(1f))
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(currentValue, style = MaterialTheme.typography.bodyMedium, color = NeonBlue, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = taSecondaryTextColor())
        }
    }
}

@Composable
private fun SettingsToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = taPrimaryTextColor())
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = taSecondaryTextColor())
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(checkedThumbColor = DeepNavy, checkedTrackColor = GoldAccent),
        )
    }
}
