package com.terra.wallpaper.debug

import android.content.Context
import com.terra.wallpaper.BuildConfig
import com.terra.wallpaper.engine.*

data class AlvoPrevia(val cena: String, val arte: String, val estilo: String)

/** A navegação no laboratório não grava a seleção permanente nem depende de compra. */
object SelecaoPrevia {
    private const val PREFS = "terra_selecao_previa"

    fun atual(c: Context): AlvoPrevia {
        val p = c.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val cena = Catalogo.por(p.getString("cena", null).orEmpty()) ?: Catalogo.padrao
        val arte = p.getString("arte", null)?.takeIf { it in cena.artes } ?: cena.artes.first()
        val estilo = p.getString("estilo", "pixel")?.takeIf { it in Estilos.ids } ?: "pixel"
        return AlvoPrevia(cena.id, arte, estilo)
    }

    fun definir(c: Context, alvo: AlvoPrevia): Boolean {
        if (!BuildConfig.DEBUG || alvo.arte !in (Catalogo.por(alvo.cena)?.artes ?: emptyList()) ||
            alvo.estilo !in Estilos.ids) return false
        c.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putString("cena", alvo.cena).putString("arte", alvo.arte).putString("estilo", alvo.estilo).apply()
        return true
    }

    fun instalada(c: Context, alvo: AlvoPrevia): Boolean {
        val cena = Catalogo.por(alvo.cena) ?: return false
        return alvo.arte in cena.artes && (alvo.arte !in cena.artesRemotas || Acervo.temArte(c, alvo.cena, alvo.arte))
    }
}
