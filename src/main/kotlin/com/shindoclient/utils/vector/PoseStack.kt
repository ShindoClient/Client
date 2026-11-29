package com.shindoclient.utils.vector

import com.google.common.collect.Queues
import com.shindoclient.utils.MathUtils
import java.util.Deque

@Suppress("UNUSED")
class PoseStack {
    private val poseStack: Deque<Pose>

    init {
        this.poseStack = Queues.newArrayDeque()
        val matrix4f = Matrix4f()
        matrix4f.setIdentity()
        val matrix3f = Matrix3f()
        matrix3f.setIdentity()
        poseStack.add(Pose(matrix4f, matrix3f))
    }

    fun translate(d: Double, e: Double, f: Double) {
        val pose = this.poseStack.getLast()
        pose.pose.multiplyWithTranslation(d.toFloat(), e.toFloat(), f.toFloat())
    }

    fun scale(f: Float, g: Float, h: Float) {
        val pose = this.poseStack.getLast()
        pose.pose.multiply(Matrix4f.createScaleMatrix(f, g, h))
        if (f == g && g == h) {
            if (f > 0.0f) return
            pose.normal.mul(-1.0f)
        }
        val i = 1.0f / f
        val j = 1.0f / g
        val k = 1.0f / h
        val l = MathUtils.fastInvCubeRoot(i * j * k)

        pose.normal.mul(Matrix3f.createScaleMatrix(l * i, l * j, l * k))
    }

    fun mulPose(quaternion: Quaternion) {
        val pose = this.poseStack.getLast()
        pose.pose.multiply(quaternion)
        pose.normal.mul(quaternion)
    }

    fun pushPose() {
        val pose = this.poseStack.getLast()
        this.poseStack.addLast(Pose(pose.pose.copy(), pose.normal.copy()))
    }

    fun popPose() {
        this.poseStack.removeLast()
    }

    fun last(): Pose {
        return this.poseStack.getLast()
    }

    fun clear(): Boolean {
        return (this.poseStack.size == 1)
    }

    fun setIdentity() {
        val pose = this.poseStack.getLast()
        pose.pose.setIdentity()
        pose.normal.setIdentity()
    }

    fun mulPoseMatrix(matrix4f: Matrix4f) {
        (this.poseStack.getLast() as Pose).pose.multiply(matrix4f)
    }
}