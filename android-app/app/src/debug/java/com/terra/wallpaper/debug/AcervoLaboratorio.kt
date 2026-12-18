package com.terra.wallpaper.debug

import android.content.Context
import com.terra.wallpaper.BuildConfig
import com.terra.wallpaper.engine.Acervo
import org.json.JSONArray
import java.io.File

/** Semente exclusiva do APK local: reutiliza a instalação atômica e validada do acervo. */
object AcervoLaboratorio {
    fun interface Progresso { fun atualizar(concluidos: Int, total: Int) }

    @JvmStatic @Synchronized
    fun preparar(context: Context, progresso: Progresso) {
        check(BuildConfig.DEBUG)
        val c = context.applicationContext
        val pacotes = JSONArray(c.assets.open("terra_laboratorio/seed.json").bufferedReader().use { it.readText() })
        instalar(c, pacotes, { sha -> c.assets.open("terra_laboratorio/packs/$sha.zip").use { it.readBytes() } }, progresso)
    }

    internal fun instalar(c: Context, pacotes: JSONArray, abrir: (String) -> ByteArray, progresso: Progresso) {
        for (i in 0 until pacotes.length()) {
            val pack = pacotes.getJSONObject(i)
            val destino = pack.getString("destino")
            val sha = pack.getString("sha256")
            require(destino.matches(Regex("pack/[a-z0-9_]+/[a-z0-9_]+")))
            require(sha.matches(Regex("[a-f0-9]{64}")))
            val pasta = File(Acervo.raiz(c), destino)
            val nomes = pack.getJSONArray("arquivos")
            val pronto = runCatching { File(pasta, ".sha256").readText() == sha }.getOrDefault(false) &&
                (0 until nomes.length()).all { File(pasta, nomes.getString(it)).isFile }
            if (!pronto) {
                val dados = abrir(sha)
                require(dados.size.toLong() == pack.getLong("bytes"))
                Acervo.extrairZip(dados, sha, pasta)
            }
            progresso.atualizar(i + 1, pacotes.length())
        }
    }
}
