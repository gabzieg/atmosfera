package com.terra.wallpaper.debug

import android.widget.Spinner
import com.terra.wallpaper.engine.*
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.File
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import java.security.MessageDigest

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28], application = android.app.Application::class)
class LaboratorioTest {
    private val app get() = RuntimeEnvironment.getApplication()

    @Before fun preparar() {
        Catalogo.carregar(app)
        Acervo.definirBase(app, "") // Testes sem rede.
        Cena.definir(app, "cabana")
        ArteFundo.definir(app, "pixel")
    }

    @Test fun `todos os pares do catalogo sao selecionaveis antes de baixar sem mudar wallpaper`() {
        var quantidade = 0
        for (cena in Catalogo.cenarios) for (arte in cena.artes) {
            val alvo = AlvoPrevia(cena.id, arte, "pixel")
            assertTrue(SelecaoPrevia.definir(app, alvo))
            assertEquals(alvo, SelecaoPrevia.atual(app))
            quantidade++
        }
        assertEquals(358, quantidade)
        assertEquals("cabana", Cena.atual(app))
        assertEquals("pixel", ArteFundo.atual(app))
        assertTrue(com.terra.wallpaper.billing.ComprasArte.produtos(app).isEmpty())
    }

    @Test fun `alvo inexistente e rejeitado e arte remota nao vira cabana`() {
        val alvo = AlvoPrevia("cabana2", "poly2", "pixel")
        assertTrue(SelecaoPrevia.definir(app, alvo))
        assertFalse(SelecaoPrevia.instalada(app, alvo))
        assertEquals(alvo, SelecaoPrevia.atual(app))
        assertFalse(SelecaoPrevia.definir(app, alvo.copy(arte = "nao_existe")))
        assertFalse(SelecaoPrevia.definir(app, alvo.copy(estilo = "nao_existe")))
        assertEquals(alvo, SelecaoPrevia.atual(app))
    }

    @Test fun `seletor de artes reflete o cenario e permite escolher poly2`() {
        val controller = Robolectric.buildActivity(DebugActivity::class.java).create()
        try {
            val activity = controller.get()
            val cena = activity.findViewById<android.view.View>(android.R.id.content)
                .findViewWithTag<Spinner>("laboratorio_cena")
            val index = Catalogo.cenarios.indexOfFirst { it.id == "cabana2" }
            cena.onItemSelectedListener!!.onItemSelected(cena, null, index, index.toLong())
            val artes = activity.findViewById<android.view.View>(android.R.id.content)
                .findViewWithTag<Spinner>("laboratorio_arte")
            val esperadas = Catalogo.por("cabana2")!!.artes
            assertEquals(esperadas.size, artes.adapter.count)
            assertTrue((0 until artes.adapter.count).any { artes.adapter.getItem(it).toString().contains("poly2") })
            val poly = esperadas.indexOf("poly2")
            artes.onItemSelectedListener!!.onItemSelected(artes, null, poly, poly.toLong())
            assertEquals(AlvoPrevia("cabana2", "poly2", "pixel"), SelecaoPrevia.atual(app))
            assertEquals("cabana", Cena.atual(app))
        } finally { controller.destroy() }
    }

    @Test fun `fase manual e clima simulado respeitam Free e Premium`() {
        DebugOverride.setLuaFase(app, 0.12f)
        DebugOverride.setCondicao(app, com.terra.wallpaper.weather.WeatherCondition.SNOW)
        DebugOverride.setNivelNeve(app, 3)
        DebugOverride.setPremiumTeste(app, true)
        val s = SceneState()
        DebugOverride.aplicar(app, s)
        assertTrue(s.nevando())
        assertEquals(180, s.dropCount)
        assertEquals(0.12f, s.luaFase)
        DebugOverride.setPremiumTeste(app, false)
        DebugOverride.aplicar(app, s)
        assertFalse(s.premium)
        assertEquals(0.5f, s.luaFase)
    }

    @Test fun `semente offline valida hash retoma instalacao e recupera arquivo removido`() {
        val buffer = ByteArrayOutputStream()
        ZipOutputStream(buffer).use { zip ->
            zip.putNextEntry(ZipEntry("fundo.webp")); zip.write(byteArrayOf(1, 2, 3)); zip.closeEntry()
        }
        val dados = buffer.toByteArray()
        val sha = MessageDigest.getInstance("SHA-256").digest(dados).joinToString("") { "%02x".format(it) }
        val seed = JSONArray().put(JSONObject().put("destino", "pack/cabana2/poly2")
            .put("sha256", sha).put("bytes", dados.size).put("arquivos", JSONArray().put("fundo.webp")))
        var leituras = 0
        val abrir: (String) -> ByteArray = { leituras++; dados }
        val destino = Acervo.pastaArte(Acervo.raiz(app), "cabana2", "poly2")
        destino.deleteRecursively()
        try {
            AcervoLaboratorio.instalar(app, seed, { dados.reversedArray() }) { _, _ -> }
            fail("Hash inválido deve ser recusado")
        } catch (_: IllegalStateException) { }
        assertFalse(File(destino, ".sha256").exists())
        AcervoLaboratorio.instalar(app, seed, abrir) { feito, total -> assertEquals(total, feito) }
        AcervoLaboratorio.instalar(app, seed, abrir) { _, _ -> }
        assertEquals(1, leituras)
        File(destino, "fundo.webp").delete()
        AcervoLaboratorio.instalar(app, seed, abrir) { _, _ -> }
        assertEquals(2, leituras)
        assertEquals(sha, File(destino, ".sha256").readText())
        destino.deleteRecursively()
    }
}
