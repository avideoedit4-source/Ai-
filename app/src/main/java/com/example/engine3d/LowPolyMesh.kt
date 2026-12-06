package com.example.engine3d

import android.opengl.GLES20
import android.opengl.Matrix
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

class LowPolyShader {
  val programId: Int

  val aPosition: Int
  val aNormal: Int
  val aColor: Int

  val uMvpMatrix: Int
  val uModelMatrix: Int
  val uLightDir: Int
  val uSunColor: Int
  val uSkyColor: Int
  val uGroundColor: Int
  val uCamPos: Int
  val uFogColor: Int
  val uFogNear: Int
  val uFogFar: Int
  val uTintColor: Int
  val uEmissive: Int
  val uSpecularStrength: Int

  init {
    val vertexSrc =
      """
      uniform mat4 uMvpMatrix;
      uniform mat4 uModelMatrix;
      attribute vec3 aPosition;
      attribute vec3 aNormal;
      attribute vec3 aColor;
      varying vec3 vWorldPos;
      varying vec3 vNormal;
      varying vec3 vColor;
      void main() {
        vec4 worldPos = uModelMatrix * vec4(aPosition, 1.0);
        vWorldPos = worldPos.xyz;
        vNormal = normalize(mat3(uModelMatrix) * aNormal);
        vColor = aColor;
        gl_Position = uMvpMatrix * vec4(aPosition, 1.0);
      }
      """
        .trimIndent()

    val fragmentSrc =
      """
      precision mediump float;
      uniform vec3 uLightDir;
      uniform vec3 uSunColor;
      uniform vec3 uSkyColor;
      uniform vec3 uGroundColor;
      uniform vec3 uCamPos;
      uniform vec3 uFogColor;
      uniform float uFogNear;
      uniform float uFogFar;
      uniform vec3 uTintColor;
      uniform float uEmissive;
      uniform float uSpecularStrength;
      varying vec3 vWorldPos;
      varying vec3 vNormal;
      varying vec3 vColor;
      void main() {
        vec3 n = normalize(vNormal);
        vec3 l = normalize(uLightDir);
        vec3 base = vColor * uTintColor;

        float ndotl = max(dot(n, l), 0.0);
        float hemi = n.y * 0.5 + 0.5;
        vec3 ambient = mix(uGroundColor, uSkyColor, hemi);

        vec3 v = normalize(uCamPos - vWorldPos);
        vec3 h = normalize(l + v);
        float spec = pow(max(dot(n, h), 0.0), 28.0) * uSpecularStrength;

        vec3 lit = base * (ambient * 0.68 + uSunColor * ndotl * 0.92) + vec3(spec) * uSunColor;
        vec3 finalCol = mix(lit, base * 1.35, clamp(uEmissive, 0.0, 1.0));

        float dist = length(uCamPos - vWorldPos);
        float fogFactor = clamp((dist - uFogNear) / max(1.0, (uFogFar - uFogNear)), 0.0, 1.0);
        finalCol = mix(finalCol, uFogColor, fogFactor);

        gl_FragColor = vec4(finalCol, 1.0);
      }
      """
        .trimIndent()

    val vs = compileShader(GLES20.GL_VERTEX_SHADER, vertexSrc)
    val fs = compileShader(GLES20.GL_FRAGMENT_SHADER, fragmentSrc)
    programId = GLES20.glCreateProgram()
    GLES20.glAttachShader(programId, vs)
    GLES20.glAttachShader(programId, fs)
    GLES20.glLinkProgram(programId)
    GLES20.glDeleteShader(vs)
    GLES20.glDeleteShader(fs)

    aPosition = GLES20.glGetAttribLocation(programId, "aPosition")
    aNormal = GLES20.glGetAttribLocation(programId, "aNormal")
    aColor = GLES20.glGetAttribLocation(programId, "aColor")

    uMvpMatrix = GLES20.glGetUniformLocation(programId, "uMvpMatrix")
    uModelMatrix = GLES20.glGetUniformLocation(programId, "uModelMatrix")
    uLightDir = GLES20.glGetUniformLocation(programId, "uLightDir")
    uSunColor = GLES20.glGetUniformLocation(programId, "uSunColor")
    uSkyColor = GLES20.glGetUniformLocation(programId, "uSkyColor")
    uGroundColor = GLES20.glGetUniformLocation(programId, "uGroundColor")
    uCamPos = GLES20.glGetUniformLocation(programId, "uCamPos")
    uFogColor = GLES20.glGetUniformLocation(programId, "uFogColor")
    uFogNear = GLES20.glGetUniformLocation(programId, "uFogNear")
    uFogFar = GLES20.glGetUniformLocation(programId, "uFogFar")
    uTintColor = GLES20.glGetUniformLocation(programId, "uTintColor")
    uEmissive = GLES20.glGetUniformLocation(programId, "uEmissive")
    uSpecularStrength = GLES20.glGetUniformLocation(programId, "uSpecularStrength")
  }

  private fun compileShader(type: Int, src: String): Int {
    val shader = GLES20.glCreateShader(type)
    GLES20.glShaderSource(shader, src)
    GLES20.glCompileShader(shader)
    return shader
  }

  fun use() {
    GLES20.glUseProgram(programId)
  }

  fun dispose() {
    GLES20.glDeleteProgram(programId)
  }
}

class LowPolyMesh(data: FloatArray) {
  private val buffer: FloatBuffer =
    ByteBuffer.allocateDirect(data.size * 4)
      .order(ByteOrder.nativeOrder())
      .asFloatBuffer()
      .apply {
        put(data)
        position(0)
      }

  val vertexCount: Int = data.size / STRIDE_FLOATS
  private var vboId: Int = 0

  fun uploadToGpu() {
    if (vboId != 0) return
    val ids = IntArray(1)
    GLES20.glGenBuffers(1, ids, 0)
    vboId = ids[0]
    GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, vboId)
    buffer.position(0)
    GLES20.glBufferData(GLES20.GL_ARRAY_BUFFER, buffer.capacity() * 4, buffer, GLES20.GL_STATIC_DRAW)
    GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, 0)
  }

  fun draw(
    shader: LowPolyShader,
    vpMatrix: FloatArray,
    modelMatrix: FloatArray,
    mvpScratch: FloatArray,
    tintR: Float = 1f,
    tintG: Float = 1f,
    tintB: Float = 1f,
    emissive: Float = 0f,
    specular: Float = 0.25f,
  ) {
    if (vertexCount <= 0) return
    if (vboId == 0) uploadToGpu()

    Matrix.multiplyMM(mvpScratch, 0, vpMatrix, 0, modelMatrix, 0)
    GLES20.glUniformMatrix4fv(shader.uMvpMatrix, 1, false, mvpScratch, 0)
    GLES20.glUniformMatrix4fv(shader.uModelMatrix, 1, false, modelMatrix, 0)
    GLES20.glUniform3f(shader.uTintColor, tintR, tintG, tintB)
    GLES20.glUniform1f(shader.uEmissive, emissive)
    GLES20.glUniform1f(shader.uSpecularStrength, specular)

    GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, vboId)
    GLES20.glEnableVertexAttribArray(shader.aPosition)
    GLES20.glVertexAttribPointer(shader.aPosition, 3, GLES20.GL_FLOAT, false, STRIDE_BYTES, 0)
    GLES20.glEnableVertexAttribArray(shader.aNormal)
    GLES20.glVertexAttribPointer(shader.aNormal, 3, GLES20.GL_FLOAT, false, STRIDE_BYTES, 12)
    GLES20.glEnableVertexAttribArray(shader.aColor)
    GLES20.glVertexAttribPointer(shader.aColor, 3, GLES20.GL_FLOAT, false, STRIDE_BYTES, 24)

    GLES20.glDrawArrays(GLES20.GL_TRIANGLES, 0, vertexCount)
    GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, 0)
  }

  fun dispose() {
    if (vboId != 0) {
      val ids = intArrayOf(vboId)
      GLES20.glDeleteBuffers(1, ids, 0)
      vboId = 0
    }
  }

  companion object {
    const val STRIDE_FLOATS = 9
    const val STRIDE_BYTES = STRIDE_FLOATS * 4
  }
}

class MeshBuilder(initialCapacityFloats: Int = 4096) {
  private var data = FloatArray(initialCapacityFloats)
  private var count = 0

  private fun ensureCapacity(extra: Int) {
    if (count + extra <= data.size) return
    var nextSize = data.size * 2
    while (nextSize < count + extra) nextSize *= 2
    data = data.copyOf(nextSize)
  }

  fun addTri(
    x1: Float,
    y1: Float,
    z1: Float,
    x2: Float,
    y2: Float,
    z2: Float,
    x3: Float,
    y3: Float,
    z3: Float,
    r: Float,
    g: Float,
    b: Float,
  ) {
    val ux = x2 - x1
    val uy = y2 - y1
    val uz = z2 - z1
    val vx = x3 - x1
    val vy = y3 - y1
    val vz = z3 - z1
    var nx = uy * vz - uz * vy
    var ny = uz * vx - ux * vz
    var nz = ux * vy - uy * vx
    val len = sqrt(nx * nx + ny * ny + nz * nz)
    if (len > 1e-5f) {
      nx /= len
      ny /= len
      nz /= len
    } else {
      nx = 0f
      ny = 1f
      nz = 0f
    }
    ensureCapacity(27)
    putVertex(x1, y1, z1, nx, ny, nz, r, g, b)
    putVertex(x2, y2, z2, nx, ny, nz, r, g, b)
    putVertex(x3, y3, z3, nx, ny, nz, r, g, b)
  }

  private fun putVertex(
    x: Float,
    y: Float,
    z: Float,
    nx: Float,
    ny: Float,
    nz: Float,
    r: Float,
    g: Float,
    b: Float,
  ) {
    data[count++] = x
    data[count++] = y
    data[count++] = z
    data[count++] = nx
    data[count++] = ny
    data[count++] = nz
    data[count++] = r
    data[count++] = g
    data[count++] = b
  }

  fun addQuad(
    x1: Float,
    y1: Float,
    z1: Float,
    x2: Float,
    y2: Float,
    z2: Float,
    x3: Float,
    y3: Float,
    z3: Float,
    x4: Float,
    y4: Float,
    z4: Float,
    r: Float,
    g: Float,
    b: Float,
  ) {
    addTri(x1, y1, z1, x2, y2, z2, x3, y3, z3, r, g, b)
    addTri(x1, y1, z1, x3, y3, z3, x4, y4, z4, r, g, b)
  }

  fun addBox(cx: Float, cy: Float, cz: Float, sx: Float, sy: Float, sz: Float, hexColor: Long) {
    val r = ((hexColor shr 16) and 0xFF) / 255f
    val g = ((hexColor shr 8) and 0xFF) / 255f
    val b = (hexColor and 0xFF) / 255f
    val hx = sx * 0.5f
    val hy = sy * 0.5f
    val hz = sz * 0.5f
    val x0 = cx - hx
    val x1 = cx + hx
    val y0 = cy - hy
    val y1 = cy + hy
    val z0 = cz - hz
    val z1 = cz + hz

    // Front (+Z)
    addQuad(x0, y0, z1, x1, y0, z1, x1, y1, z1, x0, y1, z1, r, g, b)
    // Back (-Z)
    addQuad(x1, y0, z0, x0, y0, z0, x0, y1, z0, x1, y1, z0, r, g, b)
    // Right (+X)
    addQuad(x1, y0, z1, x1, y0, z0, x1, y1, z0, x1, y1, z1, r * 0.94f, g * 0.94f, b * 0.94f)
    // Left (-X)
    addQuad(x0, y0, z0, x0, y0, z1, x0, y1, z1, x0, y1, z0, r * 0.94f, g * 0.94f, b * 0.94f)
    // Top (+Y)
    addQuad(x0, y1, z1, x1, y1, z1, x1, y1, z0, x0, y1, z0, r, g, b)
    // Bottom (-Y)
    addQuad(x0, y0, z0, x1, y0, z0, x1, y0, z1, x0, y0, z1, r * 0.8f, g * 0.8f, b * 0.8f)
  }

  fun addTaperedBox(
    cx: Float,
    cy: Float,
    cz: Float,
    bottomSx: Float,
    bottomSz: Float,
    topSx: Float,
    topSz: Float,
    sy: Float,
    hexColor: Long,
    zShiftTop: Float = 0f,
  ) {
    val r = ((hexColor shr 16) and 0xFF) / 255f
    val g = ((hexColor shr 8) and 0xFF) / 255f
    val b = (hexColor and 0xFF) / 255f
    val y0 = cy - sy * 0.5f
    val y1 = cy + sy * 0.5f
    val bx0 = cx - bottomSx * 0.5f
    val bx1 = cx + bottomSx * 0.5f
    val bz0 = cz - bottomSz * 0.5f
    val bz1 = cz + bottomSz * 0.5f
    val tx0 = cx - topSx * 0.5f
    val tx1 = cx + topSx * 0.5f
    val tz0 = cz + zShiftTop - topSz * 0.5f
    val tz1 = cz + zShiftTop + topSz * 0.5f

    addQuad(bx0, y0, bz1, bx1, y0, bz1, tx1, y1, tz1, tx0, y1, tz1, r, g, b)
    addQuad(bx1, y0, bz0, bx0, y0, bz0, tx0, y1, tz0, tx1, y1, tz0, r, g, b)
    addQuad(bx1, y0, bz1, bx1, y0, bz0, tx1, y1, tz0, tx1, y1, tz1, r * 0.94f, g * 0.94f, b * 0.94f)
    addQuad(bx0, y0, bz0, bx0, y0, bz1, tx0, y1, tz1, tx0, y1, tz0, r * 0.94f, g * 0.94f, b * 0.94f)
    addQuad(tx0, y1, tz1, tx1, y1, tz1, tx1, y1, tz0, tx0, y1, tz0, r, g, b)
    addQuad(bx0, y0, bz0, bx1, y0, bz0, bx1, y0, bz1, bx0, y0, bz1, r * 0.8f, g * 0.8f, b * 0.8f)
  }

  fun addCylinder(
    cx: Float,
    cy: Float,
    cz: Float,
    radiusTop: Float,
    radiusBottom: Float,
    height: Float,
    segments: Int,
    hexColor: Long,
    axis: Int = 1, // 0 = X (wheels), 1 = Y (vertical), 2 = Z
  ) {
    val r = ((hexColor shr 16) and 0xFF) / 255f
    val g = ((hexColor shr 8) and 0xFF) / 255f
    val b = (hexColor and 0xFF) / 255f
    val half = height * 0.5f
    val step = (2.0 * PI / segments).toFloat()

    for (i in 0 until segments) {
      val a0 = i * step
      val a1 = (i + 1) * step
      val c0 = cos(a0)
      val s0 = sin(a0)
      val c1 = cos(a1)
      val s1 = sin(a1)

      when (axis) {
        1 -> {
          val x0b = cx + c0 * radiusBottom
          val z0b = cz + s0 * radiusBottom
          val x1b = cx + c1 * radiusBottom
          val z1b = cz + s1 * radiusBottom
          val x0t = cx + c0 * radiusTop
          val z0t = cz + s0 * radiusTop
          val x1t = cx + c1 * radiusTop
          val z1t = cz + s1 * radiusTop
          val y0 = cy - half
          val y1 = cy + half
          addQuad(x1b, y0, z1b, x0b, y0, z0b, x0t, y1, z0t, x1t, y1, z1t, r, g, b)
          if (radiusTop > 0.001f) {
            addTri(cx, y1, cz, x1t, y1, z1t, x0t, y1, z0t, r, g, b)
          }
          if (radiusBottom > 0.001f) {
            addTri(cx, y0, cz, x0b, y0, z0b, x1b, y0, z1b, r * 0.85f, g * 0.85f, b * 0.85f)
          }
        }
        0 -> {
          // Wheel along X axis
          val y0b = cy + c0 * radiusBottom
          val z0b = cz + s0 * radiusBottom
          val y1b = cy + c1 * radiusBottom
          val z1b = cz + s1 * radiusBottom
          val y0t = cy + c0 * radiusTop
          val z0t = cz + s0 * radiusTop
          val y1t = cy + c1 * radiusTop
          val z1t = cz + s1 * radiusTop
          val x0 = cx - half
          val x1 = cx + half
          addQuad(x0, y0b, z0b, x0, y1b, z1b, x1, y1t, z1t, x1, y0t, z0t, r, g, b)
          addTri(x1, cy, cz, x1, y0t, z0t, x1, y1t, z1t, r, g, b)
          addTri(x0, cy, cz, x0, y1b, z1b, x0, y0b, z0b, r, g, b)
        }
        else -> {
          val x0b = cx + c0 * radiusBottom
          val y0b = cy + s0 * radiusBottom
          val x1b = cx + c1 * radiusBottom
          val y1b = cy + s1 * radiusBottom
          val x0t = cx + c0 * radiusTop
          val y0t = cy + s0 * radiusTop
          val x1t = cx + c1 * radiusTop
          val y1t = cy + s1 * radiusTop
          val z0 = cz - half
          val z1 = cz + half
          addQuad(x0b, y0b, z0, x1b, y1b, z0, x1t, y1t, z1, x0t, y0t, z1, r, g, b)
          addTri(cx, cy, z1, x0t, y0t, z1, x1t, y1t, z1, r, g, b)
          addTri(cx, cy, z0, x1b, y1b, z0, x0b, y0b, z0, r, g, b)
        }
      }
    }
  }

  fun addLowPolySphere(
    cx: Float,
    cy: Float,
    cz: Float,
    radius: Float,
    hexColor: Long,
    scaleX: Float = 1f,
    scaleY: Float = 1f,
    scaleZ: Float = 1f,
  ) {
    val r = ((hexColor shr 16) and 0xFF) / 255f
    val g = ((hexColor shr 8) and 0xFF) / 255f
    val b = (hexColor and 0xFF) / 255f
    val rings = 4
    val sectors = 7
    for (i in 0 until rings) {
      val lat0 = (PI * (-0.5 + i.toDouble() / rings)).toFloat()
      val lat1 = (PI * (-0.5 + (i + 1).toDouble() / rings)).toFloat()
      val y0 = sin(lat0) * radius * scaleY
      val y1 = sin(lat1) * radius * scaleY
      val r0 = cos(lat0) * radius
      val r1 = cos(lat1) * radius
      for (j in 0 until sectors) {
        val lon0 = (2.0 * PI * j / sectors).toFloat()
        val lon1 = (2.0 * PI * (j + 1) / sectors).toFloat()
        val x00 = cx + cos(lon0) * r0 * scaleX
        val z00 = cz + sin(lon0) * r0 * scaleZ
        val x10 = cx + cos(lon1) * r0 * scaleX
        val z10 = cz + sin(lon1) * r0 * scaleZ
        val x01 = cx + cos(lon0) * r1 * scaleX
        val z01 = cz + sin(lon0) * r1 * scaleZ
        val x11 = cx + cos(lon1) * r1 * scaleX
        val z11 = cz + sin(lon1) * r1 * scaleZ
        addQuad(x10, cy + y0, z10, x00, cy + y0, z00, x01, cy + y1, z01, x11, cy + y1, z11, r, g, b)
      }
    }
  }

  fun build(): LowPolyMesh = LowPolyMesh(data.copyOf(count))
}

fun hexToRgbFloats(hex: Long): Triple<Float, Float, Float> {
  val r = ((hex shr 16) and 0xFF) / 255f
  val g = ((hex shr 8) and 0xFF) / 255f
  val b = (hex and 0xFF) / 255f
  return Triple(r, g, b)
}
