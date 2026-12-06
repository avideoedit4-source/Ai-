package com.example.ui.screens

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.GameUiState
import com.example.model.ControlScheme
import com.example.model.GameCatalog
import com.example.model.GraphicsQuality
import com.example.model.WorldTimeTheme
import com.example.ui.components.SheruLionAvatar
import com.example.ui.components.SheruPrimaryActionButton
import com.example.ui.components.SheruTopSubpageBar
import com.example.ui.theme.SheruBorder
import com.example.ui.theme.SheruCrimson
import com.example.ui.theme.SheruElectricBlue
import com.example.ui.theme.SheruEmerald
import com.example.ui.theme.SheruObsidian
import com.example.ui.theme.SheruRoyalGold
import com.example.ui.theme.SheruSurface
import com.example.ui.theme.SheruSurfaceElevated
import com.example.ui.theme.SheruTextPrimary
import com.example.ui.theme.SheruTextSecondary
import java.util.Locale

@Composable
fun ProfileScreen(
  uiState: GameUiState,
  onBack: () -> Unit,
  onUpdateName: (String) -> Unit,
) {
  var showEditDialog by remember { mutableStateOf(false) }
  var draftName by remember(uiState.playerName) { mutableStateOf(uiState.playerName) }
  val xpProgress = (uiState.xp % 250) / 250f

  Column(
    modifier = Modifier.fillMaxSize().background(SheruObsidian).navigationBarsPadding()
  ) {
    SheruTopSubpageBar(
      title = "PLAYER PROFILE",
      coins = uiState.coins,
      onBack = onBack,
    )

    Column(
      verticalArrangement = Arrangement.spacedBy(14.dp),
      modifier =
        Modifier.fillMaxSize()
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
      // Hero Profile Card with 1:1 Sheru Gaming Logo Avatar
      Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier =
          Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(
              Brush.linearGradient(listOf(SheruSurfaceElevated, SheruSurface))
            )
            .border(1.5.dp, SheruRoyalGold.copy(alpha = 0.65f), RoundedCornerShape(20.dp))
            .padding(16.dp),
      ) {
        SheruLionAvatar(size = 104.dp, cornerRadius = 18.dp)
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
              text = uiState.playerName,
              color = SheruTextPrimary,
              fontSize = 20.sp,
              fontWeight = FontWeight.Black,
              maxLines = 1,
            )
            IconButton(onClick = { showEditDialog = true }, modifier = Modifier.size(32.dp)) {
              Icon(Icons.Rounded.Edit, contentDescription = "Edit Name", tint = SheruElectricBlue, modifier = Modifier.size(16.dp))
            }
          }
          Text(
            text = "ROYAL APEX SOVEREIGN · LEVEL ${uiState.level}",
            color = SheruRoyalGold,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp,
          )
          Spacer(modifier = Modifier.height(10.dp))
          Box(
            modifier =
              Modifier.fillMaxWidth()
                .height(8.dp)
                .clip(CircleShape)
                .background(SheruObsidian)
          ) {
            Box(
              modifier =
                Modifier.fillMaxWidth(xpProgress.coerceIn(0.08f, 1f))
                  .height(8.dp)
                  .background(Brush.horizontalGradient(listOf(SheruElectricBlue, SheruRoyalGold)))
            )
          }
          Spacer(modifier = Modifier.height(4.dp))
          Text(
            text = "${uiState.xp} XP · ${250 - (uiState.xp % 250)} XP to Level ${uiState.level + 1}",
            color = SheruTextSecondary,
            fontSize = 11.sp,
          )
        }
      }

      // Career Telemetry Stats Grid
      Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
        ProfileStatTile(
          label = "DISTANCE",
          value = String.format(Locale.US, "%.2f km", uiState.distanceDrivenKm),
          accent = SheruElectricBlue,
          modifier = Modifier.weight(1f),
        )
        ProfileStatTile(
          label = "TOP SPEED",
          value = "${uiState.topSpeedReachedKmh} km/h",
          accent = SheruRoyalGold,
          modifier = Modifier.weight(1f),
        )
      }
      Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
        ProfileStatTile(
          label = "VEHICLES",
          value = "${uiState.ownedVehicleIds.size} / ${GameCatalog.vehicles.size}",
          accent = SheruEmerald,
          modifier = Modifier.weight(1f),
        )
        ProfileStatTile(
          label = "OUTFITS",
          value = "${uiState.ownedOutfitIds.size} / ${GameCatalog.outfits.size}",
          accent = SheruRoyalGold,
          modifier = Modifier.weight(1f),
        )
      }

      // Royal Achievements
      Text(
        text = "ACHIEVEMENTS",
        color = SheruTextSecondary,
        fontSize = 12.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 1.4.sp,
      )
      GameCatalog.achievements.forEach { ach ->
        val current =
          when (ach.id) {
            "cruiser" -> uiState.distanceDrivenKm
            "speed_king" -> uiState.topSpeedReachedKmh.toFloat()
            "collector" -> uiState.ownedVehicleIds.size.toFloat()
            else -> if (uiState.exploredNightMode) 1f else 0f
          }
        val completed = current >= ach.targetValue
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
          modifier =
            Modifier.fillMaxWidth()
              .clip(RoundedCornerShape(14.dp))
              .background(SheruSurface)
              .border(1.dp, if (completed) SheruEmerald.copy(alpha = 0.6f) else SheruBorder, RoundedCornerShape(14.dp))
              .padding(14.dp),
        ) {
          Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            Icon(
              imageVector = if (completed) Icons.Rounded.CheckCircle else Icons.Rounded.EmojiEvents,
              contentDescription = null,
              tint = if (completed) SheruEmerald else SheruRoyalGold,
              modifier = Modifier.size(22.dp),
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column {
              Text(ach.title, color = SheruTextPrimary, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
              Text(ach.description, color = SheruTextSecondary, fontSize = 12.sp)
            }
          }
          Text(
            text = if (completed) "DONE" else "+${ach.rewardCoins}",
            color = if (completed) SheruEmerald else SheruRoyalGold,
            fontSize = 12.sp,
            fontWeight = FontWeight.Black,
          )
        }
      }
    }
  }

  if (showEditDialog) {
    AlertDialog(
      onDismissRequest = { showEditDialog = false },
      containerColor = SheruSurface,
      title = { Text("Edit Player Callsign", color = SheruTextPrimary, fontWeight = FontWeight.Bold) },
      text = {
        OutlinedTextField(
          value = draftName,
          onValueChange = { draftName = it },
          singleLine = true,
          label = { Text("Callsign") },
        )
      },
      confirmButton = {
        TextButton(
          onClick = {
            onUpdateName(draftName)
            showEditDialog = false
          }
        ) {
          Text("SAVE", color = SheruRoyalGold, fontWeight = FontWeight.Black)
        }
      },
      dismissButton = {
        TextButton(onClick = { showEditDialog = false }) {
          Text("CANCEL", color = SheruTextSecondary)
        }
      },
    )
  }
}

@Composable
private fun ProfileStatTile(
  label: String,
  value: String,
  accent: Color,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier =
      modifier
        .clip(RoundedCornerShape(14.dp))
        .background(SheruSurface)
        .border(1.dp, SheruBorder, RoundedCornerShape(14.dp))
        .padding(14.dp),
  ) {
    Text(label, color = SheruTextSecondary, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
    Spacer(modifier = Modifier.height(6.dp))
    Text(
      text = value,
      color = accent,
      fontFamily = FontFamily.Monospace,
      fontSize = 18.sp,
      fontWeight = FontWeight.Black,
    )
  }
}

@Composable
fun SettingsScreen(
  uiState: GameUiState,
  onBack: () -> Unit,
  onSetTheme: (WorldTimeTheme) -> Unit,
  onSetGraphics: (GraphicsQuality) -> Unit,
  onSetControls: (ControlScheme) -> Unit,
  onSetSound: (Boolean) -> Unit,
  onSetHaptics: (Boolean) -> Unit,
  onSetSensitivity: (Float) -> Unit,
  onResetProgress: () -> Unit,
) {
  var confirmReset by remember { mutableStateOf(false) }

  Column(
    modifier = Modifier.fillMaxSize().background(SheruObsidian).navigationBarsPadding()
  ) {
    SheruTopSubpageBar(
      title = "GAME SETTINGS",
      coins = uiState.coins,
      onBack = onBack,
    )

    Column(
      verticalArrangement = Arrangement.spacedBy(14.dp),
      modifier =
        Modifier.fillMaxSize()
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
      // Day / Night World Theme
      SettingsCard("WORLD TIME & LIGHTING") {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
          WorldTimeTheme.entries.forEach { theme ->
            val active = uiState.timeTheme == theme
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.Center,
              modifier =
                Modifier.weight(1f)
                  .height(48.dp)
                  .clip(RoundedCornerShape(12.dp))
                  .background(if (active) SheruRoyalGold else SheruSurfaceElevated)
                  .border(1.dp, if (active) Color.White else SheruBorder, RoundedCornerShape(12.dp))
                  .clickable { onSetTheme(theme) },
            ) {
              Icon(
                imageVector = if (theme == WorldTimeTheme.DAY) Icons.Rounded.WbSunny else Icons.Rounded.NightsStay,
                contentDescription = null,
                tint = if (active) SheruObsidian else SheruElectricBlue,
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = theme.label,
                color = if (active) SheruObsidian else SheruTextPrimary,
                fontSize = 13.sp,
                fontWeight = FontWeight.ExtraBold,
              )
            }
          }
        }
      }

      // Graphics Quality (Small APK / Battery vs Ultra)
      SettingsCard("LOW-POLY GRAPHICS QUALITY") {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
          GraphicsQuality.entries.forEach { q ->
            val active = uiState.graphicsQuality == q
            Box(
              contentAlignment = Alignment.Center,
              modifier =
                Modifier.weight(1f)
                  .height(46.dp)
                  .clip(RoundedCornerShape(10.dp))
                  .background(if (active) SheruElectricBlue else SheruSurfaceElevated)
                  .border(1.dp, if (active) Color.White else SheruBorder, RoundedCornerShape(10.dp))
                  .clickable { onSetGraphics(q) }
                  .padding(horizontal = 6.dp),
            ) {
              Text(
                text = q.label,
                color = if (active) SheruObsidian else SheruTextPrimary,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
              )
            }
          }
        }
      }

      // Mobile Driving Control Scheme
      SettingsCard("MOBILE DRIVING CONTROLS") {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
          ControlScheme.entries.forEach { scheme ->
            val active = uiState.controlScheme == scheme
            Box(
              contentAlignment = Alignment.Center,
              modifier =
                Modifier.weight(1f)
                  .height(46.dp)
                  .clip(RoundedCornerShape(10.dp))
                  .background(if (active) SheruRoyalGold else SheruSurfaceElevated)
                  .border(1.dp, if (active) Color.White else SheruBorder, RoundedCornerShape(10.dp))
                  .clickable { onSetControls(scheme) },
            ) {
              Text(
                text = scheme.label,
                color = if (active) SheruObsidian else SheruTextPrimary,
                fontSize = 12.sp,
                fontWeight = FontWeight.ExtraBold,
              )
            }
          }
        }
      }

      // Camera Sensitivity + Audio/Haptics
      SettingsCard("CAMERA & FEEDBACK") {
        Row(
          horizontalArrangement = Arrangement.SpaceBetween,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text("Camera Orbit Sensitivity", color = SheruTextPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
          Text("${(uiState.cameraSensitivity * 100).toInt()}%", color = SheruElectricBlue, fontSize = 13.sp, fontWeight = FontWeight.Bold)
        }
        Slider(
          value = uiState.cameraSensitivity,
          onValueChange = onSetSensitivity,
          valueRange = 0.2f..1.5f,
          colors = SliderDefaults.colors(thumbColor = SheruRoyalGold, activeTrackColor = SheruElectricBlue),
        )
        SettingsSwitchRow("Sound Effects", uiState.soundEnabled, onSetSound)
        SettingsSwitchRow("Haptic Vibration", uiState.hapticsEnabled, onSetHaptics)
      }

      // Reset Progress
      SheruPrimaryActionButton(
        label = "RESET SAVE DATA",
        icon = Icons.Rounded.RestartAlt,
        goldStyle = false,
        onClick = { confirmReset = true },
        modifier = Modifier.fillMaxWidth(),
      )
    }
  }

  if (confirmReset) {
    AlertDialog(
      onDismissRequest = { confirmReset = false },
      containerColor = SheruSurface,
      title = { Text("Reset Game Progress?", color = SheruCrimson, fontWeight = FontWeight.Bold) },
      text = { Text("This clears unlocked vehicles, outfits, coins, and career stats.", color = SheruTextSecondary) },
      confirmButton = {
        TextButton(
          onClick = {
            onResetProgress()
            confirmReset = false
          }
        ) {
          Text("RESET", color = SheruCrimson, fontWeight = FontWeight.Black)
        }
      },
      dismissButton = {
        TextButton(onClick = { confirmReset = false }) {
          Text("CANCEL", color = SheruTextPrimary)
        }
      },
    )
  }
}

@Composable
private fun SettingsCard(title: String, content: @Composable () -> Unit) {
  Column(
    verticalArrangement = Arrangement.spacedBy(10.dp),
    modifier =
      Modifier.fillMaxWidth()
        .clip(RoundedCornerShape(16.dp))
        .background(SheruSurface)
        .border(1.dp, SheruBorder, RoundedCornerShape(16.dp))
        .padding(14.dp),
  ) {
    Text(title, color = SheruTextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
    content()
  }
}

@Composable
private fun SettingsSwitchRow(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
  Row(
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
    modifier = Modifier.fillMaxWidth(),
  ) {
    Text(label, color = SheruTextPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
    Switch(
      checked = checked,
      onCheckedChange = onCheckedChange,
      colors = SwitchDefaults.colors(checkedThumbColor = SheruObsidian, checkedTrackColor = SheruRoyalGold),
    )
  }
}
