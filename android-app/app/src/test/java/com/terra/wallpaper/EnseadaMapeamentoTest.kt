package com.terra.wallpaper

import android.app.Application
import android.graphics.BitmapFactory
import android.graphics.Color
import com.terra.wallpaper.engine.DadosMarcacao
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
}
