package com.example.engine3d

import android.content.Context
import android.opengl.GLES20
import android.opengl.GLSurfaceView
import android.opengl.Matrix
import android.view.MotionEvent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import com.example.model.CharacterOutfit
import com.example.model.GameCatalog
import com.example.model.GameplayTelemetry
import com.example.model.GraphicsQuality
import com.example.model.VehicleSpec
import com.example.model.WorldTimeTheme
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.sin
import kotlin.math.sqrt

class GameInputController {
  @Volatile var joyX: Float = 0f
  @Volatile var joyY: Float = 0f // +1 forward, -1 backward
  @Volatile var acceleratePressed: Boolean = false
  @Volatile var brakePressed: Boolean = false
  @Volatile var steerLeftPressed: Boolean = false
  @Volatile var steerRightPressed: Boolean = false
  @Volatile var sprintActive: Boolean = false
  @Volatile var nitroPressed: Boolean = false
  @Volatile var jumpTriggerCounter: Int = 0
  @Volatile var enterExitTriggerCounter: Int = 0
}

data class WorldRenderConfig(
  val timeTheme: WorldTimeTheme,
  val graphicsQuality: GraphicsQuality,
  val selectedVehicleId: String,
  val selectedPaintHex: Long,
  val neonUnderglow: Boolean,
  val outfit: CharacterOutfit,
  val equipCrown: Boolean,
  val equipShades: Boolean,
  val equipChains: Boolean,
  val equipAura: Boolean,
  val cameraSensitivity: Float,
  val cameraDistanceMode: Int,
  val fuelCapacityLevel: Int,
  val nitroCapacityLevel: Int,
  val isPaused: Boolean,
)

private data class ParkedVehicleState(
  val spec: VehicleSpec,
  var x: Float,
  var z: Float,
  var yawRad: Float,
  var speed: Float = 0f,
  var wheelSpinDeg: Float = 0f,
  var steerDeg: Float = 0f,
  var leanDeg: Float = 0f,
  var fuel: Float = 100f,
  var nitro: Float = 100f,
  var paintOverrideHex: Long? = null,
)

class OpenWorldRenderer(
  private val input: GameInputController,
  private val onTelemetry: (GameplayTelemetry) -> Unit,
) : GLSurfaceView.Renderer {

  @Volatile var config =
    WorldRenderConfig(
      timeTheme = WorldTimeTheme.NIGHT,
      graphicsQuality = GraphicsQuality.BALANCED,
      selectedVehicleId = "sheru_apex_gt",
      selectedPaintHex = 0xFF141824,
      neonUnderglow = true,
      outfit = GameCatalog.outfits.first(),
      equipCrown = true,
      equipShades = true,
      equipChains = true,
      equipAura = true,
      cameraSensitivity = 0.7f,
      cameraDistanceMode = 0,
      fuelCapacityLevel = 1,
      nitroCapacityLevel = 1,
      isPaused = false,
    )

  private lateinit var shader: LowPolyShader
  private lateinit var worldGeo: OpenWorldGeometry
  private lateinit var lionRig: LionCharacterRig
  private lateinit var vehicleRig: VehicleModelRig

  private val projMatrix = FloatArray(16)
  private val viewMatrix = FloatArray(16)
  private val vpMatrix = FloatArray(16)
  private val identityMatrix = FloatArray(16)
  private val cloudMatrix = FloatArray(16)
  private val mvpScratch = FloatArray(16)

  private var aspectRatio = 16f / 9f
  private var lastFrameNanos = System.nanoTime()
  private var totalTimeSec = 0f
  private var telemetryAccumSec = 0f

  // Player state
  private var playerX = 0f
  private var playerY = 0f
  private var playerZ = 14f
  private var playerVelY = 0f
  private var playerYawRad = PI.toFloat() // facing -Z toward city
  private var walkAnimPhase = 0f
  private var moveIntensity = 0f
  private var lastJumpCounter = 0
  private var lastEnterExitCounter = 0

  // Camera state
  private var camOrbitOffsetRad = 0f
  private var camPitchOffset = 0f
  private var camX = 0f
  private var camY = 6f
  private var camZ = 24f
  private var camTargetX = 0f
  private var camTargetY = 1.5f
  private var camTargetZ = 14f
  private var currentFov = 58f

  // Vehicles in world
  private val vehicles =
    mutableListOf(
      ParkedVehicleState(GameCatalog.vehicles[0], 4.8f, 8.0f, PI.toFloat()),
      ParkedVehicleState(GameCatalog.vehicles[2], -5.2f, 6.0f, PI.toFloat() * 0.9f),
      ParkedVehicleState(GameCatalog.vehicles[1], 42.0f, -14.0f, 0f),
      ParkedVehicleState(GameCatalog.vehicles[3], -46.0f, 22.0f, PI.toFloat() * 0.5f),
    )
  private var activeVehicleIndex: Int = -1 // -1 = on foot
  private var lastSelectedVehicleId = "sheru_apex_gt"

  fun addCameraDrag(dx: Float, dy: Float) {
    val sens = config.cameraSensitivity * 0.006f
    camOrbitOffsetRad -= dx * sens
    camPitchOffset = (camPitchOffset + dy * sens * 0.6f).coerceIn(-0.25f, 0.55f)
  }

  fun teleportTo(x: Float, z: Float) {
    if (activeVehicleIndex >= 0) {
      val v = vehicles[activeVehicleIndex]
      v.x = x
      v.z = z
      v.speed = 0f
    }
    playerX = x
    playerZ = z
    playerY = 0f
    playerVelY = 0f
    camX = x - sin(playerYawRad) * 10f
    camZ = z - cos(playerYawRad) * 10f
  }

  fun refuelActive() {
    for (v in vehicles) {
      v.fuel = 100f
      v.nitro = 100f
    }
  }

  override fun onSurfaceCreated(gl: GL10?, configArg: EGLConfig?) {
    GLES20.glEnable(GLES20.GL_DEPTH_TEST)
    GLES20.glEnable(GLES20.GL_CULL_FACE)
    GLES20.glCullFace(GLES20.GL_BACK)
    shader = LowPolyShader()
    worldGeo = OpenWorldGeometry()
    lionRig = LionCharacterRig()
    vehicleRig = VehicleModelRig()
    Matrix.setIdentityM(identityMatrix, 0)
    lastFrameNanos = System.nanoTime()
  }

  override fun onSurfaceChanged(gl: GL10?, width: Int, height: Int) {
    GLES20.glViewport(0, 0, width, height)
    aspectRatio = width.toFloat() / height.coerceAtLeast(1).toFloat()
  }

  override fun onDrawFrame(gl: GL10?) {
    val now = System.nanoTime()
    val rawDt = (now - lastFrameNanos) / 1_000_000_000f
    lastFrameNanos = now
    val dt = rawDt.coerceIn(0.001f, 0.05f)

    val cfg = config
    if (!cfg.isPaused) {
      totalTimeSec += dt
      stepSimulation(dt, cfg)
    }

    // Sync selected garage vehicle paint & spawn if swapped outside driving
    if (cfg.selectedVehicleId != lastSelectedVehicleId && activeVehicleIndex < 0) {
      lastSelectedVehicleId = cfg.selectedVehicleId
      val matchIdx = vehicles.indexOfFirst { it.spec.id == cfg.selectedVehicleId }
      if (matchIdx >= 0) {
        val v = vehicles[matchIdx]
        v.x = playerX + 4.2f
        v.z = playerZ - 2.5f
        v.yawRad = playerYawRad
      }
    }

    val isNight = cfg.timeTheme == WorldTimeTheme.NIGHT
    val fogR = if (isNight) 0.028f else 0.44f
    val fogG = if (isNight) 0.055f else 0.72f
    val fogB = if (isNight) 0.135f else 0.94f

    GLES20.glClearColor(fogR, fogG, fogB, 1f)
    GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT or GLES20.GL_DEPTH_BUFFER_BIT)

    val distScale = cfg.graphicsQuality.detailScale
    val fogNear = 70f * distScale
    val fogFar = 195f * distScale

    Matrix.perspectiveM(projMatrix, 0, currentFov, aspectRatio, 0.4f, 340f)
    Matrix.setLookAtM(viewMatrix, 0, camX, camY, camZ, camTargetX, camTargetY, camTargetZ, 0f, 1f, 0f)
    Matrix.multiplyMM(vpMatrix, 0, projMatrix, 0, viewMatrix, 0)

    shader.use()
    if (isNight) {
      GLES20.glUniform3f(shader.uLightDir, -0.35f, 0.65f, -0.45f)
      GLES20.glUniform3f(shader.uSunColor, 0.45f, 0.58f, 0.95f)
      GLES20.glUniform3f(shader.uSkyColor, 0.14f, 0.22f, 0.46f)
      GLES20.glUniform3f(shader.uGroundColor, 0.05f, 0.07f, 0.12f)
    } else {
      GLES20.glUniform3f(shader.uLightDir, 0.55f, 0.85f, 0.35f)
      GLES20.glUniform3f(shader.uSunColor, 1.0f, 0.96f, 0.88f)
      GLES20.glUniform3f(shader.uSkyColor, 0.68f, 0.86f, 1.0f)
      GLES20.glUniform3f(shader.uGroundColor, 0.26f, 0.34f, 0.24f)
    }
    GLES20.glUniform3f(shader.uCamPos, camX, camY, camZ)
    GLES20.glUniform3f(shader.uFogColor, fogR, fogG, fogB)
    GLES20.glUniform1f(shader.uFogNear, fogNear)
    GLES20.glUniform1f(shader.uFogFar, fogFar)

    // Draw world terrain, roads, buildings
    worldGeo.groundAndRoadsMesh.draw(shader, vpMatrix, identityMatrix, mvpScratch, specular = 0.08f)
    worldGeo.cityBuildingsMesh.draw(shader, vpMatrix, identityMatrix, mvpScratch, specular = 0.22f)
    worldGeo.foliageAndVillageMesh.draw(shader, vpMatrix, identityMatrix, mvpScratch, specular = 0.08f)
    worldGeo.mountainRidgeMesh.draw(shader, vpMatrix, identityMatrix, mvpScratch, specular = 0.05f)

    // Emissive windows & streetlamps (bright at night, subtle glass shimmer during day)
    worldGeo.glowingWindowsMesh.draw(
      shader,
      vpMatrix,
      identityMatrix,
      mvpScratch,
      emissive = if (isNight) 0.95f else 0.15f,
      specular = 0.6f,
    )

    // Drifting sky clouds
    Matrix.setIdentityM(cloudMatrix, 0)
    Matrix.rotateM(cloudMatrix, 0, totalTimeSec * 0.45f, 0f, 1f, 0f)
    worldGeo.cloudsMesh.draw(
      shader,
      vpMatrix,
      cloudMatrix,
      mvpScratch,
      tintR = if (isNight) 0.35f else 1f,
      tintG = if (isNight) 0.42f else 1f,
      tintB = if (isNight) 0.65f else 1f,
      emissive = if (isNight) 0.08f else 0.2f,
      specular = 0.02f,
    )

    // Draw all vehicles
    for (i in vehicles.indices) {
      val v = vehicles[i]
      val paintHex =
        if (v.spec.id == cfg.selectedVehicleId) cfg.selectedPaintHex else (v.paintOverrideHex ?: v.spec.defaultColorHex)
      vehicleRig.draw(
        shader = shader,
        vpMatrix = vpMatrix,
        vehicleId = v.spec.id,
        x = v.x,
        y = 0f,
        z = v.z,
        yawDeg = Math.toDegrees(v.yawRad.toDouble()).toFloat(),
        paintHex = paintHex,
        wheelSpinDeg = v.wheelSpinDeg,
        steerDeg = v.steerDeg,
        leanDeg = v.leanDeg,
        underglow = cfg.neonUnderglow && (isNight || activeVehicleIndex == i),
        lightsBright = isNight || activeVehicleIndex == i,
      )
    }

    // Draw Sheru Lion character (visible on foot OR riding motorcycle)
    if (activeVehicleIndex < 0) {
      lionRig.draw(
        shader = shader,
        vpMatrix = vpMatrix,
        x = playerX,
        y = playerY,
        z = playerZ,
        yawDeg = Math.toDegrees(playerYawRad.toDouble()).toFloat(),
        animPhase = walkAnimPhase,
        moveIntensity = moveIntensity,
        outfit = cfg.outfit,
        showCrown = cfg.equipCrown,
        showShades = cfg.equipShades,
        showChains = cfg.equipChains,
        showAura = cfg.equipAura,
        timeSec = totalTimeSec,
      )
    } else if (vehicles[activeVehicleIndex].spec.isBike) {
      val bike = vehicles[activeVehicleIndex]
      lionRig.draw(
        shader = shader,
        vpMatrix = vpMatrix,
        x = bike.x,
        y = 0.45f,
        z = bike.z,
        yawDeg = Math.toDegrees(bike.yawRad.toDouble()).toFloat(),
        animPhase = 0f,
        moveIntensity = 0f,
        outfit = cfg.outfit,
        showCrown = cfg.equipCrown,
        showShades = cfg.equipShades,
        showChains = cfg.equipChains,
        showAura = cfg.equipAura,
        timeSec = totalTimeSec,
        scale = 0.84f,
      )
    }
  }

  private fun stepSimulation(dt: Float, cfg: WorldRenderConfig) {
    // Check Enter/Exit trigger
    val enterCounter = input.enterExitTriggerCounter
    if (enterCounter != lastEnterExitCounter) {
      lastEnterExitCounter = enterCounter
      if (activeVehicleIndex >= 0) {
        // Exit vehicle to left side
        val v = vehicles[activeVehicleIndex]
        val sideAngle = v.yawRad + (PI.toFloat() * 0.5f)
        val exitPos = worldGeo.resolveCollision(v.x + sin(sideAngle) * 2.5f, v.z + cos(sideAngle) * 2.5f, 0.55f)
        playerX = exitPos.first
        playerZ = exitPos.second
        playerY = 0f
        playerYawRad = v.yawRad
        v.speed *= 0.4f
        activeVehicleIndex = -1
      } else {
        // Find nearest vehicle within 5.5m
        var bestIdx = -1
        var bestDist = 5.5f
        for (i in vehicles.indices) {
          val v = vehicles[i]
          val d = sqrt((v.x - playerX) * (v.x - playerX) + (v.z - playerZ) * (v.z - playerZ))
          if (d < bestDist) {
            bestDist = d
            bestIdx = i
          }
        }
        if (bestIdx >= 0) {
          activeVehicleIndex = bestIdx
        }
      }
    }

    if (activeVehicleIndex >= 0) {
      stepDriving(dt, cfg, vehicles[activeVehicleIndex])
    } else {
      stepOnFoot(dt, cfg)
    }

    // Check fuel stations
    val activePosX = if (activeVehicleIndex >= 0) vehicles[activeVehicleIndex].x else playerX
    val activePosZ = if (activeVehicleIndex >= 0) vehicles[activeVehicleIndex].z else playerZ
    var nearFuel = false
    for (pad in worldGeo.fuelStations) {
      val d = sqrt((activePosX - pad.x) * (activePosX - pad.x) + (activePosZ - pad.z) * (activePosZ - pad.z))
      if (d <= pad.radius) {
        nearFuel = true
        if (activeVehicleIndex >= 0) {
          val v = vehicles[activeVehicleIndex]
          v.fuel = (v.fuel + 28f * dt).coerceAtMost(100f)
          v.nitro = (v.nitro + 35f * dt).coerceAtMost(100f)
        }
      }
    }

    // Telemetry push (~15 Hz)
    telemetryAccumSec += dt
    if (telemetryAccumSec >= 0.065f) {
      telemetryAccumSec = 0f
      var nearbyName: String? = null
      if (activeVehicleIndex < 0) {
        var bestDist = 5.5f
        for (v in vehicles) {
          val d = sqrt((v.x - playerX) * (v.x - playerX) + (v.z - playerZ) * (v.z - playerZ))
          if (d < bestDist) {
            bestDist = d
            nearbyName = v.spec.name
          }
        }
      }
      val activeVeh = if (activeVehicleIndex >= 0) vehicles[activeVehicleIndex] else null
      val speedKmh =
        if (activeVeh != null) {
          abs(activeVeh.speed * 4.4f).toInt()
        } else {
          (moveIntensity * (if (input.sprintActive) 24f else 12f)).toInt()
        }

      onTelemetry(
        GameplayTelemetry(
          speedKmh = speedKmh,
          fuelPercent = activeVeh?.fuel ?: 100f,
          nitroPercent = activeVeh?.nitro ?: 100f,
          playerX = activePosX,
          playerZ = activePosZ,
          playerYawRad = if (activeVeh != null) activeVeh.yawRad else playerYawRad,
          isDriving = activeVeh != null,
          activeVehicleName = activeVeh?.spec?.name ?: "",
          nearbyVehicleName = nearbyName,
          nearFuelStation = nearFuel,
          currentDistrict = worldGeo.districtAt(activePosX, activePosZ),
          isSprinting = input.sprintActive,
          nitroActive = activeVeh != null && input.nitroPressed && activeVeh.nitro > 1f,
        )
      )
    }
  }

  private fun stepOnFoot(dt: Float, cfg: WorldRenderConfig) {
    val jx = input.joyX
    val jy = input.joyY
    val mag = sqrt(jx * jx + jy * jy).coerceAtMost(1f)

    if (mag > 0.08f) {
      val camBaseYaw = playerYawRad + camOrbitOffsetRad
      // Compute world movement direction relative to camera view
      val forwardX = sin(camBaseYaw)
      val forwardZ = cos(camBaseYaw)
      val rightX = -cos(camBaseYaw)
      val rightZ = sin(camBaseYaw)

      val moveX = forwardX * jy + rightX * jx
      val moveZ = forwardZ * jy + rightZ * jx
      val targetYaw = kotlin.math.atan2(moveX, moveZ)
      playerYawRad = lerpAngle(playerYawRad, targetYaw, 1f - exp(-10f * dt))
      // Gently decay manual orbit offset when actively walking
      camOrbitOffsetRad *= exp(-1.2f * dt)

      val speedMult = 1f + cfg.outfit.speedBonusPercent / 100f
      val baseSpeed = (if (input.sprintActive) 13.5f else 6.8f) * speedMult
      val nextPos =
        worldGeo.resolveCollision(
          playerX + sin(targetYaw) * baseSpeed * mag * dt,
          playerZ + cos(targetYaw) * baseSpeed * mag * dt,
          0.55f,
        )
      playerX = nextPos.first
      playerZ = nextPos.second
      moveIntensity = if (input.sprintActive) 1.0f * mag else 0.55f * mag
      walkAnimPhase += dt * (if (input.sprintActive) 15f else 9f) * mag
    } else {
      moveIntensity *= exp(-10f * dt)
    }

    // Jump
    val jc = input.jumpTriggerCounter
    if (jc != lastJumpCounter) {
      lastJumpCounter = jc
      if (playerY <= 0.02f) {
        playerVelY = 8.4f
      }
    }
    if (playerY > 0f || playerVelY != 0f) {
      playerY += playerVelY * dt
      playerVelY -= 21f * dt
      if (playerY <= 0f) {
        playerY = 0f
        playerVelY = 0f
      }
    }

    // Third-person camera follow
    val dist = when (cfg.cameraDistanceMode) {
      1 -> 11.0f
      2 -> 5.8f
      else -> 8.0f
    }
    val height = when (cfg.cameraDistanceMode) {
      1 -> 4.6f
      2 -> 2.7f
      else -> 3.4f
    } + camPitchOffset * 4f
    val viewYaw = playerYawRad + camOrbitOffsetRad
    val desiredCamX = playerX - sin(viewYaw) * dist
    val desiredCamZ = playerZ - cos(viewYaw) * dist
    val desiredCamY = (playerY + height).coerceAtLeast(1.4f)

    val k = 1f - exp(-8f * dt)
    camX += (desiredCamX - camX) * k
    camY += (desiredCamY - camY) * k
    camZ += (desiredCamZ - camZ) * k
    camTargetX += (playerX - camTargetX) * k
    camTargetY += ((playerY + 1.45f) - camTargetY) * k
    camTargetZ += (playerZ - camTargetZ) * k
    currentFov += (56f - currentFov) * (1f - exp(-6f * dt))
  }

  private fun stepDriving(dt: Float, cfg: WorldRenderConfig, v: ParkedVehicleState) {
    val maxFwd = (v.spec.topSpeedKmh / 4.4f)
    val accelRate = 22f * v.spec.acceleration
    val brakeRate = 34f
    val turnRate = 2.4f * v.spec.handling

    val throttle =
      when {
        input.acceleratePressed -> 1f
        input.joyY > 0.15f -> input.joyY
        else -> 0f
      }
    val brakeOrRev =
      when {
        input.brakePressed -> 1f
        input.joyY < -0.15f -> -input.joyY
        else -> 0f
      }
    val steerInput =
      when {
        input.steerLeftPressed -> 1f
        input.steerRightPressed -> -1f
        abs(input.joyX) > 0.08f -> -input.joyX
        else -> 0f
      }

    val usingNitro = input.nitroPressed && v.nitro > 1f && v.fuel > 0.5f && throttle > 0f
    val nitroMult = if (usingNitro) (1f + 0.42f * v.spec.nitroBoost) else 1f
    if (usingNitro) {
      val drain = 22f / (1f + (cfg.nitroCapacityLevel - 1) * 0.35f)
      v.nitro = (v.nitro - drain * dt).coerceAtLeast(0f)
    } else {
      v.nitro = (v.nitro + 3.5f * dt).coerceAtMost(100f)
    }

    if (v.fuel > 0.2f) {
      if (throttle > 0f) {
        v.speed += accelRate * throttle * nitroMult * dt
        val fuelDrain = 1.4f / (1f + (cfg.fuelCapacityLevel - 1) * 0.35f)
        v.fuel = (v.fuel - fuelDrain * throttle * dt).coerceAtLeast(0f)
      }
      if (brakeOrRev > 0f) {
        if (v.speed > 1f) {
          v.speed = (v.speed - brakeRate * brakeOrRev * dt).coerceAtLeast(0f)
        } else {
          v.speed -= accelRate * 0.55f * brakeOrRev * dt
        }
      }
    } else {
      v.speed *= exp(-2.2f * dt)
    }

    if (throttle == 0f && brakeOrRev == 0f) {
      v.speed *= exp(-1.6f * dt)
    }
    v.speed = v.speed.coerceIn(-18f, maxFwd * nitroMult)

    val speedFactor = (abs(v.speed) / 14f).coerceIn(0f, 1f)
    val dirSign = if (v.speed >= -0.2f) 1f else -1f
    v.yawRad += steerInput * turnRate * speedFactor * dirSign * dt

    v.steerDeg += (steerInput * 28f - v.steerDeg) * (1f - exp(-10f * dt))
    val targetLean = if (v.spec.isBike) -steerInput * 22f * speedFactor else 0f
    v.leanDeg += (targetLean - v.leanDeg) * (1f - exp(-9f * dt))
    v.wheelSpinDeg = (v.wheelSpinDeg + v.speed * dt * 115f) % 360f

    val nextPos =
      worldGeo.resolveCollision(
        v.x + sin(v.yawRad) * v.speed * dt,
        v.z + cos(v.yawRad) * v.speed * dt,
        if (v.spec.isBike) 0.9f else 1.55f,
      )
    if (abs(nextPos.first - (v.x + sin(v.yawRad) * v.speed * dt)) > 0.05f ||
      abs(nextPos.second - (v.z + cos(v.yawRad) * v.speed * dt)) > 0.05f
    ) {
      v.speed *= 0.55f
    }
    v.x = nextPos.first
    v.z = nextPos.second
    playerX = v.x
    playerZ = v.z
    playerYawRad = v.yawRad

    camOrbitOffsetRad *= exp(-2.5f * dt)

    val dist = when (cfg.cameraDistanceMode) {
      1 -> 13.5f
      2 -> 7.4f
      else -> 9.8f
    } + (abs(v.speed) / maxFwd) * 2.2f
    val height = when (cfg.cameraDistanceMode) {
      1 -> 5.0f
      2 -> 2.8f
      else -> 3.6f
    } + camPitchOffset * 4f

    val viewYaw = v.yawRad + camOrbitOffsetRad
    val desiredCamX = v.x - sin(viewYaw) * dist
    val desiredCamZ = v.z - cos(viewYaw) * dist
    val desiredCamY = height.coerceAtLeast(1.8f)

    val k = 1f - exp(-9f * dt)
    camX += (desiredCamX - camX) * k
    camY += (desiredCamY - camY) * k
    camZ += (desiredCamZ - camZ) * k
    camTargetX += (v.x - camTargetX) * k
    camTargetY += (1.15f - camTargetY) * k
    camTargetZ += (v.z - camTargetZ) * k

    val desiredFov = 58f + (abs(v.speed) / maxFwd) * 16f + (if (usingNitro) 6f else 0f)
    currentFov += (desiredFov - currentFov) * (1f - exp(-5f * dt))
  }

  private fun lerpAngle(a: Float, b: Float, t: Float): Float {
    var diff = (b - a) % (2f * PI.toFloat())
    if (diff > PI) diff -= 2f * PI.toFloat()
    if (diff < -PI) diff += 2f * PI.toFloat()
    return a + diff * t
  }

  fun dispose() {
    if (::shader.isInitialized) shader.dispose()
    if (::worldGeo.isInitialized) worldGeo.dispose()
    if (::lionRig.isInitialized) lionRig.dispose()
    if (::vehicleRig.isInitialized) vehicleRig.dispose()
  }
}

class OpenWorldGLSurfaceView(
  context: Context,
  input: GameInputController,
  onTelemetry: (GameplayTelemetry) -> Unit,
) : GLSurfaceView(context) {
  val renderer: OpenWorldRenderer

  private var prevTouchX = 0f
  private var prevTouchY = 0f

  init {
    setEGLContextClientVersion(2)
    renderer = OpenWorldRenderer(input, onTelemetry)
    setRenderer(renderer)
    renderMode = RENDERMODE_CONTINUOUSLY
  }

  override fun onTouchEvent(event: MotionEvent): Boolean {
    when (event.actionMasked) {
      MotionEvent.ACTION_DOWN -> {
        prevTouchX = event.x
        prevTouchY = event.y
      }
      MotionEvent.ACTION_MOVE -> {
        val dx = event.x - prevTouchX
        val dy = event.y - prevTouchY
        prevTouchX = event.x
        prevTouchY = event.y
        queueEvent { renderer.addCameraDrag(dx, dy) }
      }
    }
    return true
  }
}

@Composable
fun OpenWorldViewport(
  input: GameInputController,
  config: WorldRenderConfig,
  fastTravelRequest: Pair<Float, Float>?,
  fastTravelCounter: Int,
  refuelCounter: Int,
  onTelemetry: (GameplayTelemetry) -> Unit,
  modifier: Modifier = Modifier,
) {
  val glViewHolder = remember { arrayOfNulls<OpenWorldGLSurfaceView>(1) }

  AndroidView(
    factory = { ctx ->
      OpenWorldGLSurfaceView(ctx, input, onTelemetry).also { view ->
        view.renderer.config = config
        glViewHolder[0] = view
      }
    },
    update = { view ->
      view.renderer.config = config
      glViewHolder[0] = view
    },
    modifier = modifier,
  )

  LaunchedEffect(fastTravelCounter) {
    if (fastTravelCounter > 0 && fastTravelRequest != null) {
      val view = glViewHolder[0]
      view?.queueEvent {
        view.renderer.teleportTo(fastTravelRequest.first, fastTravelRequest.second)
      }
    }
  }

  LaunchedEffect(refuelCounter) {
    if (refuelCounter > 0) {
      val view = glViewHolder[0]
      view?.queueEvent { view.renderer.refuelActive() }
    }
  }

  DisposableEffect(Unit) {
    onDispose {
      val view = glViewHolder[0]
      view?.onPause()
      view?.queueEvent { view.renderer.dispose() }
    }
  }
}
