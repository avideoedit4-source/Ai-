package com.example.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.SheruBorder
import com.example.ui.theme.SheruBrightGold
import com.example.ui.theme.SheruDeepBlue
import com.example.ui.theme.SheruElectricBlue
import com.example.ui.theme.SheruObsidian
import com.example.ui.theme.SheruRoyalGold
import com.example.ui.theme.SheruSurface
import com.example.ui.theme.SheruSurfaceElevated
import com.example.ui.theme.SheruTextPrimary
import com.example.ui.theme.SheruTextSecondary

@Composable
fun SheruLionAvatar(
  size: Dp,
  modifier: Modifier = Modifier,
  cornerRadius: Dp = 18.dp,
  showBlueGlow: Boolean = true,
) {
  val borderBrush =
    Brush.linearGradient(listOf(SheruBrightGold, SheruRoyalGold, SheruElectricBlue))
  Box(
    modifier =
      modifier
        .size(size)
        .then(
          if (showBlueGlow) {
            Modifier.shadow(16.dp, RoundedCornerShape(cornerRadius), ambientColor = SheruElectricBlue, spotColor = SheruRoyalGold)
          } else {
            Modifier
          }
        )
        .clip(RoundedCornerShape(cornerRadius))
        .border(2.dp, borderBrush, RoundedCornerShape(cornerRadius))
        .background(SheruObsidian)
  ) {
    Image(
      painter = painterResource(id = R.drawable.sheru_lion_avatar_1796412533608),
      contentDescription = "Sheru Gaming Royal White Lion Mascot",
      contentScale = ContentScale.Crop,
      modifier = Modifier.fillMaxSize(),
    )
  }
}

@Composable
fun Sheru3DLogo(compact: Boolean = false, modifier: Modifier = Modifier) {
  Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = modifier) {
    val mainSize = if (compact) 24.sp else 34.sp
    val subSize = if (compact) 13.sp else 16.sp
    Text(
      text = "SHERU SHERU",
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
      style =
        TextStyle(
          brush = Brush.verticalGradient(listOf(Color.White, SheruBrightGold, SheruRoyalGold)),
          fontWeight = FontWeight.Black,
          fontSize = mainSize,
          letterSpacing = 3.sp,
          shadow = Shadow(color = SheruDeepBlue, offset = Offset(0f, 5f), blurRadius = 14f),
        ),
    )
    Text(
      text = "GAMING",
      maxLines = 1,
      style =
        TextStyle(
          brush = Brush.horizontalGradient(listOf(SheruElectricBlue, Color.White, SheruElectricBlue)),
          fontWeight = FontWeight.ExtraBold,
          fontSize = subSize,
          letterSpacing = 7.sp,
          shadow = Shadow(color = Color.Black, offset = Offset(0f, 3f), blurRadius = 8f),
        ),
    )
    if (!compact) {
      Spacer(modifier = Modifier.height(6.dp))
      Text(
        text = "YOUR WORLD. YOUR RULES.",
        maxLines = 1,
        color = SheruTextSecondary,
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 2.6.sp,
      )
    }
  }
}

@Composable
fun SheruCoinsChip(coins: Int, modifier: Modifier = Modifier) {
  Row(
    verticalAlignment = Alignment.CenterVertically,
    modifier =
      modifier
        .clip(RoundedCornerShape(12.dp))
        .background(SheruSurfaceElevated.copy(alpha = 0.92f))
        .border(1.dp, SheruRoyalGold.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
        .padding(horizontal = 12.dp, vertical = 7.dp),
  ) {
    Icon(
      imageVector = Icons.Rounded.MonetizationOn,
      contentDescription = "Sheru Coins",
      tint = SheruRoyalGold,
      modifier = Modifier.size(18.dp),
    )
    Spacer(modifier = Modifier.width(6.dp))
    Text(
      text = coins.toString(),
      color = SheruTextPrimary,
      fontWeight = FontWeight.ExtraBold,
      fontSize = 14.sp,
      maxLines = 1,
    )
  }
}

@Composable
fun SheruTopSubpageBar(
  title: String,
  coins: Int,
  onBack: () -> Unit,
  modifier: Modifier = Modifier,
  trailingContent: @Composable (() -> Unit)? = null,
) {
  Row(
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
    modifier =
      modifier
        .fillMaxWidth()
        .background(SheruObsidian.copy(alpha = 0.92f))
        .statusBarsPadding()
        .padding(horizontal = 16.dp, vertical = 10.dp),
  ) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
      IconButton(
        onClick = onBack,
        modifier =
          Modifier.size(44.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(SheruSurfaceElevated)
            .border(1.dp, SheruBorder, RoundedCornerShape(12.dp)),
      ) {
        Icon(
          imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
          contentDescription = "Back",
          tint = SheruTextPrimary,
        )
      }
      Spacer(modifier = Modifier.width(12.dp))
      Text(
        text = title,
        style = MaterialTheme.typography.headlineMedium,
        color = SheruTextPrimary,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
      trailingContent?.invoke()
      SheruCoinsChip(coins = coins)
    }
  }
}

@Composable
fun SheruPrimaryActionButton(
  label: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  icon: ImageVector? = null,
  goldStyle: Boolean = true,
  enabled: Boolean = true,
) {
  val bgBrush =
    if (!enabled) {
      Brush.horizontalGradient(listOf(SheruSurfaceElevated, SheruSurface))
    } else if (goldStyle) {
      Brush.horizontalGradient(listOf(SheruRoyalGold, SheruBrightGold, SheruRoyalGold))
    } else {
      Brush.horizontalGradient(listOf(SheruDeepBlue, SheruElectricBlue))
    }
  val textColor =
    if (!enabled) SheruTextSecondary
    else if (goldStyle) SheruObsidian
    else SheruObsidian

  Surface(
    color = Color.Transparent,
    shape = RoundedCornerShape(14.dp),
    modifier =
      modifier
        .height(50.dp)
        .shadow(if (enabled) 12.dp else 0.dp, RoundedCornerShape(14.dp), ambientColor = if (goldStyle) SheruRoyalGold else SheruElectricBlue)
        .clip(RoundedCornerShape(14.dp))
        .background(bgBrush)
        .clickable(enabled = enabled, onClick = onClick),
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.Center,
      modifier = Modifier.padding(horizontal = 20.dp),
    ) {
      if (icon != null) {
        Icon(imageVector = icon, contentDescription = null, tint = textColor, modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.width(8.dp))
      }
      Text(
        text = label,
        color = textColor,
        fontWeight = FontWeight.Black,
        fontSize = 14.sp,
        letterSpacing = 1.sp,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
fun SheruStatBar(
  label: String,
  value: Float,
  accentColor: Color = SheruElectricBlue,
  modifier: Modifier = Modifier,
) {
  Column(modifier = modifier.fillMaxWidth()) {
    Row(
      horizontalArrangement = Arrangement.SpaceBetween,
      modifier = Modifier.fillMaxWidth(),
    ) {
      Text(text = label, color = SheruTextSecondary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
      Text(text = "${(value * 100).toInt()}%", color = SheruTextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
    }
    Spacer(modifier = Modifier.height(5.dp))
    Box(
      modifier =
        Modifier.fillMaxWidth()
          .height(7.dp)
          .clip(CircleShape)
          .background(SheruObsidian)
          .border(0.5.dp, SheruBorder, CircleShape)
    ) {
      Box(
        modifier =
          Modifier.fillMaxWidth(value.coerceIn(0.05f, 1f))
            .height(7.dp)
            .clip(CircleShape)
            .background(Brush.horizontalGradient(listOf(accentColor.copy(alpha = 0.7f), accentColor)))
      )
    }
  }
}
