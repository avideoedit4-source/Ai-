package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.DirectionsRun
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.TwoWheeler
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.GameUiState
import com.example.R
import com.example.engine3d.Showcase3DViewport
import com.example.engine3d.ShowcaseSubject
import com.example.model.GameCatalog
import com.example.ui.components.SheruPrimaryActionButton
import com.example.ui.components.SheruStatBar
import com.example.ui.components.SheruTopSubpageBar
import com.example.ui.theme.SheruBorder
import com.example.ui.theme.SheruElectricBlue
import com.example.ui.theme.SheruEmerald
import com.example.ui.theme.SheruObsidian
import com.example.ui.theme.SheruRoyalGold
import com.example.ui.theme.SheruSurface
import com.example.ui.theme.SheruSurfaceElevated
import com.example.ui.theme.SheruTextPrimary
import com.example.ui.theme.SheruTextSecondary

@Composable
fun GarageScreen(
  uiState: GameUiState,
  onBack: () -> Unit,
  onSelectVehicle: (String) -> Unit,
  onPurchaseVehicle: (String) -> Boolean,
  onSetPaint: (String, Long) -> Unit,
  onToggleUnderglow: () -> Unit,
  onDriveNow: () -> Unit,
) {
  var previewVehicleId by remember(uiState.selectedVehicleId) {
    mutableStateOf(uiState.selectedVehicleId)
  }
  val previewSpec =
    GameCatalog.vehicles.find { it.id == previewVehicleId } ?: GameCatalog.vehicles.first()
  val isOwned = uiState.ownedVehicleIds.contains(previewSpec.id)
  val isEquipped = uiState.selectedVehicleId == previewSpec.id
  val paintHex = uiState.vehiclePaintColors[previewSpec.id] ?: previewSpec.defaultColorHex

  Column(
    modifier = Modifier.fillMaxSize().background(SheruObsidian).navigationBarsPadding()
  ) {
    SheruTopSubpageBar(
      title = "VEHICLE GARAGE",
      coins = uiState.coins,
      onBack = onBack,
    )

    // 3D Showroom Preview Viewport
    Box(modifier = Modifier.fillMaxWidth().weight(0.46f)) {
      Image(
        painter = painterResource(id = R.drawable.sheru_garage_backdrop_1796412535232),
        contentDescription = null,
        contentScale = ContentScale.Crop,
        modifier = Modifier.fillMaxSize().alpha(0.30f),
      )
      Showcase3DViewport(
        subject =
          ShowcaseSubject.Vehicle(
            vehicleId = previewSpec.id,
            paintHex = paintHex,
            underglow = uiState.neonUnderglowEnabled,
          ),
        modifier = Modifier.fillMaxSize(),
      )
      // Subtle bottom scrim + drag hint
      Box(
        modifier =
          Modifier.align(Alignment.BottomCenter)
            .fillMaxWidth()
            .background(Brush.verticalGradient(listOf(Color.Transparent, SheruObsidian)))
            .padding(horizontal = 16.dp, vertical = 10.dp)
      ) {
        Row(
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column {
            Text(
              text = previewSpec.category.label.uppercase(),
              color = SheruElectricBlue,
              fontSize = 10.sp,
              fontWeight = FontWeight.Black,
              letterSpacing = 1.6.sp,
            )
            Text(
              text = previewSpec.name,
              color = SheruTextPrimary,
              fontSize = 22.sp,
              fontWeight = FontWeight.Black,
            )
            Text(
              text = previewSpec.subtitle,
              color = SheruTextSecondary,
              fontSize = 12.sp,
            )
          }
          Text(
            text = "DRAG TO ROTATE 360°",
            color = SheruTextSecondary,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
          )
        }
      }
    }

    // Vehicle Details, Paint & Selector
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .weight(0.54f)
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 16.dp, vertical = 8.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      // Vehicle Selector Row
      LazyRow(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(vertical = 2.dp),
      ) {
        items(GameCatalog.vehicles) { vehicle ->
          val owned = uiState.ownedVehicleIds.contains(vehicle.id)
          val selected = previewSpec.id == vehicle.id
          Column(
            modifier =
              Modifier.width(156.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(if (selected) SheruSurfaceElevated else SheruSurface)
                .border(
                  1.5.dp,
                  if (selected) SheruRoyalGold else SheruBorder,
                  RoundedCornerShape(14.dp),
                )
                .clickable { previewVehicleId = vehicle.id }
                .padding(10.dp),
          ) {
            Row(
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
              modifier = Modifier.fillMaxWidth(),
            ) {
              Icon(
                imageVector = if (vehicle.isBike) Icons.Rounded.TwoWheeler else Icons.Rounded.DirectionsCar,
                contentDescription = null,
                tint = if (selected) SheruRoyalGold else SheruElectricBlue,
                modifier = Modifier.size(20.dp),
              )
              if (!owned) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Icon(Icons.Rounded.Lock, contentDescription = null, tint = SheruRoyalGold, modifier = Modifier.size(13.dp))
                  Spacer(modifier = Modifier.width(3.dp))
                  Text("${vehicle.priceCoins}", color = SheruRoyalGold, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
              } else if (uiState.selectedVehicleId == vehicle.id) {
                Icon(Icons.Rounded.CheckCircle, contentDescription = "Active", tint = SheruEmerald, modifier = Modifier.size(16.dp))
              }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
              text = vehicle.name,
              color = SheruTextPrimary,
              fontSize = 13.sp,
              fontWeight = FontWeight.ExtraBold,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            Text(
              text = "${vehicle.topSpeedKmh} KM/H",
              color = SheruTextSecondary,
              fontSize = 11.sp,
            )
          }
        }
      }

      // Paint Swatches & Neon Underglow
      Row(
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
        modifier =
          Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(SheruSurface)
            .border(1.dp, SheruBorder, RoundedCornerShape(14.dp))
            .padding(horizontal = 14.dp, vertical = 10.dp),
      ) {
        Column {
          Text("CUSTOM PAINT", color = SheruTextSecondary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
          Spacer(modifier = Modifier.height(6.dp))
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            GameCatalog.paintPalette.forEach { (name, hex) ->
              val isPaintActive = paintHex == hex
              Box(
                modifier =
                  Modifier.size(28.dp)
                    .clip(CircleShape)
                    .background(Color(hex))
                    .border(
                      width = if (isPaintActive) 2.5.dp else 1.dp,
                      color = if (isPaintActive) SheruRoyalGold else Color.White.copy(alpha = 0.3f),
                      shape = CircleShape,
                    )
                    .clickable { onSetPaint(previewSpec.id, hex) }
              )
            }
          }
        }

        Column(horizontalAlignment = Alignment.End) {
          Text("NEON GLOW", color = SheruTextSecondary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
          Switch(
            checked = uiState.neonUnderglowEnabled,
            onCheckedChange = { onToggleUnderglow() },
            colors =
              SwitchDefaults.colors(
                checkedThumbColor = SheruObsidian,
                checkedTrackColor = SheruElectricBlue,
              ),
          )
        }
      }

      // Performance Specs
      Column(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier =
          Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(SheruSurface)
            .border(1.dp, SheruBorder, RoundedCornerShape(14.dp))
            .padding(14.dp),
      ) {
        SheruStatBar("Top Speed (${previewSpec.topSpeedKmh} km/h)", previewSpec.topSpeedKmh / 340f, SheruRoyalGold)
        SheruStatBar("Acceleration", previewSpec.acceleration, SheruElectricBlue)
        SheruStatBar("Handling & Grip", previewSpec.handling, SheruEmerald)
      }

      // Action CTA
      Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
        if (!isOwned) {
          SheruPrimaryActionButton(
            label = "UNLOCK FOR ${previewSpec.priceCoins} COINS",
            goldStyle = true,
            onClick = { onPurchaseVehicle(previewSpec.id) },
            modifier = Modifier.fillMaxWidth(),
          )
        } else {
          SheruPrimaryActionButton(
            label = if (isEquipped) "EQUIPPED" else "SELECT RIDE",
            goldStyle = false,
            enabled = !isEquipped,
            onClick = { onSelectVehicle(previewSpec.id) },
            modifier = Modifier.weight(1f),
          )
          SheruPrimaryActionButton(
            label = "DRIVE NOW",
            icon = Icons.Rounded.PlayArrow,
            goldStyle = true,
            onClick = {
              onSelectVehicle(previewSpec.id)
              onDriveNow()
            },
            modifier = Modifier.weight(1f),
          )
        }
      }
      Spacer(modifier = Modifier.height(6.dp))
    }
  }
}

@Composable
fun CharacterSelectionScreen(
  uiState: GameUiState,
  onBack: () -> Unit,
  onSelectOutfit: (String) -> Unit,
  onPurchaseOutfit: (String) -> Boolean,
  onToggleCrown: () -> Unit,
  onToggleShades: () -> Unit,
  onToggleChains: () -> Unit,
  onToggleAura: () -> Unit,
  onEnterWorld: () -> Unit,
) {
  var previewOutfitId by remember(uiState.selectedOutfitId) {
    mutableStateOf(uiState.selectedOutfitId)
  }
  var walkingPreview by remember { mutableStateOf(true) }

  val previewOutfit =
    GameCatalog.outfits.find { it.id == previewOutfitId } ?: GameCatalog.outfits.first()
  val isOwned = uiState.ownedOutfitIds.contains(previewOutfit.id)

  Column(
    modifier = Modifier.fillMaxSize().background(SheruObsidian).navigationBarsPadding()
  ) {
    SheruTopSubpageBar(
      title = "CHARACTER STUDIO",
      coins = uiState.coins,
      onBack = onBack,
    )

    // 3D Sheru Lion Preview Viewport
    Box(modifier = Modifier.fillMaxWidth().weight(0.46f)) {
      Showcase3DViewport(
        subject =
          ShowcaseSubject.Character(
            outfit = previewOutfit,
            showCrown = uiState.equipCrown,
            showShades = uiState.equipSunglasses,
            showChains = uiState.equipGoldChains,
            showAura = uiState.equipBlueAura,
            walkingPreview = walkingPreview,
          ),
        modifier = Modifier.fillMaxSize(),
      )

      // Walk/Pose Toggle
      Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier =
          Modifier.align(Alignment.TopEnd)
            .padding(14.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(SheruSurface.copy(alpha = 0.9f))
            .border(1.dp, SheruBorder, RoundedCornerShape(10.dp))
            .clickable { walkingPreview = !walkingPreview }
            .padding(horizontal = 10.dp, vertical = 6.dp),
      ) {
        Icon(Icons.AutoMirrored.Rounded.DirectionsRun, contentDescription = null, tint = SheruElectricBlue, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(5.dp))
        Text(
          text = if (walkingPreview) "WALKING" else "IDLE POSE",
          color = SheruTextPrimary,
          fontSize = 11.sp,
          fontWeight = FontWeight.Bold,
        )
      }

      Box(
        modifier =
          Modifier.align(Alignment.BottomCenter)
            .fillMaxWidth()
            .background(Brush.verticalGradient(listOf(Color.Transparent, SheruObsidian)))
            .padding(horizontal = 16.dp, vertical = 10.dp)
      ) {
        Row(
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.Bottom,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column {
            Text("ROYAL WHITE LION HERO", color = SheruRoyalGold, fontSize = 10.sp, fontWeight = FontWeight.Black, letterSpacing = 1.5.sp)
            Text("SHERU · ${previewOutfit.name}", color = SheruTextPrimary, fontSize = 20.sp, fontWeight = FontWeight.Black)
            Text(previewOutfit.subtitle, color = SheruTextSecondary, fontSize = 12.sp)
          }
          Text("DRAG TO SPIN", color = SheruTextSecondary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
        }
      }
    }

    // Outfits & Royal Accessories
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .weight(0.54f)
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 16.dp, vertical = 8.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      // Outfit Selector
      LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        items(GameCatalog.outfits) { outfit ->
          val owned = uiState.ownedOutfitIds.contains(outfit.id)
          val selected = previewOutfit.id == outfit.id
          Column(
            modifier =
              Modifier.width(154.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(if (selected) SheruSurfaceElevated else SheruSurface)
                .border(
                  1.5.dp,
                  if (selected) SheruElectricBlue else SheruBorder,
                  RoundedCornerShape(14.dp),
                )
                .clickable { previewOutfitId = outfit.id }
                .padding(12.dp),
          ) {
            Row(
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
              modifier = Modifier.fillMaxWidth(),
            ) {
              Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Box(Modifier.size(14.dp).clip(CircleShape).background(Color(outfit.primaryColorHex)).border(1.dp, Color.White.copy(alpha = 0.4f), CircleShape))
                Box(Modifier.size(14.dp).clip(CircleShape).background(Color(outfit.accentColorHex)))
              }
              if (!owned) {
                Text("${outfit.priceCoins}", color = SheruRoyalGold, fontSize = 11.sp, fontWeight = FontWeight.Bold)
              } else if (uiState.selectedOutfitId == outfit.id) {
                Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = SheruEmerald, modifier = Modifier.size(16.dp))
              }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(outfit.name, color = SheruTextPrimary, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1)
            Text("+${outfit.speedBonusPercent}% Sprint Speed", color = SheruElectricBlue, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
          }
        }
      }

      // Royal Accessories Grid
      Column(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier =
          Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(SheruSurface)
            .border(1.dp, SheruBorder, RoundedCornerShape(14.dp))
            .padding(14.dp),
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = SheruRoyalGold, modifier = Modifier.size(16.dp))
          Spacer(modifier = Modifier.width(6.dp))
          Text("SIGNATURE ACCESSORIES", color = SheruTextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
          AccessoryToggleChip("Golden Crown", uiState.equipCrown, onToggleCrown, Modifier.weight(1f))
          AccessoryToggleChip("Sunglasses", uiState.equipSunglasses, onToggleShades, Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
          AccessoryToggleChip("Gold Chains", uiState.equipGoldChains, onToggleChains, Modifier.weight(1f))
          AccessoryToggleChip("Blue Aura", uiState.equipBlueAura, onToggleAura, Modifier.weight(1f))
        }
      }

      // CTA
      if (!isOwned) {
        SheruPrimaryActionButton(
          label = "UNLOCK OUTFIT (${previewOutfit.priceCoins} COINS)",
          goldStyle = true,
          onClick = { onPurchaseOutfit(previewOutfit.id) },
          modifier = Modifier.fillMaxWidth(),
        )
      } else {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
          SheruPrimaryActionButton(
            label = if (uiState.selectedOutfitId == previewOutfit.id) "EQUIPPED" else "EQUIP LOOK",
            goldStyle = false,
            enabled = uiState.selectedOutfitId != previewOutfit.id,
            onClick = { onSelectOutfit(previewOutfit.id) },
            modifier = Modifier.weight(1f),
          )
          SheruPrimaryActionButton(
            label = "ENTER WORLD",
            icon = Icons.Rounded.PlayArrow,
            goldStyle = true,
            onClick = {
              onSelectOutfit(previewOutfit.id)
              onEnterWorld()
            },
            modifier = Modifier.weight(1f),
          )
        }
      }
      Spacer(modifier = Modifier.height(6.dp))
    }
  }
}

@Composable
private fun AccessoryToggleChip(
  label: String,
  active: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Row(
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
    modifier =
      modifier
        .height(44.dp)
        .clip(RoundedCornerShape(10.dp))
        .background(if (active) SheruRoyalGold.copy(alpha = 0.16f) else SheruSurfaceElevated)
        .border(1.dp, if (active) SheruRoyalGold else SheruBorder, RoundedCornerShape(10.dp))
        .clickable(onClick = onClick)
        .padding(horizontal = 10.dp),
  ) {
    Text(
      text = label,
      color = if (active) SheruRoyalGold else SheruTextSecondary,
      fontSize = 12.sp,
      fontWeight = FontWeight.Bold,
      maxLines = 1,
    )
    Box(
      modifier =
        Modifier.size(10.dp)
          .clip(CircleShape)
          .background(if (active) SheruRoyalGold else SheruBorder)
    )
  }
}
