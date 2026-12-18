package com.terra.wallpaper

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.dp
import com.terra.wallpaper.ui.components.rememberAncoraRolagem
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28], application = android.app.Application::class)
class AncoraAmbienteTest {
    @get:Rule val compose = createComposeRule()

    @Test fun `trocar conteudo maior e menor preserva altura do seletor tocado`() {
        compose.setContent {
            var cena by remember { mutableStateOf("lago") }
            val ancora = rememberAncoraRolagem(cena, "cabana")
            val density = LocalDensity.current
            MaterialTheme {
                Box(Modifier.height(420.dp)) {
                    Column(Modifier.verticalScroll(ancora.rolagem)) {
                        Column(Modifier.heightIn(min = with(density) { ancora.alturaMinima.toDp() })
                            .onSizeChanged { ancora.alturaConteudo = it.height }) {
                            Spacer(Modifier.height(if (cena == "lago") 700.dp else 560.dp))
                            Row(Modifier.onGloballyPositioned { ancora.posicao = cena to it.positionInWindow().y }) {
                                TextButton(onClick = { ancora.guardar(); cena = "lago" }) { Text("Lago") }
                                TextButton(onClick = { ancora.guardar(); cena = "selva" }) { Text("Selva") }
                            }
                            Spacer(Modifier.height(if (cena == "lago") 350.dp else 80.dp))
                        }
                    }
                }
            }
        }
        compose.onNodeWithText("Selva").performScrollTo()
        val antes = compose.onNodeWithText("Selva").fetchSemanticsNode().boundsInRoot.center.y
        compose.onNodeWithText("Selva").performClick()
        compose.waitForIdle()
        val depois = compose.onNodeWithText("Lago").fetchSemanticsNode().boundsInRoot.center.y
        assertEquals(antes, depois, 2f)
        compose.onNodeWithText("Lago").performClick()
        compose.waitForIdle()
        assertEquals(antes, compose.onNodeWithText("Selva").fetchSemanticsNode().boundsInRoot.center.y, 2f)
    }
}
