package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.DirectionsRun
import androidx.compose.material.icons.automirrored.rounded.ExitToApp
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Cameraswitch
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocalGasStation
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.GameUiState
import com.example.engine3d.GameInputController
import com.example.engine3d.OpenWorldViewport
import com.example.engine3d.WorldRenderConfig
import com.example.model.ControlScheme
import com.example.model.GameCatalog
import com.example.model.GameScreen
import com.example.model.GameplayTelemetry
import com.example.model.WorldTimeTheme
import com.example.ui.components.Sheru3DLogo
import com.example.ui.components.SheruPrimaryActionButton
import com.example.ui.theme.SheruBorder
import com.example.ui.theme.SheruBrightGold
import com.example.ui.theme.SheruCrimson
import com.example.ui.theme.SheruElectricBlue
import com.example.ui.theme.SheruEmerald
import com.example.ui.theme.SheruObsidian
import com.example.ui.theme.SheruRoyalGold
import com.example.ui.theme.SheruSurface
import com.example.ui.theme.SheruSurfaceElevated
import com.example.ui.theme.SheruTextPrimary
import com.example.ui.theme.SheruTextSecondary
import kotlin.math.sqrt

@Composable
fun GameplayScreen(
  uiState: GameUiState,
  onTelemetry: (GameplayTelemetry) -> Unit,
  onTogglePause: (Boolean?) -> Unit,
  onToggleTheme: () -> Unit,
  onCycleCamera: () -> Unit,
  onRefuel: () -> Unit,
  onNavigate: (GameScreen) -> Unit,
) {
  val input = remember { GameInputController() }
  var sprintOn by remember { mutableStateOf(false) }

  val activeOutfit =
    GameCatalog.outfits.find { it.id == uiState.selectedOutfitId } ?: GameCatalog.outfits.first()
  val paintHex = uiState.vehiclePaintColors[uiState.selectedVehicleId] ?: 0xFF141824

  val renderConfig =
    WorldRenderConfig(
      timeTheme = uiState.timeTheme,
      graphicsQuality = uiState.graphicsQuality,
      selectedVehicleId = uiState.selectedVehicleId,
      selectedPaintHex = paintHex,
      neonUnderglow = uiState.neonUnderglowEnabled,
      outfit = activeOutfit,
      equipCrown = uiState.equipCrown,
      equipShades = uiState.equipSunglasses,
      equipChains = uiState.equipGoldChains,
      equipAura = uiState.equipBlueAura,
      cameraSensitivity = uiState.cameraSensitivity,
      cameraDistanceMode = uiState.cameraDistanceMode,
      fuelCapacityLevel = uiState.fuelTankUpgradeLevel,
      nitroCapacityLevel = uiState.nitroCapacityUpgradeLevel,
      isPaused = uiState.isPaused,
    )

  val t = uiState.telemetry
  val isNight = uiState.timeTheme == WorldTimeTheme.NIGHT

  Box(modifier = Modifier.fillMaxSize().background(SheruObsidian)) {
    // 1. Real-time 3D OpenGL ES Open World Canvas
    OpenWorldViewport(
      input = input,
      config = renderConfig,
      fastTravelRequest = uiState.fastTravelRequest,
      fastTravelCounter = uiState.fastTravelCounter,
      refuelCounter = uiState.refuelRequestCounter,
      onTelemetry = onTelemetry,
      modifier = Modifier.fillMaxSize(),
    )

    // 2. Top HUD: Mini-map (Left) & Quick Actions (Right)
    Row(
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.Top,
      modifier =
        Modifier.fillMaxWidth()
          .statusBarsPadding()
          .padding(horizontal = 14.dp, vertical = 10.dp),
    ) {
      // Top-Left Mini-Map Radar + District Label
      Column {
        MiniMapRadar(
          playerX = t.playerX,
          playerZ = t.playerZ,
          playerYawRad = t.playerYawRad,
          onClick = { onNavigate(GameScreen.WORLD_MAP) },
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
          text = t.currentDistrict,
          color = SheruTextPrimary,
          fontSize = 11.sp,
          fontWeight = FontWeight.Bold,
          maxLines = 1,
          modifier =
            Modifier.clip(RoundedCornerShape(8.dp))
              .background(SheruObsidian.copy(alpha = 0.78f))
              .border(1.dp, SheruBorder.copy(alpha = 0.7f), RoundedCornerShape(8.dp))
              .padding(horizontal = 8.dp, vertical = 4.dp),
        )
      }

      // Top-Right Action Strip: Speed/Vehicle badge + Day/Night + Camera + Pause
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        if (t.nearFuelStation) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier =
              Modifier.clip(RoundedCornerShape(10.dp))
                .background(SheruEmerald.copy(alpha = 0.22f))
                .border(1.dp, SheruEmerald, RoundedCornerShape(10.dp))
                .clickable(onClick = onRefuel)
                .padding(horizontal = 10.dp, vertical = 7.dp),
          ) {
            Icon(Icons.Rounded.LocalGasStation, contentDescription = "Refuel", tint = SheruEmerald, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text("REFUEL", color = SheruEmerald, fontSize = 11.sp, fontWeight = FontWeight.Black)
          }
        }

        HudIconButton(
          icon = if (isNight) Icons.Rounded.NightsStay else Icons.Rounded.WbSunny,
          tint = if (isNight) SheruElectricBlue else SheruRoyalGold,
          description = "Switch Day or Night",
          onClick = onToggleTheme,
        )
        HudIconButton(
          icon = Icons.Rounded.Cameraswitch,
          tint = SheruTextPrimary,
          description = "Switch Camera Angle",
          onClick = onCycleCamera,
        )
        HudIconButton(
          icon = Icons.Rounded.Pause,
          tint = SheruRoyalGold,
          description = "Pause Game",
          onClick = { onTogglePause(true) },
        )
      }
    }

    // 3. Bottom HUD Controls: Left (Joystick or Steer) & Right (Drive/Foot + Speedometer/Fuel)
    Row(
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.Bottom,
      modifier =
        Modifier.align(Alignment.BottomCenter)
          .fillMaxWidth()
          .navigationBarsPadding()
          .padding(horizontal = 16.dp, vertical = 14.dp),
    ) {
      // Left Side: Virtual Joystick OR Left/Right Steer Buttons
      if (uiState.controlScheme == ControlScheme.JOYSTICK || !t.isDriving) {
        VirtualJoystick(
          onMove = { x, y ->
            input.joyX = x
            input.joyY = y
          }
        )
      } else {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.Bottom) {
          HoldControlButton(
            label = "LEFT",
            icon = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
            accent = SheruElectricBlue,
            onHoldChange = { input.steerLeftPressed = it },
          )
          HoldControlButton(
            label = "RIGHT",
            icon = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            accent = SheruElectricBlue,
            onHoldChange = { input.steerRightPressed = it },
          )
        }
      }

      // Center-Right Speedometer & Fuel Display when Driving (or Vehicle Entry Prompt)
      Column(
        horizontalAlignment = Alignment.End,
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        // Vehicle Enter / Exit Button (appears when driving OR near a vehicle)
        if (t.isDriving || t.nearbyVehicleName != null) {
          val label =
            if (t.isDriving) "EXIT ${t.activeVehicleName.uppercase()}"
            else "ENTER ${t.nearbyVehicleName!!.uppercase()}"
          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier =
              Modifier.clip(RoundedCornerShape(14.dp))
                .background(
                  if (t.isDriving) SheruSurfaceElevated.copy(alpha = 0.92f)
                  else SheruRoyalGold
                )
                .border(
                  1.5.dp,
                  if (t.isDriving) SheruRoyalGold else Color.White,
                  RoundedCornerShape(14.dp),
                )
                .clickable { input.enterExitTriggerCounter++ }
                .padding(horizontal = 14.dp, vertical = 10.dp),
          ) {
            Icon(
              imageVector = if (t.isDriving) Icons.AutoMirrored.Rounded.ExitToApp else Icons.Rounded.DirectionsCar,
              contentDescription = label,
              tint = if (t.isDriving) SheruRoyalGold else SheruObsidian,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = label,
              color = if (t.isDriving) SheruTextPrimary else SheruObsidian,
              fontSize = 11.sp,
              fontWeight = FontWeight.Black,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }

        if (t.isDriving) {
          // Speedometer & Fuel Gauge + Gas/Brake/Nitro
          Row(
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            SpeedometerAndFuelPanel(
              speedKmh = t.speedKmh,
              fuelPercent = t.fuelPercent,
              nitroPercent = t.nitroPercent,
              nitroActive = t.nitroActive,
            )

            Column(
              horizontalAlignment = Alignment.End,
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              HoldControlButton(
                label = "NITRO",
                icon = Icons.Rounded.Bolt,
                accent = SheruElectricBlue,
                sizeDp = 56,
                onHoldChange = { input.nitroPressed = it },
              )
              Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                HoldControlButton(
                  label = "BRAKE",
                  icon = Icons.Rounded.Pause,
                  accent = SheruCrimson,
                  sizeDp = 64,
                  onHoldChange = { input.brakePressed = it },
                )
                HoldControlButton(
                  label = "GAS",
                  icon = Icons.Rounded.ArrowUpward,
                  accent = SheruRoyalGold,
                  sizeDp = 72,
                  onHoldChange = { input.acceleratePressed = it },
                )
              }
            }
          }
        } else {
          // On-Foot Controls: Jump & Run (Sprint)
          Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(
              contentAlignment = Alignment.Center,
              modifier =
                Modifier.size(64.dp)
                  .clip(CircleShape)
                  .background(
                    if (sprintOn) SheruElectricBlue else SheruSurface.copy(alpha = 0.88f)
                  )
                  .border(
                    2.dp,
                    if (sprintOn) Color.White else SheruElectricBlue,
                    CircleShape,
                  )
                  .clickable {
                    sprintOn = !sprintOn
                    input.sprintActive = sprintOn
                  },
            ) {
              Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                  imageVector = Icons.AutoMirrored.Rounded.DirectionsRun,
                  contentDescription = "Run",
                  tint = if (sprintOn) SheruObsidian else SheruElectricBlue,
                  modifier = Modifier.size(24.dp),
                )
                Text(
                  text = if (sprintOn) "RUN ON" else "RUN",
                  color = if (sprintOn) SheruObsidian else SheruTextPrimary,
                  fontSize = 9.sp,
                  fontWeight = FontWeight.Black,
                )
              }
            }

            Box(
              contentAlignment = Alignment.Center,
              modifier =
                Modifier.size(68.dp)
                  .clip(CircleShape)
                  .background(SheruSurface.copy(alpha = 0.88f))
                  .border(2.dp, SheruRoyalGold, CircleShape)
                  .clickable { input.jumpTriggerCounter++ },
            ) {
              Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                  imageVector = Icons.Rounded.ArrowUpward,
                  contentDescription = "Jump",
                  tint = SheruRoyalGold,
                  modifier = Modifier.size(26.dp),
                )
                Text(
                  text = "JUMP",
                  color = SheruTextPrimary,
                  fontSize = 9.sp,
                  fontWeight = FontWeight.Black,
                )
              }
            }
          }
        }
      }
    }

    // 4. Pause Menu Overlay
    AnimatedVisibility(
      visible = uiState.isPaused,
      enter = fadeIn(),
      exit = fadeOut(),
    ) {
      Box(
        contentAlignment = Alignment.Center,
        modifier =
          Modifier.fillMaxSize()
            .background(SheruObsidian.copy(alpha = 0.86f))
            .clickable(enabled = false) {},
      ) {
        Column(
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(12.dp),
          modifier =
            Modifier.padding(24.dp)
              .widthIn(max = 380.dp)
              .fillMaxWidth()
              .clip(RoundedCornerShape(22.dp))
              .background(SheruSurface)
              .border(1.5.dp, SheruRoyalGold.copy(alpha = 0.7f), RoundedCornerShape(22.dp))
              .padding(22.dp),
        ) {
          Sheru3DLogo(compact = true)
          Text(
            text = "GAME PAUSED",
            color = SheruTextSecondary,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 2.sp,
          )
          Spacer(modifier = Modifier.height(4.dp))

          SheruPrimaryActionButton(
            label = "RESUME WORLD",
            icon = Icons.Rounded.PlayArrow,
            goldStyle = true,
            onClick = { onTogglePause(false) },
            modifier = Modifier.fillMaxWidth(),
          )
          SheruPrimaryActionButton(
            label = if (isNight) "SWITCH TO DAYLIGHT" else "SWITCH TO NIGHT NEON",
            icon = if (isNight) Icons.Rounded.WbSunny else Icons.Rounded.NightsStay,
            goldStyle = false,
            onClick = onToggleTheme,
            modifier = Modifier.fillMaxWidth(),
          )
          Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            PauseSecondaryButton("WORLD MAP", Icons.Rounded.Map, { onNavigate(GameScreen.WORLD_MAP) }, Modifier.weight(1f))
            PauseSecondaryButton("GARAGE", Icons.Rounded.DirectionsCar, { onNavigate(GameScreen.GARAGE) }, Modifier.weight(1f))
          }
          Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            PauseSecondaryButton("SETTINGS", Icons.Rounded.Settings, { onNavigate(GameScreen.SETTINGS) }, Modifier.weight(1f))
            PauseSecondaryButton("MAIN MENU", Icons.Rounded.Home, { onNavigate(GameScreen.HOME) }, Modifier.weight(1f))
          }
        }
      }
    }
  }
}

@Composable
private fun PauseSecondaryButton(
  label: String,
  icon: ImageVector,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Row(
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.Center,
    modifier =
      modifier
        .height(46.dp)
        .clip(RoundedCornerShape(12.dp))
        .background(SheruSurfaceElevated)
        .border(1.dp, SheruBorder, RoundedCornerShape(12.dp))
        .clickable(onClick = onClick)
        .padding(horizontal = 8.dp),
  ) {
    Icon(icon, contentDescription = null, tint = SheruElectricBlue, modifier = Modifier.size(16.dp))
    Spacer(modifier = Modifier.width(6.dp))
    Text(label, color = SheruTextPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1)
  }
}

@Composable
private fun HudIconButton(
  icon: ImageVector,
  tint: Color,
  description: String,
  onClick: () -> Unit,
) {
  IconButton(
    onClick = onClick,
    modifier =
      Modifier.size(44.dp)
        .clip(RoundedCornerShape(12.dp))
        .background(SheruObsidian.copy(alpha = 0.82f))
        .border(1.dp, SheruBorder, RoundedCornerShape(12.dp)),
  ) {
    Icon(imageVector = icon, contentDescription = description, tint = tint)
  }
}

@Composable
private fun MiniMapRadar(
  playerX: Float,
  playerZ: Float,
  playerYawRad: Float,
  onClick: () -> Unit,
) {
  Box(
    modifier =
      Modifier.size(104.dp)
        .clip(RoundedCornerShape(16.dp))
        .background(SheruObsidian.copy(alpha = 0.85f))
        .border(1.5.dp, SheruElectricBlue.copy(alpha = 0.8f), RoundedCornerShape(16.dp))
        .clickable(onClick = onClick)
        .padding(4.dp)
  ) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      val w = size.width
      val h = size.height
      val scale = w / 260f
      fun toScreen(wx: Float, wz: Float): Offset =
        Offset(w * 0.5f + wx * scale, h * 0.5f + wz * scale)

      // Park patch
      val parkTL = toScreen(40f, -26f)
      drawRect(Color(0xFF1E5C38), parkTL, Size(50f * scale, 88f * scale))
      // Village patch
      val vilTL = toScreen(-120f, 15f)
      drawRect(Color(0xFF3E5A36), vilTL, Size(64f * scale, 76f * scale))

      // Highways
      val nsRoad = toScreen(-7f, -125f)
      drawRect(Color(0xFF283448), nsRoad, Size(14f * scale, 240f * scale))
      val ewRoad = toScreen(-110f, -7f)
      drawRect(Color(0xFF283448), ewRoad, Size(220f * scale, 14f * scale))
      drawRect(Color(0xFF283448), toScreen(-90f, -62f), Size(180f * scale, 12f * scale))
      drawRect(Color(0xFF283448), toScreen(-95f, 44f), Size(190f * scale, 12f * scale))

      // Fuel station dots
      drawCircle(Color(0xFF00C2FF), radius = 3.2f, center = toScreen(16f, -14f))
      drawCircle(Color(0xFF00C2FF), radius = 3.2f, center = toScreen(-44f, 4f))

      // Player heading arrow
      val p = toScreen(playerX, playerZ)
      val yawDeg = Math.toDegrees(playerYawRad.toDouble()).toFloat()
      rotate(degrees = -yawDeg + 180f, pivot = p) {
        val path =
          Path().apply {
            moveTo(p.x, p.y - 7f)
            lineTo(p.x - 5f, p.y + 5f)
            lineTo(p.x, p.y + 2f)
            lineTo(p.x + 5f, p.y + 5f)
            close()
          }
        drawPath(path, Color(0xFFF5B82E))
      }
    }
    Text(
      text = "MAP",
      color = SheruElectricBlue,
      fontSize = 8.sp,
      fontWeight = FontWeight.Black,
      modifier = Modifier.align(Alignment.BottomEnd).padding(3.dp),
    )
  }
}

@Composable
private fun VirtualJoystick(onMove: (Float, Float) -> Unit) {
  var knobOffset by remember { mutableStateOf(Offset.Zero) }

  Box(
    contentAlignment = Alignment.Center,
    modifier =
      Modifier.size(124.dp)
        .clip(CircleShape)
        .background(SheruObsidian.copy(alpha = 0.55f))
        .border(2.dp, SheruElectricBlue.copy(alpha = 0.65f), CircleShape)
        .pointerInput(Unit) {
          awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = false)
            val center = Offset(size.width / 2f, size.height / 2f)
            val maxRadiusPx = size.width * 0.36f
            fun updateStick(pos: Offset) {
              val dx = pos.x - center.x
              val dy = pos.y - center.y
              val dist = sqrt(dx * dx + dy * dy)
              val clamped = dist.coerceAtMost(maxRadiusPx)
              val nx = if (dist > 1f) (dx / dist) * (clamped / maxRadiusPx) else 0f
              val ny = if (dist > 1f) (dy / dist) * (clamped / maxRadiusPx) else 0f
              knobOffset = Offset(nx * maxRadiusPx, ny * maxRadiusPx)
              // +Y forward means dragging UP (-dy) yields +1 joyY
              onMove(nx, -ny)
            }
            updateStick(down.position)
            while (true) {
              val event = awaitPointerEvent()
              val change = event.changes.firstOrNull { it.id == down.id }
              if (change == null || !change.pressed) {
                knobOffset = Offset.Zero
                onMove(0f, 0f)
                break
              }
              updateStick(change.position)
              change.consume()
            }
          }
        },
  ) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      val center = Offset(size.width / 2f, size.height / 2f)
      drawCircle(Color.White.copy(alpha = 0.12f), radius = size.minDimension * 0.34f, center = center)
      val knobPos = center + knobOffset
      drawCircle(SheruElectricBlue.copy(alpha = 0.35f), radius = 28.dp.toPx(), center = knobPos)
      drawCircle(SheruRoyalGold, radius = 20.dp.toPx(), center = knobPos)
    }
  }
}

@Composable
private fun HoldControlButton(
  label: String,
  icon: ImageVector,
  accent: Color,
  sizeDp: Int = 62,
  onHoldChange: (Boolean) -> Unit,
) {
  var pressed by remember { mutableStateOf(false) }

  Box(
    contentAlignment = Alignment.Center,
    modifier =
      Modifier.size(sizeDp.dp)
        .clip(RoundedCornerShape(18.dp))
        .background(if (pressed) accent else SheruObsidian.copy(alpha = 0.78f))
        .border(2.dp, if (pressed) Color.White else accent, RoundedCornerShape(18.dp))
        .pointerInput(Unit) {
          awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = false)
            pressed = true
            onHoldChange(true)
            while (true) {
              val event = awaitPointerEvent()
              val change = event.changes.firstOrNull { it.id == down.id }
              if (change == null || !change.pressed) {
                pressed = false
                onHoldChange(false)
                break
              }
              change.consume()
            }
          }
        },
  ) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
      Icon(
        imageVector = icon,
        contentDescription = label,
        tint = if (pressed) SheruObsidian else accent,
        modifier = Modifier.size(24.dp),
      )
      Text(
        text = label,
        color = if (pressed) SheruObsidian else SheruTextPrimary,
        fontSize = 9.sp,
        fontWeight = FontWeight.Black,
      )
    }
  }
}

@Composable
private fun SpeedometerAndFuelPanel(
  speedKmh: Int,
  fuelPercent: Float,
  nitroPercent: Float,
  nitroActive: Boolean,
) {
  Column(
    horizontalAlignment = Alignment.End,
    modifier =
      Modifier.width(126.dp)
        .clip(RoundedCornerShape(14.dp))
        .background(SheruObsidian.copy(alpha = 0.85f))
        .border(1.dp, if (nitroActive) SheruElectricBlue else SheruBorder, RoundedCornerShape(14.dp))
        .padding(horizontal = 10.dp, vertical = 8.dp),
  ) {
    Row(verticalAlignment = Alignment.Bottom) {
      Text(
        text = speedKmh.toString(),
        color = if (nitroActive) SheruElectricBlue else SheruBrightGold,
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.Black,
        fontSize = 24.sp,
      )
      Spacer(modifier = Modifier.width(4.dp))
      Text(
        text = "KM/H",
        color = SheruTextSecondary,
        fontSize = 10.sp,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(bottom = 3.dp),
      )
    }
    Spacer(modifier = Modifier.height(6.dp))
    // Fuel bar
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
      modifier = Modifier.fillMaxWidth(),
    ) {
      Text("FUEL", color = SheruTextSecondary, fontSize = 9.sp, fontWeight = FontWeight.Bold)
      Text("${fuelPercent.toInt()}%", color = SheruTextPrimary, fontSize = 9.sp, fontWeight = FontWeight.Bold)
    }
    Box(
      modifier =
        Modifier.fillMaxWidth()
          .height(5.dp)
          .clip(CircleShape)
          .background(SheruSurfaceElevated)
    ) {
      Box(
        modifier =
          Modifier.fillMaxWidth((fuelPercent / 100f).coerceIn(0f, 1f))
            .height(5.dp)
            .background(if (fuelPercent < 20f) SheruCrimson else SheruRoyalGold)
      )
    }
    Spacer(modifier = Modifier.height(4.dp))
    // Nitro bar
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
      modifier = Modifier.fillMaxWidth(),
    ) {
      Text("NITRO", color = SheruTextSecondary, fontSize = 9.sp, fontWeight = FontWeight.Bold)
      Text("${nitroPercent.toInt()}%", color = SheruElectricBlue, fontSize = 9.sp, fontWeight = FontWeight.Bold)
    }
    Box(
      modifier =
        Modifier.fillMaxWidth()
          .height(5.dp)
          .clip(CircleShape)
          .background(SheruSurfaceElevated)
    ) {
      Box(
        modifier =
          Modifier.fillMaxWidth((nitroPercent / 100f).coerceIn(0f, 1f))
            .height(5.dp)
            .background(SheruElectricBlue)
      )
    }
  }
}
