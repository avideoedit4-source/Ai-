package com.example.model

import androidx.compose.ui.graphics.Color

enum class GameScreen {
  SPLASH,
  LOADING,
  HOME,
  GAMEPLAY,
  GARAGE,
  CHARACTER,
  WORLD_MAP,
  SHOP,
  PROFILE,
  SETTINGS,
}

enum class WorldTimeTheme(val label: String) {
  DAY("Daylight"),
  NIGHT("Night Neon"),
}

enum class GraphicsQuality(val label: String, val detailScale: Float) {
  LOW("Low (Battery)", 0.7f),
  BALANCED("Balanced", 1.0f),
  HIGH("High (Ultra)", 1.3f),
}

enum class ControlScheme(val label: String) {
  JOYSTICK("Virtual Joystick"),
  BUTTONS("Steer Buttons"),
}

enum class VehicleCategory(val label: String) {
  SUPERCAR("Supercar"),
  LUXURY("Luxury Sports"),
  SUPERBIKE("Superbike"),
  MOTORCYCLE("Motorcycle"),
}

data class VehicleSpec(
  val id: String,
  val name: String,
  val subtitle: String,
  val category: VehicleCategory,
  val priceCoins: Int,
  val topSpeedKmh: Int,
  val acceleration: Float, // 0..1
  val handling: Float, // 0..1
  val nitroBoost: Float, // 0..1
  val defaultColorHex: Long,
  val isBike: Boolean,
)

data class CharacterOutfit(
  val id: String,
  val name: String,
  val subtitle: String,
  val priceCoins: Int,
  val primaryColorHex: Long,
  val secondaryColorHex: Long,
  val accentColorHex: Long,
  val speedBonusPercent: Int,
)

data class WorldDistrict(
  val id: String,
  val name: String,
  val subtitle: String,
  val x: Float,
  val z: Float,
  val badgeColor: Color,
)

data class AchievementItem(
  val id: String,
  val title: String,
  val description: String,
  val targetValue: Float,
  val rewardCoins: Int,
)

data class GameplayTelemetry(
  val speedKmh: Int = 0,
  val fuelPercent: Float = 100f,
  val nitroPercent: Float = 100f,
  val playerX: Float = 0f,
  val playerZ: Float = 12f,
  val playerYawRad: Float = 0f,
  val isDriving: Boolean = false,
  val activeVehicleName: String = "",
  val nearbyVehicleName: String? = null,
  val nearFuelStation: Boolean = false,
  val currentDistrict: String = "Downtown Metropolis",
  val isSprinting: Boolean = false,
  val nitroActive: Boolean = false,
)

object GameCatalog {
  val vehicles =
    listOf(
      VehicleSpec(
        id = "sheru_apex_gt",
        name = "Sheru Apex GT",
        subtitle = "Twin-Turbo Royal Supercar",
        category = VehicleCategory.SUPERCAR,
        priceCoins = 0,
        topSpeedKmh = 315,
        acceleration = 0.92f,
        handling = 0.88f,
        nitroBoost = 0.95f,
        defaultColorHex = 0xFF141824,
        isBike = false,
      ),
      VehicleSpec(
        id = "aureus_v12",
        name = "Aureus V12 Coupe",
        subtitle = "Grand Touring Luxury Sports",
        category = VehicleCategory.LUXURY,
        priceCoins = 1200,
        topSpeedKmh = 285,
        acceleration = 0.84f,
        handling = 0.94f,
        nitroBoost = 0.82f,
        defaultColorHex = 0xFF1C4E80,
        isBike = false,
      ),
      VehicleSpec(
        id = "voltx_1000r",
        name = "Volt-X 1000R",
        subtitle = "Track-Bred Electric Superbike",
        category = VehicleCategory.SUPERBIKE,
        priceCoins = 0,
        topSpeedKmh = 298,
        acceleration = 0.96f,
        handling = 0.91f,
        nitroBoost = 0.90f,
        defaultColorHex = 0xFF0096D6,
        isBike = true,
      ),
      VehicleSpec(
        id = "nightstalker_900",
        name = "Nightstalker 900",
        subtitle = "Heavy Street Cruiser Bike",
        category = VehicleCategory.MOTORCYCLE,
        priceCoins = 850,
        topSpeedKmh = 235,
        acceleration = 0.78f,
        handling = 0.86f,
        nitroBoost = 0.76f,
        defaultColorHex = 0xFFD99B1E,
        isBike = true,
      ),
    )

  val outfits =
    listOf(
      CharacterOutfit(
        id = "royal_street",
        name = "Royal Streetwear",
        subtitle = "Signature Black & White Jacket",
        priceCoins = 0,
        primaryColorHex = 0xFF141821,
        secondaryColorHex = 0xFFF2F5FA,
        accentColorHex = 0xFFF5B82E,
        speedBonusPercent = 0,
      ),
      CharacterOutfit(
        id = "midnight_sovereign",
        name = "Midnight Sovereign",
        subtitle = "Obsidian Carbon & Blue Trim",
        priceCoins = 600,
        primaryColorHex = 0xFF0B101B,
        secondaryColorHex = 0xFF1A2842,
        accentColorHex = 0xFF00C2FF,
        speedBonusPercent = 10,
      ),
      CharacterOutfit(
        id = "golden_dynasty",
        name = "Golden Dynasty",
        subtitle = "24K Gold & Ivory Regal Coat",
        priceCoins = 1100,
        primaryColorHex = 0xFFD49A1A,
        secondaryColorHex = 0xFFFFF8E8,
        accentColorHex = 0xFF0B101B,
        speedBonusPercent = 15,
      ),
      CharacterOutfit(
        id = "arctic_apex",
        name = "Arctic Apex",
        subtitle = "Glacier White & Neon Cyan",
        priceCoins = 900,
        primaryColorHex = 0xFFEAF2FA,
        secondaryColorHex = 0xFF131B2E,
        accentColorHex = 0xFF00C2FF,
        speedBonusPercent = 12,
      ),
    )

  val paintPalette =
    listOf(
      "Obsidian Black" to 0xFF141824L,
      "Royal Gold" to 0xFFE3A824L,
      "Electric Blue" to 0xFF00A8E8L,
      "Pearl White" to 0xFFEDF3FAL,
      "Crimson Apex" to 0xFFD62839L,
      "Emerald Drift" to 0xFF18A974L,
    )

  val districts =
    listOf(
      WorldDistrict(
        id = "downtown",
        name = "Downtown Metropolis",
        subtitle = "High-rise towers, wide avenues & fuel plaza",
        x = 0f,
        z = 12f,
        badgeColor = Color(0xFF00C2FF),
      ),
      WorldDistrict(
        id = "highway",
        name = "Grand Royal Highway",
        subtitle = "High-speed 4-lane straightaway",
        x = 0f,
        z = -58f,
        badgeColor = Color(0xFFF5B82E),
      ),
      WorldDistrict(
        id = "park",
        name = "Emerald Central Park",
        subtitle = "Green lawns, trees & fountain square",
        x = 68f,
        z = 20f,
        badgeColor = Color(0xFF2CE59B),
      ),
      WorldDistrict(
        id = "village",
        name = "Crown Countryside Village",
        subtitle = "Scenic cottages, windmills & dirt roads",
        x = -78f,
        z = 48f,
        badgeColor = Color(0xFFFFA94D),
      ),
      WorldDistrict(
        id = "mountains",
        name = "Ridge Lookout",
        subtitle = "Mountain pass overlooking the valley",
        x = -75f,
        z = -95f,
        badgeColor = Color(0xFFA5B4FC),
      ),
    )

  val achievements =
    listOf(
      AchievementItem("cruiser", "City Cruiser", "Drive 2.0 km across the open world", 2.0f, 300),
      AchievementItem("speed_king", "Apex Speedster", "Reach 220 km/h in any supercar or bike", 220f, 500),
      AchievementItem("collector", "Royal Garage", "Unlock 3 or more vehicles", 3f, 600),
      AchievementItem("night_prowler", "Night Sovereign", "Explore the city in Night Neon mode", 1f, 250),
    )
}
