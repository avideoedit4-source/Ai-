package com.example.engine3d

import android.content.Context
import android.opengl.GLES20
import android.opengl.GLSurfaceView
import android.opengl.Matrix
import android.view.MotionEvent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import com.example.model.CharacterOutfit
import com.example.model.GameCatalog
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.sin

sealed interface ShowcaseSubject {
  data class Vehicle(
    val vehicleId: String,
    val paintHex: Long,
    val underglow: Boolean,
  ) : ShowcaseSubject

  data class Character(
    val outfit: CharacterOutfit,
    val showCrown: Boolean,
    val showShades: Boolean,
    val showChains: Boolean,
    val showAura: Boolean,
    val walkingPreview: Boolean = true,
  ) : ShowcaseSubject
}

class ShowcaseRenderer : GLSurfaceView.Renderer {
  @Volatile
  var subject: ShowcaseSubject = ShowcaseSubject.Vehicle("sheru_apex_gt", 0xFF141824, true)

  private lateinit var shader: LowPolyShader
  private lateinit var lionRig: LionCharacterRig
  private lateinit var vehicleRig: VehicleModelRig
  private lateinit var turntableMesh: LowPolyMesh
  private lateinit var turntableRingMesh: LowPolyMesh

  private val projMatrix = FloatArray(16)
  private val viewMatrix = FloatArray(16)
  private val vpMatrix = FloatArray(16)
  private val identityMatrix = FloatArray(16)
  private val mvpScratch = FloatArray(16)

  private var aspect = 1.6f
  private var lastNanos = System.nanoTime()
  private var timeSec = 0f
  private var orbitYawDeg = 35f
  private var orbitVelocity = 0f
  private var orbitPitch = 0.32f
  private var isDragging = false

  fun addDrag(dx: Float, dy: Float) {
    orbitYawDeg += dx * 0.45f
    orbitVelocity = dx * 0.25f
    orbitPitch = (orbitPitch + dy * 0.004f).coerceIn(0.12f, 0.75f)
  }

  fun setDragging(dragging: Boolean) {
    isDragging = dragging
  }

  override fun onSurfaceCreated(gl: GL10?, config: EGLConfig?) {
    GLES20.glEnable(GLES20.GL_DEPTH_TEST)
    GLES20.glEnable(GLES20.GL_CULL_FACE)
    GLES20.glCullFace(GLES20.GL_BACK)
    shader = LowPolyShader()
    lionRig = LionCharacterRig()
    vehicleRig = VehicleModelRig()
    Matrix.setIdentityM(identityMatrix, 0)

    turntableMesh =
      MeshBuilder().apply {
        addCylinder(0f, -0.14f, 0f, 3.0f, 3.2f, 0.28f, 24, 0xFF0E1524, axis = 1)
        addBox(0f, -0.32f, 0f, 28f, 0.1f, 28f, 0xFF060911)
      }.build()

    turntableRingMesh =
      MeshBuilder().apply {
        addCylinder(0f, -0.01f, 0f, 3.06f, 3.06f, 0.04f, 24, 0xFF00C2FF, axis = 1)
      }.build()

    lastNanos = System.nanoTime()
  }

  override fun onSurfaceChanged(gl: GL10?, width: Int, height: Int) {
    GLES20.glViewport(0, 0, width, height)
    aspect = width.toFloat() / height.coerceAtLeast(1).toFloat()
  }

  override fun onDrawFrame(gl: GL10?) {
    val now = System.nanoTime()
    val dt = ((now - lastNanos) / 1_000_000_000f).coerceIn(0.001f, 0.05f)
    lastNanos = now
    timeSec += dt

    if (!isDragging) {
      orbitYawDeg += (16f + orbitVelocity) * dt
      orbitVelocity *= exp(-4f * dt)
    }

    val current = subject
    val isChar = current is ShowcaseSubject.Character
    val radius = if (isChar) 3.4f else 5.6f
    val targetY = if (isChar) 1.0f else 0.72f

    val yawRad = Math.toRadians(orbitYawDeg.toDouble()).toFloat()
    val camX = sin(yawRad) * cos(orbitPitch) * radius
    val camY = targetY + sin(orbitPitch) * radius
    val camZ = cos(yawRad) * cos(orbitPitch) * radius

    GLES20.glClearColor(0.025f, 0.04f, 0.08f, 1f)
    GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT or GLES20.GL_DEPTH_BUFFER_BIT)

    Matrix.perspectiveM(projMatrix, 0, 46f, aspect, 0.3f, 60f)
    Matrix.setLookAtM(viewMatrix, 0, camX, camY, camZ, 0f, targetY, 0f, 0f, 1f, 0f)
    Matrix.multiplyMM(vpMatrix, 0, projMatrix, 0, viewMatrix, 0)

    shader.use()
    GLES20.glUniform3f(shader.uLightDir, 0.55f, 0.85f, 0.45f)
    GLES20.glUniform3f(shader.uSunColor, 1.0f, 0.94f, 0.84f)
    GLES20.glUniform3f(shader.uSkyColor, 0.22f, 0.42f, 0.72f)
    GLES20.glUniform3f(shader.uGroundColor, 0.08f, 0.10f, 0.16f)
    GLES20.glUniform3f(shader.uCamPos, camX, camY, camZ)
    GLES20.glUniform3f(shader.uFogColor, 0.025f, 0.04f, 0.08f)
    GLES20.glUniform1f(shader.uFogNear, 12f)
    GLES20.glUniform1f(shader.uFogFar, 26f)

    turntableMesh.draw(shader, vpMatrix, identityMatrix, mvpScratch, specular = 0.45f)
    turntableRingMesh.draw(shader, vpMatrix, identityMatrix, mvpScratch, emissive = 0.9f)

    when (current) {
      is ShowcaseSubject.Vehicle -> {
        vehicleRig.draw(
          shader = shader,
          vpMatrix = vpMatrix,
          vehicleId = current.vehicleId,
          x = 0f,
          y = 0f,
          z = 0f,
          yawDeg = 0f,
          paintHex = current.paintHex,
          wheelSpinDeg = 0f,
          steerDeg = 14f,
          leanDeg = 0f,
          underglow = current.underglow,
          lightsBright = true,
        )
      }
      is ShowcaseSubject.Character -> {
        lionRig.draw(
          shader = shader,
          vpMatrix = vpMatrix,
          x = 0f,
          y = 0f,
          z = 0f,
          yawDeg = 0f,
          animPhase = timeSec * 5.2f,
          moveIntensity = if (current.walkingPreview) 0.45f else 0f,
          outfit = current.outfit,
          showCrown = current.showCrown,
          showShades = current.showShades,
          showChains = current.showChains,
          showAura = current.showAura,
          timeSec = timeSec,
          scale = 1.05f,
        )
      }
    }
  }

  fun dispose() {
    if (::shader.isInitialized) shader.dispose()
    if (::lionRig.isInitialized) lionRig.dispose()
    if (::vehicleRig.isInitialized) vehicleRig.dispose()
    if (::turntableMesh.isInitialized) turntableMesh.dispose()
    if (::turntableRingMesh.isInitialized) turntableRingMesh.dispose()
  }
}

class ShowcaseGLSurfaceView(context: Context) : GLSurfaceView(context) {
  val renderer = ShowcaseRenderer()
  private var prevX = 0f
  private var prevY = 0f

  init {
    setEGLContextClientVersion(2)
    setRenderer(renderer)
    renderMode = RENDERMODE_CONTINUOUSLY
  }

  override fun onTouchEvent(event: MotionEvent): Boolean {
    when (event.actionMasked) {
      MotionEvent.ACTION_DOWN -> {
        prevX = event.x
        prevY = event.y
        queueEvent { renderer.setDragging(true) }
      }
      MotionEvent.ACTION_MOVE -> {
        val dx = event.x - prevX
        val dy = event.y - prevY
        prevX = event.x
        prevY = event.y
        queueEvent { renderer.addDrag(dx, dy) }
      }
      MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
        queueEvent { renderer.setDragging(false) }
      }
    }
    return true
  }
}

@Composable
fun Showcase3DViewport(subject: ShowcaseSubject, modifier: Modifier = Modifier) {
  val viewHolder = remember { arrayOfNulls<ShowcaseGLSurfaceView>(1) }
  AndroidView(
    factory = { ctx ->
      ShowcaseGLSurfaceView(ctx).also { v ->
        v.renderer.subject = subject
        viewHolder[0] = v
      }
    },
    update = { v ->
      v.renderer.subject = subject
      viewHolder[0] = v
    },
    modifier = modifier,
  )
  DisposableEffect(Unit) {
    onDispose {
      val v = viewHolder[0]
      v?.onPause()
      v?.queueEvent { v.renderer.dispose() }
    }
  }
}
