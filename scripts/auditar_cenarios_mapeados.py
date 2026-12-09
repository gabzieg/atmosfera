"""Audita TODAS as artes dos cenários com marcação localizada; não altera fontes."""
import argparse
import hashlib
import io
import json
from pathlib import Path
import zipfile
import numpy as np
from PIL import Image, ImageDraw

ROOT = Path(__file__).resolve().parents[1]


def auditar(fontes, cache, saida):
    manifesto=json.loads((ROOT/'android-app/app/src/main/assets/atmosfera/catalogo/manifest.json').read_text(encoding='utf-8'))
    inventario=json.loads((ROOT/'docs/dev/evidencias/guia2-2026-12-08/mapeamento.json').read_text(encoding='utf-8'))
    cenas=[l['cenario'] for l in inventario if l['estado']=='marcação manual localizada']
    linhas=[]; tiles=[]
    saida.mkdir(parents=True,exist_ok=True)
    for cena in cenas:
        for arte,info in manifesto['cenas'][cena]['artes'].items():
            sha=info['pack']['sha256']; p=cache/(sha+'.zip'); dados=p.read_bytes()
            assert hashlib.sha256(dados).hexdigest()==sha
            with zipfile.ZipFile(io.BytesIO(dados)) as z:
                bg=Image.open(io.BytesIO(z.read('fundo.webp'))).convert('RGB')
                rem=Image.open(io.BytesIO(z.read('frente.webp'))).convert('RGBA')
                nomes=set(z.namelist())
            pasta=fontes/cena/arte
            local=Image.open(pasta/'fundo.png').convert('RGB')
            fg=Image.open(pasta/'frente.png').convert('RGBA')
            compativel=local.size==bg.size and fg.size==bg.size
            mae=float(np.abs(np.asarray(local,dtype=np.int16)-np.asarray(bg,dtype=np.int16)).mean()) if compativel else None
            compativel=compativel and mae<7
            al=np.asarray(fg)[:,:,3]; ar=np.asarray(rem)[:,:,3]
            delta=float(np.mean(np.abs(al.astype(np.int16)-ar)>16)) if al.shape==ar.shape else 1.
            fonte_mapa=pasta/'zonas.json'
            m=json.loads(fonte_mapa.read_text(encoding='utf-8')) if fonte_mapa.exists() else None
            dims=m.get('dims') if m else None
            linha={'cena':cena,'arte':arte,'sha256Pack':sha,'dimensoes':list(bg.size),
                'fonte_corresponde_ao_pack':bool(compativel),'erro_medio_RGB_fonte_pack':round(mae,4) if mae is not None else None,
                'fracao_silhueta_diferente':round(delta,5),'mapa_proprio_fonte':fonte_mapa.exists(),
                'mapa_proprio_no_pack':'zonas.json' in nomes,'dimensoes_mapa_fonte':dims,
                'luzes_fonte':len(m.get('luzes') or []) if m else None,'fumaca_fonte':len(m.get('fumaca') or []) if m else None,
                'ajuste_anterior':(ROOT/f'android-app/app/src/main/assets/atmosfera/ajustes_artes/{cena}__{arte}/ajuste.json').exists(),
                'aceite_visual':'não inferido'}
            linhas.append(linha)
            # Contato da fonte: a imagem é derivada apenas para revisão estática.
            im=bg.convert('RGBA')
            if fg.size==bg.size: im.putalpha(fg.getchannel('A'))
            fundo=Image.new('RGBA',im.size,'#989898');fundo.alpha_composite(im);fundo.thumbnail((225,285))
            tile=Image.new('RGB',(240,330),'white');tile.paste(fundo,((240-fundo.width)//2,38))
            d=ImageDraw.Draw(tile);d.text((3,4),cena+'/'+arte,fill='black');d.text((3,19),f'delta={delta:.2f}; mapa={fonte_mapa.exists()}',fill='black')
            tiles.append(tile)
    for off in range(0,len(tiles),20):
        s=Image.new('RGB',(1200,1320),'white')
        for i,t in enumerate(tiles[off:off+20]):s.paste(t,((i%5)*240,(i//5)*330))
        s.save(saida/f'contato-{off//20+1:02}.jpg')
    resumo={'cenarios':len(cenas),'artes':len(linhas),'fontes_incompativeis':sum(not l['fonte_corresponde_ao_pack'] for l in linhas),
        'mapas_individuais_faltando_no_pack':sum(l['mapa_proprio_fonte'] and not l['mapa_proprio_no_pack'] for l in linhas),
        'silhuetas_diferentes_mais_1pct':sum(l['fracao_silhueta_diferente']>.01 for l in linhas)}
    (saida/'auditoria.json').write_text(json.dumps({'resumo':resumo,'artes':linhas},ensure_ascii=False,indent=2)+'\n',encoding='utf-8')
    print(json.dumps(resumo,ensure_ascii=False))


if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__)
    for n in ('fontes','cache','saida'):p.add_argument('--'+n,type=Path,required=True)
    a=p.parse_args();auditar(a.fontes,a.cache,a.saida)
