package com.terra.wallpaper
import android.graphics.Bitmap
import android.graphics.Color
import com.terra.wallpaper.engine.PerspectivaClima
import com.terra.wallpaper.ui.estiloNome
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
@RunWith(RobolectricTestRunner::class)
@Config(sdk=[28],application=android.app.Application::class)
class PerspectivaClimaTest {
 @Test fun `atmosfera protege ceu objetos proximos e regioes sem mapa`() {
  assertEquals(0,PerspectivaClima.opacidade(0,255,0))
  assertEquals(0,PerspectivaClima.opacidade(255,0,0))
  assertEquals(0,PerspectivaClima.opacidade(255,255,255))
  assertEquals(255,PerspectivaClima.opacidade(255,255,0))
  assertTrue(PerspectivaClima.opacidade(255,255,50)>PerspectivaClima.opacidade(255,255,100))
 }
 @Test fun `mascara preserva ultima linha e alpha da silhueta sem alterar entradas`() {
  val f=Bitmap.createBitmap(2,65,Bitmap.Config.ARGB_8888)
  val p=Bitmap.createBitmap(2,65,Bitmap.Config.ARGB_8888)
  f.eraseColor(Color.WHITE);p.eraseColor(Color.BLACK)
  f.setPixel(0,64,Color.TRANSPARENT);p.setPixel(1,0,Color.WHITE)
  val m=PerspectivaClima.mascara(f,p)
  assertEquals(0,Color.alpha(m.getPixel(0,64)))
  assertEquals(255,Color.alpha(m.getPixel(1,64)))
  assertEquals(0,Color.alpha(m.getPixel(1,0)))
  assertEquals(Color.BLACK,p.getPixel(1,64))
  f.recycle();p.recycle();m.recycle()
 }
 @Test fun `nomes de estilos seguem a grafia pedida`() {
  assertEquals("Needle Felting",estiloNome("needlefelting"))
  assertEquals("Papier Mâché",estiloNome("papelmache"))
 }
}
