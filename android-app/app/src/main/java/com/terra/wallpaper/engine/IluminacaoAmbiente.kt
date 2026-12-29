package com.terra.wallpaper.engine

/** Ajustes locais de luar, com entrada gradual e sem alterar o dia. */
object IluminacaoAmbiente {
    fun ajustar(cena: String, escuro: Float, base: IntArray): IntArray {
        if (escuro <= .3f) return base
        val piso = when (cena) {
            "esfinge" -> intArrayOf(110, 120, 140)
            "enseada" -> intArrayOf(68, 77, 111)
            else -> return base
        }
        val forca=((escuro-.3f)/.45f).coerceIn(0f,1f)
        return IntArray(3) { (base[it]+(maxOf(base[it],piso[it])-base[it])*forca+.5f).toInt() }
    }
}
