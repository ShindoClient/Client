package com.shindoclient.utils.vector

class Pose(val pose: Matrix4f, val normal: Matrix3f) {
    fun pose(): Matrix4f {
        return this.pose
    }

    fun normal(): Matrix3f {
        return this.normal
    }
}
