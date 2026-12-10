package com.terra.wallpaper.engine

import android.graphics.Bitmap
import android.graphics.Color

/** Véu distante por profundidade; não modifica o recorte que oclui os astros. */
object PerspectivaClima {
    internal fun opacidade(alphaFrente: Int, alphaProf: Int, profundidade: Int): Int {
        if (alphaProf < 128) return 0
        val distante = ((.85f - profundidade / 255f) / .85f).coerceIn(0f, 1f)
        return (alphaFrente * distante).toInt()
    }
    internal fun mascara(frente: Bitmap, profundidade: Bitmap): Bitmap {
        require(frente.width == profundidade.width && frente.height == profundidade.height)
        val w=frente.width; val h=frente.height
        val saida=Bitmap.createBitmap(w,h,Bitmap.Config.ARGB_8888)
        val f=IntArray(w*32); val p=IntArray(f.size)
        var y=0
        while(y<h) {
            val n=minOf(32,h-y)
            frente.getPixels(f,0,w,0,y,w,n); profundidade.getPixels(p,0,w,0,y,w,n)
            for(i in 0 until w*n) f[i]=Color.argb(opacidade(Color.alpha(f[i]),Color.alpha(p[i]),Color.red(p[i])),255,255,255)
            saida.setPixels(f,0,w,0,y,w,n); y+=n
        }
        return saida
    }
}
