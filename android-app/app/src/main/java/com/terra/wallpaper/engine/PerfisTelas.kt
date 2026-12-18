package com.terra.wallpaper.engine

import android.content.Context
import android.content.SharedPreferences
import com.terra.wallpaper.billing.ComprasArte
import com.terra.wallpaper.debug.DebugOverride
import org.json.JSONObject

enum class TelaWallpaper { INICIAL, BLOQUEIO }
data class ArteTela(val cena: String, val arte: String)

/** O perfil inicial mantém as preferências existentes; bloqueio é opcional e atômico. */
object PerfisTelas {
    private fun prefs(c: Context) = c.getSharedPreferences("terra_perfis_telas", Context.MODE_PRIVATE)
    fun inicial(c: Context) = ArteTela(Cena.atual(c), ArteFundo.atual(c))
    fun permitida(c: Context, selecao: ArteTela): Boolean {
        val cena=Catalogo.por(selecao.cena) ?: return false
        return AcessoArte.permitida(cena,selecao.arte,DebugOverride.destravarPagos(c),
            Catalogo.produtoArte(cena,selecao.arte) in ComprasArte.produtos(c)) &&
            (selecao.arte !in cena.artesRemotas || Acervo.temArte(c,selecao.cena,selecao.arte))
    }
    fun bloqueioPersonalizado(c: Context): ArteTela? = runCatching {
        val j=JSONObject(prefs(c).getString("bloqueio",null) ?: return null)
        ArteTela(j.getString("cena"),j.getString("arte")).takeIf { permitida(c,it) }
    }.getOrNull()
    fun atual(c: Context,tela: TelaWallpaper): ArteTela =
        if(tela==TelaWallpaper.BLOQUEIO) bloqueioPersonalizado(c) ?: inicial(c) else inicial(c)
    fun definirBloqueio(c: Context,selecao: ArteTela): Boolean {
        if(!permitida(c,selecao)) return false
        return prefs(c).edit().putString("bloqueio",JSONObject().put("cena",selecao.cena).put("arte",selecao.arte).toString()).commit()
    }
    /** Listener forte enquanto o painel existe; alterações não dependem de mensagens de download. */
    fun observar(c: Context, aoMudar: () -> Unit): () -> Unit {
        val p=prefs(c)
        val listener=SharedPreferences.OnSharedPreferenceChangeListener { _, key -> if(key=="bloqueio") aoMudar() }
        p.registerOnSharedPreferenceChangeListener(listener)
        return { p.unregisterOnSharedPreferenceChangeListener(listener) }
    }
    fun acompanharInicial(c: Context) { prefs(c).edit().remove("bloqueio").apply() }
    fun definirPrevia(c: Context,tela: TelaWallpaper) { prefs(c).edit().putString("previa",tela.name).apply() }
    fun previa(c: Context): TelaWallpaper = runCatching {
        TelaWallpaper.valueOf(prefs(c).getString("previa",null).orEmpty())
    }.getOrDefault(TelaWallpaper.INICIAL)

    /** 0 = host antigo/desconhecido; preservar o comportamento original. */
    fun destino(flags: Int,bloqueado: Boolean): TelaWallpaper = when {
        flags==2 -> TelaWallpaper.BLOQUEIO
        flags==3 && bloqueado -> TelaWallpaper.BLOQUEIO
        else -> TelaWallpaper.INICIAL
    }
}
