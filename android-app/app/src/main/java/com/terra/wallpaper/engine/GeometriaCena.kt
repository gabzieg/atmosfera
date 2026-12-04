package com.terra.wallpaper.engine

import kotlin.math.max

data class Enquadramento(val escala: Float, val x: Float, val y: Float)

object GeometriaCena {
    /** Todas as camadas e máscaras compartilham o mesmo cover. */
    fun cover(largura: Float, altura: Float, cenaW: Float, cenaH: Float,
              rolagem: Boolean, offset: Float): Enquadramento {
        val escala = max(largura / cenaW, altura / cenaH)
        var x = (largura - cenaW * escala) / 2f
        if (rolagem && x < 0f) x += (offset - 0.5f).coerceIn(-0.5f, 0.5f) * (-x)
        return Enquadramento(escala, x, (altura - cenaH * escala) / 2f)
    }

    /** -1 é ausência; cinza 128..255 continua sendo profundidade válida. */
    fun profundidade(alpha: Int, cinza: Int): Int = if (alpha < 128) -1 else cinza.coerceIn(0, 255)
}
