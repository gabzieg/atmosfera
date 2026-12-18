"""Confere origem dos mapas do catálogo atual sem confundir arquivos presentes com aceite visual."""
import argparse
import json
import re
from pathlib import Path


def gerar(repo, fontes, contato, saida):
    manifesto = json.loads((repo / 'android-app/app/src/main/assets/atmosfera/catalogo/manifest.json').read_text(encoding='utf-8'))
    linhas = []
    for cena, dados in sorted(manifesto['cenas'].items()):
        pasta = fontes / cena
        js = pasta / 'zonas.js'
        origem = js.read_text(encoding='utf-8').splitlines()[0] if js.exists() else ''
        arquivos = sorted(p.name for p in (contato / cena / 'marcacao').glob('*') if p.is_file())
        recebidas=[]; adaptadas=[]
        for arte, info in dados['artes'].items():
            ajuste=repo / f'android-app/app/src/main/assets/atmosfera/ajustes_artes/{cena}__{arte}/ajuste.json'
            if not ajuste.exists(): continue
            j=json.loads(ajuste.read_text(encoding='utf-8'))
            if re.fullmatch(r'[a-f0-9]{64}',j.get('sha256PSD','')) and j.get('sha256Pack')==info['pack']['sha256']:
                recebidas.append({'arte':arte,'sha256PSD':j['sha256PSD']})
            ref=j.get('referencia',{})
            if ref.get('cena')==cena and ref.get('arte') in dados['artes'] and j.get('sha256Pack')==info['pack']['sha256']:
                base=repo / f'android-app/app/src/main/assets/atmosfera/ajustes_artes/{cena}__{ref["arte"]}/ajuste.json'
                if base.exists():
                    origem_base=json.loads(base.read_text(encoding='utf-8'))
                    if (re.fullmatch(r'[a-f0-9]{64}',ref.get('sha256PSD',''))
                            and ref['sha256PSD']==origem_base.get('sha256PSD')
                            and ref.get('sha256Pack')==origem_base.get('sha256Pack')==dados['artes'][ref['arte']]['pack']['sha256']):
                        adaptadas.append(arte)
        automatica = 'cena_auto' in origem
        manual = bool(arquivos or recebidas) or any(t in origem for t in ('marcação', 'marcacao', 'FUNDO_MARCACAO', 'cena_paint'))
        estado = 'automático; sem marcação manual localizada' if automatica and not (arquivos or recebidas) else (
            'marcação manual localizada' if manual else 'origem não comprovada')
        proprias = [a for a in dados['artes'] if (pasta / a / 'zonas.json').exists()]
        linhas.append({'cenario': cena, 'artes': list(dados['artes']), 'estado': estado,
                       'origem_zonas': origem, 'marcacoes_arquivadas': arquivos, 'marcacoes_recebidas_vinculadas': recebidas,
                       'artes_com_adaptacao_local_vinculada': adaptadas,
                       'artes_com_mapa_proprio_na_fonte': proprias,
                       'aceite_visual': 'não inferido', 'mapa_por_arte': 'conferência necessária'})
    faltam = [l['cenario'] for l in linhas if l['estado'] != 'marcação manual localizada']
    saida.mkdir(parents=True, exist_ok=True)
    (saida / 'mapeamento.json').write_text(json.dumps(linhas, ensure_ascii=False, indent=2) + '\n', encoding='utf-8')
    texto = ['# Cobertura de mapeamento — catálogo atual', '',
             f'{len(linhas)} cenários / {sum(len(l["artes"]) for l in linhas)} artes. '
             f'{len(faltam)} cenários sem marcação manual comprovada nas fontes conferidas.', '',
             'Arquivo de zonas existente pode ser automático. Marcação manual da cena base não comprova alinhamento de todas as variantes nem aceite visual.', '',
             '## Sem marcação manual comprovada', '', ', '.join(faltam) + '.', '',
             '## Evidências por cenário', '',
             '| Cenário | Origem localizada | Artes com mapa próprio na fonte | PSD recebido vinculado | Adaptação local vinculada |', '|---|---|---|---|---|']
    for l in linhas:
        recebidas=', '.join(x['arte'] for x in l['marcacoes_recebidas_vinculadas']) or 'nenhuma'
        adaptadas=', '.join(l['artes_com_adaptacao_local_vinculada']) or 'nenhuma'
        texto.append(f'| {l["cenario"]} | {l["estado"]} | {", ".join(l["artes_com_mapa_proprio_na_fonte"]) or "nenhuma"} | {recebidas} | {adaptadas} |')
    texto += ['', 'Inventário de evidências, sem criar fila paralela. Ordem de teste e retestes continuam em TASKS.md. '
              'Fontes: cenas/*/zonas.js, mapas por variante e contato/fundos/*/marcacao e ajustes por arte com SHA do PSD/pack. '
              'Não altera artes, marcações, bucket ou aplicação instalada.', '']
    (saida / 'MAPEAMENTO.md').write_text('\n'.join(texto), encoding='utf-8')
    print(json.dumps({'cenarios': len(linhas), 'sem_marcacao_comprovada': len(faltam), 'lista': faltam}, ensure_ascii=False))


if __name__ == '__main__':
    p = argparse.ArgumentParser(description=__doc__)
    p.add_argument('--fontes', type=Path, required=True)
    p.add_argument('--contato', type=Path, required=True)
    p.add_argument('--saida', type=Path, required=True)
    a = p.parse_args()
    gerar(Path(__file__).resolve().parents[1], a.fontes, a.contato, a.saida)
