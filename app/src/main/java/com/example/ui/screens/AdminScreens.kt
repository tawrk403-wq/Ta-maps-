package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.FactCheck
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.ReportProblem
import androidx.compose.material.icons.filled.SettingsApplications
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.AdminAuditLog
import com.example.data.model.AppConfigItem
import com.example.data.model.CommunitySubmission
import com.example.data.model.RoadReport
import com.example.data.model.SupportReport
import com.example.data.model.UiState
import com.example.data.model.UserProfile
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ErrorStateCard
import com.example.ui.components.GlassPanel
import com.example.ui.components.TaMapsBadge
import com.example.ui.components.TaMapsGoldButton
import com.example.ui.components.TaMapsPrimaryButton
import com.example.ui.components.TaMapsTopBar
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.NeonBlue
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.TaMapsGradients
import com.example.ui.theme.TaMapsSpacing
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TextWhite
import com.example.ui.theme.WarningAmber
import com.example.ui.viewmodel.AppViewModel
import com.example.ui.viewmodel.CloudUserViewModel

@Composable
private fun AdminGateContent(
    cloudViewModel: CloudUserViewModel,
    content: @Composable () -> Unit,
) {
    val isAdmin by cloudViewModel.isAdmin.collectAsStateWithLifecycle()
    if (!isAdmin) {
        Box(
            modifier = Modifier.fillMaxSize().padding(TaMapsSpacing.lg),
            contentAlignment = Alignment.Center,
        ) {
            EmptyStateCard(
                icon = Icons.Default.Lock,
                title = "Access Restricted — Administrator Role Required",
                message = "TA MAPS administration endpoints are protected by Firestore security rules and require an authorized admin account.",
            )
        }
    } else {
        content()
    }
}

@Composable
fun AdminDashboardScreen(
    cloudViewModel: CloudUserViewModel,
    onBack: () -> Unit,
    onOpenUsers: () -> Unit,
    onOpenMaps: () -> Unit,
    onOpenModeration: () -> Unit,
    onOpenReports: () -> Unit,
    onOpenConfig: () -> Unit,
) {
    val usersState by cloudViewModel.adminUsers.collectAsStateWithLifecycle()
    val submissionsState by cloudViewModel.adminSubmissions.collectAsStateWithLifecycle()
    val reportsState by cloudViewModel.adminSupportReports.collectAsStateWithLifecycle()
    val roadState by cloudViewModel.roadReports.collectAsStateWithLifecycle()

    val usersCount = (usersState as? UiState.Success)?.data?.size ?: 0
    val pendingSubs = (submissionsState as? UiState.Success)?.data?.count { it.status == "pending" } ?: 0
    val openTickets = (reportsState as? UiState.Success)?.data?.count { it.status == "open" } ?: 0
    val activeRoads = (roadState as? UiState.Success)?.data?.count { it.active } ?: 0

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(TaMapsGradients.navyBackdrop),
    ) {
        TaMapsTopBar(
            title = "Admin Dashboard",
            subtitle = "Taha Ali Brothers Platform Control",
            onBack = onBack,
        )

        AdminGateContent(cloudViewModel) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth().widthIn(max = 680.dp),
                    contentPadding = PaddingValues(TaMapsSpacing.md),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    item {
                        GlassPanel(modifier = Modifier.fillMaxWidth()) {
                            Text("Live Platform Overview", style = MaterialTheme.typography.titleMedium, color = GoldAccent)
                            Spacer(Modifier.height(10.dp))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                                AdminStat("$usersCount", "Users")
                                AdminStat("$pendingSubs", "Pending Queue")
                                AdminStat("$openTickets", "Open Tickets")
                                AdminStat("$activeRoads", "Active Roads")
                            }
                        }
                    }
                    item { AdminSectionButton("User Management", "View accounts, roles & suspension controls", Icons.Default.Group, onOpenUsers, "admin_users_nav") }
                    item { AdminSectionButton("Map Package Management", "Publish & track offline Pakistan regions", Icons.Default.Map, onOpenMaps, "admin_maps_nav") }
                    item { AdminSectionButton("Community Moderation", "Approve or reject place & closure edits", Icons.Default.FactCheck, onOpenModeration, "admin_mod_nav") }
                    item { AdminSectionButton("Reports & Road Incidents", "Resolve user tickets & clear road incidents", Icons.Default.ReportProblem, onOpenReports, "admin_reports_nav") }
                    item { AdminSectionButton("System Config & Audit Logs", "Announcements, providers & immutable audit trail", Icons.Default.SettingsApplications, onOpenConfig, "admin_config_nav") }
                }
            }
        }
    }
}

@Composable
private fun AdminStat(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.headlineSmall, color = NeonBlue)
        Text(label, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
    }
}

@Composable
private fun AdminSectionButton(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit,
    tag: String,
) {
    GlassPanel(
        modifier = Modifier.fillMaxWidth().testTag(tag).clickable(onClick = onClick),
        contentPadding = 14.dp,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Icon(icon, contentDescription = null, tint = GoldAccent)
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium, color = TextWhite)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            }
        }
    }
}

@Composable
fun AdminUsersScreen(
    cloudViewModel: CloudUserViewModel,
    onBack: () -> Unit,
) {
    val usersState by cloudViewModel.adminUsers.collectAsStateWithLifecycle()

    Column(modifier = Modifier.fillMaxSize().background(TaMapsGradients.navyBackdrop)) {
        TaMapsTopBar(title = "User Management", subtitle = "Roles & status", onBack = onBack)
        AdminGateContent(cloudViewModel) {
            when (usersState) {
                is UiState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = GoldAccent) }
                is UiState.Error -> Box(Modifier.padding(TaMapsSpacing.md)) { ErrorStateCard((usersState as UiState.Error).message) }
                is UiState.Success -> {
                    val users = (usersState as UiState.Success<List<UserProfile>>).data
                    LazyColumn(
                        contentPadding = PaddingValues(TaMapsSpacing.md),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        items(users, key = { it.userId }) { u ->
                            val isSuspended = u.accountStatus == "suspended"
                            GlassPanel(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(u.fullName, style = MaterialTheme.typography.titleSmall, color = TextWhite)
                                        Text("${u.email} • ${u.homeProvince}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                    }
                                    TaMapsBadge(text = u.accountStatus, color = if (isSuspended) ErrorRed else SuccessGreen)
                                }
                                Spacer(Modifier.height(8.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    TextButton(onClick = {
                                        cloudViewModel.adminUpdateUserStatus(
                                            targetUid = u.userId,
                                            newStatus = if (isSuspended) "active" else "suspended",
                                            newRole = u.role,
                                        )
                                    }) {
                                        Text(if (isSuspended) "Reactivate" else "Suspend", color = if (isSuspended) SuccessGreen else ErrorRed)
                                    }
                                    TextButton(onClick = {
                                        cloudViewModel.adminUpdateUserStatus(
                                            targetUid = u.userId,
                                            newStatus = u.accountStatus,
                                            newRole = if (u.role == "admin") "user" else "admin",
                                        )
                                    }) {
                                        Text("Role: ${u.role}", color = GoldAccent)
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

@Composable
fun AdminMapsScreen(
    appViewModel: AppViewModel,
    cloudViewModel: CloudUserViewModel,
    onBack: () -> Unit,
) {
    val packages by appViewModel.offlinePackages.collectAsStateWithLifecycle()
    val configState by cloudViewModel.appConfig.collectAsStateWithLifecycle()
    var title by remember { mutableStateOf("") }
    var versionVal by remember { mutableStateOf("2026.12") }

    val mapConfigs = (configState as? UiState.Success<List<AppConfigItem>>)?.data
        ?.filter { it.configType == "map_package" } ?: emptyList()

    Column(modifier = Modifier.fillMaxSize().background(TaMapsGradients.navyBackdrop)) {
        TaMapsTopBar(title = "Map Package Management", subtitle = "Regional catalog & local status", onBack = onBack)
        AdminGateContent(cloudViewModel) {
            LazyColumn(
                contentPadding = PaddingValues(TaMapsSpacing.md),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                item {
                    GlassPanel(modifier = Modifier.fillMaxWidth()) {
                        Text("Publish Cloud Map Catalog Notice", style = MaterialTheme.typography.titleSmall, color = GoldAccent)
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Region Name") }, singleLine = true, modifier = Modifier.fillMaxWidth(), colors = taTextFieldColors())
                        Spacer(Modifier.height(6.dp))
                        OutlinedTextField(value = versionVal, onValueChange = { versionVal = it }, label = { Text("Version Tag") }, singleLine = true, modifier = Modifier.fillMaxWidth(), colors = taTextFieldColors())
                        Spacer(Modifier.height(8.dp))
                        TaMapsPrimaryButton(
                            text = "Publish Catalog Update",
                            enabled = title.trim().length >= 3,
                            onClick = {
                                cloudViewModel.adminCreateConfig("map_package", title, "Regional Pakistan Tile Pack", versionVal)
                                title = ""
                            },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
                items(mapConfigs, key = { it.id }) { item ->
                    GlassPanel(modifier = Modifier.fillMaxWidth(), contentPadding = 12.dp) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(item.title, style = MaterialTheme.typography.titleSmall, color = TextWhite)
                                Text("Version ${item.value}", style = MaterialTheme.typography.bodySmall, color = NeonBlue)
                            }
                            Switch(checked = item.enabled, onCheckedChange = { cloudViewModel.adminToggleConfig(item.id, it) })
                        }
                    }
                }
                items(packages, key = { it.packageId }) { pkg ->
                    GlassPanel(modifier = Modifier.fillMaxWidth(), contentPadding = 12.dp) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(pkg.name, style = MaterialTheme.typography.titleSmall, color = TextWhite)
                                Text("${pkg.province} • Est. ${pkg.estimatedSizeMb} MB", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            }
                            TaMapsBadge(text = pkg.latestVersion, color = GoldAccent)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AdminModerationScreen(
    cloudViewModel: CloudUserViewModel,
    onBack: () -> Unit,
) {
    val submissionsState by cloudViewModel.adminSubmissions.collectAsStateWithLifecycle()

    Column(modifier = Modifier.fillMaxSize().background(TaMapsGradients.navyBackdrop)) {
        TaMapsTopBar(title = "Community Moderation", subtitle = "Verify user submissions", onBack = onBack)
        AdminGateContent(cloudViewModel) {
            when (submissionsState) {
                is UiState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = GoldAccent) }
                is UiState.Error -> Box(Modifier.padding(TaMapsSpacing.md)) { ErrorStateCard((submissionsState as UiState.Error).message) }
                is UiState.Success -> {
                    val itemsList = (submissionsState as UiState.Success<List<CommunitySubmission>>).data
                    if (itemsList.isEmpty()) {
                        Box(Modifier.padding(TaMapsSpacing.md)) {
                            EmptyStateCard(Icons.Default.FactCheck, "Queue Clear", "No community submissions awaiting moderation.")
                        }
                    } else {
                        LazyColumn(contentPadding = PaddingValues(TaMapsSpacing.md), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(itemsList, key = { it.id }) { sub ->
                                GlassPanel(modifier = Modifier.fillMaxWidth()) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text(sub.title, style = MaterialTheme.typography.titleSmall, color = TextWhite)
                                        TaMapsBadge(text = sub.status, color = GoldAccent)
                                    }
                                    Text("${sub.submissionType} • ${sub.province} • Risk: ${sub.validationRisk}", style = MaterialTheme.typography.labelSmall, color = NeonBlue)
                                    Text(sub.description, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                        TextButton(onClick = { cloudViewModel.adminModerateSubmission(sub.id, "approved", "Approved by TA MAPS Admin") }) {
                                            Text("Approve", color = SuccessGreen)
                                        }
                                        TextButton(onClick = { cloudViewModel.adminModerateSubmission(sub.id, "rejected", "Insufficient verification") }) {
                                            Text("Reject", color = ErrorRed)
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
}

@Composable
fun AdminReportsScreen(
    cloudViewModel: CloudUserViewModel,
    onBack: () -> Unit,
) {
    val reportsState by cloudViewModel.adminSupportReports.collectAsStateWithLifecycle()
    val roadState by cloudViewModel.roadReports.collectAsStateWithLifecycle()

    Column(modifier = Modifier.fillMaxSize().background(TaMapsGradients.navyBackdrop)) {
        TaMapsTopBar(title = "Reports & Road Incidents", subtitle = "Support tickets & traffic reports", onBack = onBack)
        AdminGateContent(cloudViewModel) {
            val tickets = (reportsState as? UiState.Success<List<SupportReport>>)?.data ?: emptyList()
            val roads = (roadState as? UiState.Success<List<RoadReport>>)?.data ?: emptyList()

            LazyColumn(contentPadding = PaddingValues(TaMapsSpacing.md), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                item { Text("Support Tickets (${tickets.size})", style = MaterialTheme.typography.titleMedium, color = GoldAccent) }
                items(tickets, key = { it.id }) { ticket ->
                    GlassPanel(modifier = Modifier.fillMaxWidth()) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(ticket.subject, style = MaterialTheme.typography.titleSmall, color = TextWhite)
                            TaMapsBadge(text = ticket.status, color = if (ticket.status == "resolved") SuccessGreen else WarningAmber)
                        }
                        Text(ticket.description, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        Row {
                            TextButton(onClick = {
                                cloudViewModel.adminResolveSupportReport(ticket.id, "resolved", "Reviewed by Taha Ali Brothers Support")
                            }) {
                                Text("Mark Resolved", color = SuccessGreen)
                            }
                        }
                    }
                }

                item { Text("Road Reports (${roads.size})", style = MaterialTheme.typography.titleMedium, color = NeonBlue) }
                items(roads, key = { it.id }) { road ->
                    GlassPanel(modifier = Modifier.fillMaxWidth()) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(road.title.ifBlank { road.roadName }, style = MaterialTheme.typography.titleSmall, color = TextWhite)
                                Text("${road.city} • ${road.severity}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            }
                            TextButton(onClick = { cloudViewModel.adminToggleRoadReport(road.id, !road.active) }) {
                                Text(if (road.active) "Clear" else "Reactivate", color = if (road.active) WarningAmber else SuccessGreen)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AdminConfigScreen(
    cloudViewModel: CloudUserViewModel,
    onBack: () -> Unit,
) {
    val configState by cloudViewModel.appConfig.collectAsStateWithLifecycle()
    val auditState by cloudViewModel.adminAuditLogs.collectAsStateWithLifecycle()

    var configType by remember { mutableStateOf("announcement") }
    var title by remember { mutableStateOf("") }
    var valueText by remember { mutableStateOf("") }

    val configs = (configState as? UiState.Success<List<AppConfigItem>>)?.data ?: emptyList()
    val logs = (auditState as? UiState.Success<List<AdminAuditLog>>)?.data ?: emptyList()

    Column(modifier = Modifier.fillMaxSize().background(TaMapsGradients.navyBackdrop)) {
        TaMapsTopBar(title = "System Config & Audit Logs", subtitle = "Announcements, providers & immutable logs", onBack = onBack)
        AdminGateContent(cloudViewModel) {
            LazyColumn(contentPadding = PaddingValues(TaMapsSpacing.md), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                item {
                    GlassPanel(modifier = Modifier.fillMaxWidth()) {
                        Text("Add System Configuration", style = MaterialTheme.typography.titleMedium, color = GoldAccent)
                        Spacer(Modifier.height(8.dp))
                        Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("announcement", "provider", "category").forEach { t ->
                                FilterChip(selected = configType == t, onClick = { configType = t }, label = { Text(t) })
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title") }, singleLine = true, modifier = Modifier.fillMaxWidth(), colors = taTextFieldColors())
                        Spacer(Modifier.height(6.dp))
                        OutlinedTextField(value = valueText, onValueChange = { valueText = it }, label = { Text("Value / Message") }, modifier = Modifier.fillMaxWidth(), colors = taTextFieldColors())
                        Spacer(Modifier.height(8.dp))
                        TaMapsGoldButton(
                            text = "Save Config",
                            icon = Icons.Default.AdminPanelSettings,
                            enabled = title.trim().length >= 2 && valueText.trim().length >= 2,
                            onClick = {
                                cloudViewModel.adminCreateConfig(configType, title, "TA MAPS System Setting", valueText)
                                title = ""
                                valueText = ""
                            },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }

                items(configs, key = { it.id }) { cfg ->
                    GlassPanel(modifier = Modifier.fillMaxWidth(), contentPadding = 12.dp) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${cfg.configType.uppercase()}: ${cfg.title}", style = MaterialTheme.typography.titleSmall, color = TextWhite)
                                Text(cfg.value, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            }
                            Switch(checked = cfg.enabled, onCheckedChange = { cloudViewModel.adminToggleConfig(cfg.id, it) })
                        }
                    }
                }

                item {
                    Text("Immutable Admin Audit Logs (${logs.size})", style = MaterialTheme.typography.titleMedium, color = NeonBlue)
                }
                items(logs, key = { it.id }) { log ->
                    GlassPanel(modifier = Modifier.fillMaxWidth(), contentPadding = 10.dp) {
                        Text(log.action, style = MaterialTheme.typography.labelLarge, color = GoldAccent)
                        Text(log.summary, style = MaterialTheme.typography.bodySmall, color = TextWhite)
                        Text("${log.adminEmail} • ${log.targetPath}", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                    }
                }
            }
        }
    }
}
