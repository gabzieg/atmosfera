"""Auditoria estática de dimensões/recorte e exemplos comerciais; não altera artes.

Uso: python scripts/verificar_ajustes_terra.py > caminho/relatorio.json
Requer Pillow, já usado nas ferramentas de processamento das artes.
"""
import json
import re
from pathlib import Path
from PIL import Image

ROOT = Path(__file__).resolve().parents[1]
ASSETS = ROOT / 'android-app/app/src/main/assets/atmosfera'
cfg = (ROOT / 'android-app/app/src/main/java/com/terra/wallpaper/engine/Cenario.kt').read_text(encoding='utf-8')
dims = {scene: (int(w), int(h)) for scene, w, h in re.findall(
    r'id = "([^"]+)"[^\n]*\n\s*cenaW = (\d+)f, cenaH = (\d+)f', cfg)}
artes = []
for path in sorted(ASSETS.glob('cenas/*/*/fundo.png')):
    cena, arte = path.parts[-3:-1]
    with Image.open(path) as fundo, Image.open(path.with_name('frente.png')) as frente:
        assert fundo.size == frente.size == dims[cena], (cena, arte, fundo.size, frente.size, dims[cena])
        alpha = frente.convert('RGBA').getchannel('A')
        recortes = {}
        for nome, (w, h) in {'9x20': (1080, 2400), '9x16': (1080, 1920),
                             'tablet_retrato': (1200, 1600), 'tablet_paisagem': (1600, 1200)}.items():
            fw, fh = fundo.size
            escala = max(w / fw, h / fh)
            x0, y0 = (fw - w / escala) / 2, (fh - h / escala) / 2
            janela = (round(x0), round(y0), round(fw - x0), round(fh - y0))
            visivel = alpha.crop(janela)
            ceu = sum(n for nivel, n in enumerate(visivel.histogram()) if nivel < 128)
            recortes[nome] = {'janela_na_arte': janela, 'ceu_visivel_percentual': round(100 * ceu / (visivel.width * visivel.height), 2)}
        prof = path.parents[1] / 'profundidade.png'
        niveis = None
        if prof.exists():
            with Image.open(prof) as mapa:
                niveis = sum(1 for r, g, b, a in mapa.convert('RGBA').getdata() if a >= 128 and r >= 128)
        artes.append({'cena': cena, 'arte': arte, 'dimensoes': fundo.size,
                      'pixels_profundidade_antes_descartados_por_sinal': niveis, 'cover_central': recortes})

catalogo = json.loads((ASSETS / 'catalogo/artes.json').read_text(encoding='utf-8'))
pares = {(a['cena'], a['arte']) for a in catalogo}
gratuitas = {('cabana', 'pixel'), ('bruxa', 'clay'), ('lavanda', 'aqua'), ('esfinge', 'vangogh'), ('jardim', 'ukiyoe')}
colecoes = {
    'aguas_ukiyoe': [(c, 'ukiyoe') for c in ['cabana', 'cachoeira', 'praia', 'farol']],
    'costa_aquarela': [(c, 'aqua') for c in ['cabana', 'cachoeira', 'praia', 'farol']],
    'viagem_pixel': [(c, 'pixel') for c in ['fiordes', 'farol', 'cachoeira', 'lavanda']],
}
for nome, conjunto in colecoes.items():
    assert len(set(conjunto)) == 4 and len({c for c, a in conjunto}) == 4, nome
    assert set(conjunto) <= pares and not set(conjunto) & gratuitas, nome

print(json.dumps({'tipo': 'auditoria_estatica_sem_execucao_android', 'artes_embarcadas': artes,
                  'exemplos_colecoes_validos': colecoes,
                  'limite': 'Não é aceite visual/dinâmico. Artes remotas, máscaras e consumo exigem execução própria.'},
                 ensure_ascii=True, indent=2))
