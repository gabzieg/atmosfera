package com.terra.wallpaper.engine

import android.content.Context
import android.os.SystemClock
import android.provider.Settings

/** Sessão local temporária; nunca concede compra nem altera a seleção permanente. */
object ExperimentoArte {
    const val DURACAO_MS = 5 * 60_000L
    private const val PREFS = "terra_experimento_arte"
    data class Sessao(val cena: String, val arte: String, val inicioMs: Long,
                      val inicioDecorrido: Long, val boot: Int)

    fun vigente(s: Sessao, agoraMs: Long, decorrido: Long, boot: Int): Boolean =
        boot >= 0 && boot == s.boot &&
            agoraMs >= s.inicioMs && agoraMs - s.inicioMs < DURACAO_MS &&
            decorrido >= s.inicioDecorrido && decorrido - s.inicioDecorrido < DURACAO_MS

    private fun boot(c: Context): Int = Settings.Global.getInt(c.contentResolver, Settings.Global.BOOT_COUNT, -1)

    fun atual(c: Context): Sessao? {
        val p = c.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val cena = p.getString("cena", null) ?: return null
        val s = Sessao(cena, p.getString("arte", "").orEmpty(), p.getLong("inicio", 0),
            p.getLong("decorrido", 0), p.getInt("boot", -1))
        val cfg = Catalogo.por(s.cena)
        if (!vigente(s, System.currentTimeMillis(), SystemClock.elapsedRealtime(), boot(c)) ||
            cfg == null || s.arte !in cfg.artes ||
            (s.arte in cfg.artesRemotas && !Acervo.temArte(c, s.cena, s.arte))) {
            encerrar(c)
            return null
        }
        return s
    }

    fun iniciar(c: Context, cena: String, arte: String): Boolean {
        val cfg = Catalogo.por(cena) ?: return false
        if (arte !in cfg.artes || (arte in cfg.artesRemotas && !Acervo.temArte(c, cena, arte))) return false
        val boot = boot(c)
        if (boot < 0) return false
        return c.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putString("cena", cena).putString("arte", arte)
            .putLong("inicio", System.currentTimeMillis()).putLong("decorrido", SystemClock.elapsedRealtime())
            .putInt("boot", boot).commit()
    }

    fun encerrar(c: Context) { c.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().clear().apply() }
}
