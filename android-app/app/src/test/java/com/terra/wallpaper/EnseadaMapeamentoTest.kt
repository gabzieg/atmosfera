package com.terra.wallpaper

import android.app.Application
import android.graphics.BitmapFactory
import android.graphics.Color
import com.terra.wallpaper.engine.DadosMarcacao
import com.terra.wallpaper.engine.AjustesArte
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk=[28],application=Application::class)
class EnseadaMapeamentoTest {
 private val a get()=RuntimeEnvironment.getApplication().assets
 private val raiz="atmosfera/ajustes_artes/enseada__pixel"
 private fun json()=JSONObject(a.open("$raiz/ajuste.json").bufferedReader().use {it.readText()})
 private fun bitmap(n:String)=a.open("$raiz/$n.png").use {BitmapFactory.decodeStream(it)}
 @Test fun `ceu nao oclui clima mas arvore barco e primeiro plano permanecem solidos`() {
  val m=bitmap("silhueta")
  assertEquals(0,Color.red(m.getPixel(100,100)))
  assertEquals(255,Color.red(m.getPixel(590,490)))
  assertEquals(255,Color.red(m.getPixel(400,1100)))
  val p=bitmap("profundidade")
  assertEquals(0,Color.alpha(p.getPixel(100,100)))
  assertTrue(Color.red(p.getPixel(650,380))<Color.red(p.getPixel(500,1400)))
  m.recycle();p.recycle()
 }
 @Test fun `agua e solido tem impactos distintos e reflexos respeitam as margens`() {
  val z=bitmap("zonas")
  assertEquals(Color.rgb(237,28,36),z.getPixel(100,900))
  assertEquals(Color.rgb(255,242,0),z.getPixel(800,1000))
  assertEquals(0,Color.alpha(z.getPixel(400,1100)))
  val marca=DadosMarcacao.ler(json().toString())
  assertTrue(marca.mar.isNotEmpty())
  for(f in marca.mar) for(x in listOf(f.x0.toInt(),f.x1.toInt())) {
   val c=z.getPixel(x,f.y.toInt());assertTrue(Color.red(c)>200 && Color.green(c)<80 && Color.alpha(c)==255)
  }
  z.recycle()
 }
 @Test fun `dois vidros da lanterna respeitam horario da legenda e origem do PSD`() {
  val j=json();assertEquals("76fc5707bfdccb2933258203ef08f342787d5fa72106031cf3d5867e8ec81d18",j.getString("sha256PSD"))
  assertFalse(j.getBoolean("apagarVidrosDuranteDia"))
  val luzes=DadosMarcacao.ler(j.toString()).luzes
  assertEquals(2,luzes.size);assertTrue(luzes.all {it.tipo=="parcial" && it.vx>=743 && it.vx+it.vw<=782})
  assertTrue(luzes[0].vx+luzes[0].vw<luzes[1].vx)
 }
 @Test fun `variantes preservam montanhas e profundidade sem herdar o corte reto antigo`() {
  for(arte in listOf("aqua","ukiyoe","vangogh")) {
   val pasta="atmosfera/ajustes_artes/enseada__$arte"
   val j=JSONObject(a.open("$pasta/ajuste.json").bufferedReader().use {it.readText()})
   val ajuste=AjustesArte.carregar(a,"enseada",arte,j.getString("sha256Pack"),1086,1448)!!
   val mask=ajuste.bitmap("silhueta")!!;val prof=ajuste.bitmap("profundidade")!!
   assertEquals(0,Color.red(mask.getPixel(100,100)))
   // O recorte publicado antigo removia toda esta montanha.
   assertEquals("$arte montanha",255,Color.red(mask.getPixel(300,380)))
   assertEquals("$arte montanha distante direita",255,Color.red(mask.getPixel(900,390)))
   assertTrue("$arte profundidade distante",Color.red(prof.getPixel(300,400))<Color.red(prof.getPixel(1000,1400)))
   for(x in 20 until 1060 step 31) {
    val borda=(0 until 600).first {Color.red(mask.getPixel(x,it))>0}
    assertEquals(0,Color.alpha(prof.getPixel(x,borda-1)))
    assertEquals(255,Color.alpha(prof.getPixel(x,borda+3)))
    assertTrue("$arte sem contorno de profundidade próxima no céu",Color.red(prof.getPixel(x,borda+3))<180)
   }
   mask.recycle();prof.recycle()
  }
 }
 @Test fun `efeitos adaptados usam agua e vidros locais com vinculo ao pack correto`() {
  val indice=JSONObject(a.open("atmosfera/catalogo/manifest.json").bufferedReader().use {it.readText()})
  for((arte,barco) in listOf("aqua" to (430 to 1100),"ukiyoe" to (440 to 1150),"vangogh" to (430 to 1130))) {
   val pasta="atmosfera/ajustes_artes/enseada__$arte"
   val j=JSONObject(a.open("$pasta/ajuste.json").bufferedReader().use {it.readText()})
   val sha=indice.getJSONObject("cenas").getJSONObject("enseada").getJSONObject("artes").getJSONObject(arte).getJSONObject("pack").getString("sha256")
   assertEquals(sha,j.getString("sha256Pack"))
   assertFalse(j.has("sha256PSD")) // Adaptação não se apresenta como novo PSD manual.
   assertEquals(json().getString("sha256PSD"),j.getJSONObject("referencia").getString("sha256PSD"))
   assertNull(AjustesArte.carregar(a,"enseada",arte,json().getString("sha256Pack"),1086,1448))
   val ajuste=AjustesArte.carregar(a,"enseada",arte,sha,1086,1448)!!
   val z=ajuste.bitmap("zonas")!!;val marca=ajuste.marca
   val agua=Color.rgb(237,28,36)
   assertEquals(agua,z.getPixel(80,1100));assertNotEquals(agua,z.getPixel(barco.first,barco.second))
   assertEquals(Color.rgb(255,242,0),z.getPixel(900,1100))
   assertEquals(0,Color.alpha(z.getPixel(100,100)))
   assertTrue(marca.mar.isNotEmpty())
   val pixels=IntArray(z.width*z.height);z.getPixels(pixels,0,z.width,0,0,z.width,z.height)
   for(f in marca.mar) for(x in f.x0.toInt()..f.x1.toInt()) {
    assertEquals("$arte reflexo somente na água",agua,pixels[f.y.toInt()*z.width+x])
   }
   assertFalse(ajuste.apagarVidrosDuranteDia);assertTrue(marca.fumaca.isEmpty())
   assertEquals(2,marca.luzes.size)
   assertTrue(marca.luzes.all {it.tipo=="parcial" && it.vx>=740 && it.vx+it.vw<=800})
   assertTrue(marca.luzes[0].vx+marca.luzes[0].vw<marca.luzes[1].vx)
   assertNotEquals(DadosMarcacao.ler(json().toString()).luzes[0].vy,marca.luzes[0].vy)
   z.recycle()
  }
 }
}
