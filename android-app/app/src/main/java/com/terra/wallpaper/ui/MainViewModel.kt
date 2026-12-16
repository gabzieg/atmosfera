package com.terra.wallpaper.ui

import android.app.Application
import android.content.Context
import android.content.SharedPreferences
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import androidx.preference.PreferenceManager
import com.terra.wallpaper.billing.BillingManager
import com.terra.wallpaper.billing.Plano
import com.terra.wallpaper.debug.DebugOverride
import com.terra.wallpaper.engine.ExperimentoArte
import com.terra.wallpaper.engine.ArteFundo
import com.terra.wallpaper.engine.AcessoArte
import com.terra.wallpaper.engine.Acervo
import com.terra.wallpaper.billing.ComprasArte
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import com.terra.wallpaper.engine.Catalogo
import com.terra.wallpaper.engine.Cena
import com.terra.wallpaper.engine.EstiloEfeito
import com.terra.wallpaper.engine.PersonalizacaoPref
import com.terra.wallpaper.weather.IntervaloClima
import com.terra.wallpaper.weather.WeatherCache
import com.terra.wallpaper.weather.WeatherState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * Procedência do clima que está na tela: onde foi medido, quando foi buscado e
 * se caiu no local padrão. (De qual passo do modelo veio o dado fica no
 * `WeatherState.fonte`, que vai pro log — na tela seria ruído.)
 */
data class ClimaInfo(
    val lugar: String?,
    val atualizadoEmMs: Long,
    val localPadrao: Boolean,
) {
    /** "São Paulo, SP · local padrão · atualizado 14:32" — ou só o horário. */
    fun resumo(): String? {
        val hora = if (atualizadoEmMs > 0L) {
            val c = java.util.Calendar.getInstance().apply { timeInMillis = atualizadoEmMs }
            String.format(java.util.Locale.US, "%02d:%02d",
                c.get(java.util.Calendar.HOUR_OF_DAY), c.get(java.util.Calendar.MINUTE))
        } else null
        val onde = when {
            localPadrao -> "São Paulo, SP · local padrão"
            lugar != null -> lugar
            else -> null
        }
        val resumo = when {
            onde != null && hora != null -> "$onde · atualizado $hora"
            hora != null -> "atualizado $hora"
            onde != null -> onde
            else -> null
        }
        return if (atualizadoEmMs > 0 && System.currentTimeMillis() - atualizadoEmMs >= com.terra.wallpaper.weather.ClimaExibicao.MAX_IDADE_MS)
            "$resumo · previsão antiga, efeitos do clima suspensos" else resumo
    }
}

class MainViewModel(application: Application) : AndroidViewModel(application), SharedPreferences.OnSharedPreferenceChangeListener {

    private val context: Context get() = getApplication()
    private val prefs = PreferenceManager.getDefaultSharedPreferences(context)
    private val cenaPrefs = context.getSharedPreferences("atmosfera_cena", Context.MODE_PRIVATE)
    private val weatherCache = WeatherCache(context)
    private val climaPrefs = context.getSharedPreferences("atmosfera_weather_cache", Context.MODE_PRIVATE)
    
    val billingManager = BillingManager(context) { onPremiumMudou(it) }
    private val _artesCompradas = MutableStateFlow(ComprasArte.produtos(context))
    val artesCompradas: StateFlow<Set<String>> = _artesCompradas
    data class DownloadArte(val id: String = "", val progresso: Float? = null, val mensagem: String? = null)
    private val _downloadArte = MutableStateFlow(DownloadArte())
    val downloadArte: StateFlow<DownloadArte> = _downloadArte
    private var downloadJob: Job? = null
    private var destinoDownload: com.terra.wallpaper.engine.TelaWallpaper? = null

    private val _hasLocationPermission = MutableStateFlow(checkPermission())
    val hasLocationPermission: StateFlow<Boolean> = _hasLocationPermission

    private val _weatherState = MutableStateFlow<WeatherState?>(climaExibivel())
    val weatherState: StateFlow<WeatherState?> = _weatherState

    // DE ONDE e DE QUANDO é o clima que está na tela. Nasceu de uma pergunta
    // dele: "o wallpaper não corresponde ao clima real" — sem isto não dá pra
    // saber se a previsão errou, se o dado está velho ou se o app está olhando
    // outra cidade (sem permissão de localização ele usa São Paulo).
    private val _climaInfo = MutableStateFlow(
        ClimaInfo(weatherCache.lugar(), weatherCache.ultimaBuscaMs(),
                  weatherCache.localPadrao())
    )
    val climaInfo: StateFlow<ClimaInfo> = _climaInfo

    private val _currentSceneId = MutableStateFlow(Cena.atual(context))
    val currentSceneId: StateFlow<String> = _currentSceneId

    private val _isPremium = MutableStateFlow(Plano.isPremium(context))
    val isPremium: StateFlow<Boolean> = _isPremium
    private val _revisaoAcesso = MutableStateFlow(0)
    val revisaoAcesso: StateFlow<Int> = _revisaoAcesso

    // Arte do fundo (pixel/clay/aqua) e estilo dos efeitos (pixel/clay/bizantino/aqua).
    // O serviço do wallpaper relê essas prefs ao voltar à tela inicial.
    private val _currentArt = MutableStateFlow(ArteFundo.atual(context))
    val currentArt: StateFlow<String> = _currentArt

    private val _currentEffectStyle = MutableStateFlow(EstiloEfeito.atual(context))
    val currentEffectStyle: StateFlow<String> = _currentEffectStyle

    private val _intervaloClimaMinutos = MutableStateFlow(IntervaloClima.atual(context))
    val intervaloClimaMinutos: StateFlow<Int> = _intervaloClimaMinutos

    private val _brilho = MutableStateFlow(PersonalizacaoPref.brilho(context))
    val brilho: StateFlow<Int> = _brilho

    private val _parallaxAtivo = MutableStateFlow(PersonalizacaoPref.parallaxAtivo(context))
    val parallaxAtivo: StateFlow<Boolean> = _parallaxAtivo
    private val _precipitacaoVisual = MutableStateFlow(PersonalizacaoPref.precipitacao(context))
    val precipitacaoVisual: StateFlow<com.terra.wallpaper.engine.PrecipitacaoVisual> = _precipitacaoVisual
    fun setPrecipitacaoVisual(modo: com.terra.wallpaper.engine.PrecipitacaoVisual) {
        if (!Plano.isPremium(context)) return
        PersonalizacaoPref.definirPrecipitacao(context, modo)
        _precipitacaoVisual.value = modo
    }

    init {
        // Preferências de versões anteriores podem apontar para um cenário que
        // agora pertence aos packs futuros. Nesse caso voltamos à cabana.
        if (Catalogo.por(_currentSceneId.value) == null) {
            setScene(Catalogo.padrao.id)
        }
        Catalogo.por(_currentSceneId.value)?.let { cenario ->
            if (_currentArt.value !in cenario.artes || !isArtUnlocked(cenario, _currentArt.value)) {
                setArt(arteInicial(cenario))
            }
        }
        prefs.registerOnSharedPreferenceChangeListener(this)
        cenaPrefs.registerOnSharedPreferenceChangeListener(this)
        climaPrefs.registerOnSharedPreferenceChangeListener(this)
        billingManager.conectar()
        if (_hasLocationPermission.value) {
            refreshWeather()
        }
    }

    override fun onCleared() {
        super.onCleared()
        prefs.unregisterOnSharedPreferenceChangeListener(this)
        cenaPrefs.unregisterOnSharedPreferenceChangeListener(this)
        climaPrefs.unregisterOnSharedPreferenceChangeListener(this)
        billingManager.encerrar()
    }

    /**
     * Só COARSE — mesma checagem que `LocationHelper.hasPermission()` faz antes
     * de buscar de fato. Antes isto aceitava FINE também, mas conceder FINE já
     * concede COARSE junto, então a condição extra nunca mudou um resultado.
     */
    fun checkPermission(): Boolean =
        ContextCompat.checkSelfPermission(
            context, android.Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

    fun onPermissionGranted() {
        _hasLocationPermission.value = true
        refreshWeather()
    }

    fun onPermissionDenied() {
        _hasLocationPermission.value = false
    }

    private fun climaExibivel(): WeatherState? = com.terra.wallpaper.weather.ClimaExibicao.paraMotor(
        weatherCache.get(), System.currentTimeMillis() - weatherCache.ultimaBuscaMs(),
        com.terra.wallpaper.weather.ClimaExibicao.origemCompativel(checkPermission(), weatherCache.permissaoNaBusca()))

    /** O companion mostra o último clima salvo; só o wallpaper na home consulta. */
    fun refreshWeather() {
        // #86, 11/11/2026: onResume também deve refletir revogação nos Ajustes.
        // Só observa a permissão e o cache; a consulta continua no wallpaper.
        _hasLocationPermission.value = checkPermission()
        _weatherState.value = climaExibivel()
        _climaInfo.value = ClimaInfo(weatherCache.lugar(), weatherCache.ultimaBuscaMs(),
            weatherCache.localPadrao())
    }

    private fun onPremiumMudou(premium: Boolean) {
        _artesCompradas.value = ComprasArte.produtos(context)
        _currentSceneId.value = Cena.atual(context)
        _currentArt.value = ArteFundo.atual(context)
        _isPremium.value = premium
        _currentEffectStyle.value = EstiloEfeito.atual(context)
        // A validade da arte é independente de compra/restauração do Premium.
        Catalogo.por(_currentSceneId.value)?.let { cenario ->
            if (!isArtUnlocked(cenario, _currentArt.value)) {
                setArt(arteInicial(cenario))
            }
        }
        prefs.edit().putLong("KEY_PREMIUM_STATUS", System.currentTimeMillis()).apply()
    }

    /** Retorno do painel debug ou da compra: refletir novamente os direitos atuais. */
    fun atualizarDireitos() {
        onPremiumMudou(Plano.isPremium(context))
        // O destrave de artes pode mudar sem alterar Premium ou compras reais.
        _revisaoAcesso.value += 1
    }

    override fun onSharedPreferenceChanged(sharedPreferences: SharedPreferences?, key: String?) {
        if (sharedPreferences == climaPrefs && key == "weather_state") refreshWeather()
        if (sharedPreferences == cenaPrefs && key == "atual") {
            _currentSceneId.value = Cena.atual(context)
            prefs.edit().putLong("KEY_CENA_ATUAL", System.currentTimeMillis()).apply()
        }
    }

    fun buyPremium(activity: android.app.Activity) {
        billingManager.comprar(activity, BillingManager.PRODUTO_PREMIUM)
    }

    fun buyScene(activity: android.app.Activity, productId: String) {
        billingManager.comprar(activity, productId)
    }

    fun setScene(sceneId: String) {
        if (Catalogo.por(sceneId) == null) return
        Cena.definir(context, sceneId)
        _currentSceneId.value = sceneId
        // A arte é preferência GLOBAL (vale pra qualquer cenário) e o serviço
        // desenha o par cenário+arte que estiver salvo. Com arte grátis avulsa
        // (só o ukiyo-e do jardim, só o pixel da cabana), trocar de cenário não
        // pode levar junto uma arte que o usuário não tem neste cenário.
        com.terra.wallpaper.engine.Catalogo.por(sceneId)?.let { c ->
            if (!isArtUnlocked(c, _currentArt.value)) setArt(arteInicial(c))
        }
    }

    /** Aplica cenário E arte juntos — é o que o botão "Aplicar" do detalhe faz. */
    fun aplicar(sceneId: String, arteId: String) {
        val cenario = Catalogo.por(sceneId) ?: return
        if (!isArtUnlocked(cenario, arteId)) return
        if (!arteInstalada(cenario, arteId)) return
        ExperimentoArte.encerrar(context)
        setScene(sceneId)
        setArt(arteId)
    }

    fun setArt(arteId: String) {
        val cenario = Catalogo.por(_currentSceneId.value) ?: return
        if (!isArtUnlocked(cenario, arteId)) return
        if (!arteInstalada(cenario, arteId)) return
        ArteFundo.definir(context, arteId)
        _currentArt.value = arteId
    }

    /**
     * Estilos de efeito são benefício do Premium (decisão SPEC.md, 2026-09-13) —
     * só "pixel" (o baseline usado como grátis em todo o resto do app) fica de
     * fora do Premium. Sem checar isso aqui, qualquer usuário grava um estilo
     * pago direto na preferência que o WALLPAPER REAL lê (EstiloEfeito.atual em
     * AtmosferaWallpaperService) — sem preview, sem compra, sem cadeado na UI.
     * A curadoria de quais estilos ficam livres sem Premium ainda está em aberto
     * (ver SPEC.md); até lá, só o pixel é grátis.
     */
    fun setEffectStyle(styleId: String) {
        if (EstiloEfeito.definir(context, styleId)) {
            _currentEffectStyle.value = EstiloEfeito.atual(context)
        }
    }

    fun setIntervaloClima(minutos: Int) {
        IntervaloClima.definir(context, minutos)
        _intervaloClimaMinutos.value = minutos
    }

    fun setBrilho(valor: Int) {
        val normalizado = valor.coerceIn(0, 100)
        PersonalizacaoPref.definirBrilho(context, normalizado)
        _brilho.value = normalizado
    }

    fun setParallaxAtivo(ativo: Boolean) {
        PersonalizacaoPref.definirParallax(context, ativo)
        _parallaxAtivo.value = ativo
    }

    /** Tamanho atual do cache descartável, em bytes (exibido na tela de Ajustes). */
    fun tamanhoCache(): Long =
        context.cacheDir.walkTopDown().filter { it.isFile }.sumOf { it.length() }

    /**
     * Limpa só o `cacheDir` (cache do WebView das páginas legais, temporários) —
     * conteúdo genuinamente descartável, recriado sozinho.
     *
     * NÃO limpa o [WeatherCache] de propósito: apesar do nome, ele é estado
     * funcional, não descarte. Apagá-lo deixaria quem está offline sem clima
     * nenhum até a próxima conexão — "limpar cache" não deve piorar o app.
     * Retorna quantos bytes foram liberados.
     */
    fun limparCache(): Long {
        val bytes = tamanhoCache()
        context.cacheDir.listFiles()?.forEach { it.deleteRecursively() }
        return bytes
    }

    fun isSceneUnlocked(cenario: com.terra.wallpaper.engine.Cenario): Boolean {
        return cenario.artes.isNotEmpty() && cenario.artes.all { isArtUnlocked(cenario, it) }
    }

    /** A mesma regra lida por ArteFundo no serviço; não depende de Premium. */
    fun isArtUnlocked(cenario: com.terra.wallpaper.engine.Cenario, arte: String): Boolean =
        AcessoArte.permitida(cenario, arte, DebugOverride.destravarPagos(context),
            Catalogo.produtoArte(cenario, arte) in ComprasArte.produtos(context))

    fun arteInstalada(cenario: com.terra.wallpaper.engine.Cenario, arte: String): Boolean =
        arte !in cenario.artesRemotas || Acervo.temArte(context, cenario.id, arte)

    fun entregaDisponivel(cenario: com.terra.wallpaper.engine.Cenario, arte: String): Boolean =
        arteInstalada(cenario, arte) || Acervo.base(context).isNotEmpty()

    fun cancelarDownload() {
        destinoDownload=null
        downloadJob?.cancel()
        _downloadArte.value = DownloadArte(mensagem = "Download cancelado.")
    }

    fun baixarEAplicar(cenario: com.terra.wallpaper.engine.Cenario, arte: String,
                       tela: com.terra.wallpaper.engine.TelaWallpaper = com.terra.wallpaper.engine.TelaWallpaper.INICIAL) {
        if (!isArtUnlocked(cenario, arte)) return
        val anterior=downloadJob
        destinoDownload=tela
        anterior?.cancel()
        val id="${cenario.id}/$arte"
        fun selecionar(): Boolean {
            if (!isArtUnlocked(cenario,arte) || !arteInstalada(cenario,arte)) return false
            return if (tela == com.terra.wallpaper.engine.TelaWallpaper.INICIAL) { aplicar(cenario.id,arte); true }
            else com.terra.wallpaper.engine.PerfisTelas.definirBloqueio(context,
                com.terra.wallpaper.engine.ArteTela(cenario.id,arte))
        }
        downloadJob=viewModelScope.launch {
            anterior?.cancelAndJoin()
            if (arteInstalada(cenario,arte)) {
                val sucesso=selecionar()
                _downloadArte.value=DownloadArte(id,mensagem=if(sucesso) "Arte configurada." else "Não foi possível configurar esta arte.")
                return@launch
            }
            Acervo.baixarArte(context,cenario.id,arte).collect { estado ->
                when(estado) {
                    is Acervo.Progresso.Baixando -> _downloadArte.value=DownloadArte(id,estado.fracao)
                    is Acervo.Progresso.Erro -> _downloadArte.value=DownloadArte(id,mensagem=estado.motivo)
                    Acervo.Progresso.Ok -> {
                        val sucesso=selecionar()
                        _downloadArte.value=DownloadArte(id,mensagem=if(sucesso) "Arte configurada." else "Arte baixada; acesso indisponível para configurar.")
                    }
                }
            }
        }
    }

    fun acompanharTelaInicial() {
        if(destinoDownload==com.terra.wallpaper.engine.TelaWallpaper.BLOQUEIO && downloadJob?.isActive==true) cancelarDownload()
        com.terra.wallpaper.engine.PerfisTelas.acompanharInicial(context)
    }

    /** Baixa pelos mesmos hashes, sem conceder posse nem iniciar o relógio. */
    fun prepararExperimento(cenario: com.terra.wallpaper.engine.Cenario, arte: String) {
        if (arte !in cenario.artes || arteInstalada(cenario, arte)) return
        destinoDownload=null
        val anterior = downloadJob
        anterior?.cancel()
        val id = "${cenario.id}/$arte"
        downloadJob = viewModelScope.launch {
            anterior?.cancelAndJoin()
            Acervo.baixarArte(context, cenario.id, arte).collect { estado ->
                _downloadArte.value = when (estado) {
                    is Acervo.Progresso.Baixando -> DownloadArte(id, estado.fracao)
                    is Acervo.Progresso.Erro -> DownloadArte(id, mensagem = estado.motivo)
                    Acervo.Progresso.Ok -> DownloadArte(id, mensagem = "Arte pronta para testar por 5 minutos.")
                }
            }
        }
    }

    fun iniciarExperimento(cenario: com.terra.wallpaper.engine.Cenario, arte: String): Boolean {
        val iniciou = ExperimentoArte.iniciar(context, cenario.id, arte)
        if (!iniciou) _downloadArte.value = DownloadArte(mensagem = "Não foi possível iniciar o teste. Confira o download e tente novamente.")
        return iniciou
    }

    fun falhaExperimento() {
        encerrarExperimento()
        _downloadArte.value = DownloadArte(mensagem = "O Android não abriu o seletor de wallpaper. Teste encerrado.")
    }

    fun encerrarExperimento() { ExperimentoArte.encerrar(context) }

    fun removerDownloads(): Boolean {
        if (downloadJob?.isActive == true || ExperimentoArte.atual(context) != null) return false
        com.terra.wallpaper.engine.PerfisTelas.bloqueioPersonalizado(context)?.let { perfil ->
            if (Catalogo.por(perfil.cena)?.artesRemotas?.contains(perfil.arte) == true) return false
        }
        val cena = Catalogo.por(Cena.atual(context))
        val arte = ArteFundo.atual(context)
        if (cena != null && arte in cena.artesRemotas) return false
        Catalogo.cenarios.filter { it.artesRemotas.isNotEmpty() }.forEach { Acervo.apagarCena(context, it.id) }
        _downloadArte.value = DownloadArte(mensagem = "Downloads removidos; compras preservadas.")
        return true
    }

    /** Tem ao menos uma arte utilizável — é o que põe o cenário em "Meus cenários". */
    fun temAlgoLiberado(cenario: com.terra.wallpaper.engine.Cenario): Boolean =
        cenario.artes.any { isArtUnlocked(cenario, it) }

    /**
     * A arte que o cenário mostra ao ser aberto/aplicado: a atual, se o usuário
     * a tem neste cenário; senão a primeira que ele tem (a grátis); cenário
     * todo bloqueado mostra a atual (ou a base) só como vitrine.
     */
    fun arteInicial(cenario: com.terra.wallpaper.engine.Cenario): String {
        val artes = artesDoCenario(cenario.id)
        val atual = _currentArt.value
        if (atual in artes && isArtUnlocked(cenario, atual)) return atual
        return artes.firstOrNull { isArtUnlocked(cenario, it) }
            ?: if (atual in artes) atual else "pixel"
    }
}
