package com.example.engine3d

import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

data class WorldCollider(val x: Float, val z: Float, val halfW: Float, val halfD: Float)

data class FuelStationPad(val x: Float, val z: Float, val radius: Float = 5.5f)

class OpenWorldGeometry {
  val groundAndRoadsMesh: LowPolyMesh
  val cityBuildingsMesh: LowPolyMesh
  val glowingWindowsMesh: LowPolyMesh
  val foliageAndVillageMesh: LowPolyMesh
  val mountainRidgeMesh: LowPolyMesh
  val cloudsMesh: LowPolyMesh

  val colliders = mutableListOf<WorldCollider>()
  val fuelStations = listOf(FuelStationPad(16f, -14f), FuelStationPad(-44f, 4f))

  init {
    val ground = MeshBuilder(16384)
    val buildings = MeshBuilder(16384)
    val windows = MeshBuilder(16384)
    val foliage = MeshBuilder(16384)
    val mountains = MeshBuilder(8192)
    val clouds = MeshBuilder(4096)

    // Base valley grass ground (-260..260)
    ground.addBox(0f, -0.50f, 0f, 540f, 1.0f, 540f, 0xFF234D32)

    // Countryside golden grass patch (West / South-West)
    ground.addBox(-90f, -0.47f, 55f, 120f, 0.98f, 120f, 0xFF3E6B38)

    // Emerald Park lawn (East)
    ground.addBox(72f, -0.46f, 20f, 80f, 0.98f, 96f, 0xFF2D7A47)
    // Park pond
    ground.addBox(74f, -0.43f, 20f, 22f, 0.98f, 16f, 0xFF1976D2)

    // City concrete plaza & avenue network (offset +0.02..0.05 above grass to prevent Z-fighting)
    ground.addBox(0f, -0.45f, 0f, 92f, 0.96f, 140f, 0xFF1D2432)

    // Main North-South Grand Highway (x = 0, width = 14)
    ground.addBox(0f, -0.42f, -10f, 14f, 0.96f, 240f, 0xFF151924)
    // East-West Boulevard (z = 0, width = 14)
    ground.addBox(0f, -0.42f, 0f, 220f, 0.96f, 14f, 0xFF151924)
    // Secondary Avenue North (z = -56)
    ground.addBox(0f, -0.42f, -56f, 180f, 0.96f, 12f, 0xFF151924)
    // Secondary Avenue South (z = 50)
    ground.addBox(0f, -0.42f, 50f, 190f, 0.96f, 12f, 0xFF151924)
    // West Avenue (x = -46)
    ground.addBox(-46f, -0.42f, 0f, 12f, 0.96f, 150f, 0xFF151924)
    // East Avenue (x = 42)
    ground.addBox(42f, -0.42f, 0f, 12f, 0.96f, 150f, 0xFF151924)

    // Highway dashed center markings
    for (z in -120..104 step 10) {
      ground.addBox(0f, 0.065f, z.toFloat(), 0.45f, 0.02f, 4.5f, 0xFFF5B82E)
    }
    for (x in -100..100 step 10) {
      ground.addBox(x.toFloat(), 0.065f, 0f, 4.5f, 0.02f, 0.45f, 0xFFF5B82E)
      if (x in -85..85) {
        ground.addBox(x.toFloat(), 0.065f, -56f, 4.0f, 0.02f, 0.4f, 0xFFE2E8F0)
        ground.addBox(x.toFloat(), 0.065f, 50f, 4.0f, 0.02f, 0.4f, 0xFFE2E8F0)
      }
    }

    // Fuel & Nitro Recharge Stations
    for (pad in fuelStations) {
      ground.addBox(pad.x, 0.06f, pad.z, 9.5f, 0.06f, 9.5f, 0xFF0E1A2E)
      windows.addBox(pad.x, 0.09f, pad.z, 8.2f, 0.04f, 8.2f, 0xFF00C2FF)
      buildings.addBox(pad.x + 3.8f, 1.6f, pad.z - 3.8f, 1.2f, 3.2f, 1.2f, 0xFFF5B82E)
      buildings.addBox(pad.x, 3.5f, pad.z, 8.5f, 0.4f, 5.5f, 0xFF131D31)
      windows.addBox(pad.x, 3.72f, pad.z, 8.6f, 0.14f, 5.6f, 0xFFF5B82E)
    }

    // Downtown Modern Skyscrapers & Houses
    data class BuildingSpec(val x: Float, val z: Float, val w: Float, val h: Float, val d: Float, val bodyHex: Long, val winHex: Long)
    val citySpecs =
      listOf(
        BuildingSpec(-22f, -24f, 14f, 30f, 14f, 0xFF1E293B, 0xFF00C2FF),
        BuildingSpec(-22f, 24f, 15f, 24f, 14f, 0xFF283548, 0xFFF5B82E),
        BuildingSpec(22f, 24f, 14f, 34f, 14f, 0xFF1B2436, 0xFF00C2FF),
        BuildingSpec(22f, -34f, 15f, 26f, 14f, 0xFF243044, 0xFFF5B82E),
        BuildingSpec(-22f, -80f, 16f, 38f, 16f, 0xFF172030, 0xFFF5B82E),
        BuildingSpec(22f, -80f, 16f, 44f, 16f, 0xFF1E2B40, 0xFF00C2FF),
        BuildingSpec(-68f, -24f, 14f, 18f, 14f, 0xFF2E3B4E, 0xFFFFDF73),
        BuildingSpec(-68f, -80f, 15f, 22f, 15f, 0xFF222E42, 0xFF00C2FF),
        BuildingSpec(-22f, 76f, 14f, 18f, 14f, 0xFF2A3648, 0xFFF5B82E),
        BuildingSpec(22f, 76f, 14f, 22f, 14f, 0xFF1F2B3D, 0xFF00C2FF),
        // Modern suburban houses near park
        BuildingSpec(64f, -24f, 10f, 6.5f, 9f, 0xFFE2E8F0, 0xFFFFD86B),
        BuildingSpec(84f, -24f, 10f, 7.5f, 9f, 0xFFCBD5E1, 0xFF00C2FF),
        BuildingSpec(64f, -80f, 10f, 6.0f, 9f, 0xFFE8EEF5, 0xFFFFD86B),
      )

    for (b in citySpecs) {
      buildings.addBox(b.x, b.h * 0.5f, b.z, b.w, b.h, b.d, b.bodyHex)
      colliders.add(WorldCollider(b.x, b.z, b.w * 0.5f + 0.6f, b.d * 0.5f + 0.6f))
      // Crown roof cap
      buildings.addBox(b.x, b.h + 0.45f, b.z, b.w * 0.86f, 0.9f, b.d * 0.86f, 0xFF0F172A)
      // Emissive window horizontal bands
      val floors = (b.h / 4.2f).toInt().coerceAtLeast(1)
      for (f in 1..floors) {
        val wy = f * 3.8f - 1.2f
        if (wy < b.h - 1.0f) {
          windows.addBox(b.x, wy, b.z, b.w + 0.16f, 0.95f, b.d * 0.72f, b.winHex)
          windows.addBox(b.x, wy, b.z, b.w * 0.72f, 0.95f, b.d + 0.16f, b.winHex)
        }
      }
    }

    // Streetlamps along Grand Highway & Boulevard
    for (z in -90..80 step 24) {
      if (z == 0 || z == -56 || z == 50) continue
      for (side in listOf(-8.5f, 8.5f)) {
        buildings.addBox(side, 2.8f, z.toFloat(), 0.28f, 5.6f, 0.28f, 0xFF334155)
        windows.addBox(side * 0.88f, 5.5f, z.toFloat(), 0.75f, 0.25f, 0.45f, 0xFFFFE082)
      }
    }

    // Emerald Park Trees & Countryside Village Cottages
    val treeSpots =
      listOf(
        56f to 8f, 64f to 36f, 88f to 10f, 92f to 42f, 58f to 44f, 82f to 58f, 96f to -8f,
        -62f to 22f, -90f to 28f, -104f to 62f, -66f to 78f, -88f to 88f, -112f to 32f,
      )
    for ((tx, tz) in treeSpots) {
      foliage.addCylinder(tx, 1.3f, tz, 0.45f, 0.55f, 2.6f, 6, 0xFF5D4037)
      foliage.addCylinder(tx, 3.4f, tz, 0.1f, 2.2f, 3.0f, 6, 0xFF2E7D32)
      foliage.addCylinder(tx, 5.0f, tz, 0.1f, 1.6f, 2.4f, 6, 0xFF388E3C)
      colliders.add(WorldCollider(tx, tz, 1.2f, 1.2f))
    }

    // Countryside Village Cottages (West)
    val villageHouses = listOf(-78f to 48f, -96f to 44f, -74f to 68f, -95f to 70f)
    for ((vx, vz) in villageHouses) {
      foliage.addBox(vx, 2.1f, vz, 7.2f, 4.2f, 6.2f, 0xFFEADBC8)
      foliage.addTaperedBox(vx, 5.2f, vz, 8.0f, 7.0f, 0.4f, 6.8f, 2.2f, 0xFFB85D3B)
      windows.addBox(vx, 2.2f, vz + 3.15f, 1.6f, 1.4f, 0.1f, 0xFFFFD86B)
      colliders.add(WorldCollider(vx, vz, 4.0f, 3.6f))
    }

    // Surrounding Crown Ridge Mountains (low-poly faceted ring at radius 155..215)
    for (i in 0 until 24) {
      val a = (i * 2.0 * PI / 24.0).toFloat()
      val dist = 165f + (i % 3) * 18f
      val mx = cos(a) * dist
      val mz = sin(a) * dist
      val mh = 34f + (i % 4) * 14f
      val mr = 24f + (i % 3) * 8f
      mountains.addCylinder(mx, mh * 0.5f - 0.5f, mz, 1.2f, mr, mh, 6, if (i % 2 == 0) 0xFF2D3748 else 0xFF374151)
      mountains.addCylinder(mx, mh * 0.85f, mz, 0.6f, mr * 0.35f, mh * 0.32f, 6, 0xFFE2E8F0) // snow cap
    }

    // Low-poly sky clouds
    for (i in 0 until 14) {
      val a = (i * 2.0 * PI / 14.0).toFloat()
      val dist = 55f + (i % 3) * 38f
      val cx = cos(a) * dist
      val cz = sin(a) * dist
      val cy = 54f + (i % 4) * 6f
      clouds.addLowPolySphere(cx, cy, cz, 5.2f, 0xFFF8FAFC, scaleX = 1.9f, scaleY = 0.65f, scaleZ = 1.2f)
      clouds.addLowPolySphere(cx + 5.5f, cy - 0.8f, cz + 1.5f, 3.8f, 0xFFE2E8F0, scaleX = 1.4f, scaleY = 0.6f, scaleZ = 1.0f)
    }

    groundAndRoadsMesh = ground.build()
    cityBuildingsMesh = buildings.build()
    glowingWindowsMesh = windows.build()
    foliageAndVillageMesh = foliage.build()
    mountainRidgeMesh = mountains.build()
    cloudsMesh = clouds.build()
  }

  fun resolveCollision(x: Float, z: Float, radius: Float): Pair<Float, Float> {
    var rx = x.coerceIn(-132f, 132f)
    var rz = z.coerceIn(-132f, 132f)
    for (c in colliders) {
      val minX = c.x - (c.halfW + radius)
      val maxX = c.x + (c.halfW + radius)
      val minZ = c.z - (c.halfD + radius)
      val maxZ = c.z + (c.halfD + radius)
      if (rx in minX..maxX && rz in minZ..maxZ) {
        val dxLeft = rx - minX
        val dxRight = maxX - rx
        val dzBack = rz - minZ
        val dzFront = maxZ - rz
        val minPen = minOf(dxLeft, dxRight, dzBack, dzFront)
        when (minPen) {
          dxLeft -> rx = minX
          dxRight -> rx = maxX
          dzBack -> rz = minZ
          else -> rz = maxZ
        }
      }
    }
    return rx to rz
  }

  fun districtAt(x: Float, z: Float): String {
    return when {
      x > 46f -> "Emerald Central Park"
      x < -52f && z > 14f -> "Crown Countryside Village"
      z < -42f -> "Grand Royal Highway"
      x * x + z * z > 95f * 95f -> "Ridge Valley Perimeter"
      else -> "Downtown Metropolis"
    }
  }

  fun dispose() {
    groundAndRoadsMesh.dispose()
    cityBuildingsMesh.dispose()
    glowingWindowsMesh.dispose()
    foliageAndVillageMesh.dispose()
    mountainRidgeMesh.dispose()
    cloudsMesh.dispose()
  }
}
