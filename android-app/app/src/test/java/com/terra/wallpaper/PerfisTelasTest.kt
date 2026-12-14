package com.terra.wallpaper

import android.app.Application
import android.content.Context
import com.terra.wallpaper.engine.*
import com.terra.wallpaper.billing.ComprasArte
import com.terra.wallpaper.debug.DebugOverride
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk=[28],application=Application::class)
class PerfisTelasTest {
 private val c get()=RuntimeEnvironment.getApplication()
 private val home=ArteTela("cabana","pixel")
 private val lock=ArteTela("bruxa","clay")
 private fun instalar(s: ArteTela) {
  val indice=JSONObject(c.assets.open("atmosfera/catalogo/manifest.json").bufferedReader().use {it.readText()})
  val cena=indice.getJSONObject("cenas").getJSONObject(s.cena)
  val r=Acervo.raiz(c)
  for((p,sha) in listOf(Acervo.pastaCena(r,s.cena) to cena.getJSONObject("cena").getString("sha256"),
    Acervo.pastaArte(r,s.cena,s.arte) to cena.getJSONObject("artes").getJSONObject(s.arte).getJSONObject("pack").getString("sha256"))) {
   p.mkdirs();File(p,".sha256").writeText(sha)
   for(n in listOf("fundo.png","frente.png","zonas.png")) File(p,n).writeBytes(byteArrayOf(0))
  }
 }
 @Before fun preparar() {
  Catalogo.carregar(c);ComprasArte.reconciliar(c,emptySet());DebugOverride.setDestravarPagos(c,false)
  c.getSharedPreferences("terra_perfis_telas",Context.MODE_PRIVATE).edit().clear().commit()
  instalar(home);instalar(lock);Cena.definir(c,home.cena);ArteFundo.definir(c,home.arte)
 }
 @Test fun `migracao acompanha preferencia anterior sem altera la`() {
  assertEquals(home,PerfisTelas.atual(c,TelaWallpaper.INICIAL));assertEquals(home,PerfisTelas.atual(c,TelaWallpaper.BLOQUEIO))
  assertNull(PerfisTelas.bloqueioPersonalizado(c))
 }
 @Test fun `bloqueio independente nao muda inicial e sobrevive a troca da inicial`() {
  assertTrue(PerfisTelas.definirBloqueio(c,lock));assertEquals(home,PerfisTelas.inicial(c))
  val outra=ArteTela("lavanda","aqua");instalar(outra);Cena.definir(c,outra.cena);ArteFundo.definir(c,outra.arte)
  assertEquals(outra,PerfisTelas.inicial(c));assertEquals(lock,PerfisTelas.atual(c,TelaWallpaper.BLOQUEIO))
 }
 @Test fun `acompanhar inicial remove apenas a personalizacao do bloqueio`() {
  PerfisTelas.definirBloqueio(c,lock);PerfisTelas.acompanharInicial(c)
  assertNull(PerfisTelas.bloqueioPersonalizado(c));assertEquals(home,PerfisTelas.atual(c,TelaWallpaper.BLOQUEIO))
 }
 @Test fun `download nao concede direito e reembolso retoma selecao segura`() {
  val paga=ArteTela("bruxa","pixel");instalar(paga)
  assertFalse(PerfisTelas.definirBloqueio(c,paga))
  val produto=Catalogo.produtoArte(Catalogo.por(paga.cena)!!,paga.arte)!!
  ComprasArte.conceder(c,produto);assertTrue(PerfisTelas.definirBloqueio(c,paga))
  ComprasArte.reconciliar(c,emptySet());assertEquals(home,PerfisTelas.atual(c,TelaWallpaper.BLOQUEIO))
 }
 @Test fun `perfil invalido ou sem pacote nao substitui perfil valido`() {
  assertTrue(PerfisTelas.definirBloqueio(c,lock))
  assertFalse(PerfisTelas.definirBloqueio(c,ArteTela("ausente","pixel")))
  val paga=ArteTela("jardim","pixel2");ComprasArte.conceder(c,Catalogo.produtoArte(Catalogo.por(paga.cena)!!,paga.arte)!!)
  assertFalse(PerfisTelas.definirBloqueio(c,paga));assertEquals(lock,PerfisTelas.atual(c,TelaWallpaper.BLOQUEIO))
 }
 @Test fun `destino distingue engines e compartilhamento sem alterar host antigo`() {
  assertEquals(TelaWallpaper.INICIAL,PerfisTelas.destino(0,true))
  assertEquals(TelaWallpaper.INICIAL,PerfisTelas.destino(1,true))
  assertEquals(TelaWallpaper.BLOQUEIO,PerfisTelas.destino(2,false))
  assertEquals(TelaWallpaper.INICIAL,PerfisTelas.destino(3,false))
  assertEquals(TelaWallpaper.BLOQUEIO,PerfisTelas.destino(3,true))
 }
 @Test fun `observacao notifica escolher acompanhar e escolher a mesma arte novamente`() {
  var alteracoes=0
  val parar=PerfisTelas.observar(c) { alteracoes++ }
  PerfisTelas.definirBloqueio(c,lock)
  org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper()).idle()
  PerfisTelas.acompanharInicial(c)
  org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper()).idle()
  PerfisTelas.definirBloqueio(c,lock)
  org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper()).idle()
  assertEquals(3,alteracoes);assertEquals(lock,PerfisTelas.atual(c,TelaWallpaper.BLOQUEIO))
  parar();PerfisTelas.acompanharInicial(c)
  org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper()).idle()
  assertEquals(3,alteracoes)
 }
 @Test fun `previa e isolada de ambos os perfis permanentes`() {
  PerfisTelas.definirBloqueio(c,lock);PerfisTelas.definirPrevia(c,TelaWallpaper.BLOQUEIO)
  assertEquals(TelaWallpaper.BLOQUEIO,PerfisTelas.previa(c));assertEquals(home,PerfisTelas.inicial(c))
  PerfisTelas.definirPrevia(c,TelaWallpaper.INICIAL);assertEquals(lock,PerfisTelas.atual(c,TelaWallpaper.BLOQUEIO))
 }
}
