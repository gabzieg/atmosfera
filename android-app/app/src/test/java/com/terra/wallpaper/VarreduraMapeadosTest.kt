package com.terra.wallpaper

import android.graphics.BitmapFactory
import android.graphics.Bitmap
import android.graphics.Color
import com.terra.wallpaper.engine.*
import com.terra.wallpaper.ui.estiloNome
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import java.io.DataInputStream

@RunWith(RobolectricTestRunner::class)
@Config(sdk=[28],application=android.app.Application::class)
class VarreduraMapeadosTest {
    private val assets get()=RuntimeEnvironment.getApplication().assets
    private val raiz="atmosfera/ajustes_artes"
    private fun json(id:String)=assets.open("$raiz/$id/ajuste.json").bufferedReader().use {JSONObject(it.readText())}
    private fun arquivos(id:String)=assets.list("$raiz/$id")!!.map {
        it.replace('\\','/').substringAfterLast('/')
    }.distinct()

    @Test fun `varredura cobre 177 artes de 37 cenarios e nao aprova mapas regionais ausentes`() {
        // Robolectric/Windows pode listar entradas do ZIP recursivamente.
        val pastas=assets.list(raiz)!!.mapNotNull {
            it.replace('\\','/').split('/').firstOrNull { parte -> parte.contains("__") }
        }.distinct()
        assertEquals(177,pastas.size)
        assertEquals(37,pastas.map {it.substringBefore("__")}.toSet().size)
        val indice=JSONObject(assets.open("atmosfera/catalogo/manifest.json").bufferedReader().use {it.readText()})
        var pendentes=0
        for(id in pastas) {
            val cena=id.substringBefore("__");val arte=id.substringAfter("__");val j=json(id)
            val nomes=arquivos(id)
            val sha=indice.getJSONObject("cenas").getJSONObject(cena).getJSONObject("artes").getJSONObject(arte).getJSONObject("pack").getString("sha256")
            val dims=j.getJSONArray("dimensoes");val saida=j.getJSONArray("dimensoesCena")
            val ajuste=AjustesArte.carregar(assets,cena,arte,sha,dims.getInt(0),dims.getInt(1))!!
            assertNull(AjustesArte.carregar(assets,cena,arte,"0".repeat(64),dims.getInt(0),dims.getInt(1)))
            if(!ajuste.mapaConferido) {
                pendentes++;assertTrue(j.has("pendenciaMapa"))
                assertFalse(nomes.contains("zonas.png"))
            } else {
                assertTrue("$id tem zonas próprias ou da referência conferida",nomes.contains("zonas.png"))
            }
            if(cena in listOf("apefino","biblioteca","cafeinterno"))
                assertTrue("$id tem vidro individual",nomes.contains("vidro.png"))
            for(nome in nomes.filter {it.endsWith(".png")}) {
                DataInputStream(assets.open("$raiz/$id/$nome")).use {
                    val assinatura=ByteArray(8);it.readFully(assinatura)
                    assertEquals(137,assinatura[0].toInt() and 255)
                    it.skipBytes(8)
                    val tamanho=j.optJSONObject("dimensoesSprites")?.optJSONArray(nome) ?: saida
                    assertEquals("$id/$nome largura",tamanho.getInt(0),it.readInt())
                    assertEquals("$id/$nome altura",tamanho.getInt(1),it.readInt())
                }
            }
        }
        assertEquals(8,pendentes)
    }

    @Test fun `Esfinge preserva arte de dia e corrige lampiao direito Van Gogh`() {
        val j=json("esfinge__vangogh")
        assertFalse(j.getBoolean("apagarVidrosDuranteDia"))
        val luz=DadosMarcacao.ler(j.toString()).luzes[1]
        assertEquals(1000f,luz.vx,.01f);assertEquals(1145f,luz.vy,.01f)
    }

    @Test fun `Lavanda preserva a fumaca aprovada e acrescenta apenas fendas discretas`() {
        val m=DadosMarcacao.ler(json("lavanda__vangogh").toString())
        assertEquals(874f,m.fumaca.single().x,.01f)
        assertEquals(572f,m.fumaca.single().y,.01f)
        val fendas=m.luzes.filter {it.modo=="fenda"}
        assertEquals(2,fendas.size);assertTrue(fendas.all {it.vw==2f && it.vh==18f})
    }

    @Test fun `Jardim e Lavanda mantem o ceu limpo sem retangulos de cor restaurados`() {
        for(id in listOf("jardim__pixel2","lavanda__pixel","lavanda__vangogh")) {
            val bm=assets.open("$raiz/$id/silhueta.png").use {BitmapFactory.decodeStream(it)}
            val inicio=if(id.startsWith("jardim")) (bm.width*.7f).toInt() else 10
            for(x in inicio until bm.width-10 step 37) assertEquals("$id céu alto",0,Color.red(bm.getPixel(x,bm.height/10)))
            val ponto=if(id.startsWith("jardim")) .75f else .5f
            assertEquals("$id céu entre a vegetação",0,Color.red(bm.getPixel((bm.width*ponto).toInt(),(bm.height*.17f).toInt())))
            bm.recycle()
        }
        assertEquals(.45,json("jardim__needlefelting").getDouble("fatorImpactos"),.001)
    }

    @Test fun `mapa equivalente exige identidade de imagem e preserva dimensoes`() {
        val j=json("cabana2__ukiyoe")
        assertTrue(j.getBoolean("mapaConferido"));assertTrue(j.getString("registro").contains("idêntica"))
        assertEquals(DadosMarcacao.ler(json("cabana__ukiyoe").toString()).fumaca.single().x,
            DadosMarcacao.ler(j.toString()).fumaca.single().x,.01f)
    }

    @Test fun `luar neutro e localizado sem mudar o dia nem outras cenas`() {
        val base=intArrayOf(55,63,101)
        assertArrayEquals(intArrayOf(110,120,140),IluminacaoAmbiente.ajustar("esfinge",.8f,base))
        assertArrayEquals(intArrayOf(55,63,101),base)
        assertSame(base,IluminacaoAmbiente.ajustar("cabana",.8f,base))
        assertSame(base,IluminacaoAmbiente.ajustar("esfinge",.1f,base))
        assertEquals("Van Gogh",estiloNome("vangogh"))
        assertTrue(Cenas.por("jardim").areaVagalumes.x1>.8f)
        assertTrue(Cenas.por("lavanda").vagalumes);assertTrue(Cenas.por("esfinge").vagalumes)
    }

    @Test fun `luar entra gradualmente sem salto no limiar da noite`() {
        val base=intArrayOf(202,114,121)
        val antes=IluminacaoAmbiente.ajustar("esfinge",.4499f,base)
        val depois=IluminacaoAmbiente.ajustar("esfinge",.4501f,base)
        for(i in 0..2) assertTrue(kotlin.math.abs(antes[i]-depois[i])<=1)
        assertArrayEquals(base,IluminacaoAmbiente.ajustar("esfinge",.3f,base))
    }

    @Test fun `enseada ganha luar discreto sem alterar outras cenas ou o dia`() {
        val base = intArrayOf(55, 63, 101)
        assertArrayEquals(intArrayOf(68, 77, 111), IluminacaoAmbiente.ajustar("enseada", .8f, base))
        assertSame(base, IluminacaoAmbiente.ajustar("enseada", .3f, base))
        assertSame(base, IluminacaoAmbiente.ajustar("natalsala", .8f, base))
        assertArrayEquals(intArrayOf(55, 63, 101), base)
    }

    @Test fun `composicao em blocos preserva a ultima linha e apaga apenas o vidro marcado`() {
        val fundo=Bitmap.createBitmap(4,65,Bitmap.Config.ARGB_8888).apply {eraseColor(Color.rgb(220,170,90))}
        val mask=Bitmap.createBitmap(4,65,Bitmap.Config.ARGB_8888).apply {
            eraseColor(Color.WHITE);setPixel(0,64,Color.BLACK)
        }
        val f=AjustesArte.frente(fundo,mask)
        assertEquals(0,Color.alpha(f.getPixel(0,64)))
        assertEquals(fundo.getPixel(3,64),f.getPixel(3,64))
        fundo.setPixel(2,30,Color.BLUE)
        val off=AjustesArte.apagadas(fundo,DadosMarcacao(luzes=listOf(LuzCena(1f,29f,2f,3f,"parcial"))))
        assertEquals(0,Color.alpha(off.getPixel(0,30)))
        assertEquals(0,Color.alpha(off.getPixel(2,30)))
        assertTrue(Color.red(off.getPixel(1,30))<220)
        assertEquals(Color.rgb(220,170,90),fundo.getPixel(1,30))
        f.recycle();off.recycle();fundo.recycle();mask.recycle()
    }
}
