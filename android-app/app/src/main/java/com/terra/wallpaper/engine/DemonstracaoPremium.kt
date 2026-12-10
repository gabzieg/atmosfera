package com.terra.wallpaper.engine

/** Somente para o comparador; não grava preferências nem consulta o provedor. */
object DemonstracaoPremium {
    fun aplicar(s: SceneState) {
        s.setSeco()
        s.hora = 22f
        s.temp = 8f
        s.forcarNeve = false
        s.vento = if (s.premium) 32f else 0f
        s.luaFase = if (s.premium) 0.12f else 0.5f
    }
}
