package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.MilitaryTech
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.AscentBrass
import com.example.ui.theme.AscentLightBlue
import com.example.ui.theme.AscentNavy
import com.example.ui.theme.LocalAscentTokens
import com.example.ui.theme.PlayfairDisplayFamily
import kotlin.math.roundToInt

enum class AscentButtonStyle {
    PRIMARY,
    SECONDARY,
    OUTLINE,
    DANGER
}

/**
 * 1. AscentButton: Minimum 48.dp touch target, spring press feedback, high-contrast labels.
 */
@Composable
fun AscentButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: AscentButtonStyle = AscentButtonStyle.PRIMARY,
    leadingIcon: ImageVector? = null,
    enabled: Boolean = true,
    testTagName: String? = null
) {
    val tokens = LocalAscentTokens.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled) 0.97f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "button_press_scale"
    )

    val taggedModifier = modifier
        .scale(scale)
        .minimumInteractiveComponentSize()
        .heightIn(min = 48.dp)
        .let { if (testTagName != null) it.testTag(testTagName) else it }

    when (style) {
        AscentButtonStyle.OUTLINE -> {
            OutlinedButton(
                onClick = onClick,
                enabled = enabled,
                interactionSource = interactionSource,
                shape = RoundedCornerShape(tokens.buttonRadius),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)),
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
                modifier = taggedModifier
            ) {
                if (leadingIcon != null) {
                    Icon(
                        imageVector = leadingIcon,
                        contentDescription = text,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                }
                Text(
                    text = text,
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
        else -> {
            val containerColor = when (style) {
                AscentButtonStyle.PRIMARY -> MaterialTheme.colorScheme.primary
                AscentButtonStyle.SECONDARY -> MaterialTheme.colorScheme.primaryContainer
                AscentButtonStyle.DANGER -> tokens.statusOverdue
                AscentButtonStyle.OUTLINE -> MaterialTheme.colorScheme.surface
            }
            val contentColor = when (style) {
                AscentButtonStyle.PRIMARY -> MaterialTheme.colorScheme.onPrimary
                AscentButtonStyle.SECONDARY -> MaterialTheme.colorScheme.onPrimaryContainer
                AscentButtonStyle.DANGER -> Color.White
                AscentButtonStyle.OUTLINE -> MaterialTheme.colorScheme.primary
            }

            Button(
                onClick = onClick,
                enabled = enabled,
                interactionSource = interactionSource,
                shape = RoundedCornerShape(tokens.buttonRadius),
                colors = ButtonDefaults.buttonColors(
                    containerColor = containerColor,
                    contentColor = contentColor
                ),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                modifier = taggedModifier
            ) {
                if (leadingIcon != null) {
                    Icon(
                        imageVector = leadingIcon,
                        contentDescription = text,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                }
                Text(
                    text = text,
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}

/**
 * 2. AscentCard: 14.dp radius, 1.dp pale navy hairline border, very soft elevation.
 */
@Composable
fun AscentCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    accentTopRule: Boolean = false,
    contentPadding: PaddingValues = PaddingValues(18.dp),
    testTagName: String? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val tokens = LocalAscentTokens.current
    val shape = RoundedCornerShape(tokens.cardRadius)
    val baseModifier = modifier
        .fillMaxWidth()
        .let { if (testTagName != null) it.testTag(testTagName) else it }

    Card(
        shape = shape,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(tokens.hairlineWidth, tokens.hairlineBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = if (onClick != null) {
            baseModifier
                .clip(shape)
                .clickable(onClick = onClick)
        } else {
            baseModifier
        }
    ) {
        if (accentTopRule) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp)
                    .background(tokens.brassAccent)
            )
        }
        Column(
            modifier = Modifier.padding(contentPadding),
            content = content
        )
    }
}

/**
 * 3. SectionHeader: Letter-spaced small-caps style label with thin muted brass divider line underneath.
 */
@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    trailingActionText: String? = null,
    onTrailingActionClick: (() -> Unit)? = null
) {
    val tokens = LocalAscentTokens.current
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title.uppercase(),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.SemiBold
            )
            if (trailingActionText != null && onTrailingActionClick != null) {
                Text(
                    text = trailingActionText,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .clickable(onClick = onTrailingActionClick)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }
        Spacer(Modifier.height(6.dp))
        HorizontalDivider(
            thickness = 1.dp,
            color = tokens.brassAccent.copy(alpha = 0.65f)
        )
    }
}

/**
 * 4. ProgressRing: Slim animated progress ring that fills smoothly on load.
 */
@Composable
fun ProgressRing(
    progress: Float,
    label: String,
    modifier: Modifier = Modifier,
    size: Dp = 68.dp,
    strokeWidth: Dp = 5.dp,
    subtitle: String? = null
) {
    val tokens = LocalAscentTokens.current
    val clamped = progress.coerceIn(0f, 1f)
    var targetProgress by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(clamped) {
        targetProgress = clamped
    }
    val animatedProgress by animateFloatAsState(
        targetValue = targetProgress,
        animationSpec = tween(durationMillis = 280, easing = FastOutSlowInEasing),
        label = "progress_ring_fill"
    )

    val trackColor = tokens.hairlineBorder
    val progressColor = if (tokens.isDark) AscentLightBlue else AscentNavy
    val brassDotColor = tokens.brassAccent
    val pct = (clamped * 100).roundToInt()

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier.semantics {
            contentDescription = "$label progress $pct percent"
        }
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(size)
        ) {
            Canvas(modifier = Modifier.size(size)) {
                val strokePx = strokeWidth.toPx()
                drawArc(
                    color = trackColor,
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    style = Stroke(width = strokePx)
                )
                drawArc(
                    color = progressColor,
                    startAngle = -90f,
                    sweepAngle = 360f * animatedProgress,
                    useCenter = false,
                    style = Stroke(width = strokePx, cap = StrokeCap.Round)
                )
                if (animatedProgress >= 0.99f) {
                    drawArc(
                        color = brassDotColor,
                        startAngle = -90f,
                        sweepAngle = 360f,
                        useCenter = false,
                        style = Stroke(width = strokePx * 0.5f)
                    )
                }
            }
            Text(
                text = "$pct%",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontFamily = PlayfairDisplayFamily
                ),
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        if (!subtitle.isNullOrBlank()) {
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}

enum class BadgeTone {
    BRASS_CREST,
    DONE_SAGE,
    SOON_AMBER,
    OVERDUE_BRICK,
    NEUTRAL_BLUE
}

/**
 * 5. CrestBadge: Small crest-style achievement or muted collegiate status badge.
 */
@Composable
fun CrestBadge(
    text: String,
    modifier: Modifier = Modifier,
    tone: BadgeTone = BadgeTone.BRASS_CREST,
    showCrestIcon: Boolean = false
) {
    val tokens = LocalAscentTokens.current
    val (bgColor, fgColor, borderColor) = when (tone) {
        BadgeTone.BRASS_CREST -> Triple(
            tokens.brassSurface,
            tokens.brassAccent,
            tokens.brassAccent.copy(alpha = 0.5f)
        )
        BadgeTone.DONE_SAGE -> Triple(
            tokens.statusDoneBg,
            tokens.statusDone,
            tokens.statusDone.copy(alpha = 0.35f)
        )
        BadgeTone.SOON_AMBER -> Triple(
            tokens.statusSoonBg,
            tokens.statusSoon,
            tokens.statusSoon.copy(alpha = 0.35f)
        )
        BadgeTone.OVERDUE_BRICK -> Triple(
            tokens.statusOverdueBg,
            tokens.statusOverdue,
            tokens.statusOverdue.copy(alpha = 0.35f)
        )
        BadgeTone.NEUTRAL_BLUE -> Triple(
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
            MaterialTheme.colorScheme.onSurface,
            tokens.hairlineBorder
        )
    }

    Surface(
        color = bgColor,
        shape = RoundedCornerShape(6.dp),
        border = BorderStroke(1.dp, borderColor),
        modifier = modifier
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        ) {
            if (showCrestIcon) {
                Icon(
                    imageVector = Icons.Outlined.Shield,
                    contentDescription = text,
                    tint = fgColor,
                    modifier = Modifier.size(13.dp)
                )
                Spacer(Modifier.width(4.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall,
                color = fgColor,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

/**
 * 6. AscentInput: Accessible collegiate text input with optional character counter.
 */
@Composable
fun AscentInput(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    singleLine: Boolean = true,
    maxChars: Int? = null,
    helperText: String? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    testTagName: String? = null
) {
    val tokens = LocalAscentTokens.current
    Column(modifier = modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = value,
            onValueChange = { newVal ->
                if (maxChars == null || newVal.length <= maxChars) {
                    onValueChange(newVal)
                }
            },
            label = { Text(label) },
            placeholder = if (placeholder.isNotBlank()) {
                { Text(placeholder) }
            } else null,
            singleLine = singleLine,
            keyboardOptions = keyboardOptions,
            shape = RoundedCornerShape(tokens.buttonRadius),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = tokens.hairlineBorder,
                focusedContainerColor = MaterialTheme.colorScheme.surface,
                unfocusedContainerColor = MaterialTheme.colorScheme.surface
            ),
            modifier = Modifier
                .fillMaxWidth()
                .let { if (testTagName != null) it.testTag(testTagName) else it }
        )
        if (maxChars != null || !helperText.isNullOrBlank()) {
            Spacer(Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = helperText.orEmpty(),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (maxChars != null) {
                    val remaining = maxChars - value.length
                    Text(
                        text = "${value.length} / $maxChars chars",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (remaining < 15) tokens.statusSoon else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

/**
 * 7. EmptyState: Short, encouraging serif line and a single clear action.
 */
@Composable
fun EmptyState(
    serifQuote: String,
    supportingText: String,
    actionLabel: String,
    onActionClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector = Icons.Outlined.MilitaryTech
) {
    val tokens = LocalAscentTokens.current
    AscentCard(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(24.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(tokens.brassSurface)
                    .border(1.dp, tokens.brassAccent.copy(alpha = 0.5f), CircleShape)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = serifQuote,
                    tint = tokens.brassAccent,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(Modifier.height(14.dp))
            Text(
                text = serifQuote,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = supportingText,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(16.dp))
            AscentButton(
                text = actionLabel,
                onClick = onActionClick,
                style = AscentButtonStyle.PRIMARY
            )
        }
    }
}
