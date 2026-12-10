package com.terra.wallpaper.engine

/** Luar neutro preserva a leitura da Esfinge sem alterar o tint das outras cenas. */
object IluminacaoAmbiente {
    fun ajustar(cena: String, escuro: Float, base: IntArray): IntArray {
        if (cena != "esfinge" || escuro <= .3f) return base
        val piso = intArrayOf(110, 120, 140)
        val forca=((escuro-.3f)/.45f).coerceIn(0f,1f)
        return IntArray(3) { (base[it]+(maxOf(base[it],piso[it])-base[it])*forca+.5f).toInt() }
    }
}
