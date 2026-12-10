package com.terra.wallpaper.engine

import android.content.res.AssetManager
import org.json.JSONObject

/** Correções pequenas embarcadas, vinculadas ao pack exato, sem reescrever o acervo. */
object AjustesLuzesArte {
    fun aplicar(assets: AssetManager, cena: String, arte: String, original: DadosMarcacao): DadosMarcacao =
        runCatching {
            val ajuste = assets.open("atmosfera/ajustes_luzes/${cena}__$arte.json")
                .bufferedReader().use { it.readText() }
            val indice = assets.open("atmosfera/catalogo/manifest.json").bufferedReader().use { JSONObject(it.readText()) }
            val sha = indice.getJSONObject("cenas").getJSONObject(cena).getJSONObject("artes")
                .getJSONObject(arte).getJSONObject("pack").getString("sha256")
            aplicar(ajuste, sha, original)
        }.getOrDefault(original)

    internal fun aplicar(json: String, shaPack: String, original: DadosMarcacao): DadosMarcacao {
        val ajuste = JSONObject(json)
        if (ajuste.optString("sha256Pack") != shaPack || shaPack.length != 64) return original
        // A lista vazia também é uma correção válida: retirar luz que não existe na arte.
        if (!ajuste.has("luzes")) return original
        val luzes = DadosMarcacao.ler(json).luzes
        return DadosMarcacao(luzes, original.fumaca, original.mar, original.cachoeiras,
            original.chuva, original.vulcao, original.goteiras)
    }
}
