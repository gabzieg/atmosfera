package com.terra.wallpaper.debug

import android.content.Context
import android.graphics.Canvas
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.util.AttributeSet
import android.view.View
import com.terra.wallpaper.BuildConfig
import com.terra.wallpaper.engine.EffectEngine
import com.terra.wallpaper.engine.SceneState
import java.util.concurrent.Executors

/** Prévia independente da seleção do wallpaper, com carga serial e alvo explícito. */
class EnginePreviewView @JvmOverloads constructor(context: Context, attrs: AttributeSet? = null) : View(context, attrs) {
    private val estado = SceneState()
    private val motor = EffectEngine(estado)
    private val handler = Handler(Looper.getMainLooper())
    private val cargas = Executors.newSingleThreadExecutor()
    @Volatile private var alvo: AlvoPrevia? = null
    @Volatile private var carregado: AlvoPrevia? = null
    @Volatile private var encerrado = false
    private var rodando = false
    var onEstado: ((String?) -> Unit)? = null
    var cenaInteira: Boolean = true
        set(value) { field = value; motor.mostrarCenaInteira = value; invalidate() }

    private val tick = object : Runnable {
        override fun run() { invalidate(); if (rodando) handler.postDelayed(this, 33L) }
    }

    fun mostrar(novo: AlvoPrevia, forcar: Boolean = false) {
        if (!BuildConfig.DEBUG || encerrado || (!forcar && alvo == novo)) return
        alvo = novo
        carregado = null
        onEstado?.invoke(if (SelecaoPrevia.instalada(context, novo)) "Carregando ${novo.cena}/${novo.arte}…"
            else "Arte ainda não baixada. Use Baixar arte e visualizar.")
        invalidate()
        cargas.execute {
            if (encerrado || alvo != novo) return@execute
            if (!SelecaoPrevia.instalada(context, novo)) { motor.liberar(); return@execute }
            val ok = runCatching { motor.carregar(context, novo.cena, novo.arte, novo.estilo) }.isSuccess
            post {
                if (!encerrado && alvo == novo) {
                    carregado = if (ok) novo else null
                    recarregar()
                    onEstado?.invoke(if (ok) null else "Não foi possível carregar a arte. Confira o download e tente novamente.")
                }
            }
        }
    }

    fun recarregar() {
        if (!BuildConfig.DEBUG || encerrado) return
        DebugOverride.aplicar(context, estado)
        estado.precipitacaoVisual = com.terra.wallpaper.engine.PersonalizacaoPref.precipitacao(context)
        motor.mostrarCenaInteira = cenaInteira
        if (motor.pronto) motor.aoMudarClima()
        invalidate()
    }

    fun liberar() {
        if (encerrado) return
        encerrado = true
        rodando = false
        handler.removeCallbacks(tick)
        cargas.execute { motor.liberar() }
        cargas.shutdown()
    }

    fun iniciar() { if (!encerrado) { rodando = true; handler.removeCallbacks(tick); handler.post(tick) } }
    fun parar() { rodando = false; handler.removeCallbacks(tick) }
    override fun onAttachedToWindow() { super.onAttachedToWindow(); iniciar() }
    override fun onDetachedFromWindow() { parar(); super.onDetachedFromWindow() }
    override fun onDraw(canvas: Canvas) {
        if (encerrado || carregado != alvo || !motor.pronto) return
        estado.hora = DebugOverride.horaEfetiva(context, SceneState.horaAtual())
        motor.draw(canvas, width.toFloat(), height.toFloat(), SystemClock.uptimeMillis())
    }
}
