package com.terra.wallpaper
import com.terra.wallpaper.engine.GeometriaCena
import com.terra.wallpaper.engine.RolagemWallpaper
import org.junit.Assert.*
import org.junit.Test
class RolagemWallpaperTest {
 @Test fun `paginas percorrem toda a imagem no mesmo sentido do gesto`() {
  val esquerda=GeometriaCena.cover(100f,200f,200f,200f,true,0f)
  val centro=GeometriaCena.cover(100f,200f,200f,200f,true,.5f)
  val direita=GeometriaCena.cover(100f,200f,200f,200f,true,1f)
  assertEquals(0f,esquerda.x,.001f);assertEquals(-50f,centro.x,.001f);assertEquals(-100f,direita.x,.001f)
  assertEquals(-50f,GeometriaCena.cover(100f,200f,200f,200f,false,1f).x,.001f)
 }
 @Test fun `launcher tem prioridade sem somar movimento do dedo`() {
  val r=RolagemWallpaper();r.host(.3f,.25f);r.iniciar(200f,50f);r.mover(20f,50f,300f)
  assertEquals(.3f,r.offset,.001f);r.host(.6f,.25f);assertEquals(.6f,r.offset,.001f)
 }
 @Test fun `gesto supre offset fixo sem saltar no proximo callback constante`() {
  val r=RolagemWallpaper();r.host(.5f,0f);r.iniciar(200f,50f);r.mover(100f,50f,200f)
  assertEquals(.75f,r.offset,.001f);r.host(.5f,0f);assertEquals(.75f,r.offset,.001f)
  r.host(.8f,0f);assertEquals(.8f,r.offset,.001f)
 }
 @Test fun `retorno a outro host permite reavaliar mantendo o enquadramento`() {
  val r=RolagemWallpaper();r.host(.3f,.25f);r.reavaliarHost()
  assertEquals(.3f,r.offset,.001f)
  r.iniciar(200f,50f);r.mover(100f,50f,200f);assertEquals(.55f,r.offset,.001f)
 }
 @Test fun `tap gesto vertical cancelamento e bordas nao deslocam indevidamente`() {
  val r=RolagemWallpaper();r.iniciar(100f,100f);r.mover(105f,100f,200f);assertEquals(.5f,r.offset,.001f)
  r.mover(120f,180f,200f);assertEquals(.5f,r.offset,.001f)
  r.terminar();r.mover(-500f,100f,200f);assertEquals(.5f,r.offset,.001f)
  r.iniciar(100f,100f);r.mover(-500f,100f,200f);assertEquals(1f,r.offset,.001f)
  r.host(Float.NaN,0f);assertEquals(1f,r.offset,.001f)
 }
}
