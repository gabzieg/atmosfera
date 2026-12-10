"""Recupera dados individuais auditados, sem editar originais ou publicar pacotes."""
import argparse
import hashlib
import io
import json
from pathlib import Path
import re
import shutil
import zipfile
import numpy as np
from PIL import Image, ImageDraw
from scipy import ndimage as ndi

ROOT=Path(__file__).resolve().parents[1]
CAMPOS=('luzes','fumaca','mar','cachoeira','chuva','vulcao','goteira','faixas')


def ler(p):
    texto=p.read_text(encoding='utf-8')
    try:return json.loads(texto)
    except json.JSONDecodeError:
        return json.loads(re.sub(r'([{,]\s*)([A-Za-z_]\w*)\s*:',r'\1"\2":',texto))


def faixas_agua(zonas, rgb):
    r,g,b=(rgb[:,:,i].astype(float) for i in range(3))
    agua=(zonas[:,:,0]>200)&(zonas[:,:,1]<80)&(zonas[:,:,2]<100)&(zonas[:,:,3]>128)
    agua &= (b>r*1.04)&(g>r*1.02)&(b>=g*.94)
    agua=ndi.binary_erosion(agua,iterations=1)
    bordas=np.diff(np.pad(agua.astype('int8'),((0,0),(1,1))),axis=1)
    yi,xi=np.where(bordas==1);yf,xf=np.where(bordas==-1)
    assert np.array_equal(yi,yf)
    return [[int(y),int(x+1),int(f-2)] for y,x,f in zip(yi,xi,xf) if f-x>=16]


def gerar(fontes,cache,auditoria,saida,evidencia,cenas=None):
    audit=json.loads(auditoria.read_text(encoding='utf-8'))
    anteriores={}
    if cenas and (evidencia/'ajustes.json').exists():
        anteriores={(x['cena'],x['arte']):x for x in ler(evidencia/'ajustes.json')['artes']}
    resultados=[];tiles=[]
    for item in audit['artes']:
        cena,arte=item['cena'],item['arte'];destino=saida/f'{cena}__{arte}'
        if cenas and cena not in cenas:
            resultados.append(anteriores[(cena,arte)])
            continue
        if cena in ('cabana','bruxa'):
            resultados.append(dict(cena=cena,arte=arte,status='correção anterior preservada',mapaConferido=True))
            continue
        if not item['fonte_corresponde_ao_pack']:
            raise ValueError('Fonte incompatível: '+cena+'/'+arte)
        sha=item['sha256Pack'];dados=(cache/(sha+'.zip')).read_bytes()
        assert hashlib.sha256(dados).hexdigest()==sha
        with zipfile.ZipFile(io.BytesIO(dados)) as z:bg=Image.open(io.BytesIO(z.read('fundo.webp'))).convert('RGB')
        rgb=np.asarray(bg);h,w=rgb.shape[:2];pasta=fontes/cena/arte
        alpha=np.asarray(Image.open(pasta/'frente.png').convert('RGBA'))[:,:,3].copy()
        doador=None
        if cena=='cabana2' and arte=='ukiyoe':
            original=np.asarray(Image.open(fontes/cena/arte/'fundo.png').convert('RGB'))
            equivalente=np.asarray(Image.open(fontes/'cabana/ukiyoe/fundo.png').convert('RGB'))
            assert np.array_equal(original,equivalente), 'Não reaproveitar mapas entre imagens diferentes'
            doador=saida/'cabana__ukiyoe'
            alpha=np.asarray(Image.open(doador/'silhueta.png').convert('L')).copy()
        proprio=pasta/'zonas.json';referencia=fontes/cena/'referencia_marcacao.json'
        ref=ler(referencia).get('arte','pixel') if referencia.exists() else 'pixel'
        mapa_ok=proprio.exists() or arte==ref
        arquivo_mapa=proprio if proprio.exists() else fontes/cena/'zonas.json'
        bruto=ler(arquivo_mapa) if mapa_ok and arquivo_mapa.exists() else {}
        if doador is not None:
            mapa_ok=True;bruto=ler(doador/'ajuste.json')
        mapa={k:bruto[k] for k in CAMPOS if k in bruto}
        # Corrige os galhos/vegetação que uma faixa horizontal do recorte antigo apagava.
        if cena=='lavanda':
            r,g,b=(rgb[:,:,i].astype(float) for i in range(3));yy=np.arange(h)[:,None]
            xx=np.arange(w)[None,:]
            if cena=='lavanda':
                faixa=((xx<w*.12)|((xx>w*.55)&(xx<w*.69))|((xx>w*.84)&(xx<w*.98)))&(yy>h*.23)
            else:faixa=(xx>w*.62)&(yy>h*.15)
            verde=(g>r*1.05)&(g>b*1.02)&(yy<h*.72)&faixa
            cc,n=ndi.label(ndi.binary_closing(verde,structure=np.ones((3,3))))
            ancoras=np.unique(cc[(alpha>128)&verde]);ancoras=ancoras[ancoras>0]
            alpha[verde&np.isin(cc,ancoras)]=255
        if cena=='esfinge':
            # O céu avança um pixel: retira a franja clara antiga sem ampliar a arte.
            alpha=ndi.grey_erosion(alpha,size=(3,3))
        if cena=='velhooeste':
            # A fonte antiga cortava só uma faixa no topo, deixando céu pintado abaixo.
            r,g,b=(rgb[:,:,i].astype(float) for i in range(3))
            pastel=(rgb.max(axis=2).astype(float)-rgb.min(axis=2)<70)&(rgb.max(axis=2)>135)
            azul=(b>r*1.05)&(b>g*.95)
            candidato=(pastel|azul)&~((g>r*1.1)&(g>b*1.03))
            candidato[int(h*.48):]=False
            rot,n=ndi.label(candidato)
            ligados=np.unique(rot[alpha==0]);ligados=ligados[ligados>0]
            alpha[np.isin(rot,ligados)]=0
        zonas_p=pasta/'zonas.png'
        if doador is not None:zonas_p=doador/'zonas.png'
        if not zonas_p.exists() and mapa_ok:zonas_p=fontes/cena/'zonas.png'
        zonas=np.asarray(Image.open(zonas_p).convert('RGBA')).copy() if zonas_p.exists() and mapa_ok else None
        if zonas is not None:
            assert zonas.shape[:2]==alpha.shape
            zonas[alpha<128]=0
            if not mapa.get('mar') and cena=='jardim':mapa['mar']=faixas_agua(zonas,rgb)
        if cena=='lavanda':
            # A fumaça Van Gogh havia sido aprovada: preserva a boca do mapa em uso.
            if arte=='vangogh':mapa['fumaca']=ler(fontes/cena/'zonas.json').get('fumaca',[])
            fendas={'pixel':[(758,675),(903,683)],'aqua':[(761,659),(904,678)],
                    'ukiyoe':[(760,713),(903,725)],'vangogh':[(756,663),(903,679)]}[arte]
            for x,y in fendas:
                mapa.setdefault('luzes',[]).append(dict(x=x,y=y,w=2,h=18,vidro=[x,y,2,18],tipo='parcial',modo='fenda',cor=[245,199,137]))
        if cena=='esfinge':
            # Preserva a iluminação noturna já aprovada nas variantes; corrige só
            # a fonte direita Van Gogh apontada no feedback, medida no vidro real.
            mapa['luzes']=ler(fontes/cena/'zonas.json').get('luzes',[])
            if arte=='vangogh' and len(mapa['luzes'])>1:
                mapa['luzes'][1].update(x=997,y=1141,w=22,h=31,vidro=[1000,1145,15,24])
        meta=dict(mapa,sha256Pack=sha,dimensoes=[w,h],dimensoesCena=[w,h],
                  mapaConferido=mapa_ok,origem='Varredura dos cenários mapeados; fonte auditada contra o pack canônico',
                  mapaIndividualFonte=proprio.exists())
        if cena=='esfinge':meta['apagarVidrosDuranteDia']=False
        if doador is not None:meta['registro']='imagem de fundo idêntica à Cabana/Ukiyo-e, comparada pixel a pixel'
        if cena=='jardim' and arte=='needlefelting':meta['fatorImpactos']=.45
        if not mapa_ok:meta['pendenciaMapa']='silhueta recuperada; marcação da cena base requer adaptação regional nesta variante'
        destino.mkdir(parents=True,exist_ok=True)
        Image.fromarray(alpha).save(destino/'silhueta.png')
        if zonas is not None:Image.fromarray(zonas).save(destino/'zonas.png')
        prof=pasta/'profundidade.png'
        if doador is not None:
            prof=doador/'profundidade.png'
            if (doador/'neve.png').exists():shutil.copyfile(doador/'neve.png',destino/'neve.png')
        if prof.exists() and mapa_ok:
            pr=np.asarray(Image.open(prof).convert('RGBA')).copy();assert pr.shape[:2]==alpha.shape
            pr[alpha<128]=0;Image.fromarray(pr).save(destino/'profundidade.png')
        vidro=pasta/'vidro.png'
        if vidro.exists() and mapa_ok:
            with Image.open(vidro) as v:
                assert v.size==(w,h) and v.convert('RGBA').getchannel('A').getextrema()==(0,255)
            shutil.copyfile(vidro,destino/'vidro.png')
        (destino/'ajuste.json').write_text(json.dumps(meta,ensure_ascii=False,separators=(',',':'))+'\n',encoding='utf-8')
        status='dados individuais recuperados' if mapa_ok else 'silhueta recuperada; mapa regional pendente'
        if doador is not None:status='mapa equivalente por imagem idêntica'
        resultados.append(dict(cena=cena,arte=arte,status=status,
            mapaConferido=mapa_ok,luzes=len(mapa.get('luzes') or []),fumaca=mapa.get('fumaca') or [],
            delta_alpha=float(np.mean(alpha!=np.asarray(Image.open(pasta/'frente.png').convert('RGBA'))[:,:,3]))))
        im=bg.convert('RGBA');im.putalpha(Image.fromarray(alpha));comp=Image.new('RGBA',im.size,'#999999');comp.alpha_composite(im)
        d=ImageDraw.Draw(comp)
        if mapa_ok:
            for l in mapa.get('luzes') or []:
                x,y,lw,lh=l.get('vidro',[l[k] for k in ('x','y','w','h')]);d.rectangle((x,y,x+lw,y+lh),outline='yellow',width=2)
            for f in mapa.get('fumaca') or []:
                x=f['x']+f['w']/2;y=f['y']+f.get('h',0)/2;d.ellipse((x-4,y-4,x+4,y+4),fill='red')
        comp.thumbnail((225,285));tile=Image.new('RGB',(240,330),'white');tile.paste(comp,((240-comp.width)//2,38));d=ImageDraw.Draw(tile)
        d.text((3,3),cena+'/'+arte,fill='black');d.text((3,19),'mapa: '+('individual/base válida' if mapa_ok else 'adaptação pendente'),fill='black');tiles.append(tile)
    evidencia.mkdir(parents=True,exist_ok=True)
    for off in range(0,len(tiles),20):
        sheet=Image.new('RGB',(1200,1320),'white')
        for i,t in enumerate(tiles[off:off+20]):sheet.paste(t,((i%5)*240,(i//5)*330))
        prefixo='foco' if cenas else 'ajustes'
        sheet.save(evidencia/f'{prefixo}-{off//20+1:02}.jpg')
    resumo={'cenarios':audit['resumo']['cenarios'],'artes':len(resultados),'mapas_regionais_pendentes':sum(not r['mapaConferido'] for r in resultados)}
    (evidencia/'ajustes.json').write_text(json.dumps(dict(resumo=resumo,artes=resultados),ensure_ascii=False,indent=2)+'\n',encoding='utf-8')
    print(json.dumps(resumo,ensure_ascii=False))


if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__)
    for n in ('fontes','cache','auditoria','saida','evidencia'):p.add_argument('--'+n,type=Path,required=True)
    p.add_argument('--cenas',nargs='+')
    a=p.parse_args();gerar(a.fontes,a.cache,a.auditoria,a.saida,a.evidencia,a.cenas)
