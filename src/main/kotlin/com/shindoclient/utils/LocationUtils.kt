package com.shindoclient.utils

import net.minecraft.block.Block
import net.minecraft.client.Minecraft
import net.minecraft.util.Vec3
import net.minecraft.util.BlockPos
import net.minecraft.entity.EntityLivingBase
import kotlin.math.sqrt

@Suppress("UNUSED")
class LocationUtils {
    private var x: Double
    private var y: Double
    private var z: Double
    private var yaw: Float
    private var pitch: Float

    constructor(x: Double, y: Double, z: Double, yaw: Float, pitch: Float) {
        this.x = x
        this.y = y
        this.z = z
        this.yaw = yaw
        this.pitch = pitch
    }

    constructor(x: Double, y: Double, z: Double) {
        this.x = x
        this.y = y
        this.z = z
        this.yaw = 0.0f
        this.pitch = 0.0f
    }

    constructor(pos: BlockPos) {
        this.x = pos.x.toDouble()
        this.y = pos.y.toDouble()
        this.z = pos.z.toDouble()
        this.yaw = 0.0f
        this.pitch = 0.0f
    }

    constructor(entity: EntityLivingBase) {
        this.x = entity.posX
        this.y = entity.posY
        this.z = entity.posZ
        this.yaw = 0.0f
        this.pitch = 0.0f
    }

    constructor(x: Int, y: Int, z: Int) {
        this.x = x.toDouble()
        this.y = y.toDouble()
        this.z = z.toDouble()
        this.yaw = 0.0f
        this.pitch = 0.0f
    }

    fun add(x: Int, y: Int, z: Int): LocationUtils {
        this.x += x.toDouble()
        this.y += y.toDouble()
        this.z += z.toDouble()
        return this
    }

    fun add(x: Double, y: Double, z: Double): LocationUtils {
        this.x += x
        this.y += y
        this.z += z
        return this
    }

    fun subtract(x: Int, y: Int, z: Int): LocationUtils {
        this.x -= x.toDouble()
        this.y -= y.toDouble()
        this.z -= z.toDouble()
        return this
    }

    fun subtract(x: Double, y: Double, z: Double): LocationUtils {
        this.x -= x
        this.y -= y
        this.z -= z
        return this
    }

    fun getBlock(): Block? = Minecraft.getMinecraft().theWorld.getBlockState(this.toBlockPos()).block

    fun getX() = x

    fun setX(x: Double): LocationUtils {
        this.x = x
        return this
    }

    fun getY() = y

    fun setY(y: Double): LocationUtils {
        this.y = y
        return this
    }

    fun getZ() = z

    fun setZ(z: Double): LocationUtils {
        this.z = z
        return this
    }

    fun getYaw() = yaw

    fun setYaw(yaw: Float): LocationUtils {
        this.yaw = yaw
        return this
    }

    fun getPitch() = pitch

    fun setPitch(pitch: Float): LocationUtils {
        this.pitch = pitch
        return this
    }

    fun toBlockPos(): BlockPos {
        return BlockPos(this.x, this.y, this.z)
    }

    fun distanceTo(loc: LocationUtils): Double {
        val dx = loc.x - this.x
        val dz = loc.z - this.z
        val dy = loc.y - this.y
        return sqrt(dx * dx + dy * dy + dz * dz)
    }

    fun distanceToXZ(loc: LocationUtils): Double {
        val dx = loc.x - this.x
        val dz = loc.z - this.z
        return sqrt(dx * dx + dz * dz)
    }

    fun distanceToY(loc: LocationUtils): Double {
        val dy = loc.y - this.y
        return sqrt(dy * dy)
    }

    fun toVector(): Vec3 {
        return Vec3(this.x, this.y, this.z)
    }

    companion object {
        @JvmStatic
        fun fromBlockPos(blockPos: BlockPos): LocationUtils {
            return LocationUtils(blockPos.x, blockPos.y, blockPos.z)
        }
    }
}