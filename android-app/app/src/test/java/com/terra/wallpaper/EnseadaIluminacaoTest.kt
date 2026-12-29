package com.terra.wallpaper

import android.app.Application
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import com.terra.wallpaper.engine.EffectEngine
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28], application = Application::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class EnseadaIluminacaoTest {
    private fun campo(nome: String) = EffectEngine::class.java.getDeclaredField(nome).apply { isAccessible = true }

    private fun mapaNoturno(cena: String): Bitmap {
        val motor = EffectEngine()
        campo("cenaId").set(motor, cena)
        campo("cenaW").setFloat(motor, 168f)
        campo("cenaH").setFloat(motor, 168f)
        val zonas = Bitmap.createBitmap(168, 168, Bitmap.Config.ARGB_8888)
        for (y in 42 until 126) for (x in 42 until 126) zonas.setPixel(x, y, Color.RED)
        EffectEngine::class.java.getDeclaredMethod("extrairZonas", Bitmap::class.java).apply {
            isAccessible = true
        }.invoke(motor, zonas)
        // A zona continua gerando impactos, mesmo sem participar da iluminação.
        assertTrue((campo("lakePts").get(motor) as List<*>).isNotEmpty())
        if (cena == "enseada") assertNull(campo("aoMask").get(motor))

        val tfTipo = EffectEngine::class.java.declaredClasses.single { it.simpleName == "Tf" }
        val tf = tfTipo.getDeclaredConstructor(Float::class.javaPrimitiveType,
            Float::class.javaPrimitiveType, Float::class.javaPrimitiveType).apply {
            isAccessible = true
        }.newInstance(1f, 0f, 0f)
        val imagem = Bitmap.createBitmap(168, 168, Bitmap.Config.ARGB_8888).apply { eraseColor(Color.WHITE) }
        EffectEngine::class.java.getDeclaredMethod("desenharMapaLuz", Canvas::class.java, tfTipo,
            Float::class.javaPrimitiveType, Long::class.javaPrimitiveType,
            Float::class.javaPrimitiveType, Float::class.javaPrimitiveType, IntArray::class.java).apply {
            isAccessible = true
        }.invoke(motor, Canvas(imagem), tf, .85f, 1000L, 168f, 168f, intArrayOf(68, 77, 111))
        motor.liberar()
        return imagem
    }

    @Test fun `zonas de pingos nao aparecem no mapa de luz da enseada`() {
        val imagem = mapaNoturno("enseada")
        val pixels = IntArray(imagem.width * imagem.height)
        imagem.getPixels(pixels, 0, imagem.width, 0, 0, imagem.width, imagem.height)
        assertTrue(pixels.all { it == pixels.first() })
        imagem.recycle()
    }

    @Test fun `oclusao das outras cenas continua disponivel`() {
        val imagem = mapaNoturno("cabana")
        assertNotEquals(imagem.getPixel(10, 10), imagem.getPixel(84, 84))
        imagem.recycle()
    }
}
