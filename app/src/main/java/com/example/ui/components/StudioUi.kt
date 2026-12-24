package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CanvasAmbientGradient
import com.example.ui.theme.EmberOrange
import com.example.ui.theme.SaliMonoFontFamily
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceCardBorder
import com.example.ui.theme.SurfaceObsidianElevated
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TextTertiary
import com.example.ui.theme.VioletPrimary

/**
 * Centered responsive canvas for hub screens so phone layouts feel spacious
 * and tablets/foldables stay within an optimal 760dp reading measure.
 */
@Composable
fun StudioPageFrame(
  modifier: Modifier = Modifier,
  maxWidth: Dp = 760.dp,
  content: @Composable BoxScope.() -> Unit
) {
  Box(
    modifier = modifier
      .fillMaxSize()
      .background(CanvasAmbientGradient)
      .drawBehind {
        // Subtle ambient violet bloom (top-start) + warm ember glow (bottom-end)
        drawCircle(
          brush = Brush.radialGradient(
            colors = listOf(VioletPrimary.copy(alpha = 0.13f), Color.Transparent),
            center = Offset(size.width * 0.15f, size.height * 0.08f),
            radius = size.maxDimension * 0.55f
          ),
          radius = size.maxDimension * 0.55f,
          center = Offset(size.width * 0.15f, size.height * 0.08f)
        )
        drawCircle(
          brush = Brush.radialGradient(
            colors = listOf(EmberOrange.copy(alpha = 0.09f), Color.Transparent),
            center = Offset(size.width * 0.90f, size.height * 0.88f),
            radius = size.maxDimension * 0.45f
          ),
          radius = size.maxDimension * 0.45f,
          center = Offset(size.width * 0.90f, size.height * 0.88f)
        )
      },
    contentAlignment = Alignment.TopCenter
  ) {
    Box(
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = maxWidth),
      content = content
    )
  }
}

/**
 * Unified top section header across all hub tabs with an accented icon badge,
 * title, concise subtitle, and optional trailing action or status pill.
 */
@Composable
fun StudioSectionHeader(
  icon: ImageVector,
  title: String,
  subtitle: String,
  accent: Color = VioletPrimary,
  modifier: Modifier = Modifier,
  trailing: (@Composable () -> Unit)? = null
) {
  Row(
    modifier = modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically
  ) {
    Row(
      modifier = Modifier.weight(1f),
      verticalAlignment = Alignment.CenterVertically
    ) {
      Box(
        modifier = Modifier
          .size(40.dp)
          .clip(RoundedCornerShape(12.dp))
          .background(
            Brush.linearGradient(
              listOf(accent.copy(alpha = 0.22f), accent.copy(alpha = 0.08f))
            )
          )
          .border(1.dp, accent.copy(alpha = 0.38f), RoundedCornerShape(12.dp)),
        contentAlignment = Alignment.Center
      ) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = accent,
          modifier = Modifier.size(20.dp)
        )
      }
      Spacer(modifier = Modifier.width(12.dp))
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = title,
          color = TextPrimary,
          fontSize = 18.sp,
          fontWeight = FontWeight.Bold,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis
        )
        Text(
          text = subtitle,
          color = TextSecondary,
          fontSize = 11.5.sp,
          lineHeight = 16.sp,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis
        )
      }
    }

    if (trailing != null) {
      Spacer(modifier = Modifier.width(10.dp))
      trailing()
    }
  }
}

/**
 * Elevated obsidian card with subtle border hierarchy and consistent inner padding.
 */
@Composable
fun StudioCard(
  modifier: Modifier = Modifier,
  borderColor: Color = SurfaceCardBorder,
  containerColor: Color = SurfaceCard,
  cornerRadius: Dp = 18.dp,
  contentPadding: Dp = 14.dp,
  content: @Composable ColumnScope.() -> Unit
) {
  val borderBrush = Brush.verticalGradient(
    colors = listOf(
      borderColor.copy(alpha = (borderColor.alpha * 1.15f).coerceAtMost(1f)),
      borderColor.copy(alpha = (borderColor.alpha * 0.72f).coerceAtLeast(0.2f))
    )
  )
  Surface(
    modifier = modifier.fillMaxWidth(),
    shape = RoundedCornerShape(cornerRadius),
    color = containerColor.copy(alpha = 0.92f),
    border = BorderStroke(1.dp, borderBrush),
    tonalElevation = 2.dp
  ) {
    Column(
      modifier = Modifier.padding(contentPadding),
      content = content
    )
  }
}

/**
 * Compact pill badge with an optional glowing indicator dot.
 */
@Composable
fun StudioPillBadge(
  text: String,
  accent: Color,
  modifier: Modifier = Modifier,
  showDot: Boolean = false,
  monospace: Boolean = false
) {
  Row(
    modifier = modifier
      .clip(RoundedCornerShape(999.dp))
      .background(accent.copy(alpha = 0.14f))
      .border(1.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(999.dp))
      .padding(horizontal = 9.dp, vertical = 4.dp),
    verticalAlignment = Alignment.CenterVertically
  ) {
    if (showDot) {
      Box(
        modifier = Modifier
          .size(6.dp)
          .clip(CircleShape)
          .background(accent)
      )
      Spacer(modifier = Modifier.width(5.dp))
    }
    Text(
      text = text,
      color = accent,
      fontSize = 10.5.sp,
      fontWeight = FontWeight.SemiBold,
      fontFamily = if (monospace) SaliMonoFontFamily else null,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis
    )
  }
}

/**
 * Telemetry KPI stat tile with tabular figures so live updates never shift layout.
 */
@Composable
fun StudioStatTile(
  label: String,
  value: String,
  accent: Color,
  modifier: Modifier = Modifier,
  subValue: String? = null
) {
  Column(
    modifier = modifier
      .clip(RoundedCornerShape(13.dp))
      .background(SurfaceObsidianElevated)
      .border(1.dp, SurfaceCardBorder, RoundedCornerShape(13.dp))
      .padding(horizontal = 10.dp, vertical = 9.dp)
  ) {
    Text(
      text = label,
      color = TextTertiary,
      fontSize = 10.sp,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis
    )
    Text(
      text = value,
      color = accent,
      fontSize = 14.sp,
      fontWeight = FontWeight.Bold,
      fontFamily = SaliMonoFontFamily,
      style = TextStyle(fontFeatureSettings = "tnum"),
      maxLines = 1,
      overflow = TextOverflow.Ellipsis
    )
    if (!subValue.isNullOrBlank()) {
      Text(
        text = subValue,
        color = TextSecondary,
        fontSize = 9.5.sp,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
      )
    }
  }
}

/**
 * Friendly, cohesive empty state with a subtle glowing icon halo and optional action button.
 */
@Composable
fun StudioEmptyState(
  icon: ImageVector,
  title: String,
  description: String,
  accent: Color = VioletPrimary,
  modifier: Modifier = Modifier,
  action: (@Composable () -> Unit)? = null
) {
  Column(
    modifier = modifier
      .fillMaxWidth()
      .padding(horizontal = 20.dp, vertical = 28.dp),
    horizontalAlignment = Alignment.CenterHorizontally
  ) {
    Box(
      modifier = Modifier
        .size(64.dp)
        .clip(CircleShape)
        .background(
          Brush.radialGradient(
            colors = listOf(accent.copy(alpha = 0.24f), accent.copy(alpha = 0.04f))
          )
        )
        .border(1.dp, accent.copy(alpha = 0.35f), CircleShape),
      contentAlignment = Alignment.Center
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = accent,
        modifier = Modifier.size(28.dp)
      )
    }
    Spacer(modifier = Modifier.height(12.dp))
    Text(
      text = title,
      color = TextPrimary,
      fontSize = 14.5.sp,
      fontWeight = FontWeight.Bold,
      textAlign = TextAlign.Center
    )
    Spacer(modifier = Modifier.height(5.dp))
    Text(
      text = description,
      color = TextSecondary,
      fontSize = 11.5.sp,
      lineHeight = 18.sp,
      textAlign = TextAlign.Center
    )
    if (action != null) {
      Spacer(modifier = Modifier.height(14.dp))
      action()
    }
  }
}
