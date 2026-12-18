package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddAlert
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.LocationCity
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Traffic
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.model.MapLayerMode
import com.example.data.model.PakistanProvince
import com.example.data.model.RoadReport
import com.example.data.model.UiState
import com.example.data.model.WeatherDayForecast
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ErrorStateCard
import com.example.ui.components.GlassPanel
import com.example.ui.components.OfflineStatusBanner
import com.example.ui.components.SheruGuidanceIconButton
import com.example.ui.components.SheruGuidanceModalSheet
import com.example.ui.components.SheruGuidanceSpeechCard
import com.example.ui.components.TaMapsBadge
import com.example.ui.components.TaMapsGoldButton
import com.example.ui.components.TaMapsLibreMapView
import com.example.ui.components.TaMapsTopBar
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ErrorRed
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
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun WeatherScreen(
    appViewModel: AppViewModel,
    onBack: () -> Unit,
    onOpenSheruGuide: () -> Unit,
) {
    val weather by appViewModel.weatherState.collectAsStateWithLifecycle()
    val isLoading by appViewModel.isLoadingWeather.collectAsStateWithLifecycle()
    val error by appViewModel.weatherError.collectAsStateWithLifecycle()
    val gps by appViewModel.gpsReading.collectAsStateWithLifecycle()
    var showCityPicker by remember { mutableStateOf(false) }
    var selectedForecastDay by remember { mutableStateOf<WeatherDayForecast?>(null) }
    var showGuidanceSheet by remember { mutableStateOf(false) }

    val guidance = remember { appViewModel.getContextualGuidance("Weather") }

    val cities = remember {
        listOf(
            "Islamabad" to (33.6844 to 73.0479),
            "Lahore" to (31.5204 to 74.3587),
            "Karachi" to (24.8607 to 67.0011),
            "Peshawar" to (34.0151 to 71.5249),
            "Quetta" to (30.1798 to 66.9750),
            "Hunza" to (36.3167 to 74.6500),
            "Skardu" to (35.2971 to 75.6333),
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(TaMapsGradients.navyBackdrop),
    ) {
        TaMapsTopBar(
            title = "Weather Forecast",
            subtitle = "Open-Meteo live conditions & offline cache",
            onBack = onBack,
            actions = {
                IconButton(onClick = { showCityPicker = true }) {
                    Icon(Icons.Default.LocationCity, contentDescription = "Choose city", tint = GoldAccent)
                }
                IconButton(
                    onClick = { appViewModel.fetchWeather(gps.latitude, gps.longitude, "Current Area") },
                    modifier = Modifier.testTag("weather_refresh_button"),
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = "Refresh weather", tint = NeonBlue)
                }
                SheruGuidanceIconButton(onClick = { showGuidanceSheet = true })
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
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    cities.forEach { (city, coords) ->
                        FilterChip(
                            selected = weather?.locationName == city,
                            onClick = { appViewModel.fetchWeather(coords.first, coords.second, city) },
                            label = { Text(city) },
                        )
                    }
                }

                if (isLoading) {
                    Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = GoldAccent)
                    }
                } else if (error != null && weather == null) {
                    ErrorStateCard(
                        message = error!!,
                        onRetry = { appViewModel.fetchWeather(gps.latitude, gps.longitude, "Islamabad") },
                    )
                } else {
                    weather?.let { data ->
                        val updatedStr = SimpleDateFormat("MMM d, HH:mm", Locale.US).format(Date(data.lastUpdatedMillis))
                        if (data.isCachedOffline) {
                            OfflineStatusBanner(
                                message = "Cached Offline Weather • Last updated $updatedStr"
                            )
                        }

                        // Scenic Weather Hero Card matching mockup!
                        Surface(
                            shape = RoundedCornerShape(TaMapsRadii.large),
                            border = BorderStroke(1.3.dp, NeonCardBorder),
                            shadowElevation = 10.dp,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(TaMapsGradients.weatherBackdrop),
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.img_pakistan_hero),
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.matchParentSize().alpha(0.18f),
                                )
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(18.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(TaMapsRadii.pill),
                                        color = DeepNavy.copy(alpha = 0.65f),
                                        border = BorderStroke(1.dp, NeonBlue.copy(alpha = 0.5f)),
                                        modifier = Modifier.clickable { showCityPicker = true },
                                    ) {
                                        Text(
                                            text = "${data.locationName}, Pakistan  ▾",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = TextWhite,
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                                        )
                                    }
                                    Spacer(Modifier.height(12.dp))
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                                    ) {
                                        Icon(
                                            imageVector = if (data.weatherCode <= 2) Icons.Default.WbSunny else Icons.Default.Cloud,
                                            contentDescription = data.conditionLabel,
                                            tint = GoldAccent,
                                            modifier = Modifier.size(60.dp),
                                        )
                                        Column {
                                            Text(
                                                text = "${data.temperatureC.toInt()}°C",
                                                style = MaterialTheme.typography.displayLarge,
                                                color = TextWhite,
                                                fontWeight = FontWeight.Bold,
                                            )
                                            Text(
                                                text = data.conditionLabel,
                                                style = MaterialTheme.typography.titleMedium,
                                                color = GoldAccent,
                                            )
                                        }
                                    }
                                    Spacer(Modifier.height(14.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        WeatherMetricTile(
                                            icon = Icons.Default.WaterDrop,
                                            label = "Humidity",
                                            value = "${data.humidityPercent}%",
                                            tint = NeonBlue,
                                            modifier = Modifier.weight(1f),
                                        )
                                        WeatherMetricTile(
                                            icon = Icons.Default.Air,
                                            label = "Wind",
                                            value = "${data.windSpeedKmh.toInt()} km/h",
                                            tint = GoldAccent,
                                            modifier = Modifier.weight(1f),
                                        )
                                        WeatherMetricTile(
                                            icon = Icons.Default.Refresh,
                                            label = "Updated",
                                            value = updatedStr.substringAfter(", "),
                                            tint = SuccessGreen,
                                            modifier = Modifier.weight(1f),
                                        )
                                    }
                                }
                            }
                        }

                        if (data.forecast.isNotEmpty()) {
                            Text("5-Day Forecast (Tap a day for details)", style = MaterialTheme.typography.titleMedium, color = GoldAccent)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                data.forecast.take(5).forEach { day ->
                                    Surface(
                                        modifier = Modifier
                                            .weight(1f)
                                            .defaultMinSize(minHeight = 114.dp)
                                            .clickable { selectedForecastDay = day },
                                        shape = RoundedCornerShape(16.dp),
                                        color = MidnightBlue,
                                        border = BorderStroke(1.dp, NeonCardBorder.copy(alpha = 0.6f)),
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 10.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.SpaceBetween,
                                        ) {
                                            Text(
                                                text = day.dateLabel.take(6),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = NeonBlue,
                                                maxLines = 1,
                                            )
                                            Icon(
                                                imageVector = if (day.weatherCode <= 2) Icons.Default.WbSunny else Icons.Default.Cloud,
                                                contentDescription = day.condition,
                                                tint = GoldAccent,
                                                modifier = Modifier.size(22.dp),
                                            )
                                            Text(
                                                text = "${day.maxTempC.toInt()}°",
                                                style = MaterialTheme.typography.titleSmall,
                                                color = TextWhite,
                                                fontWeight = FontWeight.Bold,
                                            )
                                            Text(
                                                text = "${day.minTempC.toInt()}°",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = TextSecondary,
                                            )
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

    if (showCityPicker) {
        AlertDialog(
            onDismissRequest = { showCityPicker = false },
            containerColor = MidnightBlue,
            titleContentColor = GoldAccent,
            textContentColor = TextWhite,
            title = { Text("Select Pakistan City") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Surface(
                        modifier = Modifier.fillMaxWidth().clickable {
                            appViewModel.fetchWeather(gps.latitude, gps.longitude, "Current Area")
                            showCityPicker = false
                        },
                        shape = RoundedCornerShape(12.dp),
                        color = ElectricBlue.copy(alpha = 0.25f),
                    ) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.MyLocation, contentDescription = null, tint = GoldAccent)
                            Spacer(Modifier.width(10.dp))
                            Text("Use Current GPS Location", color = TextWhite)
                        }
                    }
                    cities.forEach { (city, coords) ->
                        Surface(
                            modifier = Modifier.fillMaxWidth().clickable {
                                appViewModel.fetchWeather(coords.first, coords.second, city)
                                showCityPicker = false
                            },
                            shape = RoundedCornerShape(12.dp),
                            color = DeepNavy,
                        ) {
                            Text(city, color = TextWhite, modifier = Modifier.padding(12.dp))
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showCityPicker = false }) {
                    Text("Close", color = GoldAccent)
                }
            },
        )
    }

    selectedForecastDay?.let { day ->
        AlertDialog(
            onDismissRequest = { selectedForecastDay = null },
            containerColor = MidnightBlue,
            titleContentColor = GoldAccent,
            textContentColor = TextWhite,
            title = { Text("${day.dateLabel} Forecast") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Condition: ${day.condition}", color = NeonBlue)
                    Text("High: ${day.maxTempC.toInt()}°C", color = GoldAccent)
                    Text("Low: ${day.minTempC.toInt()}°C", color = TextSecondary)
                }
            },
            confirmButton = {
                TextButton(onClick = { selectedForecastDay = null }) {
                    Text("OK", color = GoldAccent)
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
private fun WeatherMetricTile(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
    tint: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = DeepNavy.copy(alpha = 0.72f),
        border = BorderStroke(1.dp, GlassBorder),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(18.dp))
            Spacer(Modifier.height(4.dp))
            Text(value, style = MaterialTheme.typography.labelLarge, color = TextWhite, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(label, style = MaterialTheme.typography.labelSmall, color = TextSecondary, textAlign = TextAlign.Center, maxLines = 1)
        }
    }
}

@Composable
fun TrafficScreen(
    appViewModel: AppViewModel,
    cloudViewModel: CloudUserViewModel,
    onBack: () -> Unit,
    onOpenSheruGuide: () -> Unit,
) {
    val reportsState by cloudViewModel.roadReports.collectAsStateWithLifecycle()
    val camera by appViewModel.mapCamera.collectAsStateWithLifecycle()
    val gps by appViewModel.gpsReading.collectAsStateWithLifecycle()
    val settings by appViewModel.settings.collectAsStateWithLifecycle()
    val dismissedScreens by appViewModel.sessionDismissedScreens.collectAsStateWithLifecycle()

    var showReportDialog by remember { mutableStateOf(false) }
    var selectedIncident by remember { mutableStateOf<RoadReport?>(null) }
    var showGuidanceSheet by remember { mutableStateOf(false) }
    var title by remember { mutableStateOf("") }
    var roadName by remember { mutableStateOf("") }
    var city by remember { mutableStateOf("") }
    var province by remember { mutableStateOf(PakistanProvince.PUNJAB.displayName) }
    var severity by remember { mutableStateOf("moderate") }
    var description by remember { mutableStateOf("") }

    val reports = (reportsState as? UiState.Success<List<RoadReport>>)?.data ?: emptyList()
    val showAutoGuidance = appViewModel.shouldAutoShowGuidance("Traffic", settings, dismissedScreens)
    val guidance = remember { appViewModel.getContextualGuidance("Traffic") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(TaMapsGradients.navyBackdrop),
    ) {
        TaMapsTopBar(
            title = "Traffic & Road Conditions",
            subtitle = "Community & admin verified reports across Pakistan",
            onBack = onBack,
            actions = { SheruGuidanceIconButton(onClick = { showGuidanceSheet = true }) },
        )

        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp)
                    .windowInsetsPadding(WindowInsets.navigationBars),
                contentPadding = PaddingValues(TaMapsSpacing.md),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (showAutoGuidance) {
                    item {
                        SheruGuidanceSpeechCard(
                            guidance = guidance,
                            onMoreHelp = {
                                appViewModel.dismissGuidance("Traffic")
                                showGuidanceSheet = true
                            },
                            onDismiss = { appViewModel.dismissGuidance("Traffic") },
                        )
                    }
                }

                item {
                    val activeCount = reports.count { it.active }
                    GlassPanel(
                        modifier = Modifier.fillMaxWidth(),
                        borderColor = if (activeCount == 0) SuccessGreen.copy(alpha = 0.6f) else NeonCardBorder,
                        contentPadding = 12.dp,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background((if (activeCount == 0) SuccessGreen else WarningAmber).copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = if (activeCount == 0) Icons.Default.CheckCircle else Icons.Default.Traffic,
                                    contentDescription = null,
                                    tint = if (activeCount == 0) SuccessGreen else WarningAmber,
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (activeCount == 0) "No Major Road Incidents" else "$activeCount Active Road Reports",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = TextWhite,
                                )
                                Text(
                                    text = "Source Status: Community & Admin Road Feed (Commercial sensor live feed requires external traffic key).",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary,
                                )
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                        ) {
                            TaMapsBadge(text = "Smooth", color = SuccessGreen)
                            TaMapsBadge(text = "Moderate", color = WarningAmber)
                            TaMapsBadge(text = "Heavy / Closure", color = ErrorRed)
                        }
                    }
                }

                item {
                    TaMapsLibreMapView(
                        cameraState = camera,
                        layerMode = MapLayerMode.STANDARD,
                        darkMapAppearance = settings.darkMapAppearance,
                        gpsLat = gps.latitude,
                        gpsLon = gps.longitude,
                        roadReports = reports,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp)
                            .clip(RoundedCornerShape(TaMapsRadii.large)),
                    )
                }

                item {
                    TaMapsGoldButton(
                        text = "Report Road Condition or Closure",
                        icon = Icons.Default.AddAlert,
                        onClick = { showReportDialog = true },
                        modifier = Modifier.fillMaxWidth().testTag("traffic_report_button"),
                    )
                }

                if (reportsState is UiState.Loading) {
                    item {
                        Box(Modifier.fillMaxWidth().padding(18.dp), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = GoldAccent)
                        }
                    }
                } else if (reportsState is UiState.Error) {
                    item {
                        ErrorStateCard(message = (reportsState as UiState.Error).message)
                    }
                } else if (reports.isEmpty()) {
                    item {
                        EmptyStateCard(
                            icon = Icons.Default.Traffic,
                            title = "No Active Road Incidents",
                            message = "All reported corridors are clear. Tap above to submit a road closure or congestion update.",
                        )
                    }
                } else {
                    items(reports, key = { it.id }) { report ->
                        val color = when (report.severity) {
                            "smooth" -> SuccessGreen
                            "heavy", "closure" -> ErrorRed
                            else -> WarningAmber
                        }
                        GlassPanel(
                            modifier = Modifier.fillMaxWidth().clickable {
                                selectedIncident = report
                            },
                            borderColor = color.copy(alpha = 0.55f),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                    Text(report.title.ifBlank { report.roadName }, style = MaterialTheme.typography.titleMedium, color = TextWhite)
                                    Text("${report.roadName} • ${report.city}, ${report.province}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                }
                                TaMapsBadge(
                                    text = if (!report.active) "Cleared" else report.severity.uppercase(),
                                    color = if (!report.active) TextSecondary else color,
                                )
                            }
                            if (report.description.isNotBlank()) {
                                Spacer(Modifier.height(6.dp))
                                Text(report.description, style = MaterialTheme.typography.bodySmall, color = TextWhite)
                            }
                        }
                    }
                }
            }
        }
    }

    selectedIncident?.let { report ->
        AlertDialog(
            onDismissRequest = { selectedIncident = null },
            containerColor = MidnightBlue,
            titleContentColor = GoldAccent,
            textContentColor = TextWhite,
            title = { Text(report.title.ifBlank { report.roadName }) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("${report.roadName} • ${report.city}, ${report.province}", color = NeonBlue)
                    Text("Severity: ${report.severity.uppercase()}", color = GoldAccent)
                    if (report.description.isNotBlank()) Text(report.description, color = TextSecondary)
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    appViewModel.flyToLocation(report.latitude, report.longitude, 15.0)
                    selectedIncident = null
                }) {
                    Text("Center on Map", color = GoldAccent)
                }
            },
            dismissButton = {
                TextButton(onClick = { selectedIncident = null }) {
                    Text("Close", color = TextSecondary)
                }
            },
        )
    }

    if (showReportDialog) {
        AlertDialog(
            onDismissRequest = { showReportDialog = false },
            containerColor = MidnightBlue,
            titleContentColor = TextWhite,
            textContentColor = TextSecondary,
            title = { Text("Submit Road Condition") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Summary Title") }, singleLine = true, colors = taTextFieldColors())
                    OutlinedTextField(value = roadName, onValueChange = { roadName = it }, label = { Text("Road / Motorway Name") }, singleLine = true, colors = taTextFieldColors())
                    OutlinedTextField(value = city, onValueChange = { city = it }, label = { Text("City / Area") }, singleLine = true, colors = taTextFieldColors())
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
                        listOf("smooth", "moderate", "heavy", "closure").forEach { sev ->
                            FilterChip(selected = severity == sev, onClick = { severity = sev }, label = { Text(sev) })
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
                        PakistanProvince.entries.filter { it != PakistanProvince.ALL }.forEach { prov ->
                            FilterChip(selected = province == prov.displayName, onClick = { province = prov.displayName }, label = { Text(prov.displayName) })
                        }
                    }
                    OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Details") }, colors = taTextFieldColors())
                }
            },
            confirmButton = {
                TextButton(
                    enabled = title.trim().length >= 3 && roadName.trim().length >= 2,
                    onClick = {
                        cloudViewModel.submitRoadReport(
                            title = title,
                            roadName = roadName,
                            city = city.ifBlank { "Islamabad" },
                            province = province,
                            severity = severity,
                            description = description,
                            latitude = camera.latitude,
                            longitude = camera.longitude,
                        )
                        showReportDialog = false
                        title = ""
                        roadName = ""
                        description = ""
                    },
                ) {
                    Text("Publish", color = GoldAccent)
                }
            },
            dismissButton = {
                TextButton(onClick = { showReportDialog = false }) {
                    Text("Cancel", color = TextSecondary)
                }
            },
        )
    }

    if (showGuidanceSheet) {
        SheruGuidanceModalSheet(
            guidance = guidance,
            onDismiss = {
                appViewModel.dismissGuidance("Traffic")
                showGuidanceSheet = false
            },
            onSpeakSummary = { appViewModel.speakMessage(it) },
            onOpenFullGuide = onOpenSheruGuide,
        )
    }
}
