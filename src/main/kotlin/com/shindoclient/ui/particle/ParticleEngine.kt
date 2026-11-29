package com.shindoclient.ui.particle

import net.minecraft.client.Minecraft
import com.shindoclient.utils.render.RenderUtils
import java.awt.Color
import java.util.ArrayList
import java.util.Random

class ParticleEngine {
    private val mc: Minecraft = Minecraft.getMinecraft()

    private val particles: MutableList<Particle> = ArrayList<Particle>()
    private var amount = 0

    private var prevWidth = 0
    private var prevHeight = 0

    fun draw(mouseX: Int, mouseY: Int) {
        if (particles.isEmpty() || prevWidth != mc.displayWidth || prevHeight != mc.displayHeight) {
            particles.clear()
            amount = (mc.displayWidth + mc.displayHeight) / 8
            create()
        }

        prevWidth = mc.displayWidth
        prevHeight = mc.displayHeight

        for (particle in particles) {
            if (particle.getTimer().delay((1000 / 60).toLong())) {
                particle.fall()
                particle.interpolation()

                particle.getTimer().reset()
            }

            val range = 50
            val mouseOver = (mouseX >= particle.getX() - range) &&
                    (mouseY >= particle.getY() - range) &&
                    (mouseX <= particle.getX() + range) &&
                    (mouseY <= particle.getY() + range)

            if (mouseOver) {
                particles.stream()
                    .filter { part: Particle? ->
                        (part!!.getX() > particle.getX() && part.getX() - particle.getX() < range && particle.getX() - part.getX() < range)
                                && (part.getY() > particle.getY() && part.getY() - particle.getY() < range
                                || particle.getY() > part.getY() && particle.getY() - part.getY() < range)
                    }
                    .forEach { connectable: Particle? -> particle.connect(connectable!!.getX(), connectable.getY()) }
            }

            RenderUtils.drawRect(particle.getX(), particle.getY(), particle.getSize(), particle.getSize(), Color.WHITE)
        }
    }

    private fun create() {
        val random = Random()

        for (i in 0..<amount) {
            particles.add(Particle(random.nextInt(mc.displayWidth), random.nextInt(mc.displayHeight)))
        }
    }
}