package com.terra.wallpaper.ui.components

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.*
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first

/** Mantém o controle tocado no mesmo lugar quando o conteúdo anterior muda de altura. */
@Stable
internal class AncoraRolagem(val rolagem: ScrollState) {
    var posicao by mutableStateOf<Pair<String, Float>?>(null)
    var destino by mutableStateOf<Float?>(null)
    var alturaConteudo by mutableStateOf(0)
    var alturaMinima by mutableStateOf(0)

    fun guardar() {
        destino = posicao?.second
        // Evita que a página menor limite o scroll antes de reposicionar a âncora.
        alturaMinima = alturaConteudo
    }
}

@Composable
internal fun rememberAncoraRolagem(chave: String, grupo: String): AncoraRolagem {
    val rolagem = rememberScrollState()
    val ancora = remember(grupo, rolagem) { AncoraRolagem(rolagem) }
    LaunchedEffect(chave, ancora) {
        val destino = ancora.destino ?: return@LaunchedEffect
        val atual = snapshotFlow { ancora.posicao }.filterNotNull().first { it.first == chave }
        rolagem.scrollBy(atual.second - destino)
        ancora.destino = null
    }
    return ancora
}
