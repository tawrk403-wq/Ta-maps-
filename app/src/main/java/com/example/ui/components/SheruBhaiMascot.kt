package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.PanTool
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.SheruState
import com.example.data.provider.ContextualGuidance
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.GlassNavy
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.MidnightBlue
import com.example.ui.theme.NeonBlue
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.TaMapsRadii
import com.example.ui.theme.TaMapsSpacing
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TextWhite
import com.example.ui.theme.WarningAmber

@Composable
fun SheruBhaiAvatar(
    state: SheruState,
    size: Dp = 64.dp,
    modifier: Modifier = Modifier,
) {
    val ringColor = when (state) {
        SheruState.WARNING -> WarningAmber
        SheruState.CELEBRATING -> SuccessGreen
        SheruState.NAVIGATING -> NeonBlue
        SheruState.TALKING -> ElectricBlue
        else -> GoldAccent
    }

    val badgeIcon = when (state) {
        SheruState.IDLE -> Icons.Default.Explore
        SheruState.TALKING -> Icons.Default.RecordVoiceOver
        SheruState.WAVING -> Icons.Default.PanTool
        SheruState.POINTING -> Icons.Default.TouchApp
        SheruState.WARNING -> Icons.Default.Warning
        SheruState.NAVIGATING -> Icons.Default.Navigation
        else -> Icons.Default.HelpOutline
    }

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center,
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_sheru_bhai),
            contentDescription = "Sheru Guidance mascot",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(size * 0.9f)
                .clip(CircleShape)
                .border(2.dp, ringColor, CircleShape),
        )

        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .size((size * 0.34f).coerceAtLeast(20.dp))
                .clip(CircleShape)
                .background(DeepNavy)
                .border(1.5.dp, ringColor, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = badgeIcon,
                contentDescription = null,
                tint = ringColor,
                modifier = Modifier.size((size * 0.19f).coerceAtLeast(12.dp)),
            )
        }
    }
}

@Composable
fun SheruBhaiFloatingButton(
    state: SheruState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    badgeLabel: String? = "Sheru Guidance",
) {
    Surface(
        modifier = modifier
            .testTag("sheru_guidance_trigger_button")
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(28.dp),
        color = GlassNavy,
        border = BorderStroke(1.5.dp, GoldAccent),
        shadowElevation = 8.dp,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SheruBhaiAvatar(state = state, size = 38.dp)
            if (!badgeLabel.isNullOrBlank()) {
                Spacer(Modifier.width(8.dp))
                Text(
                    text = badgeLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = GoldAccent,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(end = 4.dp),
                )
            }
        }
    }
}

@Composable
fun SheruGuidanceIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    IconButton(
        onClick = onClick,
        modifier = modifier.testTag("sheru_topbar_help_button"),
    ) {
        Icon(
            imageVector = Icons.Default.HelpOutline,
            contentDescription = "Open Sheru Guidance for this screen",
            tint = GoldAccent,
        )
    }
}

@Composable
fun SheruGuidanceSpeechCard(
    guidance: ContextualGuidance,
    onMoreHelp: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(TaMapsRadii.medium),
        color = MidnightBlue.copy(alpha = 0.96f),
        border = BorderStroke(1.2.dp, GoldAccent.copy(alpha = 0.65f)),
        shadowElevation = 8.dp,
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                SheruBhaiAvatar(state = guidance.sheruState, size = 44.dp)
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = "Sheru Guidance • ${guidance.headline}",
                            style = MaterialTheme.typography.labelLarge,
                            color = GoldAccent,
                            modifier = Modifier.weight(1f),
                        )
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.testTag("sheru_guidance_dismiss_icon"),
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Dismiss Sheru Guidance",
                                tint = TextSecondary,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                    Text(
                        text = guidance.shortSummary,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextWhite,
                    )
                }
            }
            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TextButton(
                    onClick = onMoreHelp,
                    modifier = Modifier.testTag("sheru_guidance_steps_button"),
                ) {
                    Text("View Steps", color = NeonBlue)
                }
                Spacer(Modifier.width(4.dp))
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = GoldAccent,
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("sheru_guidance_got_it_button")
                        .clickable(onClick = onDismiss),
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                        Text(
                            text = "Got it",
                            color = DeepNavy,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SheruBhaiContextualBanner(
    state: SheruState,
    tipText: String,
    onAskSheru: () -> Unit,
    onDismiss: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    GlassPanel(
        modifier = modifier.fillMaxWidth(),
        borderColor = GoldAccent.copy(alpha = 0.55f),
        contentPadding = 12.dp,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            SheruBhaiAvatar(state = state, size = 48.dp)
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Sheru Guidance",
                    style = MaterialTheme.typography.labelLarge,
                    color = GoldAccent,
                )
                Text(
                    text = tipText,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = ElectricBlue,
                    modifier = Modifier
                        .testTag("sheru_banner_guide_button")
                        .clickable(onClick = onAskSheru),
                ) {
                    Text(
                        text = "Steps",
                        color = TextWhite,
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    )
                }
                AnimatedVisibility(visible = onDismiss != null, enter = fadeIn(), exit = fadeOut()) {
                    Text(
                        text = "Dismiss",
                        color = TextSecondary,
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier
                            .clickable { onDismiss?.invoke() }
                            .padding(horizontal = 8.dp, vertical = 8.dp),
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SheruGuidanceModalSheet(
    guidance: ContextualGuidance,
    onDismiss: () -> Unit,
    onSpeakSummary: ((String) -> Unit)? = null,
    onOpenFullGuide: (() -> Unit)? = null,
) {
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
                .padding(horizontal = TaMapsSpacing.lg, vertical = TaMapsSpacing.sm)
                .padding(bottom = TaMapsSpacing.xl),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                SheruBhaiAvatar(state = guidance.sheruState, size = 58.dp)
                Column(modifier = Modifier.weight(1f)) {
                    Text("Sheru Guidance", style = MaterialTheme.typography.labelLarge, color = GoldAccent)
                    Text(guidance.screenTitle, style = MaterialTheme.typography.headlineSmall, color = TextWhite)
                }
                if (onSpeakSummary != null) {
                    IconButton(
                        onClick = {
                            onSpeakSummary("${guidance.headline}. ${guidance.shortSummary}")
                        },
                        modifier = Modifier.testTag("sheru_sheet_listen_button"),
                    ) {
                        Icon(Icons.Default.VolumeUp, contentDescription = "Read guidance aloud", tint = NeonBlue)
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(TaMapsRadii.medium),
                color = DeepNavy.copy(alpha = 0.85f),
                border = BorderStroke(1.dp, GlassBorder),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(guidance.headline, style = MaterialTheme.typography.titleMedium, color = NeonBlue)
                    Text(guidance.shortSummary, style = MaterialTheme.typography.bodyMedium, color = TextWhite)
                }
            }

            Text("Step-by-Step Guide for This Screen", style = MaterialTheme.typography.titleSmall, color = GoldAccent)
            guidance.steps.forEachIndexed { idx, step ->
                Surface(
                    shape = RoundedCornerShape(TaMapsRadii.small),
                    color = DeepNavy.copy(alpha = 0.65f),
                    border = BorderStroke(1.dp, GlassBorder),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.Top,
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = ElectricBlue,
                            modifier = Modifier.size(24.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text("${idx + 1}", style = MaterialTheme.typography.labelSmall, color = TextWhite, fontWeight = FontWeight.Bold)
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(step.title, style = MaterialTheme.typography.labelLarge, color = TextWhite)
                            Text(step.detail, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (onOpenFullGuide != null) {
                    TaMapsSecondaryButton(
                        text = "All Feature Guides",
                        onClick = {
                            onDismiss()
                            onOpenFullGuide()
                        },
                        modifier = Modifier.weight(1f),
                    )
                }
                TaMapsGoldButton(
                    text = "Got It",
                    onClick = onDismiss,
                    modifier = Modifier.weight(1f).testTag("sheru_sheet_close_button"),
                )
            }
        }
    }
}
