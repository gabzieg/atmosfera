package com.terra.wallpaper

import android.app.Application
import android.provider.Settings
import com.terra.wallpaper.billing.ComprasArte
import com.terra.wallpaper.engine.*
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowSystemClock
import java.time.Duration

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = Application::class)
class ExperimentoArtePersistenciaTest {
    private val context get() = RuntimeEnvironment.getApplication()
    @Before fun preparar() {
        Settings.Global.putInt(context.contentResolver, Settings.Global.BOOT_COUNT, 1)
        ExperimentoArte.encerrar(context)
        Cena.definir(context, "cabana")
        ArteFundo.definir(context, "pixel")
    }

    @Test fun `teste de arte paga nao concede posse nem troca selecao permanente`() {
        assertTrue(ExperimentoArte.iniciar(context, "bruxa", "pixel"))
        assertEquals("bruxa", ExperimentoArte.atual(context)?.cena)
        assertEquals("cabana", Cena.atual(context))
        assertEquals("pixel", ArteFundo.atual(context))
        assertTrue(ComprasArte.produtos(context).isEmpty())
        assertFalse(AcessoArte.permitida(Catalogo.por("bruxa")!!, "pixel"))
        ExperimentoArte.encerrar(context)
        assertNull(ExperimentoArte.atual(context))
        assertEquals("cabana", Cena.atual(context))
    }

    @Test fun `reler sessao nao renova prazo e expirar limpa estado persistido`() {
        assertTrue(ExperimentoArte.iniciar(context, "bruxa", "pixel"))
        val inicio = ExperimentoArte.atual(context)!!.inicioDecorrido
        ShadowSystemClock.advanceBy(Duration.ofMinutes(4))
        assertEquals(inicio, ExperimentoArte.atual(context)!!.inicioDecorrido)
        ShadowSystemClock.advanceBy(Duration.ofMinutes(1))
        assertNull(ExperimentoArte.atual(context))
        assertNull(ExperimentoArte.atual(context))
        assertEquals("cabana", Cena.atual(context))
    }

    @Test fun `reinicio encerra e repeticao explicita inicia sessao nova`() {
        assertTrue(ExperimentoArte.iniciar(context, "bruxa", "pixel"))
        Settings.Global.putInt(context.contentResolver, Settings.Global.BOOT_COUNT, 2)
        assertNull(ExperimentoArte.atual(context))
        assertTrue(ExperimentoArte.iniciar(context, "jardim", "ukiyoe"))
        assertEquals("jardim", ExperimentoArte.atual(context)?.cena)
        assertTrue(ComprasArte.produtos(context).isEmpty())
    }

    @Test fun `arte inexistente ou remota ausente nao inicia teste`() {
        assertFalse(ExperimentoArte.iniciar(context, "inexistente", "pixel"))
        assertFalse(ExperimentoArte.iniciar(context, "cabana", "inexistente"))
        Catalogo.carregar(context)
        assertFalse(ExperimentoArte.iniciar(context, "cabana", "aqua"))
        assertNull(ExperimentoArte.atual(context))
    }
}
