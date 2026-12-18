package com.example.ui.components

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.content.pm.PackageManager
import android.location.LocationManager
import android.net.Uri
import android.provider.Settings
import android.widget.Toast
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.location.LocationManagerCompat
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.DividerNavy
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.GlassNavy
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.LightBackground
import com.example.ui.theme.LightOutline
import com.example.ui.theme.LightSurface
import com.example.ui.theme.LightSurfaceVariant
import com.example.ui.theme.LightTextPrimary
import com.example.ui.theme.LightTextSecondary
import com.example.ui.theme.LocalIsDarkTheme
import com.example.ui.theme.MidnightBlue
import com.example.ui.theme.NeonBlue
import com.example.ui.theme.NeonCardBorder
import com.example.ui.theme.TaMapsGradients
import com.example.ui.theme.TaMapsRadii
import com.example.ui.theme.TaMapsSpacing
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TextWhite
import com.example.ui.theme.WarningAmber

@Composable
fun taBackdropBrush(): Brush = if (LocalIsDarkTheme.current) {
    TaMapsGradients.navyBackdrop
} else {
    Brush.verticalGradient(listOf(LightBackground, Color(0xFFE9F0FA), LightSurfaceVariant))
}

@Composable
fun taCardContainerColor(): Color = if (LocalIsDarkTheme.current) GlassNavy else LightSurface.copy(alpha = 0.96f)

@Composable
fun taCardBorderColor(): Color = if (LocalIsDarkTheme.current) GlassBorder else LightOutline

@Composable
fun taPrimaryTextColor(): Color = if (LocalIsDarkTheme.current) TextWhite else LightTextPrimary

@Composable
fun taSecondaryTextColor(): Color = if (LocalIsDarkTheme.current) TextSecondary else LightTextSecondary

@Composable
fun GlassPanel(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = TaMapsRadii.large,
    borderColor: Color? = null,
    containerColor: Color? = null,
    contentPadding: Dp = TaMapsSpacing.md,
    content: @Composable ColumnScope.() -> Unit,
) {
    val isDark = LocalIsDarkTheme.current
    val resolvedContainer = containerColor ?: if (isDark) GlassNavy else LightSurface
    val resolvedBorder = borderColor ?: if (isDark) GlassBorder else LightOutline
    val innerBackground = if (isDark) {
        TaMapsGradients.glassCard
    } else {
        Brush.verticalGradient(listOf(LightSurface, Color(0xFFF6F9FE)))
    }

    Surface(
        modifier = modifier
            .border(1.2.dp, resolvedBorder, RoundedCornerShape(cornerRadius))
            .animateContentSize(),
        shape = RoundedCornerShape(cornerRadius),
        color = resolvedContainer,
        tonalElevation = if (isDark) 8.dp else 3.dp,
        shadowElevation = if (isDark) 10.dp else 4.dp,
    ) {
        Column(
            modifier = Modifier
                .background(innerBackground)
                .padding(contentPadding),
            content = content,
        )
    }
}

@Composable
fun TaMapsTopBar(
    title: String,
    subtitle: String? = null,
    onBack: (() -> Unit)? = null,
    leadingContent: (@Composable () -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
) {
    val isDark = LocalIsDarkTheme.current
    Surface(
        color = if (isDark) MidnightBlue.copy(alpha = 0.96f) else LightSurface.copy(alpha = 0.98f),
        border = BorderStroke(1.dp, if (isDark) NeonCardBorder.copy(alpha = 0.35f) else LightOutline),
        shadowElevation = 6.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(horizontal = TaMapsSpacing.xs, vertical = TaMapsSpacing.xs),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (leadingContent != null) {
                leadingContent()
            } else if (onBack != null) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("top_bar_back_button"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Navigate back",
                        tint = if (isDark) TextWhite else LightTextPrimary,
                    )
                }
            } else {
                Spacer(Modifier.width(TaMapsSpacing.sm))
            }
            Column(modifier = Modifier.weight(1f).padding(end = 6.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    color = if (isDark) TextWhite else LightTextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isDark) TextSecondary else LightTextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            actions()
        }
    }
}

@Composable
fun TaMapsPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.defaultMinSize(minHeight = 50.dp),
        shape = RoundedCornerShape(TaMapsRadii.medium),
        colors = ButtonDefaults.buttonColors(
            containerColor = ElectricBlue,
            contentColor = TextWhite,
            disabledContainerColor = ElectricBlue.copy(alpha = 0.35f),
            disabledContentColor = TextWhite.copy(alpha = 0.55f),
        ),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun TaMapsGoldButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.defaultMinSize(minHeight = 50.dp),
        shape = RoundedCornerShape(TaMapsRadii.medium),
        colors = ButtonDefaults.buttonColors(
            containerColor = GoldAccent,
            contentColor = DeepNavy,
            disabledContainerColor = GoldAccent.copy(alpha = 0.35f),
            disabledContentColor = DeepNavy.copy(alpha = 0.6f),
        ),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun TaMapsSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    tint: Color = NeonBlue,
) {
    val isDark = LocalIsDarkTheme.current
    val resolvedTint = if (isDark) tint else ElectricBlue
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.defaultMinSize(minHeight = 48.dp),
        shape = RoundedCornerShape(TaMapsRadii.medium),
        border = BorderStroke(1.2.dp, resolvedTint.copy(alpha = 0.72f)),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = if (isDark) DeepNavy.copy(alpha = 0.55f) else LightSurfaceVariant.copy(alpha = 0.8f),
            contentColor = resolvedTint,
        ),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun TaMapsDangerButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
) {
    Button(
        onClick = onClick,
        modifier = modifier.defaultMinSize(minHeight = 48.dp),
        shape = RoundedCornerShape(TaMapsRadii.medium),
        colors = ButtonDefaults.buttonColors(
            containerColor = ErrorRed,
            contentColor = TextWhite,
        ),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun CircleQuickActionTile(
    icon: ImageVector,
    label: String,
    tint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = DeepNavy.copy(alpha = 0.9f),
    circleSize: Dp = 50.dp,
    testTag: String = "",
) {
    val isDark = LocalIsDarkTheme.current
    Column(
        modifier = modifier
            .then(if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier)
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 4.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Surface(
            modifier = Modifier.size(circleSize),
            shape = CircleShape,
            color = containerColor,
            border = BorderStroke(1.3.dp, tint.copy(alpha = 0.72f)),
            shadowElevation = 6.dp,
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = tint,
                    modifier = Modifier.size(23.dp),
                )
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = if (isDark) TextWhite else LightTextPrimary,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun CircularStorageGauge(
    fraction: Float,
    percentText: String,
    modifier: Modifier = Modifier,
    size: Dp = 104.dp,
    ringColor: Color = NeonBlue,
    trackColor: Color = DividerNavy,
) {
    val isDark = LocalIsDarkTheme.current
    val clamped = fraction.coerceIn(0.02f, 1f)
    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokePx = 10.dp.toPx()
            val arcSize = Size(this.size.width - strokePx, this.size.height - strokePx)
            val topLeft = Offset(strokePx / 2f, strokePx / 2f)
            drawArc(
                color = if (isDark) trackColor else LightOutline,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round),
            )
            drawArc(
                brush = Brush.sweepGradient(listOf(ElectricBlue, ringColor, GoldAccent)),
                startAngle = -90f,
                sweepAngle = 360f * clamped,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round),
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = percentText,
                style = MaterialTheme.typography.titleLarge,
                color = GoldAccent,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = "USED",
                style = MaterialTheme.typography.labelSmall,
                color = if (isDark) TextSecondary else LightTextSecondary,
            )
        }
    }
}

@Composable
fun TaMapsBadge(
    text: String,
    color: Color = NeonBlue,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        color = color.copy(alpha = 0.18f),
        shape = RoundedCornerShape(TaMapsRadii.pill),
        border = BorderStroke(1.dp, color.copy(alpha = 0.52f)),
    ) {
        Text(
            text = text,
            color = color,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun OfflineStatusBanner(
    message: String = "Offline Mode — Using downloaded maps & cached data",
    modifier: Modifier = Modifier,
) {
    val isDark = LocalIsDarkTheme.current
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = WarningAmber.copy(alpha = if (isDark) 0.18f else 0.14f),
        border = BorderStroke(1.dp, WarningAmber.copy(alpha = 0.55f)),
        shape = RoundedCornerShape(TaMapsRadii.small),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Icons.Default.CloudOff, contentDescription = null, tint = WarningAmber, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text(message, style = MaterialTheme.typography.bodySmall, color = if (isDark) TextWhite else LightTextPrimary)
        }
    }
}

@Composable
fun EmptyStateCard(
    icon: ImageVector,
    title: String,
    message: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
) {
    val isDark = LocalIsDarkTheme.current
    GlassPanel(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = TaMapsSpacing.lg),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .size(58.dp)
                    .clip(CircleShape)
                    .background(ElectricBlue.copy(alpha = 0.2f))
                    .border(1.dp, NeonBlue.copy(alpha = 0.45f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, contentDescription = null, tint = NeonBlue, modifier = Modifier.size(28.dp))
            }
            Spacer(Modifier.height(TaMapsSpacing.sm))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = if (isDark) TextWhite else LightTextPrimary,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(TaMapsSpacing.xxs))
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = if (isDark) TextSecondary else LightTextSecondary,
                textAlign = TextAlign.Center,
            )
            if (actionLabel != null && onAction != null) {
                Spacer(Modifier.height(TaMapsSpacing.md))
                TaMapsPrimaryButton(text = actionLabel, onClick = onAction)
            }
        }
    }
}

@Composable
fun ErrorStateCard(
    message: String,
    onRetry: (() -> Unit)? = null,
) {
    val isDark = LocalIsDarkTheme.current
    GlassPanel(
        modifier = Modifier.fillMaxWidth(),
        borderColor = ErrorRed.copy(alpha = 0.65f),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.ErrorOutline, contentDescription = null, tint = ErrorRed)
            Spacer(Modifier.width(10.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = if (isDark) TextWhite else LightTextPrimary,
                modifier = Modifier.weight(1f),
            )
            if (onRetry != null) {
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "Retry",
                    color = GoldAccent,
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(onClick = onRetry)
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                )
            }
        }
    }
}

enum class MainNavTab(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val tag: String,
) {
    HOME("Home", Icons.Filled.Home, Icons.Outlined.Home, "nav_tab_home"),
    MAP("Map", Icons.Filled.LocationOn, Icons.Outlined.LocationOn, "nav_tab_map"),
    EXPLORE("Explore", Icons.Filled.Explore, Icons.Outlined.Explore, "nav_tab_explore"),
    SAVED("Saved", Icons.Filled.Bookmark, Icons.Outlined.BookmarkBorder, "nav_tab_saved"),
    MORE("More", Icons.Filled.Menu, Icons.Outlined.Menu, "nav_tab_more"),
}

@Composable
fun TaMapsBottomNavBar(
    currentTab: MainNavTab,
    onSelectTab: (MainNavTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    val isDark = LocalIsDarkTheme.current
    Surface(
        color = if (isDark) DeepNavy.copy(alpha = 0.98f) else LightSurface,
        border = BorderStroke(1.dp, if (isDark) NeonCardBorder.copy(alpha = 0.35f) else LightOutline),
        shadowElevation = 12.dp,
    ) {
        NavigationBar(
            modifier = modifier,
            containerColor = Color.Transparent,
            contentColor = if (isDark) TextWhite else LightTextPrimary,
            windowInsets = WindowInsets.navigationBars,
        ) {
            MainNavTab.entries.forEach { tab ->
                val selected = tab == currentTab
                NavigationBarItem(
                    selected = selected,
                    onClick = { onSelectTab(tab) },
                    modifier = Modifier.testTag(tab.tag),
                    icon = {
                        Icon(
                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                            contentDescription = tab.label,
                        )
                    },
                    label = {
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = if (isDark) NeonBlue else ElectricBlue,
                        selectedTextColor = if (isDark) NeonBlue else ElectricBlue,
                        indicatorColor = ElectricBlue.copy(alpha = if (isDark) 0.22f else 0.14f),
                        unselectedIconColor = if (isDark) TextSecondary else LightTextSecondary,
                        unselectedTextColor = if (isDark) TextSecondary else LightTextSecondary,
                    ),
                )
            }
        }
    }
}

@Composable
fun TaMapsNavigationRail(
    currentTab: MainNavTab,
    onSelectTab: (MainNavTab) -> Unit,
) {
    val isDark = LocalIsDarkTheme.current
    NavigationRail(
        containerColor = if (isDark) DeepNavy else LightSurface,
        contentColor = if (isDark) TextWhite else LightTextPrimary,
        windowInsets = WindowInsets.statusBars,
    ) {
        Spacer(Modifier.height(16.dp))
        MainNavTab.entries.forEach { tab ->
            val selected = tab == currentTab
            NavigationRailItem(
                selected = selected,
                onClick = { onSelectTab(tab) },
                modifier = Modifier.testTag(tab.tag),
                icon = {
                    Icon(
                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                        contentDescription = tab.label,
                    )
                },
                label = { Text(tab.label, style = MaterialTheme.typography.labelSmall) },
                colors = NavigationRailItemDefaults.colors(
                    selectedIconColor = if (isDark) NeonBlue else ElectricBlue,
                    selectedTextColor = if (isDark) NeonBlue else ElectricBlue,
                    indicatorColor = ElectricBlue.copy(alpha = 0.22f),
                    unselectedIconColor = if (isDark) TextSecondary else LightTextSecondary,
                    unselectedTextColor = if (isDark) TextSecondary else LightTextSecondary,
                ),
            )
        }
    }
}

@Composable
fun AdaptiveMainShell(
    currentTab: MainNavTab,
    onSelectTab: (MainNavTab) -> Unit,
    content: @Composable (Boolean) -> Unit,
) {
    val backdrop = taBackdropBrush()
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(backdrop),
    ) {
        val isExpanded = maxWidth >= 700.dp
        if (isExpanded) {
            Row(modifier = Modifier.fillMaxSize()) {
                TaMapsNavigationRail(currentTab = currentTab, onSelectTab = onSelectTab)
                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    content(true)
                }
            }
        } else {
            Column(modifier = Modifier.fillMaxSize()) {
                Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    content(false)
                }
                TaMapsBottomNavBar(currentTab = currentTab, onSelectTab = onSelectTab)
            }
        }
    }
}

@Composable
fun CenteredResponsiveColumn(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 680.dp)
                .padding(horizontal = TaMapsSpacing.md),
            verticalArrangement = Arrangement.spacedBy(TaMapsSpacing.md),
            content = content,
        )
    }
}

tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

fun safeStartActivity(
    context: Context,
    intent: Intent,
    chooserTitle: String? = null,
    unavailableMessage: String = "No compatible app found on this device.",
) {
    runCatching {
        val targetIntent = if (chooserTitle != null) {
            Intent.createChooser(intent, chooserTitle)
        } else {
            intent
        }
        if (context.findActivity() == null) {
            targetIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(targetIntent)
    }.onFailure {
        Toast.makeText(context, unavailableMessage, Toast.LENGTH_SHORT).show()
    }
}

data class DeviceLocationState(
    val hasAnyPermission: Boolean,
    val hasPrecisePermission: Boolean,
    val isGpsEnabled: Boolean,
)

fun checkDeviceLocationState(context: Context): DeviceLocationState {
    val fineGranted = ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.ACCESS_FINE_LOCATION,
    ) == PackageManager.PERMISSION_GRANTED
    val coarseGranted = ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.ACCESS_COARSE_LOCATION,
    ) == PackageManager.PERMISSION_GRANTED
    val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
    val gpsEnabled = lm != null && runCatching { LocationManagerCompat.isLocationEnabled(lm) }.getOrDefault(false)
    return DeviceLocationState(
        hasAnyPermission = fineGranted || coarseGranted,
        hasPrecisePermission = fineGranted,
        isGpsEnabled = gpsEnabled,
    )
}

fun openAppLocationPermissionSettings(context: Context) {
    val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
        data = Uri.fromParts("package", context.packageName, null)
    }
    safeStartActivity(
        context = context,
        intent = intent,
        unavailableMessage = "Unable to open app settings on this device.",
    )
}

fun openDeviceLocationSourceSettings(context: Context) {
    safeStartActivity(
        context = context,
        intent = Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS),
        unavailableMessage = "Unable to open device location settings.",
    )
}
