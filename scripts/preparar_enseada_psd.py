"""Importa o mapa achatado da Enseada Pixel sem editar PSD ou pacotes publicados.

Legenda histórica: roxo=céu, ciano=pingo sólido, azul=pingo água,
amarelo=luz até meia-noite, cinzas=profundidade (escuro distante).
"""
import argparse,hashlib,io,json,zipfile
from pathlib import Path
import numpy as np
from PIL import Image
from psd_tools import PSDImage
from scipy import ndimage as ndi
ROOT=Path(__file__).resolve().parents[1]


def gerar(arquivo,cache,saida,evidencia):
    origem=arquivo.read_bytes()
    psd=PSDImage.open(io.BytesIO(origem))
    assert psd.size==(1086,1448) and len(psd)==1, 'Conferir estrutura do PSD antes de importar'
    rgb=np.array(psd.composite().convert('RGB'));h,w=rgb.shape[:2]
    indice=json.loads((ROOT/'android-app/app/src/main/assets/atmosfera/catalogo/manifest.json').read_text(encoding='utf-8'))
    sha=indice['cenas']['enseada']['artes']['pixel']['pack']['sha256']
    dados=(cache/(sha+'.zip')).read_bytes();assert hashlib.sha256(dados).hexdigest()==sha
    with zipfile.ZipFile(io.BytesIO(dados)) as z:bg=Image.open(io.BytesIO(z.read('fundo.webp'))).convert('RGB')
    assert bg.size==psd.size, 'Dimensões da arte e marcação precisam coincidir'
    def cor(c):return np.abs(rgb.astype(int)-np.array(c)).sum(axis=2)<64
    ceu=cor((170,0,255));solido=cor((0,255,255));agua=cor((0,0,255));vidros=cor((255,255,0))
    assert ceu.sum()>300000 and solido.sum()>60000 and agua.sum()>200000 and vidros.sum()>500
    assert not np.any(ceu & (solido|agua|vidros))
    alpha=np.where(ceu,0,255).astype('uint8')
    zonas=np.zeros((h,w,4),dtype='uint8')
    zonas[solido]=[255,242,0,255];zonas[agua]=[237,28,36,255]
    # Preserva todos os níveis cinza pintados. As marcas coloridas do primeiro
    # plano substituíram o cinza: ficam no nível próximo (255), sem supor distância perdida.
    cinza=(rgb.max(axis=2).astype(int)-rgb.min(axis=2).astype(int))<=3
    nivel=np.where(cinza,np.rint(rgb.mean(axis=2)),255).astype('uint8')
    prof=np.dstack((nivel,nivel,nivel,alpha));prof[ceu]=0
    labels,n=ndi.label(vidros)
    luzes=[]
    for i,s in enumerate(ndi.find_objects(labels),start=1):
        if s is None or np.count_nonzero(labels[s]==i)<20:continue
        y,x=s
        luzes.append({'x':x.start,'y':y.start,'w':x.stop-x.start,'h':y.stop-y.start,
            'vidro':[x.start,y.start,x.stop-x.start,y.stop-y.start],'tipo':'parcial'})
    assert len(luzes)==2, 'Conferir os dois vidros sem incluir moldura da lanterna'
    # Reflexos só dentro da água marcada, com margem de dois pixels.
    segura=ndi.binary_erosion(agua,iterations=2)
    bordas=np.diff(np.pad(segura.astype('int8'),((0,0),(1,1))),axis=1)
    ys,xs=np.where(bordas==1);yf,xf=np.where(bordas==-1);assert np.array_equal(ys,yf)
    mar=[[int(y),int(x),int(f-1)] for y,x,f in zip(ys,xs,xf) if f-x>=12]
    meta={'sha256Pack':sha,'sha256PSD':hashlib.sha256(origem).hexdigest(),
        'dimensoes':[w,h],'dimensoesCena':[w,h],'mapaConferido':True,'apagarVidrosDuranteDia':False,
        'origem':'pixel21.psd recebido de Rafael; legenda histórica por cor e cinzas; somente Enseada Pixel',
        'luzes':luzes,'fumaca':[],'mar':mar}
    saida.mkdir(parents=True,exist_ok=True)
    for nome,a in [('silhueta',alpha),('zonas',zonas),('profundidade',prof),('distancia_clima',prof)]:Image.fromarray(a).save(saida/(nome+'.png'))
    (saida/'ajuste.json').write_text(json.dumps(meta,ensure_ascii=False,separators=(',',':'))+'\n',encoding='utf-8')
    evidencia.mkdir(parents=True,exist_ok=True)
    frente=bg.convert('RGBA');frente.putalpha(Image.fromarray(alpha))
    contato=Image.new('RGBA',bg.size,'#777b86');contato.alpha_composite(frente);contato.save(evidencia/'recorte-conferencia.png')
    resumo={'arquivoPSD':arquivo.name,'sha256PSD':meta['sha256PSD'],'sha256Pack':sha,'dimensoes':[w,h],
        'camadasPSD':len(psd),'ceu_pixels':int(ceu.sum()),'solido_pixels':int(solido.sum()),'agua_pixels':int(agua.sum()),
        'luzes':luzes,'cores_cinza_distintas':int(len(np.unique(nivel[cinza&~ceu]))),'faixas_agua':len(mar),
        'validacao_alinhamento':'contato estático conferido; PSD contém mapa sem RGB original, não há comparação RGB fonte-pack',
        'variantes_restantes':['aqua','ukiyoe','vangogh'],'aceite_visual_Android':'pendente'}
    (evidencia/'importacao.json').write_text(json.dumps(resumo,ensure_ascii=False,indent=2)+'\n',encoding='utf-8')
    print(json.dumps(resumo,ensure_ascii=False))

if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__)
    for n in ('psd','cache','saida','evidencia'):p.add_argument('--'+n,type=Path,required=True)
    a=p.parse_args();gerar(a.psd,a.cache,a.saida,a.evidencia)
