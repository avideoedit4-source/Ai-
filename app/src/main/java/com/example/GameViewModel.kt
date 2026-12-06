package com.example

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import com.example.model.ControlScheme
import com.example.model.GameCatalog
import com.example.model.GameScreen
import com.example.model.GameplayTelemetry
import com.example.model.GraphicsQuality
import com.example.model.WorldTimeTheme
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlin.math.max

data class GameUiState(
  val currentScreen: GameScreen = GameScreen.SPLASH,
  val previousScreen: GameScreen = GameScreen.HOME,
  val isPaused: Boolean = false,
  val playerName: String = "SHERU KING",
  val coins: Int = 2400,
  val xp: Int = 1250,
  val level: Int = 7,
  val distanceDrivenKm: Float = 1.4f,
  val topSpeedReachedKmh: Int = 195,
  val exploredNightMode: Boolean = false,
  val claimedDailyBonus: Boolean = false,
  val ownedVehicleIds: Set<String> = setOf("sheru_apex_gt", "voltx_1000r"),
  val selectedVehicleId: String = "sheru_apex_gt",
  val vehiclePaintColors: Map<String, Long> =
    GameCatalog.vehicles.associate { it.id to it.defaultColorHex },
  val neonUnderglowEnabled: Boolean = true,
  val ownedOutfitIds: Set<String> = setOf("royal_street"),
  val selectedOutfitId: String = "royal_street",
  val equipCrown: Boolean = true,
  val equipSunglasses: Boolean = true,
  val equipGoldChains: Boolean = true,
  val equipBlueAura: Boolean = true,
  val fuelTankUpgradeLevel: Int = 1,
  val nitroCapacityUpgradeLevel: Int = 1,
  val timeTheme: WorldTimeTheme = WorldTimeTheme.NIGHT,
  val graphicsQuality: GraphicsQuality = GraphicsQuality.BALANCED,
  val controlScheme: ControlScheme = ControlScheme.JOYSTICK,
  val soundEnabled: Boolean = true,
  val hapticsEnabled: Boolean = true,
  val cameraSensitivity: Float = 0.7f,
  val cameraDistanceMode: Int = 0, // 0 = Normal, 1 = Wide, 2 = Close Action
  val telemetry: GameplayTelemetry = GameplayTelemetry(),
  val fastTravelRequest: Pair<Float, Float>? = null,
  val fastTravelCounter: Int = 0,
  val refuelRequestCounter: Int = 0,
  val statusBannerMessage: String? = null,
)

class GameViewModel(application: Application) : AndroidViewModel(application) {
  private val prefs = application.getSharedPreferences("sheru_gaming_prefs", Context.MODE_PRIVATE)

  private val _uiState = MutableStateFlow(loadInitialState())
  val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

  private var lastTelemetryX = 0f
  private var lastTelemetryZ = 12f
  private var hasLastPos = false

  private fun loadInitialState(): GameUiState {
    val savedName = prefs.getString("player_name", "SHERU KING") ?: "SHERU KING"
    val savedCoins = prefs.getInt("coins", 2400)
    val savedXp = prefs.getInt("xp", 1250)
    val savedDist = prefs.getFloat("distance_km", 1.4f)
    val savedTopSpeed = prefs.getInt("top_speed", 195)
    val savedVehicles =
      prefs.getStringSet("owned_vehicles", setOf("sheru_apex_gt", "voltx_1000r"))
        ?: setOf("sheru_apex_gt", "voltx_1000r")
    val savedOutfits =
      prefs.getStringSet("owned_outfits", setOf("royal_street")) ?: setOf("royal_street")
    val selectedVehicle = prefs.getString("selected_vehicle", "sheru_apex_gt") ?: "sheru_apex_gt"
    val selectedOutfit = prefs.getString("selected_outfit", "royal_street") ?: "royal_street"
    val isDay = prefs.getBoolean("is_day", false)
    val underglow = prefs.getBoolean("underglow", true)
    val crown = prefs.getBoolean("crown", true)
    val shades = prefs.getBoolean("shades", true)
    val chains = prefs.getBoolean("chains", true)
    val aura = prefs.getBoolean("aura", true)

    val paints =
      GameCatalog.vehicles.associate { v ->
        v.id to prefs.getLong("paint_${v.id}", v.defaultColorHex)
      }

    return GameUiState(
      playerName = savedName,
      coins = savedCoins,
      xp = savedXp,
      level = 1 + savedXp / 250,
      distanceDrivenKm = savedDist,
      topSpeedReachedKmh = savedTopSpeed,
      ownedVehicleIds = savedVehicles,
      selectedVehicleId = selectedVehicle,
      vehiclePaintColors = paints,
      neonUnderglowEnabled = underglow,
      ownedOutfitIds = savedOutfits,
      selectedOutfitId = selectedOutfit,
      equipCrown = crown,
      equipSunglasses = shades,
      equipGoldChains = chains,
      equipBlueAura = aura,
      timeTheme = if (isDay) WorldTimeTheme.DAY else WorldTimeTheme.NIGHT,
      exploredNightMode = !isDay,
    )
  }

  private fun persistState(state: GameUiState) {
    prefs
      .edit()
      .putString("player_name", state.playerName)
      .putInt("coins", state.coins)
      .putInt("xp", state.xp)
      .putFloat("distance_km", state.distanceDrivenKm)
      .putInt("top_speed", state.topSpeedReachedKmh)
      .putStringSet("owned_vehicles", state.ownedVehicleIds)
      .putStringSet("owned_outfits", state.ownedOutfitIds)
      .putString("selected_vehicle", state.selectedVehicleId)
      .putString("selected_outfit", state.selectedOutfitId)
      .putBoolean("is_day", state.timeTheme == WorldTimeTheme.DAY)
      .putBoolean("underglow", state.neonUnderglowEnabled)
      .putBoolean("crown", state.equipCrown)
      .putBoolean("shades", state.equipSunglasses)
      .putBoolean("chains", state.equipGoldChains)
      .putBoolean("aura", state.equipBlueAura)
      .apply {
        state.vehiclePaintColors.forEach { (id, color) -> putLong("paint_$id", color) }
      }
      .apply()
  }

  fun navigateTo(screen: GameScreen) {
    _uiState.update { state ->
      val prev =
        if (state.currentScreen != GameScreen.SPLASH && state.currentScreen != GameScreen.LOADING) {
          state.currentScreen
        } else {
          GameScreen.HOME
        }
      state.copy(
        currentScreen = screen,
        previousScreen = prev,
        isPaused = false,
        statusBannerMessage = null,
      )
    }
  }

  fun playNow() {
    _uiState.update { it.copy(currentScreen = GameScreen.GAMEPLAY, isPaused = false) }
  }

  fun togglePause(paused: Boolean? = null) {
    _uiState.update { it.copy(isPaused = paused ?: !it.isPaused) }
  }

  fun toggleTimeTheme() {
    _uiState.update { state ->
      val nextTheme =
        if (state.timeTheme == WorldTimeTheme.DAY) WorldTimeTheme.NIGHT else WorldTimeTheme.DAY
      val next =
        state.copy(
          timeTheme = nextTheme,
          exploredNightMode = state.exploredNightMode || nextTheme == WorldTimeTheme.NIGHT,
        )
      persistState(next)
      next
    }
  }

  fun setTimeTheme(theme: WorldTimeTheme) {
    _uiState.update { state ->
      val next =
        state.copy(
          timeTheme = theme,
          exploredNightMode = state.exploredNightMode || theme == WorldTimeTheme.NIGHT,
        )
      persistState(next)
      next
    }
  }

  fun setGraphicsQuality(quality: GraphicsQuality) {
    _uiState.update { it.copy(graphicsQuality = quality) }
  }

  fun setControlScheme(scheme: ControlScheme) {
    _uiState.update { it.copy(controlScheme = scheme) }
  }

  fun setSoundEnabled(enabled: Boolean) {
    _uiState.update { it.copy(soundEnabled = enabled) }
  }

  fun setHapticsEnabled(enabled: Boolean) {
    _uiState.update { it.copy(hapticsEnabled = enabled) }
  }

  fun setCameraSensitivity(value: Float) {
    _uiState.update { it.copy(cameraSensitivity = value.coerceIn(0.2f, 1.5f)) }
  }

  fun cycleCameraMode() {
    _uiState.update { it.copy(cameraDistanceMode = (it.cameraDistanceMode + 1) % 3) }
  }

  fun updatePlayerName(name: String) {
    val clean = name.trim().take(18).ifEmpty { "SHERU KING" }
    _uiState.update { state ->
      val next = state.copy(playerName = clean)
      persistState(next)
      next
    }
  }

  fun selectVehicle(vehicleId: String) {
    if (!_uiState.value.ownedVehicleIds.contains(vehicleId)) return
    _uiState.update { state ->
      val next = state.copy(selectedVehicleId = vehicleId)
      persistState(next)
      next
    }
  }

  fun setVehiclePaint(vehicleId: String, colorHex: Long) {
    _uiState.update { state ->
      val updatedMap = state.vehiclePaintColors.toMutableMap().apply { put(vehicleId, colorHex) }
      val next = state.copy(vehiclePaintColors = updatedMap)
      persistState(next)
      next
    }
  }

  fun toggleUnderglow() {
    _uiState.update { state ->
      val next = state.copy(neonUnderglowEnabled = !state.neonUnderglowEnabled)
      persistState(next)
      next
    }
  }

  fun selectOutfit(outfitId: String) {
    if (!_uiState.value.ownedOutfitIds.contains(outfitId)) return
    _uiState.update { state ->
      val next = state.copy(selectedOutfitId = outfitId)
      persistState(next)
      next
    }
  }

  fun toggleCrown() = _uiState.update { s -> s.copy(equipCrown = !s.equipCrown).also(::persistState) }
  fun toggleSunglasses() =
    _uiState.update { s -> s.copy(equipSunglasses = !s.equipSunglasses).also(::persistState) }
  fun toggleGoldChains() =
    _uiState.update { s -> s.copy(equipGoldChains = !s.equipGoldChains).also(::persistState) }
  fun toggleBlueAura() =
    _uiState.update { s -> s.copy(equipBlueAura = !s.equipBlueAura).also(::persistState) }

  fun purchaseVehicle(vehicleId: String): Boolean {
    val spec = GameCatalog.vehicles.find { it.id == vehicleId } ?: return false
    val state = _uiState.value
    if (state.ownedVehicleIds.contains(vehicleId)) {
      selectVehicle(vehicleId)
      return true
    }
    if (state.coins < spec.priceCoins) {
      _uiState.update { it.copy(statusBannerMessage = "Need ${spec.priceCoins - state.coins} more Sheru Coins") }
      return false
    }
    _uiState.update { s ->
      val next =
        s.copy(
          coins = s.coins - spec.priceCoins,
          xp = s.xp + 200,
          level = 1 + (s.xp + 200) / 250,
          ownedVehicleIds = s.ownedVehicleIds + vehicleId,
          selectedVehicleId = vehicleId,
          statusBannerMessage = "Unlocked ${spec.name}!",
        )
      persistState(next)
      next
    }
    return true
  }

  fun purchaseOutfit(outfitId: String): Boolean {
    val outfit = GameCatalog.outfits.find { it.id == outfitId } ?: return false
    val state = _uiState.value
    if (state.ownedOutfitIds.contains(outfitId)) {
      selectOutfit(outfitId)
      return true
    }
    if (state.coins < outfit.priceCoins) {
      _uiState.update { it.copy(statusBannerMessage = "Need ${outfit.priceCoins - state.coins} more Sheru Coins") }
      return false
    }
    _uiState.update { s ->
      val next =
        s.copy(
          coins = s.coins - outfit.priceCoins,
          xp = s.xp + 150,
          level = 1 + (s.xp + 150) / 250,
          ownedOutfitIds = s.ownedOutfitIds + outfitId,
          selectedOutfitId = outfitId,
          statusBannerMessage = "Unlocked ${outfit.name}!",
        )
      persistState(next)
      next
    }
    return true
  }

  fun upgradeFuelTank() {
    val state = _uiState.value
    val cost = 400 * state.fuelTankUpgradeLevel
    if (state.fuelTankUpgradeLevel >= 3) return
    if (state.coins < cost) {
      _uiState.update { it.copy(statusBannerMessage = "Need $cost Sheru Coins to upgrade fuel tank") }
      return
    }
    _uiState.update { s ->
      val next =
        s.copy(
          coins = s.coins - cost,
          fuelTankUpgradeLevel = s.fuelTankUpgradeLevel + 1,
          statusBannerMessage = "Fuel capacity upgraded to Tier ${s.fuelTankUpgradeLevel + 1}",
        )
      persistState(next)
      next
    }
  }

  fun upgradeNitro() {
    val state = _uiState.value
    val cost = 450 * state.nitroCapacityUpgradeLevel
    if (state.nitroCapacityUpgradeLevel >= 3) return
    if (state.coins < cost) {
      _uiState.update { it.copy(statusBannerMessage = "Need $cost Sheru Coins to upgrade nitro") }
      return
    }
    _uiState.update { s ->
      val next =
        s.copy(
          coins = s.coins - cost,
          nitroCapacityUpgradeLevel = s.nitroCapacityUpgradeLevel + 1,
          statusBannerMessage = "Nitro boost upgraded to Tier ${s.nitroCapacityUpgradeLevel + 1}",
        )
      persistState(next)
      next
    }
  }

  fun claimDailyRoyalBonus() {
    _uiState.update { s ->
      if (s.claimedDailyBonus) return@update s
      val next =
        s.copy(
          coins = s.coins + 750,
          xp = s.xp + 100,
          level = 1 + (s.xp + 100) / 250,
          claimedDailyBonus = true,
          statusBannerMessage = "+750 Royal Sheru Coins claimed!",
        )
      persistState(next)
      next
    }
  }

  fun clearBanner() {
    _uiState.update { it.copy(statusBannerMessage = null) }
  }

  fun fastTravelTo(x: Float, z: Float) {
    _uiState.update {
      it.copy(
        fastTravelRequest = x to z,
        fastTravelCounter = it.fastTravelCounter + 1,
        currentScreen = GameScreen.GAMEPLAY,
        isPaused = false,
      )
    }
  }

  fun triggerRefuel() {
    _uiState.update { it.copy(refuelRequestCounter = it.refuelRequestCounter + 1) }
  }

  fun updateTelemetry(telemetry: GameplayTelemetry) {
    var addedKm = 0f
    if (hasLastPos) {
      val dx = telemetry.playerX - lastTelemetryX
      val dz = telemetry.playerZ - lastTelemetryZ
      val dist = kotlin.math.sqrt(dx * dx + dz * dz)
      if (dist < 15f) {
        addedKm = dist / 1000f
      }
    }
    lastTelemetryX = telemetry.playerX
    lastTelemetryZ = telemetry.playerZ
    hasLastPos = true

    _uiState.update { s ->
      val nextTopSpeed = max(s.topSpeedReachedKmh, telemetry.speedKmh)
      val nextDist = s.distanceDrivenKm + addedKm
      val bonusCoins = if (telemetry.speedKmh > 180 && (addedKm > 0.02f)) 1 else 0
      s.copy(
        telemetry = telemetry,
        distanceDrivenKm = nextDist,
        topSpeedReachedKmh = nextTopSpeed,
        coins = s.coins + bonusCoins,
      )
    }
  }

  fun resetProgress() {
    prefs.edit().clear().apply()
    _uiState.value = GameUiState(currentScreen = GameScreen.SETTINGS)
  }
}
