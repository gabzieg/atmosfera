package com.terra.wallpaper

import android.graphics.Bitmap
import android.graphics.Color
import com.terra.wallpaper.engine.*
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28], application = android.app.Application::class)
class AjustesGuia2Test {
    private val assets get() = RuntimeEnvironment.getApplication().assets

    @Test fun `as doze artes tem ajuste vinculado ao pack e suas proprias dimensoes`() {
        val indice = JSONObject(assets.open("atmosfera/catalogo/manifest.json").bufferedReader().use { it.readText() })
        var total=0
        for (cena in listOf("cabana", "bruxa")) {
            val artes=indice.getJSONObject("cenas").getJSONObject(cena).getJSONObject("artes")
            for (arte in artes.keys()) {
                val w=if(cena=="cabana") 688 else 1086; val h=if(cena=="cabana") 1538 else 1448
                val sha=artes.getJSONObject(arte).getJSONObject("pack").getString("sha256")
                val a=AjustesArte.carregar(assets,cena,arte,sha,w,h)!!
                assertFalse(AjustesArte.compativel(a.json,"0".repeat(64),w,h))
                assertFalse(AjustesArte.compativel(a.json,sha,w+1,h))
                val dims=JSONObject(a.json).getJSONArray("dimensoesCena")
                for(nome in listOf("silhueta","zonas","profundidade")) {
                    val bm=a.bitmap(nome)!!
                    assertEquals(dims.getInt(0),bm.width); assertEquals(dims.getInt(1),bm.height); bm.recycle()
                }
                assertTrue(a.marca.luzes.isNotEmpty()); assertTrue(a.marca.fumaca.isNotEmpty())
                if(cena=="cabana") assertTrue(a.marca.mar.isNotEmpty())
                if(cena!="cabana" || arte!="pixel") { val neve=a.bitmap("neve")!!; assertEquals(dims.getInt(0),neve.width); neve.recycle() }
                total++
            }
        }
        assertEquals(12,total)
    }

    @Test fun `silhueta usa RGB da arte atual em vez de carregar imagem de outra variante`() {
        val b=Bitmap.createBitmap(intArrayOf(Color.RED,Color.BLUE),2,1,Bitmap.Config.ARGB_8888)
        val m=Bitmap.createBitmap(intArrayOf(Color.BLACK,Color.WHITE),2,1,Bitmap.Config.ARGB_8888)
        val f=AjustesArte.frente(b,m)
        assertEquals(0,Color.alpha(f.getPixel(0,0))); assertEquals(Color.BLUE,f.getPixel(1,0))
        b.recycle(); m.recycle(); f.recycle()
    }

    @Test fun `Doodle recupera largura original sem esticar a cena recortada`() {
        val a=AjustesArte.carregar(assets,"cabana","doodle",null,688,1538)!!
        val b=a.bitmap("fundo")!!
        assertEquals(1023,b.width); assertEquals(1537,b.height)
        // A boca acompanha o deslocamento do recorte antigo para o original completo.
        assertEquals(239.7f,a.marca.fumaca.single().x,1f)
        assertEquals(567.6f,a.marca.fumaca.single().y,1f)
        b.recycle()
    }

    @Test fun `Bruxa Clay usa a boca da sua chamine e inclui lampioes ate amanhecer`() {
        val a=AjustesArte.carregar(assets,"bruxa","clay",null,1086,1448)!!
        val boca=a.marca.fumaca.single()
        assertEquals(466f,boca.x,.1f); assertEquals(282.5f,boca.y,.1f)
        assertTrue(a.marca.luzes.size>4)
        assertTrue(a.marca.luzes.any {it.tipo=="completa"})
    }

    @Test fun `voo rebate em vez de colar na borda e formar linhas`() {
        val f=Firefly(9.9f,5f,0f,4f,0f,1f)
        VooParticulas.avancar(f,.1f,0f,0f,10f,10f)
        assertTrue(f.x<10f)
        val depois=f.x
        VooParticulas.avancar(f,.1f,0f,0f,10f,10f)
        assertTrue(f.x<depois)
        repeat(1000) { VooParticulas.avancar(f,.05f,0f,0f,10f,10f); assertTrue(f.x in 0f..10f); assertTrue(f.y in 0f..10f) }
    }
}
