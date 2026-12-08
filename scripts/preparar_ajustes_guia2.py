"""Deriva máscaras/mapas locais, sem modificar originais nem publicar o acervo.

Requer Pillow, numpy, scipy e OpenCV. Cada ajuste fica vinculado ao SHA do pack.
"""
import argparse
import hashlib
import io
import json
from pathlib import Path
import zipfile
import cv2
import numpy as np
from PIL import Image, ImageDraw, ImageOps
from scipy import ndimage as ndi

ROOT = Path(__file__).resolve().parents[1]


def afim(base, alvo):
    sift = cv2.SIFT_create(6000)
    def detectar(im):
        return sift.detectAndCompute(cv2.GaussianBlur(cv2.cvtColor(im, cv2.COLOR_RGB2GRAY), (0, 0), 2), None)
    kb, db = detectar(base); ka, da = detectar(alvo)
    pares = [a for a, b in cv2.BFMatcher().knnMatch(db, da, k=2) if a.distance < 0.78 * b.distance]
    if len(pares) < 30:
        raise ValueError('Correspondências insuficientes; não aplicar mapa genérico')
    m, inliers = cv2.estimateAffinePartial2D(np.float32([kb[p.queryIdx].pt for p in pares]),
        np.float32([ka[p.trainIdx].pt for p in pares]), method=cv2.RANSAC, ransacReprojThreshold=5, maxIters=20000)
    if m is None or int(inliers.sum()) < 30:
        raise ValueError('Registro não confiável; revisão manual necessária')
    return m


def luz(x, y, w, h, tipo='parcial'):
    return dict(x=x, y=y, w=w, h=h, tipo=tipo, vidro=[x, y, w, h])


def gerar(fontes, cache, saida, evidencia):
    indice = json.loads((ROOT / 'android-app/app/src/main/assets/atmosfera/catalogo/manifest.json').read_text())
    resumo = []; contato = []
    for cena in ('cabana', 'bruxa'):
        pasta = fontes / cena
        base = np.asarray(Image.open(pasta / 'pixel/fundo.png').convert('RGB'))
        zbase = np.asarray(Image.open(pasta / 'zonas.png').convert('RGBA'))
        prof = Image.open(pasta / 'profundidade.png').convert('RGBA') if (pasta / 'profundidade.png').exists() else None
        for arte, dados in indice['cenas'][cena]['artes'].items():
            sha = dados['pack']['sha256']; arquivo = cache / (sha + '.zip')
            assert hashlib.sha256(arquivo.read_bytes()).hexdigest() == sha
            with zipfile.ZipFile(arquivo) as z:
                bg = Image.open(io.BytesIO(z.read('fundo.webp'))).convert('RGB')
            a = np.asarray(bg); h, w = a.shape[:2]
            local = pasta / arte
            fonte = np.asarray(Image.open(local / 'fundo.png').convert('RGB'))
            assert fonte.shape == a.shape and np.abs(fonte.astype(float) - a).mean() < 7
            fg = np.asarray(Image.open(local / 'frente.png').convert('RGBA'))
            alpha = fg[:, :, 3].copy()
            # Repara céu residual e preserva vegetação: só a banda superior é elegível.
            r, g, b = (a[:, :, i].astype(float) for i in range(3))
            limite = int(h * (0.64 if cena == 'bruxa' else 0.44))
            verde = (g > r * 1.05) & (g > b * 1.02)
            alpha[:limite][verde[:limite]] = 255
            ceu = (b > r * 1.10) & (b > g * 1.015)
            ceu[limite:] = False
            # Mantém colinas/montanhas da fonte revisada; busca apenas franja junto ao céu.
            perto = ndi.binary_dilation(alpha == 0, iterations=3)
            alpha[ceu & perto] = 0

            proprio = local / 'zonas.json'
            mapa = json.loads(proprio.read_text(encoding='utf-8')) if proprio.exists() else {}
            if cena == 'bruxa':
                ref = json.loads((pasta / 'pixel/zonas.json').read_text())['luzes']
                pb = np.array([[l['x'], l['y'], 1] for l in ref])
                pa = np.array([[l['x'], l['y']] for l in mapa['luzes']])
                m = np.linalg.lstsq(pb, pa, rcond=None)[0].T
                assert np.max(np.abs(pb @ m.T - pa)) < 5
            elif arte in ('pixel', 'aqua', 'clay'):
                m = np.array([[1., 0., 0.], [0., 1., 0.]])
            elif cena == 'cabana' and arte in ('doodle', 'needlefelting', 'ukiyoe'):
                # A composição mudou: mapas de impacto próprios ou ajuste afim medido.
                m = {'doodle': np.array([[1.05, 0., -48.], [0., 1.05, -62.]]),
                     'needlefelting': np.array([[1.03, 0., -8.], [0., 1.03, -80.]]),
                     'ukiyoe': np.array([[0.93, 0., 42.], [0., 0.93, 78.]])}[arte]
            else:
                m = afim(base, a)
            zp = local / 'zonas.png'
            zonas = np.asarray(Image.open(zp).convert('RGBA')).copy() if zp.exists() else cv2.warpAffine(zbase, m, (w, h), flags=cv2.INTER_NEAREST)
            zonas[alpha < 128] = 0
            if cena == 'cabana' and arte in ('needlefelting', 'ukiyoe'):
                # Conservador: onde a marcação transferida cruza a fachada, só
                # manter impactos dentro do plano de telhado conferido na arte.
                caixa = (70,630,400,1005) if arte == 'needlefelting' else (55,680,420,1000)
                telhado = [(126,646),(265,654),(274,777),(67,777)] if arte == 'needlefelting' else [(161,696),(267,705),(241,826),(70,817)]
                permitido = np.zeros((h,w), 'uint8'); cv2.fillPoly(permitido,[np.array(telhado)],255)
                x0,y0,x1,y1=caixa
                reg=zonas[y0:y1,x0:x1]; parcial=(reg[:,:,0]>200)&(reg[:,:,1]>200)&(reg[:,:,2]<100)
                reg[parcial & (permitido[y0:y1,x0:x1]==0)]=0
            if cena == 'cabana':
                padrao = [luz(299, 771, 20, 33), luz(120, 878, 27, 39), luz(324, 865, 21, 38),
                          luz(225, 884, 13, 12, 'completa'), luz(269, 969, 11, 11, 'completa')]
                luzes = []
                for l in padrao:
                    x, y = m @ np.array([l['x'], l['y'], 1.])
                    luzes.append(luz(round(x), round(y), round(l['w'] * m[0, 0]), round(l['h'] * m[1, 1]), l['tipo']))
                fuma = m @ np.array([166., 649., 1.])
                fumaca = [dict(x=float(fuma[0]), y=float(fuma[1]), w=24)]
                if arte == 'doodle':
                    luzes = [luz(272, 719, 24, 45), luz(5, 859, 27, 34), luz(307, 853, 27, 44),
                             luz(167, 876, 15, 24, 'completa'), luz(232, 1001, 13, 27, 'completa')]
                    fumaca = [dict(x=72, y=568, w=32)]
                elif arte == 'needlefelting':
                    luzes = [luz(306, 707, 26, 36), luz(122, 830, 22, 32), luz(334, 804, 24, 44),
                             luz(230, 852, 13, 18, 'completa'), luz(279, 947, 12, 21, 'completa')]
                    fumaca = [dict(x=163, y=579, w=38)]
                elif arte == 'ukiyoe':
                    luzes = [luz(161, 869, 27, 65), luz(208, 865, 27, 67), luz(258, 857, 27, 69), luz(303, 758, 20, 23)]
                    fumaca = [dict(x=164, y=648, w=34)]
                mapa['luzes'] = luzes; mapa['fumaca'] = fumaca
            else:
                # Os mapas individuais existem na fonte, mas faltam no pack público.
                assert proprio.exists()
                luzes = mapa['luzes']
                for l in luzes:
                    if l['w'] > 60:
                        x, y, lw, lh = l['vidro']; l['vidro'] = [x + lw * .23, y + lh * .12, lw * .54, lh * .76]
                origem = json.loads((pasta / 'pixel/zonas.json').read_text())['luzes']
                pb = np.array([[l['x'], l['y'], 1] for l in origem])
                pa = np.array([[l['x'], l['y']] for l in luzes])
                transformacao = np.linalg.lstsq(pb, pa, rcond=None)[0]
                for x, y, lw, lh, tipo in [(427, 606, 17, 23, 'parcial'), (452, 735, 15, 22, 'parcial'),
                        (451, 845, 17, 25, 'parcial'), (497, 856, 15, 24, 'parcial'),
                        (320, 673, 13, 22, 'completa'), (719, 593, 12, 23, 'completa'),
                        (550, 710, 9, 15, 'completa'), (727, 734, 8, 15, 'completa')]:
                    tx, ty = np.array([x, y, 1]) @ transformacao
                    luzes.append(luz(round(tx), round(ty), lw, lh, tipo))
                # Sem halo no céu: projeção geométrica não comprova que existe uma luminária.
                def sobre_arte(l):
                    x, y, lw, lh = map(int, l['vidro'])
                    reg = alpha[max(0,y):min(h,y+lh),max(0,x):min(w,x+lw)]
                    return reg.size > 0 and np.mean(reg > 128) > .95
                mapa['luzes'] = [l for l in mapa['luzes'] if sobre_arte(l)]
            if cena == 'cabana':
                # DadosMarcacao converte a caixa para o centro da boca.
                for f in mapa['fumaca']: f['x'] -= f['w'] / 2
            # Água permanente marcada em vermelho, separada das poças laranja.
            agua = (zonas[:, :, 0] > 200) & (zonas[:, :, 1] < 80) & (zonas[:, :, 2] < 100) & (zonas[:, :, 3] > 128)
            agua &= (b > r*1.05) & (g > r*1.02) & (b >= g*.94)
            agua = ndi.binary_erosion(agua, iterations=1)
            mar = []
            for y in range(h):
                linha = np.flatnonzero(agua[y])
                for xs in np.split(linha, np.where(np.diff(linha) > 1)[0] + 1):
                    if len(xs) >= 14: mar.append([y, int(xs[0]), int(xs[-1])])
            mapa['mar'] = mar
            dims_pack = [w, h]
            fundo_inteiro = None
            if cena == 'cabana' and arte == 'doodle':
                fundo_inteiro = Image.open(fontes.parent.parent / 'fontes/cabana doodle.png').convert('RGB')
                comparavel=np.asarray(ImageOps.fit(fundo_inteiro,(w,h),method=Image.Resampling.LANCZOS)).astype(float)
                assert np.abs(comparavel-a).mean()<7, 'Original Doodle não corresponde ao pack'
                nw, nh = fundo_inteiro.size; escala = nh / h; dx = (nw-w*escala)/2
                restaurar = np.array([[escala, 0., dx], [0., escala, 0.]])
                zonas = cv2.warpAffine(zonas, restaurar, (nw, nh), flags=cv2.INTER_NEAREST)
                m = (np.vstack((restaurar, [0.,0.,1.])) @ np.vstack((m,[0.,0.,1.])))[:2]
                for l in mapa['luzes']:
                    for chave in ('x',): l[chave] = l[chave]*escala+dx
                    for chave in ('y','w','h'): l[chave] *= escala
                    x,y,lw,lh=l['vidro']; l['vidro']=[x*escala+dx,y*escala,lw*escala,lh*escala]
                for f in mapa['fumaca']:
                    f['x']=f['x']*escala+dx; f['y']*=escala; f['w']*=escala
                mapa['mar']=[[y*escala,x0*escala+dx,x1*escala+dx] for y,x0,x1 in mar]
                bg=fundo_inteiro; a=np.asarray(bg); w,h=nw,nh
                rr,gg,bb=(a[:,:,i].astype(float) for i in range(3))
                sky=((bb>rr*1.07)&(bb>=gg*.99)) | (a.min(axis=2)>190)
                sky[int(h*.43):]=False
                lab,n=ndi.label(sky); ligados=set(np.unique(np.concatenate((lab[0],lab[:,0],lab[:,-1]))))-{0}
                alpha=np.where(np.isin(lab,list(ligados)),0,255).astype('uint8')
            mapa['dims'] = [w, h]
            destino = saida / f'{cena}__{arte}'; destino.mkdir(parents=True, exist_ok=True)
            Image.fromarray(alpha).save(destino / 'silhueta.png')
            Image.fromarray(zonas).save(destino / 'zonas.png')
            if not (cena == 'cabana' and arte == 'pixel'):
                # Acúmulo só nas superfícies sólidas já marcadas; sem cobrir água,
                # céu ou usar o desenho de neve da Cabana Pixel em outra composição.
                solido=(zonas[:,:,0]>200)&(zonas[:,:,1]>200)&(zonas[:,:,2]<100)&(zonas[:,:,3]>128)&(alpha>128)
                if cena=='cabana' and arte in ('needlefelting','ukiyoe'):
                    solido[:int(h*.75)] &= permitido[:int(h*.75)]>0
                for l in mapa['luzes']:
                    x,y,lw,lh=map(int,l['vidro']); solido[max(0,y-2):min(h,y+lh+2),max(0,x-2):min(w,x+lw+2)]=False
                neve=np.zeros((h,w,4),'uint8')
                lum=a[:,:,0]*.2126+a[:,:,1]*.7152+a[:,:,2]*.0722
                tom=np.clip(125+.65*lum,0,245)
                for canal,delta in enumerate((0,5,10)): neve[:,:,canal]=np.clip(tom+delta,0,255).astype('uint8')
                neve[:,:,3]=(solido.astype(float)*215).astype('uint8')
                neve[~solido]=0  # nenhum RGB oculto da cena inteira no overlay
                Image.fromarray(neve).save(destino/'neve.png')
            if fundo_inteiro is not None: fundo_inteiro.save(destino / 'fundo.png')
            if prof:
                pr = cv2.warpAffine(np.asarray(prof), m, (w, h), flags=cv2.INTER_NEAREST)
                pr[alpha < 128] = 0
                Image.fromarray(pr).save(destino / 'profundidade.png')
            mapa.update(sha256Pack=sha, dimensoes=dims_pack, dimensoesCena=[w,h], silhueta='silhueta.png',
                        origem='Guia 2; fonte local conferida contra o pack canônico; mapas e recorte por arte')
            (destino / 'ajuste.json').write_text(json.dumps(mapa, ensure_ascii=False, separators=(',', ':')) + '\n', encoding='utf-8')
            resumo.append({'cena': cena, 'arte': arte, 'sha256Pack': sha, 'luzes': len(mapa['luzes']),
                           'fumaca': mapa['fumaca'], 'faixas_agua': len(mar), 'mapa_manual_proprio_na_fonte': proprio.exists(),
                           'alpha_fonte_sha256': hashlib.sha256((local / 'frente.png').read_bytes()).hexdigest()})
            if fundo_inteiro is not None:
                resumo[-1]['fundo_original_sha256']=hashlib.sha256((fontes.parent.parent/'fontes/cabana doodle.png').read_bytes()).hexdigest()
            # Diagnóstico sobre cinza: camada corrigida e caixas propostas, sem alterar o original.
            comp = Image.new('RGBA', bg.size, '#999999'); f = bg.convert('RGBA'); f.putalpha(Image.fromarray(alpha)); comp.alpha_composite(f)
            d = ImageDraw.Draw(comp)
            for l in mapa['luzes']:
                x, y, lw, lh = l.get('vidro', [l[k] for k in ('x', 'y', 'w', 'h')]); d.rectangle((x, y, x+lw, y+lh), outline='yellow', width=2)
            for p in mapa['fumaca']: d.ellipse((p['x']-4, p['y']-4, p['x']+4, p['y']+4), fill='red')
            comp.thumbnail((300, 410)); tile = Image.new('RGB', (310, 440), 'white'); tile.paste(comp, ((310-comp.width)//2, 25)); ImageDraw.Draw(tile).text((3, 5), f'{cena}/{arte}', fill='black'); contato.append(tile)
    evidencia.mkdir(parents=True, exist_ok=True)
    (evidencia / 'ajustes.json').write_text(json.dumps(resumo, ensure_ascii=False, indent=2)+'\n', encoding='utf-8')
    sheet = Image.new('RGB', (310*4, 440*3), 'white')
    for i, tile in enumerate(contato): sheet.paste(tile, ((i % 4)*310, (i // 4)*440))
    sheet.save(evidencia / 'ajustes-contato.jpg')
    print(f'{len(resumo)} artes preparadas; originais e bucket preservados')


if __name__ == '__main__':
    p = argparse.ArgumentParser(description=__doc__)
    for nome in ('fontes', 'cache', 'saida', 'evidencia'): p.add_argument('--'+nome, type=Path, required=True)
    a = p.parse_args(); gerar(a.fontes, a.cache, a.saida, a.evidencia)
