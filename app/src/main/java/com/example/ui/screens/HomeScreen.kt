package com.example.ui.screens

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.GameUiState
import com.example.R
import com.example.model.GameCatalog
import com.example.model.GameScreen
import com.example.model.WorldTimeTheme
import com.example.ui.components.Sheru3DLogo
import com.example.ui.components.SheruCoinsChip
import com.example.ui.components.SheruLionAvatar
import com.example.ui.theme.SheruBorder
import com.example.ui.theme.SheruBrightGold
import com.example.ui.theme.SheruElectricBlue
import com.example.ui.theme.SheruObsidian
import com.example.ui.theme.SheruRoyalGold
import com.example.ui.theme.SheruSurface
import com.example.ui.theme.SheruSurfaceElevated
import com.example.ui.theme.SheruTextPrimary
import com.example.ui.theme.SheruTextSecondary

@Composable
fun HomeScreen(
  uiState: GameUiState,
  onPlayNow: () -> Unit,
  onNavigate: (GameScreen) -> Unit,
  onToggleTheme: () -> Unit,
) {
  val infinite = rememberInfiniteTransition(label = "home_bg")
  val bgScale by
    infinite.animateFloat(
      initialValue = 1.02f,
      targetValue = 1.09f,
      animationSpec = infiniteRepeatable(tween(9000), RepeatMode.Reverse),
      label = "bg_scale",
    )
  val playGlow by
    infinite.animateFloat(
      initialValue = 0.98f,
      targetValue = 1.03f,
      animationSpec = infiniteRepeatable(tween(1500), RepeatMode.Reverse),
      label = "play_glow",
    )

  val selectedVehicle = GameCatalog.vehicles.find { it.id == uiState.selectedVehicleId } ?: GameCatalog.vehicles.first()
  val isNight = uiState.timeTheme == WorldTimeTheme.NIGHT

  Box(modifier = Modifier.fillMaxSize().background(SheruObsidian)) {
    // Cinematic 3D city backdrop
    Image(
      painter = painterResource(id = R.drawable.sheru_city_backdrop_1796412533689),
      contentDescription = "Sheru City Open World Backdrop",
      contentScale = ContentScale.Crop,
      modifier =
        Modifier.fillMaxSize().graphicsLayer {
          scaleX = bgScale
          scaleY = bgScale
        },
    )

    // Atmospheric gradient scrim (darker in Night mode, crisp blue-obsidian in Day mode)
    Box(
      modifier =
        Modifier.fillMaxSize()
          .background(
            Brush.verticalGradient(
              colors =
                listOf(
                  SheruObsidian.copy(alpha = if (isNight) 0.86f else 0.72f),
                  SheruObsidian.copy(alpha = if (isNight) 0.34f else 0.22f),
                  SheruObsidian.copy(alpha = 0.94f),
                )
            )
          )
    )

    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.SpaceBetween,
      modifier =
        Modifier.fillMaxSize()
          .statusBarsPadding()
          .navigationBarsPadding()
          .padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
      // Top Utility Bar: Profile · Coins · Theme · Settings
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth(),
      ) {
        // Profile Button
        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier =
            Modifier.clip(RoundedCornerShape(14.dp))
              .background(SheruSurface.copy(alpha = 0.88f))
              .border(1.dp, SheruRoyalGold.copy(alpha = 0.55f), RoundedCornerShape(14.dp))
              .clickable { onNavigate(GameScreen.PROFILE) }
              .padding(horizontal = 10.dp, vertical = 6.dp),
        ) {
          SheruLionAvatar(size = 40.dp, cornerRadius = 10.dp, showBlueGlow = false)
          Spacer(modifier = Modifier.width(10.dp))
          Column {
            Text(
              text = uiState.playerName,
              color = SheruTextPrimary,
              fontWeight = FontWeight.ExtraBold,
              fontSize = 13.sp,
              maxLines = 1,
            )
            Text(
              text = "LVL ${uiState.level} · PROFILE",
              color = SheruElectricBlue,
              fontWeight = FontWeight.Bold,
              fontSize = 10.sp,
              maxLines = 1,
            )
          }
        }

        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          SheruCoinsChip(coins = uiState.coins)

          IconButton(
            onClick = onToggleTheme,
            modifier =
              Modifier.size(44.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(SheruSurface.copy(alpha = 0.88f))
                .border(1.dp, SheruBorder, RoundedCornerShape(12.dp)),
          ) {
            Icon(
              imageVector = if (isNight) Icons.Rounded.NightsStay else Icons.Rounded.WbSunny,
              contentDescription = "Toggle Day or Night Theme",
              tint = if (isNight) SheruElectricBlue else SheruRoyalGold,
            )
          }

          IconButton(
            onClick = { onNavigate(GameScreen.SETTINGS) },
            modifier =
              Modifier.size(44.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(SheruSurface.copy(alpha = 0.88f))
                .border(1.dp, SheruBorder, RoundedCornerShape(12.dp)),
          ) {
            Icon(
              imageVector = Icons.Rounded.Settings,
              contentDescription = "Settings",
              tint = SheruTextPrimary,
            )
          }
        }
      }

      // Upper Hero Logo
      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.padding(top = 6.dp),
      ) {
        Sheru3DLogo(compact = false)
        Spacer(modifier = Modifier.height(10.dp))
        Text(
          text = "ACTIVE RIDE: ${selectedVehicle.name.uppercase()}  ·  ${uiState.timeTheme.label.uppercase()}",
          color = SheruTextSecondary,
          fontSize = 11.sp,
          fontWeight = FontWeight.Bold,
          letterSpacing = 1.2.sp,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }

      // Lower Focal Anchor: PLAY NOW + Navigation Dock
      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.widthIn(max = 620.dp).fillMaxWidth(),
      ) {
        // Large Glowing PLAY NOW Button
        Box(
          contentAlignment = Alignment.Center,
          modifier =
            Modifier.scale(playGlow)
              .widthIn(min = 240.dp, max = 340.dp)
              .fillMaxWidth(0.78f)
              .height(62.dp)
              .shadow(24.dp, RoundedCornerShape(18.dp), ambientColor = SheruElectricBlue, spotColor = SheruRoyalGold)
              .clip(RoundedCornerShape(18.dp))
              .background(
                Brush.horizontalGradient(listOf(SheruRoyalGold, SheruBrightGold, SheruRoyalGold))
              )
              .border(2.dp, Color.White.copy(alpha = 0.65f), RoundedCornerShape(18.dp))
              .clickable(onClick = onPlayNow),
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector = Icons.Rounded.PlayArrow,
              contentDescription = null,
              tint = SheruObsidian,
              modifier = Modifier.size(30.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = "PLAY NOW",
              color = SheruObsidian,
              fontWeight = FontWeight.Black,
              fontSize = 20.sp,
              letterSpacing = 2.sp,
              maxLines = 1,
            )
          }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Clean 5-button Gaming Dock: Garage, Character, Map, Shop, Settings
        Row(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          modifier =
            Modifier.fillMaxWidth()
              .clip(RoundedCornerShape(18.dp))
              .background(SheruSurface.copy(alpha = 0.90f))
              .border(1.dp, SheruBorder, RoundedCornerShape(18.dp))
              .padding(8.dp),
        ) {
          HomeDockButton(
            label = "Garage",
            icon = Icons.Rounded.DirectionsCar,
            accent = SheruRoyalGold,
            onClick = { onNavigate(GameScreen.GARAGE) },
            modifier = Modifier.weight(1f),
          )
          HomeDockButton(
            label = "Character",
            icon = Icons.Rounded.Person,
            accent = SheruElectricBlue,
            onClick = { onNavigate(GameScreen.CHARACTER) },
            modifier = Modifier.weight(1f),
          )
          HomeDockButton(
            label = "Map",
            icon = Icons.Rounded.Map,
            accent = SheruElectricBlue,
            onClick = { onNavigate(GameScreen.WORLD_MAP) },
            modifier = Modifier.weight(1f),
          )
          HomeDockButton(
            label = "Shop",
            icon = Icons.Rounded.ShoppingBag,
            accent = SheruRoyalGold,
            onClick = { onNavigate(GameScreen.SHOP) },
            modifier = Modifier.weight(1f),
          )
          HomeDockButton(
            label = "Settings",
            icon = Icons.Rounded.Settings,
            accent = SheruTextSecondary,
            onClick = { onNavigate(GameScreen.SETTINGS) },
            modifier = Modifier.weight(1f),
          )
        }
      }
    }
  }
}

@Composable
private fun HomeDockButton(
  label: String,
  icon: ImageVector,
  accent: Color,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.Center,
    modifier =
      modifier
        .height(62.dp)
        .clip(RoundedCornerShape(12.dp))
        .background(SheruSurfaceElevated.copy(alpha = 0.85f))
        .border(1.dp, SheruBorder.copy(alpha = 0.7f), RoundedCornerShape(12.dp))
        .clickable(onClick = onClick)
        .padding(horizontal = 4.dp, vertical = 6.dp),
  ) {
    Icon(
      imageVector = icon,
      contentDescription = label,
      tint = accent,
      modifier = Modifier.size(22.dp),
    )
    Spacer(modifier = Modifier.height(4.dp))
    Text(
      text = label,
      color = SheruTextPrimary,
      fontSize = 11.sp,
      fontWeight = FontWeight.Bold,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
  }
}
