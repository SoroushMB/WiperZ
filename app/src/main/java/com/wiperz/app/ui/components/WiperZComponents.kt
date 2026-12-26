package com.wiperz.app.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.core.EaseInOut
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PlainTooltip
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TooltipAnchorPosition
import androidx.compose.material3.TooltipBox
import androidx.compose.material3.TooltipDefaults
import androidx.compose.material3.rememberTooltipState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.wiperz.app.theme.WiperZAmber
import com.wiperz.app.theme.WiperZDanger
import com.wiperz.app.theme.WiperZEmerald
import uniffi.wiperz_core.AccessMode
import uniffi.wiperz_core.RiskTier

@Composable
fun ExpressiveOledCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainer,
    borderColor: Color = MaterialTheme.colorScheme.outlineVariant,
    content: @Composable () -> Unit,
) {
    if (onClick != null) {
        Surface(
            modifier = modifier.fillMaxWidth(),
            onClick = onClick,
            shape = MaterialTheme.shapes.large,
            color = containerColor,
            border = BorderStroke(1.dp, borderColor),
        ) {
            Column(modifier = Modifier.padding(18.dp)) { content() }
        }
    } else {
        Surface(
            modifier = modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.large,
            color = containerColor,
            border = BorderStroke(1.dp, borderColor),
        ) {
            Column(modifier = Modifier.padding(18.dp)) { content() }
        }
    }
}

@Composable
fun AccessModeBadge(
    mode: AccessMode,
    shizukuReady: Boolean,
    onClick: () -> Unit,
) {
    val label = when {
        mode == AccessMode.FULL_SHIZUKU && shizukuReady -> "Full · Ready"
        mode == AccessMode.FULL_SHIZUKU -> "Full · Off"
        else -> "Normal"
    }
    val tint = when {
        mode == AccessMode.FULL_SHIZUKU && shizukuReady -> WiperZEmerald
        mode == AccessMode.FULL_SHIZUKU -> WiperZAmber
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = tint.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, tint.copy(alpha = 0.35f)),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = WiperZIcons.Shield,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(14.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(text = label, style = MaterialTheme.typography.labelMedium, color = tint)
        }
    }
}

@Composable
fun RiskBadge(risk: RiskTier) {
    val (label, color, icon) = when (risk) {
        RiskTier.SAFE -> Triple("Safe", WiperZEmerald, WiperZIcons.CheckCircle)
        RiskTier.CAUTION -> Triple("Caution", WiperZAmber, WiperZIcons.WarningAmber)
        RiskTier.CRITICAL -> Triple("Critical", WiperZDanger, WiperZIcons.ErrorOutline)
    }
    Surface(
        shape = RoundedCornerShape(50),
        color = color.copy(alpha = 0.14f),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(12.dp),
            )
            Text(text = label, style = MaterialTheme.typography.labelSmall, color = color)
        }
    }
}

@Composable
fun MetricPill(
    label: String,
    value: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    accent: Color = MaterialTheme.colorScheme.primary,
) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(18.dp),
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InfoToggleIcon(
    expanded: Boolean,
    onToggle: () -> Unit,
    label: String = "More info",
) {
    TooltipBox(
        positionProvider = TooltipDefaults.rememberTooltipPositionProvider(TooltipAnchorPosition.Above),
        tooltip = { PlainTooltip { Text(if (expanded) "Hide info" else label) } },
        state = rememberTooltipState(),
    ) {
        IconButton(onClick = onToggle) {
            Icon(
                imageVector = WiperZIcons.Info,
                contentDescription = if (expanded) "Hide info" else label,
                tint = if (expanded) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IconAction(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    enabled: Boolean = true,
    tint: Color = MaterialTheme.colorScheme.onSurface,
    filled: Boolean = false,
    tonal: Boolean = false,
) {
    TooltipBox(
        positionProvider = TooltipDefaults.rememberTooltipPositionProvider(TooltipAnchorPosition.Above),
        tooltip = { PlainTooltip { Text(label) } },
        state = rememberTooltipState(),
    ) {
        when {
            filled -> FilledIconButton(onClick = onClick, enabled = enabled) {
                Icon(imageVector = icon, contentDescription = label)
            }
            tonal -> FilledTonalIconButton(onClick = onClick, enabled = enabled) {
                Icon(imageVector = icon, contentDescription = label)
            }
            else -> IconButton(
                onClick = onClick,
                enabled = enabled,
                colors = IconButtonDefaults.iconButtonColors(contentColor = tint),
            ) {
                Icon(imageVector = icon, contentDescription = label)
            }
        }
    }
}

const val WiperZAnimDurationMs = 500

@Composable
fun WiperZExpandable(
    visible: Boolean,
    content: @Composable AnimatedVisibilityScope.() -> Unit,
) {
    val specFloat = tween<Float>(durationMillis = WiperZAnimDurationMs, easing = EaseInOut)
    val specSize = tween<androidx.compose.ui.unit.IntSize>(durationMillis = WiperZAnimDurationMs, easing = EaseInOut)
    AnimatedVisibility(
        visible = visible,
        enter = expandVertically(animationSpec = specSize) + fadeIn(animationSpec = specFloat),
        exit = shrinkVertically(animationSpec = specSize) + fadeOut(animationSpec = specFloat),
        content = content,
    )
}
