package com.example.engine3d

import android.opengl.Matrix
import com.example.model.CharacterOutfit
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

class LionCharacterRig {
  private val torsoMesh: LowPolyMesh
  private val sleeveMesh: LowPolyMesh
  private val pantsMesh: LowPolyMesh
  private val shoeMesh: LowPolyMesh
  private val headMesh: LowPolyMesh
  private val maneMesh: LowPolyMesh
  private val crownMesh: LowPolyMesh
  private val shadesMesh: LowPolyMesh
  private val chainMesh: LowPolyMesh
  private val auraMesh: LowPolyMesh
  private val tailMesh: LowPolyMesh

  private val matBase = FloatArray(16)
  private val matPart = FloatArray(16)
  private val mvpScratch = FloatArray(16)

  init {
    // Torso (jacket body, pivot at hip y=0)
    torsoMesh =
      MeshBuilder().apply {
        addBox(0f, 0.34f, 0f, 0.56f, 0.68f, 0.34f, 0xFFFFFFFF)
        addBox(0f, 0.34f, 0.175f, 0.18f, 0.58f, 0.02f, 0xFFEEEEEE) // white front shirt strip
      }.build()

    // Arm sleeve + white lion paw (pivot at shoulder y=0)
    sleeveMesh =
      MeshBuilder().apply {
        addBox(0f, -0.24f, 0f, 0.19f, 0.48f, 0.19f, 0xFFFFFFFF)
        addBox(0f, -0.52f, 0f, 0.17f, 0.15f, 0.17f, 0xFFF4F7FC) // white lion paw
      }.build()

    // Leg (pivot at hip y=0)
    pantsMesh =
      MeshBuilder().apply {
        addBox(0f, -0.30f, 0f, 0.22f, 0.58f, 0.22f, 0xFF1A202E)
      }.build()

    // Sneaker shoe (attached to leg bottom)
    shoeMesh =
      MeshBuilder().apply {
        addBox(0f, -0.63f, 0.05f, 0.23f, 0.13f, 0.34f, 0xFFFFFFFF)
        addBox(0f, -0.68f, 0.05f, 0.24f, 0.05f, 0.35f, 0xFF00C2FF) // electric blue sole
      }.build()

    // White lion head + snout + ears (pivot at neck y=0)
    headMesh =
      MeshBuilder().apply {
        addBox(0f, 0.24f, 0f, 0.44f, 0.42f, 0.42f, 0xFFF7FAFF)
        addBox(0f, 0.16f, 0.23f, 0.24f, 0.16f, 0.14f, 0xFFFFFFFF) // snout
        addBox(0f, 0.21f, 0.30f, 0.09f, 0.06f, 0.05f, 0xFF1F2736) // nose
        addBox(-0.19f, 0.47f, -0.02f, 0.11f, 0.12f, 0.08f, 0xFFEDF3FA) // left ear
        addBox(0.19f, 0.47f, -0.02f, 0.11f, 0.12f, 0.08f, 0xFFEDF3FA) // right ear
      }.build()

    // Royal white & ice-blue spiky mane
    maneMesh =
      MeshBuilder().apply {
        addBox(0f, 0.25f, -0.08f, 0.66f, 0.62f, 0.44f, 0xFFE3EEFA)
        addTaperedBox(0f, 0.54f, -0.04f, 0.58f, 0.38f, 0.38f, 0.22f, 0.16f, 0xFFD0E6FA)
        addBox(-0.31f, 0.22f, -0.04f, 0.14f, 0.46f, 0.36f, 0xFFCFE8FF)
        addBox(0.31f, 0.22f, -0.04f, 0.14f, 0.46f, 0.36f, 0xFFCFE8FF)
      }.build()

    // Golden royal crown
    crownMesh =
      MeshBuilder().apply {
        addCylinder(0f, 0.54f, 0f, 0.22f, 0.20f, 0.10f, 8, 0xFFF5B82E, axis = 1)
        for (i in 0 until 5) {
          val a = (i * 2.0 * PI / 5.0).toFloat()
          val px = cos(a) * 0.17f
          val pz = sin(a) * 0.17f
          addCylinder(px, 0.65f, pz, 0.01f, 0.055f, 0.15f, 4, 0xFFFFDF73, axis = 1)
        }
      }.build()

    // Stylish gold-rimmed sunglasses
    shadesMesh =
      MeshBuilder().apply {
        addBox(-0.11f, 0.28f, 0.23f, 0.17f, 0.09f, 0.04f, 0xFF070C18)
        addBox(0.11f, 0.28f, 0.23f, 0.17f, 0.09f, 0.04f, 0xFF070C18)
        addBox(0f, 0.32f, 0.235f, 0.44f, 0.025f, 0.04f, 0xFFF5B82E)
      }.build()

    // Heavy golden chains + medallion
    chainMesh =
      MeshBuilder().apply {
        addTaperedBox(0f, 0.61f, 0.04f, 0.38f, 0.34f, 0.42f, 0.38f, 0.07f, 0xFFF5B82E)
        addBox(0f, 0.46f, 0.19f, 0.13f, 0.13f, 0.04f, 0xFFFFDF73)
      }.build()

    // Glowing electric blue energy ring around feet/shoulders
    auraMesh =
      MeshBuilder().apply {
        for (i in 0 until 12) {
          val a = (i * 2.0 * PI / 12.0).toFloat()
          addBox(cos(a) * 0.55f, 0.06f, sin(a) * 0.55f, 0.12f, 0.04f, 0.12f, 0xFF00C2FF)
        }
      }.build()

    // Lion tail
    tailMesh =
      MeshBuilder().apply {
        addBox(0f, -0.15f, -0.18f, 0.07f, 0.38f, 0.07f, 0xFFEBF2FA)
        addBox(0f, -0.36f, -0.22f, 0.12f, 0.14f, 0.12f, 0xFF00C2FF)
      }.build()
  }

  fun draw(
    shader: LowPolyShader,
    vpMatrix: FloatArray,
    x: Float,
    y: Float,
    z: Float,
    yawDeg: Float,
    animPhase: Float,
    moveIntensity: Float, // 0 idle, 0.5 walk, 1.0 sprint
    outfit: CharacterOutfit,
    showCrown: Boolean,
    showShades: Boolean,
    showChains: Boolean,
    showAura: Boolean,
    timeSec: Float,
    scale: Float = 1.0f,
  ) {
    val (pR, pG, pB) = hexToRgbFloats(outfit.primaryColorHex)
    val (sR, sG, sB) = hexToRgbFloats(outfit.secondaryColorHex)
    val (aR, aG, aB) = hexToRgbFloats(outfit.accentColorHex)

    val bob = if (moveIntensity > 0.05f) kotlin.math.abs(sin(animPhase * 2f)) * 0.08f * moveIntensity else sin(timeSec * 2.5f) * 0.02f
    val swingAngle = sin(animPhase) * (38f * moveIntensity)

    Matrix.setIdentityM(matBase, 0)
    Matrix.translateM(matBase, 0, x, y + 0.70f * scale + bob, z)
    Matrix.rotateM(matBase, 0, yawDeg, 0f, 1f, 0f)
    Matrix.scaleM(matBase, 0, scale, scale, scale)

    // Torso
    torsoMesh.draw(shader, vpMatrix, matBase, mvpScratch, pR, pG, pB, emissive = 0f, specular = 0.25f)

    // Left Arm
    copyMatrix4(matPart, matBase)
    Matrix.translateM(matPart, 0, -0.39f, 0.62f, 0f)
    Matrix.rotateM(matPart, 0, swingAngle, 1f, 0f, 0f)
    sleeveMesh.draw(shader, vpMatrix, matPart, mvpScratch, sR, sG, sB, specular = 0.2f)

    // Right Arm
    copyMatrix4(matPart, matBase)
    Matrix.translateM(matPart, 0, 0.39f, 0.62f, 0f)
    Matrix.rotateM(matPart, 0, -swingAngle, 1f, 0f, 0f)
    sleeveMesh.draw(shader, vpMatrix, matPart, mvpScratch, sR, sG, sB, specular = 0.2f)

    // Left Leg
    copyMatrix4(matPart, matBase)
    Matrix.translateM(matPart, 0, -0.15f, 0.02f, 0f)
    Matrix.rotateM(matPart, 0, -swingAngle * 1.15f, 1f, 0f, 0f)
    pantsMesh.draw(shader, vpMatrix, matPart, mvpScratch, 1f, 1f, 1f, specular = 0.15f)
    shoeMesh.draw(shader, vpMatrix, matPart, mvpScratch, 1f, 1f, 1f, specular = 0.35f)

    // Right Leg
    copyMatrix4(matPart, matBase)
    Matrix.translateM(matPart, 0, 0.15f, 0.02f, 0f)
    Matrix.rotateM(matPart, 0, swingAngle * 1.15f, 1f, 0f, 0f)
    pantsMesh.draw(shader, vpMatrix, matPart, mvpScratch, 1f, 1f, 1f, specular = 0.15f)
    shoeMesh.draw(shader, vpMatrix, matPart, mvpScratch, 1f, 1f, 1f, specular = 0.35f)

    // Tail
    copyMatrix4(matPart, matBase)
    Matrix.translateM(matPart, 0, 0f, 0.12f, -0.10f)
    Matrix.rotateM(matPart, 0, sin(timeSec * 4f) * 14f, 0f, 1f, 0f)
    tailMesh.draw(shader, vpMatrix, matPart, mvpScratch, 1f, 1f, 1f)

    // Head group
    copyMatrix4(matPart, matBase)
    Matrix.translateM(matPart, 0, 0f, 0.70f, 0f)
    Matrix.rotateM(matPart, 0, sin(timeSec * 1.8f) * 3f, 0f, 1f, 0f)
    headMesh.draw(shader, vpMatrix, matPart, mvpScratch, 1f, 1f, 1f, specular = 0.2f)
    maneMesh.draw(shader, vpMatrix, matPart, mvpScratch, 1f, 1f, 1f, emissive = if (showAura) 0.12f else 0f)

    if (showCrown) {
      crownMesh.draw(shader, vpMatrix, matPart, mvpScratch, 1f, 1f, 1f, emissive = 0.18f, specular = 0.85f)
    }
    if (showShades) {
      shadesMesh.draw(shader, vpMatrix, matPart, mvpScratch, 1f, 1f, 1f, specular = 0.9f)
    }
    if (showChains) {
      chainMesh.draw(shader, vpMatrix, matBase, mvpScratch, aR * 0.2f + 0.8f, aG * 0.2f + 0.8f, aB * 0.2f + 0.8f, emissive = 0.12f, specular = 0.85f)
    }
    if (showAura) {
      Matrix.setIdentityM(matPart, 0)
      Matrix.translateM(matPart, 0, x, y, z)
      Matrix.rotateM(matPart, 0, timeSec * 75f, 0f, 1f, 0f)
      Matrix.scaleM(matPart, 0, scale, scale, scale)
      auraMesh.draw(shader, vpMatrix, matPart, mvpScratch, 1f, 1f, 1f, emissive = 0.95f)
    }
  }

  fun dispose() {
    torsoMesh.dispose()
    sleeveMesh.dispose()
    pantsMesh.dispose()
    shoeMesh.dispose()
    headMesh.dispose()
    maneMesh.dispose()
    crownMesh.dispose()
    shadesMesh.dispose()
    chainMesh.dispose()
    auraMesh.dispose()
    tailMesh.dispose()
  }
}

private fun copyMatrix4(dst: FloatArray, src: FloatArray) {
  System.arraycopy(src, 0, dst, 0, 16)
}

class VehicleModelRig {
  private val supercarBody: LowPolyMesh
  private val supercarTrim: LowPolyMesh
  private val supercarLights: LowPolyMesh
  private val luxuryBody: LowPolyMesh
  private val luxuryTrim: LowPolyMesh
  private val luxuryLights: LowPolyMesh
  private val carWheelMesh: LowPolyMesh

  private val superbikeBody: LowPolyMesh
  private val superbikeTrim: LowPolyMesh
  private val superbikeLights: LowPolyMesh
  private val cruiserBody: LowPolyMesh
  private val cruiserTrim: LowPolyMesh
  private val cruiserLights: LowPolyMesh
  private val bikeWheelMesh: LowPolyMesh
  private val underglowMesh: LowPolyMesh

  private val matBase = FloatArray(16)
  private val matWheel = FloatArray(16)
  private val mvpScratch = FloatArray(16)

  init {
    // 1. Sheru Apex GT Supercar
    supercarBody =
      MeshBuilder().apply {
        addBox(0f, 0.56f, 0f, 2.04f, 0.44f, 4.35f, 0xFFFFFFFF) // main lower hull
        addTaperedBox(0f, 0.78f, 1.30f, 1.98f, 1.55f, 1.72f, 1.25f, 0.22f, 0xFFFFFFFF, zShiftTop = -0.15f) // front hood slope
        addTaperedBox(0f, 1.02f, -0.25f, 1.74f, 2.10f, 1.38f, 1.25f, 0.44f, 0xFF101828, zShiftTop = -0.1f) // tinted cabin
        addBox(-0.98f, 0.58f, -0.35f, 0.14f, 0.34f, 1.60f, 0xFFE5E9F0) // left side intake
        addBox(0.98f, 0.58f, -0.35f, 0.14f, 0.34f, 1.60f, 0xFFE5E9F0) // right side intake
      }.build()

    supercarTrim =
      MeshBuilder().apply {
        addBox(0f, 1.18f, -1.92f, 1.96f, 0.08f, 0.36f, 0xFFF5B82E) // rear GT wing
        addBox(-0.62f, 0.98f, -1.92f, 0.08f, 0.36f, 0.14f, 0xFF111827) // wing strut L
        addBox(0.62f, 0.98f, -1.92f, 0.08f, 0.36f, 0.14f, 0xFF111827) // wing strut R
        addBox(0f, 0.38f, 2.18f, 2.02f, 0.10f, 0.18f, 0xFFF5B82E) // gold front splitter
        addBox(0f, 0.42f, -2.18f, 1.90f, 0.16f, 0.14f, 0xFF1A2233) // rear diffuser
      }.build()

    supercarLights =
      MeshBuilder().apply {
        addBox(-0.72f, 0.64f, 2.18f, 0.36f, 0.11f, 0.08f, 0xFF00E5FF) // LED headlight L
        addBox(0.72f, 0.64f, 2.18f, 0.36f, 0.11f, 0.08f, 0xFF00E5FF) // LED headlight R
        addBox(0f, 0.72f, -2.19f, 1.72f, 0.10f, 0.07f, 0xFFFF2E55) // full-width taillight bar
      }.build()

    // 2. Aureus V12 Luxury Coupe
    luxuryBody =
      MeshBuilder().apply {
        addBox(0f, 0.60f, 0f, 2.06f, 0.52f, 4.55f, 0xFFFFFFFF)
        addTaperedBox(0f, 1.08f, -0.35f, 1.82f, 2.35f, 1.52f, 1.50f, 0.48f, 0xFF121A2A, zShiftTop = -0.15f)
        addBox(0f, 0.85f, 1.35f, 1.92f, 0.16f, 1.65f, 0xFFFFFFFF)
      }.build()

    luxuryTrim =
      MeshBuilder().apply {
        addBox(0f, 0.60f, 2.29f, 1.15f, 0.28f, 0.08f, 0xFFF5B82E) // gold luxury grille
        addBox(-1.04f, 0.56f, 0f, 0.04f, 0.08f, 3.80f, 0xFFF5B82E) // gold side trim L
        addBox(1.04f, 0.56f, 0f, 0.04f, 0.08f, 3.80f, 0xFFF5B82E) // gold side trim R
      }.build()

    luxuryLights =
      MeshBuilder().apply {
        addBox(-0.75f, 0.68f, 2.28f, 0.32f, 0.13f, 0.06f, 0xFFFFF4D2)
        addBox(0.75f, 0.68f, 2.28f, 0.32f, 0.13f, 0.06f, 0xFFFFF4D2)
        addBox(-0.70f, 0.72f, -2.29f, 0.44f, 0.12f, 0.06f, 0xFFFF3355)
        addBox(0.70f, 0.72f, -2.29f, 0.44f, 0.12f, 0.06f, 0xFFFF3355)
      }.build()

    // Car wheel (radius 0.38)
    carWheelMesh =
      MeshBuilder().apply {
        addCylinder(0f, 0f, 0f, 0.38f, 0.38f, 0.28f, 12, 0xFF161922, axis = 0)
        addCylinder(0f, 0f, 0f, 0.23f, 0.23f, 0.30f, 8, 0xFFF5B82E, axis = 0) // gold alloy rim
      }.build()

    // 3. Volt-X 1000R Superbike
    superbikeBody =
      MeshBuilder().apply {
        addTaperedBox(0f, 0.80f, 0.30f, 0.42f, 1.15f, 0.32f, 0.85f, 0.42f, 0xFFFFFFFF) // aero fairing + tank
        addBox(0f, 0.86f, -0.45f, 0.34f, 0.18f, 0.68f, 0xFF141824) // sport seat
        addTaperedBox(0f, 0.96f, -0.82f, 0.30f, 0.46f, 0.18f, 0.24f, 0.18f, 0xFFFFFFFF, zShiftTop = -0.12f) // tail cowl
      }.build()

    superbikeTrim =
      MeshBuilder().apply {
        addBox(0f, 0.62f, 0.0f, 0.34f, 0.42f, 0.85f, 0xFF1E2738) // twin-spar frame/engine
        addBox(0f, 1.06f, 0.56f, 0.74f, 0.06f, 0.10f, 0xFFF5B82E) // gold handlebars
        addBox(-0.14f, 0.72f, 0.72f, 0.06f, 0.62f, 0.06f, 0xFFD9B24C) // front fork L
        addBox(0.14f, 0.72f, 0.72f, 0.06f, 0.62f, 0.06f, 0xFFD9B24C) // front fork R
        addBox(0.20f, 0.46f, -0.62f, 0.08f, 0.12f, 0.65f, 0xFFCBD5E1) // titanium exhaust
      }.build()

    superbikeLights =
      MeshBuilder().apply {
        addBox(0f, 0.86f, 0.88f, 0.24f, 0.12f, 0.06f, 0xFF00E5FF)
        addBox(0f, 0.96f, -1.06f, 0.16f, 0.08f, 0.05f, 0xFFFF2E55)
      }.build()

    // 4. Nightstalker 900 Cruiser Motorcycle
    cruiserBody =
      MeshBuilder().apply {
        addTaperedBox(0f, 0.82f, 0.28f, 0.44f, 0.75f, 0.30f, 0.52f, 0.30f, 0xFFFFFFFF) // teardrop tank
        addBox(0f, 0.72f, -0.36f, 0.38f, 0.18f, 0.62f, 0xFF151922) // deep leather seat
        addBox(0f, 0.58f, -0.78f, 0.28f, 0.24f, 0.55f, 0xFFFFFFFF) // rear fender
      }.build()

    cruiserTrim =
      MeshBuilder().apply {
        addBox(0f, 0.56f, 0.06f, 0.42f, 0.38f, 0.62f, 0xFF94A3B8) // V-twin chrome block
        addBox(0f, 1.12f, 0.54f, 0.86f, 0.06f, 0.08f, 0xFFE2E8F0) // wide cruiser bars
        addBox(-0.15f, 0.74f, 0.82f, 0.07f, 0.72f, 0.07f, 0xFFE2E8F0)
        addBox(0.15f, 0.74f, 0.82f, 0.07f, 0.72f, 0.07f, 0xFFE2E8F0)
        addBox(0.24f, 0.36f, -0.35f, 0.09f, 0.11f, 1.10f, 0xFFF5B82E) // gold exhaust pipe
      }.build()

    cruiserLights =
      MeshBuilder().apply {
        addCylinder(0f, 0.94f, 0.86f, 0.14f, 0.14f, 0.12f, 8, 0xFFFFF4D2, axis = 2)
        addBox(0f, 0.66f, -1.06f, 0.16f, 0.09f, 0.05f, 0xFFFF2E55)
      }.build()

    // Bike wheel (radius 0.36)
    bikeWheelMesh =
      MeshBuilder().apply {
        addCylinder(0f, 0f, 0f, 0.36f, 0.36f, 0.20f, 12, 0xFF141720, axis = 0)
        addCylinder(0f, 0f, 0f, 0.21f, 0.21f, 0.22f, 8, 0xFF00C2FF, axis = 0)
      }.build()

    // Underglow bar rectangle beneath vehicle
    underglowMesh =
      MeshBuilder().apply {
        addBox(0f, 0.08f, 0f, 1.48f, 0.04f, 3.20f, 0xFF00C2FF)
      }.build()
  }

  fun draw(
    shader: LowPolyShader,
    vpMatrix: FloatArray,
    vehicleId: String,
    x: Float,
    y: Float,
    z: Float,
    yawDeg: Float,
    paintHex: Long,
    wheelSpinDeg: Float = 0f,
    steerDeg: Float = 0f,
    leanDeg: Float = 0f,
    underglow: Boolean = true,
    lightsBright: Boolean = true,
  ) {
    val (pR, pG, pB) = hexToRgbFloats(paintHex)
    val isBike = vehicleId == "voltx_1000r" || vehicleId == "nightstalker_900"

    Matrix.setIdentityM(matBase, 0)
    Matrix.translateM(matBase, 0, x, y, z)
    Matrix.rotateM(matBase, 0, yawDeg, 0f, 1f, 0f)
    if (isBike && leanDeg != 0f) {
      Matrix.rotateM(matBase, 0, leanDeg, 0f, 0f, 1f)
    }

    val emissiveBoost = if (lightsBright) 0.95f else 0.35f

    when (vehicleId) {
      "aureus_v12" -> {
        luxuryBody.draw(shader, vpMatrix, matBase, mvpScratch, pR, pG, pB, specular = 0.72f)
        luxuryTrim.draw(shader, vpMatrix, matBase, mvpScratch, 1f, 1f, 1f, specular = 0.85f)
        luxuryLights.draw(shader, vpMatrix, matBase, mvpScratch, 1f, 1f, 1f, emissive = emissiveBoost)
        drawCarWheels(shader, vpMatrix, wheelSpinDeg, steerDeg)
      }
      "voltx_1000r" -> {
        superbikeBody.draw(shader, vpMatrix, matBase, mvpScratch, pR, pG, pB, specular = 0.68f)
        superbikeTrim.draw(shader, vpMatrix, matBase, mvpScratch, 1f, 1f, 1f, specular = 0.8f)
        superbikeLights.draw(shader, vpMatrix, matBase, mvpScratch, 1f, 1f, 1f, emissive = emissiveBoost)
        drawBikeWheels(shader, vpMatrix, wheelSpinDeg, steerDeg, frontZ = 0.84f, rearZ = -0.78f)
      }
      "nightstalker_900" -> {
        cruiserBody.draw(shader, vpMatrix, matBase, mvpScratch, pR, pG, pB, specular = 0.65f)
        cruiserTrim.draw(shader, vpMatrix, matBase, mvpScratch, 1f, 1f, 1f, specular = 0.9f)
        cruiserLights.draw(shader, vpMatrix, matBase, mvpScratch, 1f, 1f, 1f, emissive = emissiveBoost)
        drawBikeWheels(shader, vpMatrix, wheelSpinDeg, steerDeg, frontZ = 0.94f, rearZ = -0.80f)
      }
      else -> {
        supercarBody.draw(shader, vpMatrix, matBase, mvpScratch, pR, pG, pB, specular = 0.75f)
        supercarTrim.draw(shader, vpMatrix, matBase, mvpScratch, 1f, 1f, 1f, specular = 0.85f)
        supercarLights.draw(shader, vpMatrix, matBase, mvpScratch, 1f, 1f, 1f, emissive = emissiveBoost)
        drawCarWheels(shader, vpMatrix, wheelSpinDeg, steerDeg)
      }
    }

    if (underglow) {
      copyMatrix4(matWheel, matBase)
      if (isBike) {
        Matrix.scaleM(matWheel, 0, 0.35f, 1f, 0.55f)
      }
      underglowMesh.draw(shader, vpMatrix, matWheel, mvpScratch, 1f, 1f, 1f, emissive = 0.95f)
    }
  }

  private fun drawCarWheels(
    shader: LowPolyShader,
    vpMatrix: FloatArray,
    spinDeg: Float,
    steerDeg: Float,
  ) {
    val wheelOffsets =
      arrayOf(
        floatArrayOf(-0.98f, 0.38f, 1.38f, 1f),
        floatArrayOf(0.98f, 0.38f, 1.38f, 1f),
        floatArrayOf(-0.98f, 0.38f, -1.38f, 0f),
        floatArrayOf(0.98f, 0.38f, -1.38f, 0f),
      )
    for (w in wheelOffsets) {
      copyMatrix4(matWheel, matBase)
      Matrix.translateM(matWheel, 0, w[0], w[1], w[2])
      if (w[3] > 0.5f) {
        Matrix.rotateM(matWheel, 0, steerDeg, 0f, 1f, 0f)
      }
      Matrix.rotateM(matWheel, 0, spinDeg, 1f, 0f, 0f)
      carWheelMesh.draw(shader, vpMatrix, matWheel, mvpScratch, 1f, 1f, 1f, specular = 0.65f)
    }
  }

  private fun drawBikeWheels(
    shader: LowPolyShader,
    vpMatrix: FloatArray,
    spinDeg: Float,
    steerDeg: Float,
    frontZ: Float,
    rearZ: Float,
  ) {
    // Front wheel
    copyMatrix4(matWheel, matBase)
    Matrix.translateM(matWheel, 0, 0f, 0.36f, frontZ)
    Matrix.rotateM(matWheel, 0, steerDeg, 0f, 1f, 0f)
    Matrix.rotateM(matWheel, 0, spinDeg, 1f, 0f, 0f)
    bikeWheelMesh.draw(shader, vpMatrix, matWheel, mvpScratch, 1f, 1f, 1f, specular = 0.7f)

    // Rear wheel
    copyMatrix4(matWheel, matBase)
    Matrix.translateM(matWheel, 0, 0f, 0.36f, rearZ)
    Matrix.rotateM(matWheel, 0, spinDeg, 1f, 0f, 0f)
    bikeWheelMesh.draw(shader, vpMatrix, matWheel, mvpScratch, 1f, 1f, 1f, specular = 0.7f)
  }

  fun dispose() {
    supercarBody.dispose()
    supercarTrim.dispose()
    supercarLights.dispose()
    luxuryBody.dispose()
    luxuryTrim.dispose()
    luxuryLights.dispose()
    carWheelMesh.dispose()
    superbikeBody.dispose()
    superbikeTrim.dispose()
    superbikeLights.dispose()
    cruiserBody.dispose()
    cruiserTrim.dispose()
    cruiserLights.dispose()
    bikeWheelMesh.dispose()
    underglowMesh.dispose()
  }
}
