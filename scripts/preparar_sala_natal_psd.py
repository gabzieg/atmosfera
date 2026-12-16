"""Lê a demarcação PSD da Sala de Natal Pixel; não modifica o PSD nem publica packs."""
import argparse,hashlib,io,json,zipfile
from pathlib import Path
import cv2
import numpy as np
from PIL import Image,ImageDraw
from psd_tools import PSDImage
ROOT=Path(__file__).resolve().parents[1]

def gerar(arquivo,cache,saida):
    psd=PSDImage.open(arquivo);assert psd.size==(1086,1448) and len(psd)==4
    m=json.loads((ROOT/'android-app/app/src/main/assets/atmosfera/catalogo/manifest.json').read_text(encoding='utf-8'))
    sha=m['cenas']['natalsala']['artes']['pixel']['pack']['sha256'];dados=(cache/(sha+'.zip')).read_bytes();assert hashlib.sha256(dados).hexdigest()==sha
    with zipfile.ZipFile(io.BytesIO(dados)) as z:bg=np.array(Image.open(io.BytesIO(z.read('fundo.webp'))).convert('RGB'))
    fonte=np.array(psd[0].composite().convert('RGB'));assert fonte.shape==bg.shape and np.abs(fonte.astype(float)-bg).mean()<7
    def camada(i):
        a=np.zeros((1448,1086,4),dtype='uint8');l=psd[i];im=np.array(l.composite().convert('RGBA'));x0,y0,x1,y1=l.bbox;a[y0:y1,x0:x1]=im;return a
    janela=camada(1)[:,:,3]>128;exterior=camada(2);ceu=camada(3)[:,:,3]>128
    objetos=(exterior[:,:,3]>128)&janela
    alpha=np.full(janela.shape,255,dtype='uint8');alpha[janela]=0;alpha[objetos]=255
    prof=np.zeros_like(exterior);prof[:,:,3]=255;prof[:,:,:3]=255;prof[janela]=0
    for i in range(3):prof[:,:,i][objetos]=exterior[:,:,i][objetos]
    prof[:,:,3][objetos]=255
    vidro=np.zeros_like(exterior);vidro[:,:,:3]=255;vidro[:,:,3]=janela.astype('uint8')*255
    zonas=np.zeros_like(exterior)
    # Ponteiros pintados e pêndulo originais: restauro só dentro de suas regiões.
    mask=np.zeros(janela.shape,dtype='uint8')
    yy,xx=np.indices(janela.shape)
    tinta=np.zeros(janela.shape,dtype='uint8')
    tinta[115:174,232:276]=(fonte[115:174,232:276].max(axis=2)<140).astype('uint8')
    _,labels,_,_=cv2.connectedComponentsWithStats(tinta,8)
    ids=set(np.unique(labels[143:153,247:258]))-{0}
    assert ids, 'Ponteiros não localizados; não apagar o mostrador'
    ponteiros=np.isin(labels,list(ids)).astype('uint8')
    originais=np.dstack((bg,ponteiros*255))[115:174,232:276]
    mask[cv2.dilate(ponteiros,np.ones((3,3),dtype='uint8'))>0]=255
    pend=((abs(xx-245)<=3)&(yy>=212)&(yy<=248))|(((xx-245)/15)**2+((yy-259)/20)**2<=1)
    sprite=np.dstack((fonte,np.where(pend,255,0).astype('uint8')))[208:282,225:267]
    mask[cv2.dilate(pend.astype('uint8'),np.ones((5,5),dtype='uint8'))>0]=255
    restaurado=cv2.inpaint(bg,mask,4,cv2.INPAINT_TELEA)
    # Toras recortadas da própria arte, recolocadas à frente das chamas.
    rgb=fonte[731:802,138:289];rr,gg,bb=(rgb[:,:,i].astype(float) for i in range(3))
    madeira=(rr>gg*1.12)&(gg>bb*1.12)&(gg>43)
    toras=np.dstack((rgb,np.where(madeira,255,0).astype('uint8')))
    faixas=[]
    for y in range(1448):
        xs=np.flatnonzero(janela[y])
        for seg in np.split(xs,np.where(np.diff(xs)>1)[0]+1):
            if len(seg):faixas.append([y,int(seg[0]),int(seg[-1])])
    pontos=[(552,312,9),(661,303,10),(518,418,8),(621,474,11),(725,508,10),(749,601,9),(794,681,8),(752,739,11),(574,664,9),(636,366,10),(527,538,9),(700,706,10),(580,360,12),(693,585,10),(490,513,9),(610,278,8),(564,454,8),(660,411,8),(594,590,8),(722,615,8)]
    brilhos=[]
    for x,y,r in pontos:
        patch=fonte[y-3:y+4,x-3:x+4];cor=np.percentile(patch.reshape(-1,3),75,axis=0).astype(int).tolist();brilhos.append({'x':x,'y':y,'r':r,'cor':cor})
    meta={'sha256Pack':sha,'dimensoes':[1086,1448],'dimensoesCena':[1086,1448],'mapaConferido':True,'apagarVidrosDuranteDia':False,'origem':'Demarcação pixel20.psd fornecida por Rafael; camada marrom governa janela e guirlanda','sha256PSD':hashlib.sha256(arquivo.read_bytes()).hexdigest(),'chuva':faixas,'luzes':[],'fumaca':[],
        'dimensoesSprites':{'ponteiros.png':[44,59],'pendulo.png':[42,74],'toras.png':[151,71]},'salaNatal':{'brilhos':brilhos,'velas':[[100,264],[140,289]],'cafes':[[591,977],[869,982]],'ponteiros':[232,115],'relogio':[253,148,22,40],'pendulo':[225,208,245,211],'toras':[138,731],'lareira':[137,620,327,803]}}
    saida.mkdir(parents=True,exist_ok=True)
    for nome,arr in [('fundo',restaurado),('silhueta',alpha),('profundidade',prof),('distancia_clima',prof),('vidro',vidro),('zonas',zonas),('pendulo',sprite),('toras',toras),('ponteiros',originais)]:Image.fromarray(arr).save(saida/(nome+'.png'))
    (saida/'ajuste.json').write_text(json.dumps(meta,ensure_ascii=False,separators=(',',':'))+'\n',encoding='utf-8')
    print(json.dumps({'sha256PSD':meta['sha256PSD'],'sha256Pack':sha,'janela_pixels':int(janela.sum()),'objetos_externos_pixels':int(objetos.sum()),'ceu_pixels':int(ceu.sum()),'brilhos':len(brilhos)},ensure_ascii=False))
if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__)
    for n in ('psd','cache','saida'):p.add_argument('--'+n,type=Path,required=True)
    a=p.parse_args();gerar(a.psd,a.cache,a.saida)
