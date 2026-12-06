package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.FlightTakeoff
import androidx.compose.material.icons.rounded.LocalGasStation
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.TwoWheeler
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.GameUiState
import com.example.model.GameCatalog
import com.example.model.WorldTimeTheme
import com.example.ui.components.SheruPrimaryActionButton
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
fun WorldMapScreen(
  uiState: GameUiState,
  onBack: () -> Unit,
  onToggleTheme: () -> Unit,
  onFastTravel: (Float, Float) -> Unit,
) {
  var selectedDistrict by remember { mutableStateOf(GameCatalog.districts.first()) }
  var zoom by remember { mutableFloatStateOf(1f) }
  var panOffset by remember { mutableStateOf(Offset.Zero) }
  val isNight = uiState.timeTheme == WorldTimeTheme.NIGHT

  Column(
    modifier = Modifier.fillMaxSize().background(SheruObsidian).navigationBarsPadding()
  ) {
    SheruTopSubpageBar(
      title = "WORLD MAP",
      coins = uiState.coins,
      onBack = onBack,
      trailingContent = {
        IconButton(
          onClick = onToggleTheme,
          modifier =
            Modifier.size(40.dp)
              .clip(RoundedCornerShape(10.dp))
              .background(SheruSurfaceElevated)
              .border(1.dp, SheruBorder, RoundedCornerShape(10.dp)),
        ) {
          Icon(
            imageVector = if (isNight) Icons.Rounded.NightsStay else Icons.Rounded.WbSunny,
            contentDescription = "Toggle Map Theme",
            tint = if (isNight) SheruElectricBlue else SheruRoyalGold,
          )
        }
      },
    )

    // Interactive Tactical Map Canvas
    Box(
      modifier =
        Modifier.fillMaxWidth()
          .weight(1f)
          .padding(horizontal = 16.dp, vertical = 10.dp)
          .clip(RoundedCornerShape(20.dp))
          .background(if (isNight) Color(0xFF070D19) else Color(0xFF1A3A2C))
          .border(1.5.dp, SheruBorder, RoundedCornerShape(20.dp))
          .pointerInput(Unit) {
            detectTransformGestures { _, pan, gestureZoom, _ ->
              zoom = (zoom * gestureZoom).coerceIn(0.8f, 2.2f)
              panOffset =
                Offset(
                  (panOffset.x + pan.x).coerceIn(-180f, 180f),
                  (panOffset.y + pan.y).coerceIn(-180f, 180f),
                )
            }
          }
    ) {
      Canvas(modifier = Modifier.fillMaxSize()) {
        val cx = size.width * 0.5f + panOffset.x
        val cy = size.height * 0.5f + panOffset.y
        val scale = (size.minDimension / 270f) * zoom

        fun mapPoint(wx: Float, wz: Float): Offset = Offset(cx + wx * scale, cy + wz * scale)

        // Mountain ring
        drawCircle(
          color = if (isNight) Color(0xFF1A2236) else Color(0xFF3E4C5E),
          radius = 135f * scale,
          center = mapPoint(0f, 0f),
          style = Stroke(width = 18f * scale),
        )

        // Emerald Park
        drawRect(
          color = if (isNight) Color(0xFF103B28) else Color(0xFF2D7A47),
          topLeft = mapPoint(36f, -28f),
          size = Size(68f * scale, 96f * scale),
        )
        // Countryside Village
        drawRect(
          color = if (isNight) Color(0xFF263322) else Color(0xFF4F7A42),
          topLeft = mapPoint(-122f, 12f),
          size = Size(72f * scale, 88f * scale),
        )
        // Downtown concrete district
        drawRect(
          color = if (isNight) Color(0xFF111827) else Color(0xFF263142),
          topLeft = mapPoint(-46f, -70f),
          size = Size(92f * scale, 140f * scale),
        )

        // Highways & avenues
        val roadColor = if (isNight) Color(0xFF1F2B40) else Color(0xFF181E2B)
        drawRect(roadColor, mapPoint(-7f, -125f), Size(14f * scale, 240f * scale))
        drawRect(roadColor, mapPoint(-110f, -7f), Size(220f * scale, 14f * scale))
        drawRect(roadColor, mapPoint(-90f, -62f), Size(180f * scale, 12f * scale))
        drawRect(roadColor, mapPoint(-95f, 44f), Size(190f * scale, 12f * scale))
        drawRect(roadColor, mapPoint(-52f, -75f), Size(12f * scale, 150f * scale))
        drawRect(roadColor, mapPoint(36f, -75f), Size(12f * scale, 150f * scale))

        // Fuel Stations
        drawCircle(SheruEmerald, radius = 6f * scale, center = mapPoint(16f, -14f))
        drawCircle(SheruEmerald, radius = 6f * scale, center = mapPoint(-44f, 4f))

        // District Pins
        for (d in GameCatalog.districts) {
          val p = mapPoint(d.x, d.z)
          val isSel = d.id == selectedDistrict.id
          if (isSel) {
            drawCircle(d.badgeColor.copy(alpha = 0.28f), radius = 18f * scale, center = p)
          }
          drawCircle(d.badgeColor, radius = if (isSel) 9f * scale else 6.5f * scale, center = p)
          drawCircle(Color.White, radius = 3f * scale, center = p)
        }

        // Current Player Marker
        val playerPt = mapPoint(uiState.telemetry.playerX, uiState.telemetry.playerZ)
        drawCircle(SheruRoyalGold.copy(alpha = 0.35f), radius = 14f * scale, center = playerPt)
        drawCircle(SheruRoyalGold, radius = 6f * scale, center = playerPt)
      }

      // Legend badge
      Row(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier =
          Modifier.align(Alignment.TopStart)
            .padding(12.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(SheruObsidian.copy(alpha = 0.85f))
            .border(1.dp, SheruBorder, RoundedCornerShape(10.dp))
            .padding(horizontal = 10.dp, vertical = 6.dp),
      ) {
        Text("● YOU", color = SheruRoyalGold, fontSize = 10.sp, fontWeight = FontWeight.Black)
        Text("● FUEL", color = SheruEmerald, fontSize = 10.sp, fontWeight = FontWeight.Black)
        Text("PINCH / DRAG", color = SheruTextSecondary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
      }
    }

    // District Fast-Travel Strip
    Column(
      verticalArrangement = Arrangement.spacedBy(10.dp),
      modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
    ) {
      LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        items(GameCatalog.districts) { d ->
          val active = d.id == selectedDistrict.id
          Column(
            modifier =
              Modifier.width(168.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(if (active) SheruSurfaceElevated else SheruSurface)
                .border(1.5.dp, if (active) d.badgeColor else SheruBorder, RoundedCornerShape(14.dp))
                .clickable { selectedDistrict = d }
                .padding(12.dp),
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Box(Modifier.size(8.dp).clip(CircleShape).background(d.badgeColor))
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = d.name,
                color = SheruTextPrimary,
                fontSize = 12.sp,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
              text = d.subtitle,
              color = SheruTextSecondary,
              fontSize = 11.sp,
              maxLines = 2,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }
      }

      SheruPrimaryActionButton(
        label = "FAST TRAVEL TO ${selectedDistrict.name.uppercase()}",
        icon = Icons.Rounded.FlightTakeoff,
        goldStyle = true,
        onClick = { onFastTravel(selectedDistrict.x, selectedDistrict.z) },
        modifier = Modifier.fillMaxWidth(),
      )
    }
  }
}

@Composable
fun ShopScreen(
  uiState: GameUiState,
  onBack: () -> Unit,
  onPurchaseVehicle: (String) -> Boolean,
  onPurchaseOutfit: (String) -> Boolean,
  onUpgradeFuel: () -> Unit,
  onUpgradeNitro: () -> Unit,
  onClaimBonus: () -> Unit,
  onClearBanner: () -> Unit,
) {
  var selectedTab by remember { mutableIntStateOf(0) } // 0=Vehicles, 1=Outfits, 2=Upgrades
  val tabs = listOf("Vehicles", "Outfits", "Upgrades")

  Column(
    modifier = Modifier.fillMaxSize().background(SheruObsidian).navigationBarsPadding()
  ) {
    SheruTopSubpageBar(
      title = "ROYAL SHOP",
      coins = uiState.coins,
      onBack = onBack,
    )

    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
      // Status feedback banner if any
      if (uiState.statusBannerMessage != null) {
        Row(
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
          modifier =
            Modifier.fillMaxWidth()
              .padding(top = 8.dp)
              .clip(RoundedCornerShape(12.dp))
              .background(SheruElectricBlue.copy(alpha = 0.18f))
              .border(1.dp, SheruElectricBlue, RoundedCornerShape(12.dp))
              .clickable(onClick = onClearBanner)
              .padding(horizontal = 12.dp, vertical = 10.dp),
        ) {
          Text(uiState.statusBannerMessage, color = SheruTextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
          Text("OK", color = SheruElectricBlue, fontSize = 11.sp, fontWeight = FontWeight.Black)
        }
      }

      // Daily Royal Bonus Card
      if (!uiState.claimedDailyBonus) {
        Row(
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
          modifier =
            Modifier.fillMaxWidth()
              .padding(top = 10.dp)
              .clip(RoundedCornerShape(16.dp))
              .background(SheruSurfaceElevated)
              .border(1.5.dp, SheruRoyalGold, RoundedCornerShape(16.dp))
              .padding(14.dp),
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text("DAILY ROYAL GIFT", color = SheruRoyalGold, fontSize = 10.sp, fontWeight = FontWeight.Black, letterSpacing = 1.4.sp)
            Text("Claim +750 Sheru Coins", color = SheruTextPrimary, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
          }
          SheruPrimaryActionButton(
            label = "CLAIM",
            goldStyle = true,
            onClick = onClaimBonus,
          )
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      // Category Tabs
      Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier =
          Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(SheruSurface)
            .border(1.dp, SheruBorder, RoundedCornerShape(14.dp))
            .padding(5.dp),
      ) {
        tabs.forEachIndexed { idx, label ->
          val active = selectedTab == idx
          Box(
            contentAlignment = Alignment.Center,
            modifier =
              Modifier.weight(1f)
                .height(40.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(if (active) SheruRoyalGold else Color.Transparent)
                .clickable { selectedTab = idx },
          ) {
            Text(
              text = label.uppercase(),
              color = if (active) SheruObsidian else SheruTextSecondary,
              fontSize = 12.sp,
              fontWeight = FontWeight.Black,
              maxLines = 1,
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      LazyColumn(
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(bottom = 18.dp),
        modifier = Modifier.fillMaxSize(),
      ) {
        when (selectedTab) {
          0 -> {
            items(GameCatalog.vehicles) { v ->
              val owned = uiState.ownedVehicleIds.contains(v.id)
              val equipped = uiState.selectedVehicleId == v.id
              ShopItemCard(
                title = v.name,
                subtitle = "${v.category.label} · ${v.topSpeedKmh} KM/H",
                icon = if (v.isBike) Icons.Rounded.TwoWheeler else Icons.Rounded.DirectionsCar,
                price = v.priceCoins,
                owned = owned,
                equipped = equipped,
                onAction = { onPurchaseVehicle(v.id) },
              )
            }
          }
          1 -> {
            items(GameCatalog.outfits) { o ->
              val owned = uiState.ownedOutfitIds.contains(o.id)
              val equipped = uiState.selectedOutfitId == o.id
              ShopItemCard(
                title = o.name,
                subtitle = "${o.subtitle} · +${o.speedBonusPercent}% Sprint",
                icon = Icons.Rounded.Person,
                price = o.priceCoins,
                owned = owned,
                equipped = equipped,
                onAction = { onPurchaseOutfit(o.id) },
              )
            }
          }
          else -> {
            item {
              val fuelCost = 400 * uiState.fuelTankUpgradeLevel
              ShopUpgradeCard(
                title = "Royal Fuel Cell (Tier ${uiState.fuelTankUpgradeLevel}/3)",
                subtitle = "Reduces fuel burn across supercars & superbikes by 35% per tier",
                icon = Icons.Rounded.LocalGasStation,
                isMax = uiState.fuelTankUpgradeLevel >= 3,
                cost = fuelCost,
                onUpgrade = onUpgradeFuel,
              )
            }
            item {
              val nitroCost = 450 * uiState.nitroCapacityUpgradeLevel
              ShopUpgradeCard(
                title = "Hyper Nitro Core (Tier ${uiState.nitroCapacityUpgradeLevel}/3)",
                subtitle = "Extends nitro boost duration by 35% per tier",
                icon = Icons.Rounded.Bolt,
                isMax = uiState.nitroCapacityUpgradeLevel >= 3,
                cost = nitroCost,
                onUpgrade = onUpgradeNitro,
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun ShopItemCard(
  title: String,
  subtitle: String,
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  price: Int,
  owned: Boolean,
  equipped: Boolean,
  onAction: () -> Unit,
) {
  Row(
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
    modifier =
      Modifier.fillMaxWidth()
        .clip(RoundedCornerShape(16.dp))
        .background(SheruSurface)
        .border(1.dp, if (equipped) SheruRoyalGold else SheruBorder, RoundedCornerShape(16.dp))
        .padding(14.dp),
  ) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
      Box(
        contentAlignment = Alignment.Center,
        modifier =
          Modifier.size(48.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(SheruSurfaceElevated)
            .border(1.dp, SheruBorder, RoundedCornerShape(12.dp)),
      ) {
        Icon(icon, contentDescription = null, tint = SheruElectricBlue, modifier = Modifier.size(26.dp))
      }
      Spacer(modifier = Modifier.width(12.dp))
      Column {
        Text(title, color = SheruTextPrimary, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1)
        Text(subtitle, color = SheruTextSecondary, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
      }
    }
    Spacer(modifier = Modifier.width(10.dp))
    if (equipped) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = SheruEmerald, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(4.dp))
        Text("ACTIVE", color = SheruEmerald, fontSize = 11.sp, fontWeight = FontWeight.Black)
      }
    } else if (owned) {
      SheruPrimaryActionButton(label = "EQUIP", goldStyle = false, onClick = onAction)
    } else {
      SheruPrimaryActionButton(
        label = "$price",
        icon = Icons.Rounded.ShoppingBag,
        goldStyle = true,
        onClick = onAction,
      )
    }
  }
}

@Composable
private fun ShopUpgradeCard(
  title: String,
  subtitle: String,
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  isMax: Boolean,
  cost: Int,
  onUpgrade: () -> Unit,
) {
  Row(
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
    modifier =
      Modifier.fillMaxWidth()
        .clip(RoundedCornerShape(16.dp))
        .background(SheruSurface)
        .border(1.dp, SheruBorder, RoundedCornerShape(16.dp))
        .padding(14.dp),
  ) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
      Box(
        contentAlignment = Alignment.Center,
        modifier =
          Modifier.size(48.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(SheruSurfaceElevated)
            .border(1.dp, SheruBorder, RoundedCornerShape(12.dp)),
      ) {
        Icon(icon, contentDescription = null, tint = SheruRoyalGold, modifier = Modifier.size(26.dp))
      }
      Spacer(modifier = Modifier.width(12.dp))
      Column {
        Text(title, color = SheruTextPrimary, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
        Text(subtitle, color = SheruTextSecondary, fontSize = 12.sp)
      }
    }
    Spacer(modifier = Modifier.width(10.dp))
    SheruPrimaryActionButton(
      label = if (isMax) "MAXED" else "UPGRADE ($cost)",
      goldStyle = !isMax,
      enabled = !isMax,
      onClick = onUpgrade,
    )
  }
}
