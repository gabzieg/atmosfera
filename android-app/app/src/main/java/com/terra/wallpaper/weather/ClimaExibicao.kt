package com.terra.wallpaper.weather

/** Dado histórico não é observação atual: após 3 h, suspende precipitação e vento. */
object ClimaExibicao {
    const val MAX_IDADE_MS = 3 * 60 * 60_000L
    fun paraMotor(salvo: WeatherState?, idadeMs: Long, origemCompativel: Boolean): WeatherState? {
        if (!origemCompativel) return null
        if (salvo == null || idadeMs < 0 || idadeMs >= MAX_IDADE_MS) return null
        return salvo
    }

    fun origemCompativel(temPermissao: Boolean, permissaoNaBusca: Boolean): Boolean =
        temPermissao == permissaoNaBusca
}
