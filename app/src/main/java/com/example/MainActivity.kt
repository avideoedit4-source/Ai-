package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.GameScreen
import com.example.ui.screens.CharacterSelectionScreen
import com.example.ui.screens.GameplayScreen
import com.example.ui.screens.GarageScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LoadingScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.ShopScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.WorldMapScreen
import com.example.ui.theme.SheruGamingTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      SheruGamingTheme {
        SheruSheruGamingApp()
      }
    }
  }
}

@Composable
fun SheruSheruGamingApp(gameViewModel: GameViewModel = viewModel()) {
  val uiState by gameViewModel.uiState.collectAsState()

  BackHandler(enabled = uiState.currentScreen != GameScreen.HOME && uiState.currentScreen != GameScreen.SPLASH && uiState.currentScreen != GameScreen.LOADING) {
    if (uiState.currentScreen == GameScreen.GAMEPLAY) {
      gameViewModel.togglePause()
    } else {
      val backTarget =
        if (uiState.previousScreen == GameScreen.GAMEPLAY) GameScreen.GAMEPLAY else GameScreen.HOME
      gameViewModel.navigateTo(backTarget)
    }
  }

  AnimatedContent(
    targetState = uiState.currentScreen,
    transitionSpec = {
      (fadeIn(animationSpec = tween(260)) + scaleIn(initialScale = 0.98f, animationSpec = tween(260)))
        .togetherWith(fadeOut(animationSpec = tween(200)))
    },
    label = "sheru_screen_transition",
  ) { screen ->
    when (screen) {
      GameScreen.SPLASH -> {
        SplashScreen(onFinished = { gameViewModel.navigateTo(GameScreen.LOADING) })
      }
      GameScreen.LOADING -> {
        LoadingScreen(onLoaded = { gameViewModel.navigateTo(GameScreen.HOME) })
      }
      GameScreen.HOME -> {
        HomeScreen(
          uiState = uiState,
          onPlayNow = { gameViewModel.playNow() },
          onNavigate = { gameViewModel.navigateTo(it) },
          onToggleTheme = { gameViewModel.toggleTimeTheme() },
        )
      }
      GameScreen.GAMEPLAY -> {
        GameplayScreen(
          uiState = uiState,
          onTelemetry = { gameViewModel.updateTelemetry(it) },
          onTogglePause = { gameViewModel.togglePause(it) },
          onToggleTheme = { gameViewModel.toggleTimeTheme() },
          onCycleCamera = { gameViewModel.cycleCameraMode() },
          onRefuel = { gameViewModel.triggerRefuel() },
          onNavigate = { gameViewModel.navigateTo(it) },
        )
      }
      GameScreen.GARAGE -> {
        GarageScreen(
          uiState = uiState,
          onBack = {
            gameViewModel.navigateTo(
              if (uiState.previousScreen == GameScreen.GAMEPLAY) GameScreen.GAMEPLAY else GameScreen.HOME
            )
          },
          onSelectVehicle = { gameViewModel.selectVehicle(it) },
          onPurchaseVehicle = { gameViewModel.purchaseVehicle(it) },
          onSetPaint = { id, hex -> gameViewModel.setVehiclePaint(id, hex) },
          onToggleUnderglow = { gameViewModel.toggleUnderglow() },
          onDriveNow = { gameViewModel.playNow() },
        )
      }
      GameScreen.CHARACTER -> {
        CharacterSelectionScreen(
          uiState = uiState,
          onBack = { gameViewModel.navigateTo(GameScreen.HOME) },
          onSelectOutfit = { gameViewModel.selectOutfit(it) },
          onPurchaseOutfit = { gameViewModel.purchaseOutfit(it) },
          onToggleCrown = { gameViewModel.toggleCrown() },
          onToggleShades = { gameViewModel.toggleSunglasses() },
          onToggleChains = { gameViewModel.toggleGoldChains() },
          onToggleAura = { gameViewModel.toggleBlueAura() },
          onEnterWorld = { gameViewModel.playNow() },
        )
      }
      GameScreen.WORLD_MAP -> {
        WorldMapScreen(
          uiState = uiState,
          onBack = {
            gameViewModel.navigateTo(
              if (uiState.previousScreen == GameScreen.GAMEPLAY) GameScreen.GAMEPLAY else GameScreen.HOME
            )
          },
          onToggleTheme = { gameViewModel.toggleTimeTheme() },
          onFastTravel = { x, z -> gameViewModel.fastTravelTo(x, z) },
        )
      }
      GameScreen.SHOP -> {
        ShopScreen(
          uiState = uiState,
          onBack = { gameViewModel.navigateTo(GameScreen.HOME) },
          onPurchaseVehicle = { gameViewModel.purchaseVehicle(it) },
          onPurchaseOutfit = { gameViewModel.purchaseOutfit(it) },
          onUpgradeFuel = { gameViewModel.upgradeFuelTank() },
          onUpgradeNitro = { gameViewModel.upgradeNitro() },
          onClaimBonus = { gameViewModel.claimDailyRoyalBonus() },
          onClearBanner = { gameViewModel.clearBanner() },
        )
      }
      GameScreen.PROFILE -> {
        ProfileScreen(
          uiState = uiState,
          onBack = { gameViewModel.navigateTo(GameScreen.HOME) },
          onUpdateName = { gameViewModel.updatePlayerName(it) },
        )
      }
      GameScreen.SETTINGS -> {
        SettingsScreen(
          uiState = uiState,
          onBack = {
            gameViewModel.navigateTo(
              if (uiState.previousScreen == GameScreen.GAMEPLAY) GameScreen.GAMEPLAY else GameScreen.HOME
            )
          },
          onSetTheme = { gameViewModel.setTimeTheme(it) },
          onSetGraphics = { gameViewModel.setGraphicsQuality(it) },
          onSetControls = { gameViewModel.setControlScheme(it) },
          onSetSound = { gameViewModel.setSoundEnabled(it) },
          onSetHaptics = { gameViewModel.setHapticsEnabled(it) },
          onSetSensitivity = { gameViewModel.setCameraSensitivity(it) },
          onResetProgress = { gameViewModel.resetProgress() },
        )
      }
    }
  }
}
