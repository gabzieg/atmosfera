package com.terra.wallpaper.engine

import android.graphics.*
import org.json.JSONObject
import kotlin.math.*

/** Animações físicas da Sala de Natal, habilitadas só por mapa da própria arte. */
class SalaNatal private constructor(private val cfg: JSONObject, private val pendulo: Bitmap?, private val toras: Bitmap?, private val ponteiros: Bitmap?) {
    private val p=Paint().apply { isAntiAlias=false }
    private val caminho=Path()
    private val lenhaQuente=LightingColorFilter(Color.rgb(147,147,147),0)
    private val lenhaQueimada=LightingColorFilter(Color.rgb(56,56,56),0)
    private val velas=cfg.getJSONArray("velas")
    private val cafes=cfg.getJSONArray("cafes")
    private val relogio=cfg.getJSONArray("relogio")
    private val pend=cfg.getJSONArray("pendulo")
    private val madeira=cfg.getJSONArray("toras")
    private val lareira=cfg.getJSONArray("lareira")
    private data class Brilho(val x: Float,val y: Float,val r: Float,val fase: Float,val p: Paint)
    private val brilhos=cfg.getJSONArray("brilhos").let { a -> List(a.length()) { i ->
        val b=a.getJSONObject(i);val cor=b.getJSONArray("cor");val c=Color.rgb(cor.getInt(0),cor.getInt(1),cor.getInt(2));val r=b.getDouble("r").toFloat()*2
        Brilho(b.getDouble("x").toFloat(),b.getDouble("y").toFloat(),r,i*2.399f,Paint().apply {
            shader=RadialGradient(0f,0f,r,intArrayOf(c,c and 0x00ffffff),null,Shader.TileMode.CLAMP)
        })
    } }
    fun solidos(c: Canvas,hora: Float,ts: Long,premium: Boolean) {
        val t=segundos(ts)
        pendulo?.let {
            val save=c.save();c.rotate(if(premium) (sin(t*3.927)*7).toFloat() else 0f,pend.getDouble(2).toFloat(),pend.getDouble(3).toFloat())
            p.colorFilter=null;p.alpha=255;c.drawBitmap(it,pend.getDouble(0).toFloat(),pend.getDouble(1).toFloat(),p);c.restoreToCount(save)
        }
        if (!premium) {
            ponteiros?.let {
                val pos=cfg.getJSONArray("ponteiros")
                p.colorFilter=null;p.alpha=255;c.drawBitmap(it,pos.getDouble(0).toFloat(),pos.getDouble(1).toFloat(),p)
            }
            return
        }
        val x=relogio.getDouble(0).toFloat();val y=relogio.getDouble(1).toFloat()
        val rx=relogio.getDouble(2).toFloat();val ry=relogio.getDouble(3).toFloat()
        val h=normalizarHora(hora)
        p.color=Color.rgb(38,27,18);p.alpha=255;p.strokeWidth=2.3f
        var a=anguloHora(h)
        c.drawLine(x,y,x+sin(a)*rx*.57f,y-cos(a)*ry*.57f,p)
        p.strokeWidth=1.7f;a=anguloMinuto(h)
        c.drawLine(x,y,x+sin(a)*rx*.83f,y-cos(a)*ry*.83f,p);c.drawCircle(x,y,2.4f,p)
    }
    fun luzECalor(c: Canvas,hora: Float,escuro: Float,ts: Long,premium: Boolean) {
        val t=segundos(ts)
        if(premium) for(b in brilhos) {
            b.p.alpha=((.12f+.88f*escuro)*(.16f+.84f*(.5f+.5f*sin(t*(.8f+b.fase*.02f)+b.fase)).pow(4))*210).toInt().coerceIn(0,255)
            val s=c.save();c.translate(b.x,b.y);c.drawCircle(0f,0f,b.r,b.p);c.restoreToCount(s)
        }
        if(fogoAtivo(hora)) {
            for(i in 0 until velas.length()) {
                val v=velas.getJSONArray(i);chama(c,v.getDouble(0).toFloat(),v.getDouble(1).toFloat(),4f,13f,t+i*2)
            }
            if(premium) {
            val s=c.save();c.clipRect(lareira.getDouble(0).toFloat(),lareira.getDouble(1).toFloat(),lareira.getDouble(2).toFloat(),lareira.getDouble(3).toFloat())
            for(i in 0..4) chama(c,164f+i*25f,779f-i%2*10,18f,75f+i%3*14,t+i*1.71f)
            c.restoreToCount(s)
            }
        }
        // A madeira permanece na frente do fogo, escurecida depois da meia-noite.
        if(premium) toras?.let {
            p.alpha=255
            p.colorFilter=if(fogoAtivo(hora)) lenhaQuente else lenhaQueimada
            c.drawBitmap(it,madeira.getDouble(0).toFloat(),madeira.getDouble(1).toFloat(),p);p.colorFilter=null
        }
        for(i in 0 until cafes.length()) {
            val v=cafes.getJSONArray(i);val x=v.getDouble(0).toFloat();val y=v.getDouble(1).toFloat()
            for(j in 0..3) {
                val fase=((t*.22+j*.25)%1).toFloat();val yy=y-fase*54f;val dx=sin(t*.7+j).toFloat()*5f
                p.color=Color.rgb(229,222,204);p.alpha=(sin(fase*PI.toFloat())*85).toInt().coerceIn(0,255);p.style=Paint.Style.STROKE;p.strokeWidth=1.5f
                caminho.reset();caminho.moveTo(x+dx,yy);caminho.cubicTo(x-5+dx,yy-5,x+5+dx,yy-9,x+dx,yy-15);c.drawPath(caminho,p)
            }
        }
        p.alpha=255;p.style=Paint.Style.FILL
    }
    private fun chama(c: Canvas,x: Float,y: Float,w: Float,h: Float,t: Double) {
        val altura=h*(.82f+.13f*sin(t*11).toFloat()+.07f*sin(t*19).toFloat());val dx=w*.3f*sin(t*5).toFloat()
        p.style=Paint.Style.FILL;p.color=Color.argb(50,255,150,46);c.drawOval(x-w*2,y-h*1.1f,x+w*2,y+w,p)
        caminho.reset();caminho.moveTo(x-w,y);caminho.lineTo(x-w*.7f,y-altura*.4f);caminho.lineTo(x+dx,y-altura);caminho.lineTo(x+w*.6f,y-altura*.35f);caminho.lineTo(x+w,y);caminho.close()
        p.color=Color.rgb(245,111,24);c.drawPath(caminho,p)
        p.color=Color.rgb(255,204,79);c.drawOval(x-w*.45f,y-altura*.52f,x+w*.45f,y,p)
    }
    fun liberar() { pendulo?.recycle();toras?.recycle();ponteiros?.recycle() }
    companion object {
        fun segundos(ts: Long): Double = ts/1000.0
        fun normalizarHora(hora: Float): Float = if(hora.isFinite()) (hora%24f+24f)%24f else 0f
        fun anguloHora(hora: Float): Float = (normalizarHora(hora)%12f)*PI.toFloat()/6f
        fun anguloMinuto(hora: Float): Float { val h=normalizarHora(hora);return (h-floor(h))*2f*PI.toFloat() }
        fun fogoAtivo(hora: Float): Boolean = hora.isFinite() && normalizarHora(hora)>=18f
        fun criar(ajuste: AjusteArte?): SalaNatal? = ajuste?.let { a ->
            runCatching { JSONObject(a.json).optJSONObject("salaNatal")?.let { SalaNatal(it,a.bitmap("pendulo"),a.bitmap("toras"),a.bitmap("ponteiros")) } }.getOrNull()
        }
    }
}

