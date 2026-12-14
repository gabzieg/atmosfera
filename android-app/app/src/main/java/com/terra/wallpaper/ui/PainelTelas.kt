package com.terra.wallpaper.ui

import android.app.WallpaperManager
import android.content.ComponentName
import android.os.Build
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.terra.wallpaper.engine.*
import com.terra.wallpaper.service.AtmosferaWallpaperService
import com.terra.wallpaper.ui.components.SceneThumbnail
import com.terra.wallpaper.ui.theme.Spacing
import com.terra.wallpaper.ui.theme.DimensoesTelas
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private data class EstadoTelas(val inicial: ArteTela, val bloqueio: ArteTela,
    val acompanha: Boolean, val inicialConfirmada: Boolean?, val bloqueioConfirmado: Boolean?)

/** Não confunde preferência salva com confirmação de aplicação pelo Android. */
@Composable
internal fun PainelTelas(viewModel: MainViewModel) {
    val context=LocalContext.current
    val ciclo=LocalLifecycleOwner.current
    val cena by viewModel.currentSceneId.collectAsState()
    val arte by viewModel.currentArt.collectAsState()
    val revisao by viewModel.revisaoAcesso.collectAsState()
    val compras by viewModel.artesCompradas.collectAsState()
    val download by viewModel.downloadArte.collectAsState()
    var atualizar by remember { mutableIntStateOf(0) }
    var trocar by remember { mutableStateOf<TelaWallpaper?>(null) }
    var estado by remember { mutableStateOf(EstadoTelas(PerfisTelas.inicial(context),
        PerfisTelas.atual(context,TelaWallpaper.BLOQUEIO),PerfisTelas.bloqueioPersonalizado(context)==null,null,null)) }
    DisposableEffect(context) {
        val parar=PerfisTelas.observar(context) { atualizar++ }
        onDispose { parar() }
    }
    DisposableEffect(ciclo) {
        val observer=LifecycleEventObserver { _, evento -> if(evento==Lifecycle.Event.ON_RESUME) atualizar++ }
        ciclo.lifecycle.addObserver(observer)
        onDispose { ciclo.lifecycle.removeObserver(observer) }
    }
    LaunchedEffect(cena,arte,revisao,compras,atualizar) {
        estado=withContext(Dispatchers.IO) {
            val manager=WallpaperManager.getInstance(context)
            val proprio=ComponentName(context,AtmosferaWallpaperService::class.java)
            fun confirmado(flags: Int): Boolean? = runCatching {
                val info=if(Build.VERSION.SDK_INT>=34) manager.getWallpaperInfo(flags)
                    else if(flags==WallpaperManager.FLAG_SYSTEM) manager.wallpaperInfo else null
                info?.let { it.component==proprio }
            }.getOrNull()
            EstadoTelas(PerfisTelas.inicial(context),PerfisTelas.atual(context,TelaWallpaper.BLOQUEIO),
                PerfisTelas.bloqueioPersonalizado(context)==null,
                confirmado(WallpaperManager.FLAG_SYSTEM),confirmado(WallpaperManager.FLAG_LOCK))
        }
    }
    Column(verticalArrangement=Arrangement.spacedBy(Spacing.md)) {
        Text("Papéis de parede por tela",style=MaterialTheme.typography.titleMedium)
        for(tela in TelaWallpaper.entries) {
            val inicial=tela==TelaWallpaper.INICIAL
            val selecao=if(inicial) estado.inicial else estado.bloqueio
            val confirmado=if(inicial) estado.inicialConfirmada else estado.bloqueioConfirmado
            Card(modifier=Modifier.fillMaxWidth()) {
                Column(modifier=Modifier.padding(Spacing.lg),verticalArrangement=Arrangement.spacedBy(Spacing.sm)) {
                    Text(if(inicial) "Tela inicial" else "Tela de bloqueio",style=MaterialTheme.typography.titleSmall)
                    Row(horizontalArrangement=Arrangement.spacedBy(Spacing.md)) {
                        SceneThumbnail(selecao.cena,arte=selecao.arte,modifier=Modifier.width(DimensoesTelas.miniaturaLargura).height(DimensoesTelas.miniaturaAltura))
                        Column(modifier=Modifier.weight(1f)) {
                            Text(Catalogo.por(selecao.cena)?.nome ?: selecao.cena)
                            Text(estiloNome(selecao.arte),style=MaterialTheme.typography.bodySmall)
                            Text("Arte configurada",style=MaterialTheme.typography.labelSmall)
                            Text(when(confirmado) {
                                true -> "TERRA confirmado nesta tela"
                                false -> "Outro wallpaper animado nesta tela"
                                null -> "Aplicação não confirmada pelo Android"
                            },style=MaterialTheme.typography.bodySmall)
                        }
                    }
                    if(!inicial && estado.acompanha) Text("Acompanha a arte da tela inicial",style=MaterialTheme.typography.bodySmall)
                    Row(horizontalArrangement=Arrangement.spacedBy(Spacing.sm)) {
                        TextButton(onClick={ trocar=tela },enabled=inicial || Build.VERSION.SDK_INT>=34) { Text("Trocar") }
                        TextButton(onClick={ aplicarWallpaper(context,tela) }) { Text("Aplicar no Android") }
                    }
                    if(!inicial && !estado.acompanha) TextButton(onClick={ viewModel.acompanharTelaInicial() }) { Text("Usar a mesma arte da tela inicial") }
                }
            }
        }
        if(Build.VERSION.SDK_INT<34) Text("Neste Android, o TERRA mantém uma seleção compartilhada. Artes independentes para bloqueio exigem Android 14 ou posterior e suporte do aparelho.",style=MaterialTheme.typography.bodySmall)
        Text("Escolher uma arte não instala o TERRA em outra tela. Em Aplicar no Android, confirme o destino nas opções oferecidas pelo aparelho.",style=MaterialTheme.typography.bodySmall)
        download.progresso?.let { LinearProgressIndicator(progress={it},modifier=Modifier.fillMaxWidth()) }
        download.progresso?.let { TextButton(onClick={viewModel.cancelarDownload()}) { Text("Cancelar download") } }
        download.mensagem?.let { Text(it,style=MaterialTheme.typography.bodySmall) }
    }
    trocar?.let { tela ->
        val opcoes=remember(revisao,compras,cena,arte,tela) { PrioridadeArtes.ordenar(
            Catalogo.cenarios.flatMap { c -> artesDoCenario(c.id).filter { viewModel.isArtUnlocked(c,it) }.map { c to it } }
        ) { (c,a) -> Catalogo.produtoArte(c,a) in compras } }
        Dialog(onDismissRequest={trocar=null}) {
            Surface(shape=MaterialTheme.shapes.large) {
                Column(modifier=Modifier.padding(Spacing.lg).heightIn(max=DimensoesTelas.seletorAltura),verticalArrangement=Arrangement.spacedBy(Spacing.sm)) {
                    Text(if(tela==TelaWallpaper.INICIAL) "Arte da tela inicial" else "Arte da tela de bloqueio",style=MaterialTheme.typography.titleMedium)
                    LazyColumn(modifier=Modifier.weight(1f,fill=false)) {
                        items(opcoes,key={"${it.first.id}/${it.second}"}) { (c,a) ->
                            Row(modifier=Modifier.fillMaxWidth().clickable {
                                viewModel.baixarEAplicar(c,a,tela); trocar=null
                            }.padding(Spacing.sm),horizontalArrangement=Arrangement.spacedBy(Spacing.md)) {
                                SceneThumbnail(c.id,arte=a,modifier=Modifier.width(DimensoesTelas.miniaturaLargura).height(DimensoesTelas.miniaturaAltura))
                                Column { Text(c.nome); Text(estiloNome(a),style=MaterialTheme.typography.bodySmall) }
                            }
                        }
                    }
                    TextButton(onClick={trocar=null}) { Text("Cancelar") }
                }
            }
        }
    }
}
