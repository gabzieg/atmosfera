package com.terra.wallpaper

import com.terra.wallpaper.engine.*
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28], application = android.app.Application::class)
class MapaPolyNeveTest {
    @Test fun `mapa poly substitui so luzes e exige o pack correto`() {
        val assets = RuntimeEnvironment.getApplication().assets
        val original = DadosMarcacao(luzes = listOf(LuzCena(147f, 648f, 59f, 40f, "parcial")),
            mar = listOf(FaixaMar(1200f, 300f, 400f)), fumaca = listOf(BocaFumaca(130f, 580f, 10f)))
        val aplicado = AjustesLuzesArte.aplicar(assets, "cabana2", "poly2", original)
        assertEquals(4, aplicado.luzes.size)
        assertTrue(aplicado.luzes.all { it.y > 750f && it.tipo == "parcial" })
        assertSame(original.mar, aplicado.mar)
        assertSame(original.fumaca, aplicado.fumaca)
        val json = assets.open("atmosfera/ajustes_luzes/cabana2__poly2.json").bufferedReader().use { it.readText() }
        assertSame(original, AjustesLuzesArte.aplicar(json, "0".repeat(64), original))
        assertSame(original, AjustesLuzesArte.aplicar(assets, "cabana2", "pixel", original))
    }

    @Test fun `overlay de neve da cabana nao e aplicado a composicao diferente`() {
        assertTrue(Cenas.por("cabana").temAcumuloNa("pixel"))
        assertFalse(Cenas.por("cabana").temAcumuloNa("clay"))
        assertFalse(Cenas.por("cabana").temAcumuloNa("ukiyoe"))
        assertFalse(Cenas.por("cabana2").temAcumuloNa("poly2"))
    }
}
