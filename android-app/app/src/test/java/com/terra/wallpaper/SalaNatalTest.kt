package com.terra.wallpaper

import android.app.Application
import android.graphics.BitmapFactory
import android.graphics.Color
import com.terra.wallpaper.engine.*
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import kotlin.math.PI

@RunWith(RobolectricTestRunner::class)
@Config(sdk=[28],application=Application::class)
class SalaNatalTest {
 private val assets get()=RuntimeEnvironment.getApplication().assets
 private val pasta="atmosfera/ajustes_artes/natalsala__pixel"
 private fun meta()=JSONObject(assets.open("$pasta/ajuste.json").bufferedReader().use{it.readText()})
 @Test fun `velas e lareira acendem as 18 e apagam exatamente a meia noite`() {
  for(h in listOf(0f,6f,17.999f,24f)) assertFalse("hora $h",SalaNatal.fogoAtivo(h))
  for(h in listOf(18f,18.1f,23.999f)) assertTrue("hora $h",SalaNatal.fogoAtivo(h))
  assertFalse(SalaNatal.fogoAtivo(Float.NaN))
 }
 @Test fun `animacoes preservam passos de frame mesmo apos meses de uptime`() {
  val ts=90L*24*60*60*1000
  assertEquals(.033,SalaNatal.segundos(ts+33)-SalaNatal.segundos(ts),.00001)
 }
 @Test fun `ponteiros mostram minutos e horas incluindo a meia hora`() {
  assertEquals(0f,SalaNatal.anguloHora(24f),.0001f)
  assertEquals((PI*105/180).toFloat(),SalaNatal.anguloHora(3.5f),.0001f)
  assertEquals(PI.toFloat(),SalaNatal.anguloMinuto(3.5f),.0001f)
  assertEquals((PI/2).toFloat(),SalaNatal.anguloMinuto(12.25f),.0001f)
 }
 @Test fun `premium escolhe aparencia e free sempre segue precipitacao real`() {
  val estado=SceneState();estado.clima="chuva";estado.temp=30f
  for(premium in listOf(false,true)) for(real in listOf(false,true)) for(modo in PrecipitacaoVisual.entries) {
   estado.premium=premium;estado.forcarNeve=real;estado.precipitacaoVisual=modo
   val esperado=if(!premium || modo==PrecipitacaoVisual.REAL) real else modo==PrecipitacaoVisual.NEVE
   assertEquals("$premium $real $modo",esperado,estado.nevando())
   assertEquals(real,estado.forcarNeve);assertEquals("chuva",estado.clima)
   estado.setSeco();assertFalse(estado.nevando());estado.clima="chuva"
  }
 }
 @Test fun `aparencia chuva em neve forte nao inventa trovoada`() {
  val estado=SceneState();estado.precipitacaoVisual=PrecipitacaoVisual.CHUVA
  SceneState.aplicarClima(estado,com.terra.wallpaper.weather.WeatherState(
   com.terra.wallpaper.weather.WeatherCondition.SNOW,com.terra.wallpaper.weather.DayPeriod.NIGHT,
   -3.0,-3.0,"Neve forte",weatherCode=75),true)
  assertFalse(estado.nevando());assertTrue(estado.forcarNeve);assertFalse(estado.raios)
 }
 @Test fun `preferencia persiste e nao perde escolha ao sair do premium`() {
  val c=RuntimeEnvironment.getApplication()
  PersonalizacaoPref.definirPrecipitacao(c,PrecipitacaoVisual.NEVE)
  assertEquals(PrecipitacaoVisual.NEVE,PersonalizacaoPref.precipitacao(c))
  val estado=SceneState();estado.clima="chuva";estado.precipitacaoVisual=PersonalizacaoPref.precipitacao(c)
  estado.premium=true;assertTrue(estado.nevando())
  estado.premium=false;assertFalse(estado.nevando())
  estado.forcarNeve=true;assertTrue(estado.nevando())
  estado.premium=true;assertTrue(estado.nevando())
 }
 @Test
 @org.robolectric.annotation.GraphicsMode(org.robolectric.annotation.GraphicsMode.Mode.NATIVE)
 fun `free preserva relogio parado e nao desenha brilhos fogo ou toras queimadas`() {
  val j=meta();val ajuste=AjustesArte.carregar(assets,"natalsala","pixel",j.getString("sha256Pack"),1086,1448)!!
  val sala=SalaNatal.criar(ajuste)!!
  fun render(premium:Boolean,h:Float,t:Long):android.graphics.Bitmap {
   val b=android.graphics.Bitmap.createBitmap(1086,1448,android.graphics.Bitmap.Config.ARGB_8888)
   val c=android.graphics.Canvas(b);sala.solidos(c,h,t,premium);sala.luzECalor(c,h,1f,t,premium);return b
  }
  fun pixels(b:android.graphics.Bitmap,x:Int,y:Int,w:Int,h:Int)=IntArray(w*h).also{b.getPixels(it,0,w,x,y,w,h)}
  val a=render(false,19f,1000);val b=render(false,23f,1500);val premium=render(true,19f,1000)
  assertArrayEquals(pixels(a,220,110,65,175),pixels(b,220,110,65,175))
  assertTrue(pixels(a,220,110,65,175).any{Color.alpha(it)>0})
  assertFalse(pixels(a,220,110,65,175).contentEquals(pixels(premium,220,110,65,175)))
  for(r in listOf(intArrayOf(470,240,350,550),intArrayOf(137,620,190,183))) {
   assertTrue(pixels(a,r[0],r[1],r[2],r[3]).all{Color.alpha(it)==0})
   assertTrue(pixels(premium,r[0],r[1],r[2],r[3]).any{Color.alpha(it)>0})
  }
  a.recycle();b.recycle();premium.recycle();sala.liberar()
 }
 @Test fun `janela marrom protege guirlanda moldura e interior com galhos visiveis`() {
  val s=assets.open("$pasta/silhueta.png").use{BitmapFactory.decodeStream(it)}
  val v=assets.open("$pasta/vidro.png").use{BitmapFactory.decodeStream(it)}
  for((x,y) in listOf(850 to 260,908 to 180,500 to 1000)) {
   assertEquals(255,Color.red(s.getPixel(x,y)));assertEquals(0,Color.alpha(v.getPixel(x,y)))
  }
  for((x,y) in listOf(1000 to 200,883 to 265)) {
   assertEquals(0,Color.red(s.getPixel(x,y)));assertEquals(255,Color.alpha(v.getPixel(x,y)))
  }
  assertEquals(255,Color.red(s.getPixel(800,264)));assertEquals(255,Color.alpha(v.getPixel(800,264)))
  assertEquals(255,Color.red(s.getPixel(870,400)))
  s.recycle();v.recycle()
 }
 @Test fun `mapa e efeitos estao vinculados a arte e ao PSD exatos`() {
  val j=meta();assertEquals("22f5fa1e6cca27f045947f99ac7c338a56fcd4ffd3f7f239784eecf04ff46e36",j.getString("sha256PSD"))
  val ajuste=AjustesArte.carregar(assets,"natalsala","pixel",j.getString("sha256Pack"),1086,1448)!!
  assertNotNull(SalaNatal.criar(ajuste)?.also{it.liberar()})
  assertNull(AjustesArte.carregar(assets,"natalsala","pixel","0".repeat(64),1086,1448))
  assertNull(SalaNatal.criar(null))
 }
 @Test fun `objetos animados tem duas velas duas canecas e vinte brilhos coloridos`() {
  val f=meta().getJSONObject("salaNatal")
  assertEquals(2,f.getJSONArray("velas").length());assertEquals(2,f.getJSONArray("cafes").length())
  assertEquals(20,f.getJSONArray("brilhos").length())
  val cores=(0 until 20).map{f.getJSONArray("brilhos").getJSONObject(it).getJSONArray("cor").toString()}.toSet()
  assertTrue(cores.size>10)
 }
}
