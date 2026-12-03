package com.terra.wallpaper

import com.terra.wallpaper.engine.*
import com.terra.wallpaper.weather.*
import org.junit.Assert.*
import org.junit.Test

class AjustesTerraTest {
    @Test fun `compra restauracao e remocao preservam ordem dentro dos grupos`() {
        val editorial = listOf("amostra", "a", "b", "c")
        assertEquals(listOf("b", "amostra", "a", "c"), PrioridadeArtes.ordenar(editorial) { it == "b" })
        assertEquals(listOf("a", "c", "amostra", "b"), PrioridadeArtes.ordenar(editorial) { it in setOf("a", "c") })
        assertEquals(editorial, PrioridadeArtes.ordenar(editorial) { false })
        assertEquals(listOf("c", "a"), PrioridadeArtes.ordenar(editorial.filter { it in setOf("a", "c") }) { it == "c" })
    }

    private val sessao = ExperimentoArte.Sessao("bruxa", "pixel", 1_000_000, 100_000, 7)
    @Test fun `teste expira no limite exato e nao reabre por relogio atrasado`() {
        assertTrue(ExperimentoArte.vigente(sessao, 1_299_999, 399_999, 7))
        assertFalse(ExperimentoArte.vigente(sessao, 1_300_000, 400_000, 7))
        assertFalse(ExperimentoArte.vigente(sessao, 999_999, 110_000, 7))
        assertFalse(ExperimentoArte.vigente(sessao, 1_010_000, 400_000, 7))
    }
    @Test fun `matar processo preserva prazo reiniciar aparelho encerra`() {
        assertTrue(ExperimentoArte.vigente(sessao.copy(), 1_120_000, 220_000, 7))
        assertFalse(ExperimentoArte.vigente(sessao, 1_120_000, 220_000, 8))
        assertFalse(ExperimentoArte.vigente(sessao, 1_120_000, 50, 7))
        assertFalse(ExperimentoArte.vigente(sessao, 1_120_000, 220_000, -1))
    }
    @Test fun `todos os niveis opacos de profundidade sao validos`() {
        for (cinza in 0..255) assertEquals(cinza, GeometriaCena.profundidade(255, cinza))
        assertEquals(-1, GeometriaCena.profundidade(0, 255))
        assertEquals(-1, GeometriaCena.profundidade(127, 128))
    }
    @Test fun `cover e rolagem nunca revelam bordas em celulares e tablets`() {
        for ((w, h) in listOf(1080f to 2400f, 1080f to 1920f, 1600f to 1200f, 1200f to 1600f)) {
            for ((cw, ch) in listOf(688f to 1538f, 1086f to 1448f, 841f to 1870f)) {
                for (offset in listOf(-1f, 0f, 0.5f, 1f, 2f)) {
                    val e = GeometriaCena.cover(w, h, cw, ch, true, offset)
                    assertTrue(e.x <= 0.01f && e.y <= 0.01f)
                    assertTrue(e.x + cw * e.escala >= w - 0.01f)
                    assertTrue(e.y + ch * e.escala >= h - 0.01f)
                }
            }
        }
    }
    @Test fun `sem cache o motor nao inventa precipitacao`() {
        val s = SceneState()
        assertEquals("seco", s.clima)
        assertFalse(s.nevando())
    }
    @Test fun `demo torna vento e fase visiveis sem conceder Premium`() {
        val gratis = SceneState()
        val premium = SceneState().apply { this.premium = true }
        DemonstracaoPremium.aplicar(gratis)
        DemonstracaoPremium.aplicar(premium)
        assertEquals(22f, premium.hora)
        assertEquals(32f, premium.vento)
        assertEquals(0.25f, premium.luaFase)
        assertEquals(0f, gratis.vento)
        assertEquals(0.5f, gratis.luaFase)
        assertFalse(gratis.premium)
        assertEquals("seco", premium.clima)
    }
    private val chuva = WeatherState(WeatherCondition.LIGHT_RAIN, DayPeriod.AFTERNOON, 24.0, 24.0, "Chuva fraca")
    @Test fun `chuva antiga ou de permissao anterior nao e clima atual`() {
        assertEquals(chuva, ClimaExibicao.paraMotor(chuva, 60_000, true))
        assertNull(ClimaExibicao.paraMotor(chuva, ClimaExibicao.MAX_IDADE_MS, true))
        assertNull(ClimaExibicao.paraMotor(chuva, -1, true))
        assertNull(ClimaExibicao.paraMotor(chuva, 0, false))
        assertFalse(ClimaExibicao.origemCompativel(false, true))
        assertFalse(ClimaExibicao.origemCompativel(true, false))
        assertTrue(ClimaExibicao.origemCompativel(true, true))
    }
    @Test fun `transicao de temporal para seco retira neve raios e chuva`() {
        val s = SceneState().apply { forcarNeve = true; nevoa = 1f }
        SceneState.aplicarClima(s, chuva.copy(condition = WeatherCondition.STORM), true)
        SceneState.aplicarClima(s, chuva.copy(condition = WeatherCondition.SUNNY), true)
        assertEquals("seco", s.clima)
        assertFalse(s.raios)
        assertFalse(s.forcarNeve)
        assertEquals(0f, s.nevoa)
    }
}
