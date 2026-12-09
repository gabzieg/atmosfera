package com.terra.wallpaper.engine

import android.content.res.AssetManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import org.json.JSONObject

/** Mapas corretivos pequenos por arte; o original e o pack remoto permanecem intactos. */
class AjusteArte(private val assets: AssetManager, private val pasta: String, val json: String) {
    val mapaConferido: Boolean = JSONObject(json).optBoolean("mapaConferido", true)
    val apagarVidrosDuranteDia: Boolean = JSONObject(json).optBoolean("apagarVidrosDuranteDia", true)
    val marca: DadosMarcacao get() = DadosMarcacao.ler(json)
    fun bitmap(nome: String): Bitmap? = runCatching {
        assets.open("$pasta/$nome.png").use { BitmapFactory.decodeStream(it) }
    }.getOrNull()
}

object AjustesArte {
    fun carregar(assets: AssetManager, cena: String, arte: String, shaInstalado: String?, w: Int, h: Int): AjusteArte? = runCatching {
        val pasta = "atmosfera/ajustes_artes/${cena}__$arte"
        val texto = assets.open("$pasta/ajuste.json").bufferedReader().use { it.readText() }
        val indice = assets.open("atmosfera/catalogo/manifest.json").bufferedReader().use { JSONObject(it.readText()) }
        val sha = shaInstalado ?: indice.getJSONObject("cenas").getJSONObject(cena).getJSONObject("artes")
            .getJSONObject(arte).getJSONObject("pack").getString("sha256")
        if (!compativel(texto, sha, w, h)) null else AjusteArte(assets, pasta, texto)
    }.getOrNull()

    internal fun compativel(json: String, sha: String, w: Int, h: Int): Boolean {
        val o = JSONObject(json); val dims = o.getJSONArray("dimensoes")
        return sha.length == 64 && o.getString("sha256Pack") == sha && dims.getInt(0) == w && dims.getInt(1) == h
    }

    /** RGB da própria arte, alpha do seu mapa; nunca pinta a silhueta de outra variante. */
    internal fun frente(fundo: Bitmap, mascara: Bitmap): Bitmap {
        require(fundo.width == mascara.width && fundo.height == mascara.height)
        val w=fundo.width; val h=fundo.height
        val resultado=Bitmap.createBitmap(w,h,Bitmap.Config.ARGB_8888)
        // Blocos pequenos evitam duas cópias inteiras da arte no heap durante a troca.
        val px=IntArray(w*32); val m=IntArray(px.size)
        var y=0
        while(y<h) {
            val linhas=minOf(32,h-y)
            fundo.getPixels(px,0,w,0,y,w,linhas)
            mascara.getPixels(m,0,w,0,y,w,linhas)
            for(i in 0 until w*linhas) px[i]=(px[i] and 0x00FFFFFF) or (Color.red(m[i]) shl 24)
            resultado.setPixels(px,0,w,0,y,w,linhas)
            y+=linhas
        }
        return resultado
    }

    /** Apaga somente vidro quente mapeado, preservando molduras e a textura da arte atual. */
    internal fun apagadas(fundo: Bitmap, marca: DadosMarcacao): Bitmap {
        val w = fundo.width; val h = fundo.height
        val resultado=Bitmap.createBitmap(w,h,Bitmap.Config.ARGB_8888)
        for (l in marca.luzes) {
            val x0 = l.vx.toInt().coerceIn(0, w); val x1 = (l.vx + l.vw).toInt().coerceIn(0, w)
            val y0 = l.vy.toInt().coerceIn(0, h); val y1 = (l.vy + l.vh).toInt().coerceIn(0, h)
            val lw=x1-x0; val lh=y1-y0
            if(lw<=0 || lh<=0) continue
            val original=IntArray(lw*lh);val out=IntArray(original.size)
            fundo.getPixels(original,0,lw,x0,y0,lw,lh)
            for (i in original.indices) {
                val c = original[i]; val r = Color.red(c); val g = Color.green(c); val b = Color.blue(c)
                if (r > 100 && g > 75 && r > b * 1.12f && g > b * 1.10f)
                    out[i] = Color.rgb((r * .72f).toInt(), (g * .72f).toInt(), (b * .78f).toInt())
            }
            resultado.setPixels(out,0,lw,x0,y0,lw,lh)
        }
        return resultado
    }
}
