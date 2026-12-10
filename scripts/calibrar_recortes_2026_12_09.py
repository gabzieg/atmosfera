"""Retoques conservadores dos prints de Cabana/Bruxa; fontes permanecem intactas."""
from pathlib import Path
import argparse,json
import numpy as np
from PIL import Image
from scipy import ndimage as ndi

def calibrar(fontes,ajustes,saida):
    resultado=[]
    for pasta in sorted(ajustes.iterdir()):
        cena,arte=pasta.name.split('__',1)
        if cena not in ('cabana','bruxa') or (cena=='cabana' and arte=='ukiyoe'):continue
        im=Image.open(pasta/'silhueta.png').convert('L');a=np.array(im);antes=a.copy();h,w=a.shape
        bg=np.array(Image.open(pasta/'fundo.png' if (pasta/'fundo.png').exists() else fontes/cena/arte/'fundo.png').convert('RGB')).astype(float)
        if cena=='cabana' and arte in ('clay','doodle'):
            # Céu residual: só cores vistas no céu já recortado, na faixa das copas.
            r,g,b=bg[:,:,0],bg[:,:,1],bg[:,:,2]
            topo=bg[:max(1,int(h*.08))][a[:max(1,int(h*.08))]<16]
            cor=np.median(topo,axis=0)
            proximo=np.linalg.norm(bg-cor,axis=2)<32
            candidato=proximo & (b>=g*.99) & (b>r*1.025)
            candidato[int(h*.43):]=False
            if arte=='doodle':
                candidato |= (bg.min(axis=2)>150)&(b>r*1.03)&(b>=g*.98)&(np.arange(h)[:,None]<h*.42)
            if arte=='clay':
                candidato |= (bg.min(axis=2)>110)&(b>r*1.06)&(g>r*1.03)&(b>g*1.01)&(np.arange(h)[:,None]<h*.38)
            a[candidato]=0
        if cena=='cabana' and arte=='needlefelting':
            r,g,b=bg[:,:,0],bg[:,:,1],bg[:,:,2]
            roi=np.zeros_like(a,dtype=bool);roi[int(h*.36):int(h*.56),int(w*.15):int(w*.66)]=True
            solido=((r>g*1.08)&(r>b*1.10))|((bg.max(axis=2)-bg.min(axis=2)<28)&(bg.mean(axis=2)>70))
            a[roi&solido]=255
        if cena=='bruxa':
            # Pequenos furos fechados dentro do objeto; não cruza a borda da silhueta.
            fechado=ndi.binary_fill_holes(a>=128)&(a<128)
            labels,n=ndi.label(fechado);tam=np.bincount(labels.ravel());ids=np.flatnonzero((tam>0)&(tam<=160));ids=ids[ids!=0]
            a[np.isin(labels,ids)]=255
            # Planos azuis ao longe nos prints: apenas laterais e faixa das colinas.
            prof=pasta/'profundidade.png'
            if prof.exists():
                d=np.array(Image.open(prof).convert('RGBA'))
                r,g,b=bg[:,:,0],bg[:,:,1],bg[:,:,2]
                yy,xx=np.indices(a.shape)
                distante=(b>r*1.15)&(g>r*1.10)&(b>=g*.85)&(a>=128)&(d[:,:,3]>=128)
                distante&=(yy>h*.3)&(yy<h*.78)&((xx<w*.31)|(xx>w*.76))
                d[:,:,:3][distante]=np.minimum(d[:,:,:3][distante],60)
                Image.fromarray(d).save(pasta/'distancia_clima.png')

        Image.fromarray(a).save(pasta/'silhueta.png')
        resultado.append({'arte':pasta.name,'pixels_alterados':int(np.count_nonzero(a!=antes))})
    saida.write_text(json.dumps(resultado,ensure_ascii=False,indent=2)+'\n',encoding='utf-8')

if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__)
    for k in ('fontes','ajustes','saida'):p.add_argument('--'+k,type=Path,required=True)
    a=p.parse_args();calibrar(a.fontes,a.ajustes,a.saida)
