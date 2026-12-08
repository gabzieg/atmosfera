package com.terra.wallpaper.engine

import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/** Reflete o voo nas bordas em vez de prender todos os insetos na mesma linha. */
object VooParticulas {
    fun avancar(f: Firefly, dt: Float, x0: Float, y0: Float, x1: Float, y1: Float) {
        val x = f.x + cos(f.ang) * f.vel * dt
        val y = f.y + sin(f.ang) * f.vel * dt * .6f
        f.x = when { x < x0 -> { f.ang = PI.toFloat() - f.ang; 2*x0-x }
            x > x1 -> { f.ang = PI.toFloat() - f.ang; 2*x1-x }; else -> x }.coerceIn(x0, x1)
        f.y = when { y < y0 -> { f.ang = -f.ang; 2*y0-y }
            y > y1 -> { f.ang = -f.ang; 2*y1-y }; else -> y }.coerceIn(y0, y1)
        f.fase += f.velFase * dt
    }
}
