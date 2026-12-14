package com.terra.wallpaper.engine

import kotlin.math.abs

/** Prefere o launcher; o gesto só supre hosts que não enviam deslocamento. */
class RolagemWallpaper(private val tolerancia: Float = 12f) {
    var offset = .5f; private set
    private var ultimoHost: Float? = null
    private var hostAtivo = false
    private var inicioX = 0f
    private var inicioY = 0f
    private var inicioOffset = .5f
    private var tocando = false

    fun host(valor: Float, passo: Float) {
        if (!valor.isFinite()) return
        val v=valor.coerceIn(0f,1f)
        if ((passo.isFinite() && passo > 0f && passo <= 1f) ||
            ultimoHost?.let { abs(it-v) > .001f } == true) hostAtivo=true
        ultimoHost=v
        if (hostAtivo) offset=v
    }
    fun iniciar(x: Float, y: Float) {
        inicioX=x; inicioY=y; inicioOffset=offset; tocando=true
    }
    fun mover(x: Float, y: Float, largura: Float) {
        if (!tocando || hostAtivo || largura <= 0f) return
        val dx=x-inicioX; val dy=y-inicioY
        if (abs(dx) <= tolerancia || abs(dx) <= abs(dy)) return
        offset=(inicioOffset-dx/largura*.5f).coerceIn(0f,1f)
    }
    fun terminar() { tocando=false }
    fun reavaliarHost() { hostAtivo=false; ultimoHost=null; terminar() }
}
