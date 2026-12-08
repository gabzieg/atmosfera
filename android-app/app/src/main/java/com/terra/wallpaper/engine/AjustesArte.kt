package com.terra.wallpaper.engine

import android.content.res.AssetManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import org.json.JSONObject

/** Mapas corretivos pequenos por arte; o original e o pack remoto permanecem intactos. */
class AjusteArte(private val assets: AssetManager, private val pasta: String, val json: String) {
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
        val px = IntArray(fundo.width * fundo.height); val m = IntArray(px.size)
        fundo.getPixels(px, 0, fundo.width, 0, 0, fundo.width, fundo.height)
        mascara.getPixels(m, 0, fundo.width, 0, 0, fundo.width, fundo.height)
        for (i in px.indices) px[i] = (px[i] and 0x00FFFFFF) or (Color.red(m[i]) shl 24)
        return Bitmap.createBitmap(px, fundo.width, fundo.height, Bitmap.Config.ARGB_8888)
    }

    /** Apaga somente vidro quente mapeado, preservando molduras e a textura da arte atual. */
    internal fun apagadas(fundo: Bitmap, marca: DadosMarcacao): Bitmap {
        val w = fundo.width; val h = fundo.height; val original = IntArray(w * h); val out = IntArray(w * h)
        fundo.getPixels(original, 0, w, 0, 0, w, h)
        for (l in marca.luzes) {
            val x0 = l.vx.toInt().coerceIn(0, w); val x1 = (l.vx + l.vw).toInt().coerceIn(0, w)
            val y0 = l.vy.toInt().coerceIn(0, h); val y1 = (l.vy + l.vh).toInt().coerceIn(0, h)
            for (y in y0 until y1) for (x in x0 until x1) {
                val c = original[y * w + x]; val r = Color.red(c); val g = Color.green(c); val b = Color.blue(c)
                if (r > 100 && g > 75 && r > b * 1.12f && g > b * 1.10f)
                    out[y * w + x] = Color.rgb((r * .72f).toInt(), (g * .72f).toInt(), (b * .78f).toInt())
            }
        }
        return Bitmap.createBitmap(out, w, h, Bitmap.Config.ARGB_8888)
    }
}
