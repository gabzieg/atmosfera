package com.terra.wallpaper.debug

import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.view.ViewGroup.LayoutParams.MATCH_PARENT
import android.view.ViewGroup.LayoutParams.WRAP_CONTENT
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.FrameLayout
import android.view.Gravity
import android.content.Intent
import android.content.res.Configuration
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import com.terra.wallpaper.ui.estiloNome
import android.widget.SeekBar
import android.widget.Spinner
import android.widget.Switch
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.terra.wallpaper.BuildConfig
import com.terra.wallpaper.billing.Plano
import com.terra.wallpaper.engine.Acervo
import com.terra.wallpaper.engine.Catalogo
import com.terra.wallpaper.engine.Estilos
import com.terra.wallpaper.weather.WeatherCondition
import kotlinx.coroutines.launch

/**
 * Painel de TESTE (só em builds debug): força clima/hora/vento/névoa e mostra
 * uma prévia ao vivo do motor. O que estiver aqui também dirige o live wallpaper
 * na tela inicial quando "Forçar clima" estiver ligado.
 */
class DebugActivity : AppCompatActivity() {

    private lateinit var preview: EnginePreviewView
    private lateinit var artesSpinner: Spinner
    private lateinit var estilosSpinner: Spinner
    private lateinit var estadoAcervo: TextView
    private lateinit var baixarButton: Button
    private lateinit var cancelarButton: Button
    private var downloadJob: Job? = null
    private val acervoMutex = Mutex()

    private val condicoes = listOf(
        "☀️ Ensolarado" to WeatherCondition.SUNNY,
        "⛅ Parcialmente nublado" to WeatherCondition.PARTLY_CLOUDY,
        "☁️ Nublado" to WeatherCondition.CLOUDY,
        "🌫 Névoa" to WeatherCondition.FOGGY,
        "🌦 Chuva fraca" to WeatherCondition.LIGHT_RAIN,
        "🌧 Chuva forte" to WeatherCondition.HEAVY_RAIN,
        "⛈ Temporal" to WeatherCondition.STORM,
        "❄️ Neve" to WeatherCondition.SNOW,
        "🌙 Noite limpa" to WeatherCondition.CLEAR_NIGHT,
    )

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (!BuildConfig.DEBUG) { finish(); return } // defesa extra além do exported=false
        title = "Terra — Teste"

        val horizontal = resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
        val raiz = LinearLayout(this).apply {
            orientation = if (horizontal) LinearLayout.HORIZONTAL else LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#0E1116"))
        }

        preview = EnginePreviewView(this).apply { setBackgroundColor(Color.BLACK) }
        val quadro = FrameLayout(this)
        val aviso = TextView(this).apply {
            setTextColor(Color.WHITE); textSize = 16f; gravity = Gravity.CENTER
            setPadding(dp(16), dp(16), dp(16), dp(16))
        }
        quadro.addView(preview, FrameLayout.LayoutParams(MATCH_PARENT, MATCH_PARENT))
        quadro.addView(aviso, FrameLayout.LayoutParams(MATCH_PARENT, MATCH_PARENT))
        preview.onEstado = { texto -> aviso.text = texto.orEmpty(); aviso.visibility = if (texto == null) View.GONE else View.VISIBLE }
        raiz.addView(quadro, if (horizontal) LinearLayout.LayoutParams(0, MATCH_PARENT, 3f)
            else LinearLayout.LayoutParams(MATCH_PARENT, 0, 3f))

        val scroll = ScrollView(this)
        val col = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(12), dp(16), dp(24))
        }
        scroll.addView(col)
        raiz.addView(scroll, if (horizontal) LinearLayout.LayoutParams(0, MATCH_PARENT, 2f)
            else LinearLayout.LayoutParams(MATCH_PARENT, 0, 2f))
        setContentView(raiz)

        // Com targetSdk 35+ o edge-to-edge é imposto pelo sistema: sem tratar os
        // insets, a prévia entra por baixo da barra de status e o botão "Fechar"
        // some atrás da barra de navegação. As telas Compose já estão cobertas
        // pelo Scaffold; esta aqui é View crua, então precisa aplicar na mão.
        ViewCompat.setOnApplyWindowInsetsListener(raiz) { v, insets ->
            val barras = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(barras.left, barras.top, barras.right, barras.bottom)
            insets
        }

        montarControles(col)
        atualizarPrevia()
    }

    override fun onResume() { super.onResume(); if (::preview.isInitialized) preview.iniciar() }
    override fun onPause() { if (::preview.isInitialized) preview.parar(); super.onPause() }

    override fun onDestroy() {
        if (::preview.isInitialized) preview.liberar()
        super.onDestroy()
    }

    private fun atualizarPrevia(forcar: Boolean = false) {
        val alvo = SelecaoPrevia.atual(this)
        preview.mostrar(if (Plano.isPremium(this)) alvo else alvo.copy(estilo = "pixel"), forcar)
        preview.recarregar()
    }

    private fun alterarAlvo(novo: AlvoPrevia) {
        val antigo = SelecaoPrevia.atual(this)
        if (!SelecaoPrevia.definir(this, novo)) return
        if (antigo.cena != novo.cena || antigo.arte != novo.arte) downloadJob?.cancel()
        atualizarSeletores()
        atualizarPrevia()
        atualizarAcervo()
    }

    private fun atualizarSeletores() {
        val alvo = SelecaoPrevia.atual(this)
        configurarDropdown(artesSpinner, Catalogo.por(alvo.cena)!!.artes.map { it to "${estiloNome(it)} [$it]" }, alvo.arte) {
            alterarAlvo(SelecaoPrevia.atual(this).copy(arte = it))
        }
        configurarDropdown(estilosSpinner, Estilos.ids.map { it to estiloNome(it) },
            if (Plano.isPremium(this)) alvo.estilo else "pixel") {
            alterarAlvo(SelecaoPrevia.atual(this).copy(estilo = it))
        }
        estilosSpinner.isEnabled = Plano.isPremium(this)
    }

    private fun montarControles(col: LinearLayout) {
        val alvo = SelecaoPrevia.atual(this)
        col.addView(rotulo("Prévia simulada · ${BuildConfig.VERSION_NAME}"))
        col.addView(rotulo("A seleção abaixo não altera o wallpaper. Artes remotas precisam ser baixadas uma vez."))
        col.addView(rotulo("Cenário"))
        col.addView(dropdown(Catalogo.cenarios.map { it.id to it.nome }, alvo.cena) { id ->
            val atual = SelecaoPrevia.atual(this)
            val cena = Catalogo.por(id) ?: return@dropdown
            alterarAlvo(atual.copy(cena = id, arte = atual.arte.takeIf { it in cena.artes } ?: cena.artes.first()))
        }.apply { tag = "laboratorio_cena" })
        col.addView(rotulo("Arte deste cenário"))
        artesSpinner = Spinner(this).apply { tag = "laboratorio_arte" }
        col.addView(artesSpinner)
        col.addView(rotulo("Estilo dos efeitos (Free usa Pixel)"))
        estilosSpinner = Spinner(this).apply { tag = "laboratorio_estilo" }
        col.addView(estilosSpinner)
        atualizarSeletores()
        col.addView(switch("Encaixar cena inteira (desligue para conferir o recorte)", true) { on -> preview.cenaInteira = on })
        col.addView(rotulo("——"))

        // Condição
        col.addView(rotulo("Condição"))
        val spinner = Spinner(this)
        spinner.adapter = ArrayAdapter(
            this, android.R.layout.simple_spinner_dropdown_item, condicoes.map { it.first }
        )
        spinner.setSelection(condicoes.indexOfFirst { it.second == DebugOverride.condicao(this) }.coerceAtLeast(0))
        spinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(p: AdapterView<*>?, v: View?, pos: Int, id: Long) {
                DebugOverride.setCondicao(this@DebugActivity, condicoes[pos].second)
                preview.recarregar()
            }
            override fun onNothingSelected(p: AdapterView<*>?) {}
        }
        col.addView(spinner)

        // Nível de neve 1..3 (só afeta a condição ❄️)
        col.addView(sliderInt(
            "Nível de neve (só ❄️)", 1, 3, DebugOverride.nivelNeve(this),
            persist = { DebugOverride.setNivelNeve(this, it) }, fmt = { "Nível $it" }
        ))

        // Temperatura
        col.addView(sliderFloat(
            "Temperatura", -15f, 35f, DebugOverride.temp(this),
            persist = { DebugOverride.setTemp(this, it) }, fmt = { "${it.toInt()}°C" }
        ))

        // Vento
        col.addView(sliderFloat(
            "Vento", 0f, 60f, DebugOverride.vento(this),
            persist = { DebugOverride.setVento(this, it) }, fmt = { "${it.toInt()} km/h" }
        ))

        // Hora (com switch "usar hora real")
        val horaAtual = DebugOverride.hora(this)
        val horaSlider = sliderFloat(
            "Hora do dia", 0f, 23.99f, if (horaAtual < 0f) 12f else horaAtual,
            persist = { DebugOverride.setHora(this, it) },
            fmt = { h -> val hh = h.toInt(); val mm = ((h - hh) * 60).toInt(); String.format("%02d:%02d", hh, mm) }
        )
        horaSlider.isEnabled = horaAtual >= 0f
        col.addView(switch("Usar hora real (relógio)", horaAtual < 0f) { on ->
            DebugOverride.setHora(this, if (on) -1f else 12f)
            if (!on) ajustarSlider(horaSlider, 12f, 0f, 23.99f)
            horaSlider.isEnabled = !on
            preview.recarregar()
        })
        col.addView(horaSlider)

        val faseAtual = DebugOverride.luaFase(this)
        val faseSlider = sliderFloat("Fase da Lua", 0f, 1f, if (faseAtual < 0f) 0.5f else faseAtual,
            persist = { DebugOverride.setLuaFase(this, it) }, fmt = { "%.2f (0/1=nova, 0.5=cheia)".format(it) })
        faseSlider.isEnabled = faseAtual >= 0f
        col.addView(switch("Usar fase real da Lua", faseAtual < 0f) { real ->
            DebugOverride.setLuaFase(this, if (real) -1f else 0.12f)
            if (!real) ajustarSlider(faseSlider, 0.12f, 0f, 1f)
            faseSlider.isEnabled = !real
            preview.recarregar()
        })
        col.addView(faseSlider)

        // Névoa (com switch manual)
        val nevoaAtual = DebugOverride.nevoa(this)
        val nevoaSlider = sliderFloat(
            "Névoa", 0f, 1f, if (nevoaAtual < 0f) 0.6f else nevoaAtual,
            persist = { DebugOverride.setNevoa(this, it) }, fmt = { "${(it * 100).toInt()}%" }
        )
        nevoaSlider.isEnabled = nevoaAtual >= 0f
        col.addView(switch("Névoa manual (senão segue a condição)", nevoaAtual >= 0f) { on ->
            DebugOverride.setNevoa(this, if (on) 0.6f else -1f)
            if (on) ajustarSlider(nevoaSlider, 0.6f, 0f, 1f)
            nevoaSlider.isEnabled = on
            preview.recarregar()
        })
        col.addView(nevoaSlider)

        // Premium
        col.addView(switch("Simular Premium (efeitos)", DebugOverride.premiumTeste(this)) { on ->
            DebugOverride.setPremiumTeste(this, on); atualizarSeletores(); atualizarPrevia(forcar = true)
        })

        // Simula o acesso Premium às artes no emulador, onde não há Play Store.
        col.addView(switch("Liberar artes para avaliação", DebugOverride.destravarPagos(this)) { on ->
            DebugOverride.setDestravarPagos(this, on)
            Toast.makeText(
                this,
                if (on) "Cenários pagos liberados. Abra a Loja para escolher."
                else "Cenários pagos voltaram a exigir compra.",
                Toast.LENGTH_SHORT
            ).show()
        })
        col.addView(TextView(this).apply {
            text = "Só vale em build debug: no APK de release este destrave não existe."
            setTextColor(Color.parseColor("#8A94A6")); textSize = 12f
            setPadding(0, dp(2), 0, 0)
        })

        // Master: forçar clima no wallpaper real
        col.addView(rotulo("——"))
        col.addView(switch("Forçar este clima no wallpaper", DebugOverride.ativo(this)) { on ->
            DebugOverride.setAtivo(this, on)
            Toast.makeText(
                this,
                if (on) "Ligado. Volte à tela inicial para ver no wallpaper."
                else "Desligado. O wallpaper volta ao clima real.",
                Toast.LENGTH_SHORT
            ).show()
        })
        col.addView(TextView(this).apply {
            text = "A prévia acima sempre mostra a configuração escolhida. " +
                "O switch acima decide se o wallpaper de verdade também usa ela."
            setTextColor(Color.parseColor("#8A94A6")); textSize = 12f
            setPadding(0, dp(6), 0, 0)
        })

        secaoAcervo(col)

        col.addView(Button(this).apply {
            text = "Abrir aplicativo completo"
            setOnClickListener { startActivity(Intent(this@DebugActivity, com.terra.wallpaper.ui.MainActivity::class.java)) }
        })
        col.addView(Button(this).apply {
            text = "Fechar"
            setOnClickListener { finish() }
            layoutParams = LinearLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT).apply { topMargin = dp(16) }
        })
    }

    private fun atualizarAcervo() {
        if (!::estadoAcervo.isInitialized) return
        val alvo = SelecaoPrevia.atual(this)
        val instalada = SelecaoPrevia.instalada(this, alvo)
        val bytes = if (instalada) 0L else Acervo.bytesParaBaixar(this, alvo.cena, alvo.arte)
        estadoAcervo.text = "${alvo.cena}/${alvo.arte}: " + if (instalada) "pronta para visualizar" else
            "download necessário (%.1f MB)".format(bytes / 1e6)
        baixarButton.isEnabled = downloadJob?.isActive != true && (instalada || Acervo.base(this).isNotEmpty())
        cancelarButton.isEnabled = downloadJob?.isActive == true
    }

    private fun secaoAcervo(col: LinearLayout) {
        col.addView(rotulo("—— Download da arte selecionada ——"))
        estadoAcervo = TextView(this).apply { setTextColor(Color.WHITE); textSize = 13f }
        val campo = android.widget.EditText(this).apply {
            hint = "Servidor HTTPS do acervo"; setText(Acervo.base(this@DebugActivity))
            setTextColor(Color.WHITE); textSize = 13f
        }
        col.addView(campo)
        col.addView(Button(this).apply {
            text = "Salvar servidor"
            setOnClickListener { Acervo.definirBase(this@DebugActivity, campo.text.toString().trim()); atualizarAcervo() }
        })
        baixarButton = Button(this).apply {
            text = "Baixar arte e visualizar"
            setOnClickListener {
                val alvo = SelecaoPrevia.atual(this@DebugActivity)
                if (SelecaoPrevia.instalada(this@DebugActivity, alvo)) { atualizarPrevia(forcar = true); return@setOnClickListener }
                if (downloadJob?.isActive == true) return@setOnClickListener
                val anterior = downloadJob
                val tarefa = lifecycleScope.launch(start = CoroutineStart.LAZY) {
                    val estaTarefa = currentCoroutineContext()[Job]
                    try {
                        anterior?.cancelAndJoin()
                        acervoMutex.withLock { Acervo.baixarArte(this@DebugActivity, alvo.cena, alvo.arte).collect { estado ->
                            if (SelecaoPrevia.atual(this@DebugActivity).let { it.cena != alvo.cena || it.arte != alvo.arte }) return@collect
                            when (estado) {
                                is Acervo.Progresso.Baixando -> estadoAcervo.text = "Baixando ${alvo.cena}/${alvo.arte}: %.0f%%".format(estado.fracao * 100)
                                is Acervo.Progresso.Erro -> estadoAcervo.text = "Download não concluído: ${estado.motivo}"
                                Acervo.Progresso.Ok -> { atualizarAcervo(); atualizarPrevia(forcar = true) }
                            }
                        } }
                    } finally {
                        if (downloadJob === estaTarefa) {
                            downloadJob = null
                            baixarButton.isEnabled = true
                            cancelarButton.isEnabled = false
                        }
                    }
                }
                downloadJob = tarefa
                baixarButton.isEnabled = false; cancelarButton.isEnabled = true
                tarefa.start()
            }
        }
        col.addView(baixarButton)
        cancelarButton = Button(this).apply {
            text = "Cancelar download"; isEnabled = false
            setOnClickListener { downloadJob?.cancel(); estadoAcervo.text = "Download cancelado. A seleção foi preservada." }
        }
        col.addView(cancelarButton)
        col.addView(Button(this).apply {
            text = "Remover downloads deste cenário"
            setOnClickListener {
                val alvo = SelecaoPrevia.atual(this@DebugActivity)
                lifecycleScope.launch {
                    downloadJob?.cancelAndJoin()
                    acervoMutex.withLock { withContext(Dispatchers.IO) { Acervo.apagarCena(this@DebugActivity, alvo.cena) } }
                    atualizarAcervo(); atualizarPrevia(forcar = true)
                }
            }
        })
        col.addView(estadoAcervo)
        atualizarAcervo()
    }

    // ── Helpers de UI ────────────────────────────────────────────────
    private fun ajustarSlider(view: View, valor: Float, min: Float, max: Float) {
        val bar = (view as LinearLayout).getChildAt(1) as SeekBar
        bar.progress = (((valor - min) / (max - min)) * bar.max).toInt().coerceIn(0, bar.max)
    }
    /** Callback apenas quando o ID realmente muda, inclusive depois de atualizar a lista. */
    private fun dropdown(itens: List<Pair<String, String>>, atual: String, onSel: (String) -> Unit): Spinner =
        Spinner(this).also { configurarDropdown(it, itens, atual, onSel) }

    private fun configurarDropdown(sp: Spinner, itens: List<Pair<String, String>>, atual: String, onSel: (String) -> Unit) {
        sp.onItemSelectedListener = null
        sp.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, itens.map { it.second })
        val indice = itens.indexOfFirst { it.first == atual }.coerceAtLeast(0)
        var selecionado = itens.getOrNull(indice)?.first
        sp.setSelection(indice, false)
        sp.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(p: AdapterView<*>?, v: View?, pos: Int, id: Long) {
                val novo = itens.getOrNull(pos)?.first ?: return
                if (novo != selecionado) { selecionado = novo; onSel(novo) }
            }
            override fun onNothingSelected(p: AdapterView<*>?) {}
        }
    }

    private fun rotulo(txt: String) = TextView(this).apply {
        text = txt
        setTextColor(Color.parseColor("#C7D0DE")); textSize = 13f
        setPadding(0, dp(14), 0, dp(2))
    }

    private fun switch(txt: String, ligado: Boolean, onChange: (Boolean) -> Unit) = Switch(this).apply {
        text = txt; isChecked = ligado
        setTextColor(Color.parseColor("#E4E9F1")); textSize = 14f
        setPadding(0, dp(10), 0, dp(4))
        setOnCheckedChangeListener { _, v -> onChange(v) }
    }

    /**
     * Slider float. [persist] grava o valor (só em interação do usuário);
     * [fmt] só formata o texto exibido — sem efeitos colaterais.
     * Retorna uma View cujo setEnabled também habilita/desabilita a barra.
     */
    private fun sliderFloat(
        label: String, min: Float, max: Float, valor: Float,
        persist: (Float) -> Unit, fmt: (Float) -> String,
    ): View {
        val tv = TextView(this).apply { setTextColor(Color.parseColor("#C7D0DE")); textSize = 13f }
        val bar = SeekBar(this).apply { this.max = 1000 }
        fun valDe(prog: Int): Float = min + (max - min) * prog / 1000f
        tv.text = "$label:  ${fmt(valor)}"
        bar.progress = (((valor - min) / (max - min)) * 1000f).toInt().coerceIn(0, 1000)
        bar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(sb: SeekBar?, p: Int, fromUser: Boolean) {
                val v = valDe(p); tv.text = "$label:  ${fmt(v)}"
                if (fromUser) { persist(v); preview.recarregar() }
            }
            override fun onStartTrackingTouch(sb: SeekBar?) {}
            override fun onStopTrackingTouch(sb: SeekBar?) {}
        })
        return caixaSlider(tv, bar)
    }

    private fun sliderInt(
        label: String, min: Int, max: Int, valor: Int,
        persist: (Int) -> Unit, fmt: (Int) -> String,
    ): View {
        val tv = TextView(this).apply { setTextColor(Color.parseColor("#C7D0DE")); textSize = 13f }
        val bar = SeekBar(this).apply { this.max = max - min }
        tv.text = "$label:  ${fmt(valor)}"
        bar.progress = (valor - min).coerceIn(0, max - min)
        bar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(sb: SeekBar?, p: Int, fromUser: Boolean) {
                val v = min + p; tv.text = "$label:  ${fmt(v)}"
                if (fromUser) { persist(v); preview.recarregar() }
            }
            override fun onStartTrackingTouch(sb: SeekBar?) {}
            override fun onStopTrackingTouch(sb: SeekBar?) {}
        })
        return caixaSlider(tv, bar)
    }

    /** Empacota rótulo + barra; setEnabled propaga para a barra e esmaece o rótulo. */
    private fun caixaSlider(tv: TextView, bar: SeekBar): View =
        object : LinearLayout(this) {
            init {
                orientation = LinearLayout.VERTICAL
                setPadding(0, dp(8), 0, 0)
                addView(tv); addView(bar)
            }
            override fun setEnabled(enabled: Boolean) {
                super.setEnabled(enabled)
                bar.isEnabled = enabled
                tv.alpha = if (enabled) 1f else 0.4f
            }
        }
}
