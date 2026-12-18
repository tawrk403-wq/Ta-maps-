package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.AlertDialog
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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.model.SheruState
import com.example.data.model.SupportReport
import com.example.data.model.UiState
import com.example.data.provider.SheruGuidanceRepository
import com.example.ui.components.GlassPanel
import com.example.ui.components.SheruBhaiAvatar
import com.example.ui.components.TaMapsBadge
import com.example.ui.components.TaMapsGoldButton
import com.example.ui.components.TaMapsPrimaryButton
import com.example.ui.components.TaMapsSecondaryButton
import com.example.ui.components.TaMapsTopBar
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.ElectricBlue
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

@Composable
fun SheruGuidanceScreen(
    initialScreenId: String,
    appViewModel: AppViewModel,
    onBack: () -> Unit,
) {
    var selectedScreenId by remember(initialScreenId) { mutableStateOf(initialScreenId) }
    val guidance = remember(selectedScreenId) {
        appViewModel.getContextualGuidance(selectedScreenId)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(TaMapsGradients.navyBackdrop),
    ) {
        TaMapsTopBar(
            title = "Sheru Guidance",
            subtitle = "Contextual instructions for TA MAPS features",
            onBack = onBack,
            actions = {
                IconButton(
                    onClick = { appViewModel.speakMessage("${guidance.headline}. ${guidance.shortSummary}") },
                    modifier = Modifier.testTag("sheru_screen_speak_button"),
                ) {
                    Icon(Icons.Default.VolumeUp, contentDescription = "Read guidance aloud", tint = NeonBlue)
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
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                GlassPanel(
                    modifier = Modifier.fillMaxWidth(),
                    borderColor = GoldAccent.copy(alpha = 0.72f),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        SheruBhaiAvatar(state = guidance.sheruState, size = 80.dp)
                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(16.dp),
                            color = DeepNavy.copy(alpha = 0.85f),
                            border = BorderStroke(1.dp, NeonCardBorder),
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text("Sheru Guidance", style = MaterialTheme.typography.labelLarge, color = GoldAccent)
                                Text(guidance.screenTitle, style = MaterialTheme.typography.titleLarge, color = TextWhite)
                                Spacer(Modifier.height(4.dp))
                                Text(guidance.shortSummary, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            }
                        }
                    }
                }

                Text("Select Screen or Feature", style = MaterialTheme.typography.titleSmall, color = GoldAccent)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    SheruGuidanceRepository.allScreenGuideIds.forEach { (id, title) ->
                        FilterChip(
                            selected = selectedScreenId == id,
                            onClick = { selectedScreenId = id },
                            label = { Text(title, style = MaterialTheme.typography.labelSmall) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ElectricBlue,
                                selectedLabelColor = TextWhite,
                                containerColor = MidnightBlue,
                                labelColor = TextSecondary,
                            ),
                        )
                    }
                }

                Text(guidance.headline, style = MaterialTheme.typography.titleMedium, color = NeonBlue)
                guidance.steps.forEachIndexed { index, step ->
                    GlassPanel(modifier = Modifier.fillMaxWidth(), borderColor = NeonCardBorder, contentPadding = 12.dp) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.Top,
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = ElectricBlue,
                                modifier = Modifier.size(28.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text("${index + 1}", style = MaterialTheme.typography.labelMedium, color = TextWhite, fontWeight = FontWeight.Bold)
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(step.title, style = MaterialTheme.typography.titleSmall, color = TextWhite)
                                Spacer(Modifier.height(2.dp))
                                Text(step.detail, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun HelpSupportScreen(
    appViewModel: AppViewModel,
    cloudViewModel: CloudUserViewModel,
    onBack: () -> Unit,
    onOpenSheruGuide: () -> Unit,
) {
    val tutorials = appViewModel.tutorials
    val ticketsState by cloudViewModel.userSupportReports.collectAsStateWithLifecycle()

    var expandedId by remember { mutableStateOf<String?>(tutorials.firstOrNull()?.id) }
    var subject by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Bug") }
    var description by remember { mutableStateOf("") }

    val tickets = (ticketsState as? UiState.Success<List<SupportReport>>)?.data ?: emptyList()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(TaMapsGradients.navyBackdrop),
    ) {
        TaMapsTopBar(
            title = "Help & Support",
            subtitle = "Guides, FAQs & contact Taha Ali Brothers",
            onBack = onBack,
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
                item {
                    GlassPanel(modifier = Modifier.fillMaxWidth(), borderColor = GoldAccent.copy(alpha = 0.65f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            SheruBhaiAvatar(state = SheruState.WAVING, size = 68.dp)
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Welcome to TA MAPS Help!", style = MaterialTheme.typography.titleMedium, color = GoldAccent)
                                Text(
                                    text = "Browse quick feature guides below or open step-by-step Sheru Guidance for any screen.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextWhite,
                                )
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        TaMapsPrimaryButton(
                            text = "Open Screen-by-Screen Sheru Guidance",
                            onClick = onOpenSheruGuide,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }

                item {
                    Text("Feature Guides & FAQs", style = MaterialTheme.typography.titleMedium, color = GoldAccent)
                }

                items(tutorials, key = { it.id }) { tut ->
                    val expanded = expandedId == tut.id
                    GlassPanel(
                        modifier = Modifier.fillMaxWidth().clickable {
                            expandedId = if (expanded) null else tut.id
                        },
                        borderColor = NeonCardBorder,
                        contentPadding = 12.dp,
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(tut.title, style = MaterialTheme.typography.titleSmall, color = TextWhite)
                                Text(tut.summary, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            }
                            Icon(
                                imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                contentDescription = if (expanded) "Collapse" else "Expand",
                                tint = NeonBlue,
                            )
                        }
                        if (expanded) {
                            Spacer(Modifier.height(8.dp))
                            tut.steps.forEachIndexed { idx, step ->
                                Text(
                                    text = "${idx + 1}. $step",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextWhite,
                                    modifier = Modifier.padding(vertical = 2.dp),
                                )
                            }
                        }
                    }
                }

                item {
                    GlassPanel(modifier = Modifier.fillMaxWidth(), borderColor = NeonCardBorder) {
                        Text("Report a Problem or Send Feedback", style = MaterialTheme.typography.titleMedium, color = TextWhite)
                        Spacer(Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            listOf("Bug", "Map Data", "Offline", "Suggestion").forEach { cat ->
                                FilterChip(selected = category == cat, onClick = { category = cat }, label = { Text(cat) })
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(
                            value = subject,
                            onValueChange = { subject = it },
                            label = { Text("Subject") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("support_subject_input"),
                            colors = taTextFieldColors(),
                        )
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(
                            value = description,
                            onValueChange = { description = it },
                            label = { Text("Describe what happened") },
                            modifier = Modifier.fillMaxWidth().testTag("support_description_input"),
                            colors = taTextFieldColors(),
                        )
                        Spacer(Modifier.height(10.dp))
                        TaMapsGoldButton(
                            text = "Submit Report",
                            icon = Icons.Default.BugReport,
                            enabled = subject.trim().length >= 3 && description.trim().length >= 5,
                            onClick = {
                                cloudViewModel.submitSupportReport(subject, category, description, "HelpSupport")
                                subject = ""
                                description = ""
                            },
                            modifier = Modifier.fillMaxWidth().testTag("support_submit_button"),
                        )
                    }
                }

                if (tickets.isNotEmpty()) {
                    item {
                        Text("Your Submitted Tickets", style = MaterialTheme.typography.titleMedium, color = TextWhite)
                    }
                    items(tickets, key = { it.id }) { ticket ->
                        GlassPanel(modifier = Modifier.fillMaxWidth(), borderColor = NeonCardBorder, contentPadding = 12.dp) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(ticket.subject, style = MaterialTheme.typography.titleSmall, color = TextWhite, modifier = Modifier.weight(1f))
                                TaMapsBadge(
                                    text = ticket.status,
                                    color = if (ticket.status == "resolved") SuccessGreen else WarningAmber,
                                )
                            }
                            Text(ticket.description, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            ticket.adminReply?.takeIf { it.isNotBlank() }?.let {
                                Spacer(Modifier.height(4.dp))
                                Text("Response: $it", style = MaterialTheme.typography.labelSmall, color = GoldAccent)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AboutScreen(
    onBack: () -> Unit,
) {
    var dialogTitle by remember { mutableStateOf<String?>(null) }
    var dialogBody by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(TaMapsGradients.navyBackdrop),
    ) {
        TaMapsTopBar(
            title = "About TA MAPS",
            subtitle = "Version 1.0 • Taha Ali Brothers",
            onBack = onBack,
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
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(TaMapsRadii.large))
                        .background(MidnightBlue)
                        .border(1.3.dp, NeonCardBorder, RoundedCornerShape(TaMapsRadii.large)),
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_pakistan_hero),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.matchParentSize().alpha(0.24f),
                    )
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(116.dp)
                                .clip(RoundedCornerShape(26.dp))
                                .border(2.dp, GoldAccent, RoundedCornerShape(26.dp))
                                .background(androidx.compose.ui.graphics.Color.Black)
                                .padding(8.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.ic_tamaps_logo),
                                contentDescription = "TA MAPS Logo",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.fillMaxSize(),
                            )
                        }
                        Spacer(Modifier.height(12.dp))
                        Text("TA MAPS", style = MaterialTheme.typography.headlineLarge, color = GoldAccent, fontWeight = FontWeight.Bold)
                        Text("Explore More. Discover Everything.", style = MaterialTheme.typography.titleSmall, color = NeonBlue)
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Developed & Published by Taha Ali Brothers\nCompletely Free • Built for Pakistan",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                            textAlign = TextAlign.Center,
                        )
                    }
                }

                GlassPanel(modifier = Modifier.fillMaxWidth(), borderColor = NeonCardBorder) {
                    Text("Open-Source & Geospatial Attributions", style = MaterialTheme.typography.titleMedium, color = GoldAccent)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "• MapLibre Native Android SDK (BSD)\n" +
                            "• Map Data © OpenStreetMap contributors (ODbL)\n" +
                            "• Vector 3D Tiles © OpenFreeMap & OpenStreetMap\n" +
                            "• Aerial Satellite Imagery © Esri, Maxar, Earthstar Geographics\n" +
                            "• Terrain Contours © OpenTopoMap (CC-BY-SA) & SRTM\n" +
                            "• Live Weather Forecasts via Open-Meteo\n" +
                            "• Routing Engine via OSRM",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextWhite,
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    TaMapsSecondaryButton(
                        text = "Privacy Policy",
                        onClick = {
                            dialogTitle = "TA MAPS Privacy Policy"
                            dialogBody = "TA MAPS collects only the account and location records needed to display your position, save places, and store optional location history. You can pause recording or delete your data anytime."
                        },
                        modifier = Modifier.weight(1f),
                    )
                    TaMapsSecondaryButton(
                        text = "Terms of Use",
                        onClick = {
                            dialogTitle = "Terms of Use"
                            dialogBody = "TA MAPS is provided 100% free by Taha Ali Brothers for navigation and exploration in Pakistan. Always follow official traffic signs and local road authorities."
                        },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }

    if (dialogTitle != null) {
        AlertDialog(
            onDismissRequest = { dialogTitle = null },
            containerColor = MidnightBlue,
            titleContentColor = GoldAccent,
            textContentColor = TextWhite,
            title = { Text(dialogTitle!!) },
            text = { Text(dialogBody) },
            confirmButton = {
                TextButton(onClick = { dialogTitle = null }) {
                    Text("Close", color = GoldAccent)
                }
            },
        )
    }
}
