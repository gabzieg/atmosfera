"""Inventário da cobertura de neve por arte publicável, sem alterar artes ou bucket."""
import json
import re
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
JAVA = ROOT / 'android-app/app/src/main/java/com/terra/wallpaper/engine'
conf = (JAVA / 'Cenario.kt').read_text(encoding='utf-8')
catalogo = (JAVA / 'Catalogo.kt').read_text(encoding='utf-8')
nomes = (JAVA / 'NomesCatalogo.kt').read_text(encoding='utf-8')
ids = set(re.findall(r'id = "([a-z0-9_]+)"', conf))
excluidos = set(re.findall(r'"([a-z0-9_]+)"', re.search(r'private val excluidos = setOf\(([^)]*)\)', catalogo)[1]))
fora = set(re.findall(r'"([a-z0-9_]+)"', re.search(r'temporariamenteFora = setOf\(([^)]*)\)', nomes)[1]))
dados = json.loads((ROOT / 'android-app/app/src/main/assets/atmosfera/catalogo/artes.json').read_text(encoding='utf-8'))
linhas = []
for arte in dados:
    cena = arte['cena']
    if cena not in ids or cena in excluidos | fora:
        continue
    especifica = cena == 'cabana' and arte['arte'] == 'pixel'
    ajuste = ROOT / f'android-app/app/src/main/assets/atmosfera/ajustes_artes/{cena}__{arte["arte"]}'
    mapeada = (ajuste / 'neve.png').is_file() and (ajuste / 'ajuste.json').is_file()
    linhas.append({'cena': cena, 'arte': arte['arte'],
                   'queda_de_flocos': 'motor_generico_sem_aceite_visual_individual',
                   'acumulo': 'overlay_especifico_existente' if especifica else (
                       'mascara_superficies_mapeadas_existente' if mapeada else 'mascara_por_arte_pendente'),
                   'revisao_visual_neve': 'pendente'})
print(json.dumps({'tipo': 'inventario_estatico_nao_e_aceite_visual', 'pares': len(linhas),
                  'cenarios': len({x['cena'] for x in linhas}),
                  'com_overlay_especifico': sum(x['acumulo'] == 'overlay_especifico_existente' for x in linhas),
                  'com_mascara_superficies': sum(x['acumulo'] == 'mascara_superficies_mapeadas_existente' for x in linhas),
                  'com_acumulo_configurado': sum(x['acumulo'] != 'mascara_por_arte_pendente' for x in linhas),
                  'artes': linhas}, ensure_ascii=False, indent=2))
