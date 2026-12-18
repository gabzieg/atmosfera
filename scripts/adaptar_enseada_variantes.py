"""Adapta o mapa recebido de Enseada/Pixel às três composições canônicas.

Pontos medidos nas imagens, em meia resolução (543x724). A triangulação
transfere regiões/profundidade; céu e vidros são conferidos por arte.
Não altera PSD, fundos, packs, manifesto ou dados instalados.
"""
import argparse
import hashlib
import io
import json
import zipfile
from pathlib import Path

import cv2
import numpy as np
from PIL import Image, ImageDraw
from scipy import ndimage as ndi
from scipy.spatial import Delaunay

ROOT = Path(__file__).resolve().parents[1]
PSD_SHA = '76fc5707bfdccb2933258203ef08f342787d5fa72106031cf3d5867e8ec81d18'
PIXEL_SHA = 'd11edf61d74105e46864a4fc188c88605264d86c691236659b3f949c4254a630'
ARTES = ('aqua', 'ukiyoe', 'vangogh')

# nome, Pixel, Aquarela, Ukiyo-e, Van Gogh. Pontos distintos para os vários
# planos: não há uma única escala/deslocamento aplicada à cena inteira.
PONTOS = [
    ('canto-se', (0, 0), (0, 0), (0, 0), (0, 0)),
    ('topo', (271, 0), (271, 0), (271, 0), (271, 0)),
    ('canto-sd', (542.5, 0), (542.5, 0), (542.5, 0), (542.5, 0)),
    ('montanha-esquerda', (0, 187), (0, 175), (0, 183), (0, 166)),
    ('pico-principal', (150, 165), (150, 145), (150, 153), (150, 138)),
    ('vale-central', (256, 189), (253, 177), (252, 183), (253, 172)),
    ('pico-distante', (319, 176), (315, 157), (318, 166), (315, 157)),
    ('vale-direito', (453, 194), (450, 178), (455, 186), (457, 178)),
    ('montanha-direita', (542.5, 175), (542.5, 158), (542.5, 171), (542.5, 158)),
    ('horizonte-esquerda', (0, 287), (0, 275), (0, 301), (0, 281)),
    ('copa', (287, 212), (285, 193), (281, 208), (285, 194)),
    ('copa-esquerda', (257, 242), (255, 226), (249, 246), (253, 233)),
    ('copa-direita', (317, 243), (320, 230), (331, 252), (325, 231)),
    ('tronco', (286, 272), (286, 261), (280, 284), (284, 271)),
    ('ilha-esquerda', (205, 299), (201, 288), (192, 319), (204, 296)),
    ('ilha-direita', (355, 301), (355, 290), (369, 319), (358, 298)),
    ('horizonte-direita', (542.5, 287), (542.5, 274), (542.5, 301), (542.5, 281)),
    ('margem-media-esquerda', (0, 390), (0, 370), (0, 405), (0, 382)),
    ('poste-lanterna-topo', (405, 353), (408, 337), (412, 365), (408, 349)),
    ('lanterna-topo', (381, 365), (383, 346), (386, 379), (382, 361)),
    ('lanterna-base', (381, 416), (384, 397), (386, 430), (383, 413)),
    ('poste-traseiro-topo', (278, 423), (280, 402), (283, 433), (279, 421)),
    ('deque-fundo-esquerda', (278, 443), (280, 423), (284, 451), (280, 441)),
    ('deque-fundo-direita', (414, 440), (416, 419), (422, 449), (416, 437)),
    ('deque-lateral-direita', (542.5, 475), (542.5, 453), (542.5, 486), (542.5, 473)),
    ('barco-proa', (129, 455), (130, 434), (135, 465), (130, 451)),
    ('barco-costado-esquerdo', (124, 495), (125, 473), (130, 506), (126, 490)),
    ('barco-banco-frente', (160, 479), (162, 458), (166, 489), (161, 475)),
    ('barco-banco-meio', (191, 505), (191, 482), (195, 514), (190, 500)),
    ('barco-ponta-direita', (289, 552), (288, 529), (294, 561), (291, 550)),
    ('barco-fundo', (216, 582), (217, 558), (220, 591), (217, 580)),
    ('remo-esquerdo-ponta', (188, 532), (194, 510), (197, 543), (195, 530)),
    ('remo-direito-ponta', (217, 535), (220, 514), (227, 552), (222, 534)),
    ('banco-traseiro', (249, 529), (249, 507), (253, 539), (250, 526)),
    ('poste-central-topo', (318, 470), (324, 455), (323, 480), (321, 468)),
    ('poste-central-base', (318, 592), (325, 573), (325, 600), (322, 590)),
    ('deque-canto-frente', (360, 580), (363, 563), (363, 590), (361, 578)),
    ('poste-frente-topo', (395, 589), (416, 573), (400, 599), (398, 580)),
    ('deque-frente-direita', (542.5, 647), (542.5, 638), (542.5, 632), (542.5, 645)),
    ('rochas-esquerda', (180, 723.5), (130, 723.5), (190, 723.5), (157, 723.5)),
    ('rochas-meio', (316, 661), (309, 657), (321, 663), (311, 658)),
    ('rochas-frente', (390, 649), (397, 648), (393, 649), (392, 644)),
    ('lateral-esquerda', (0, 570), (0, 548), (0, 583), (0, 566)),
    ('lateral-direita', (542.5, 570), (542.5, 553), (542.5, 581), (542.5, 568)),
    ('canto-ie', (0, 723.5), (0, 723.5), (0, 723.5), (0, 723.5)),
    ('base', (380, 723.5), (380, 723.5), (380, 723.5), (380, 723.5)),
    ('canto-id', (542.5, 723.5), (542.5, 723.5), (542.5, 723.5), (542.5, 723.5)),
]

# Contorno do céu medido independentemente em cada arte; o recorte publicado
# cortava montanhas/árvores e não é usado como verdade geométrica.
CEU = {
    'aqua': [(0,174),(20,172),(40,164),(60,162),(80,158),(100,153),(120,150),(140,147),
             (152,145),(170,149),(190,153),(210,160),(230,170),(253,177),(276,165),
             (300,161),(315,157),(335,162),(354,165),(373,165),(390,171),(410,166),
             (430,171),(450,178),(470,170),(490,167),(510,162),(530,159),(542.5,158)],
    'ukiyoe': [(0,183),(20,180),(40,176),(60,173),(80,169),(100,163),(120,157),(140,154),
               (150,153),(170,158),(190,165),(210,171),(230,177),(252,183),(274,176),
               (295,169),(318,166),(338,170),(359,175),(379,179),(398,174),(418,179),
               (438,182),(455,186),(470,186),(475,184),(495,179),(515,175),(535,172),(542.5,171)],
    'vangogh': [(0,166),(20,162),(40,157),(60,151),(80,147),(100,143),(120,141),(140,139),
                (150,138),(170,143),(190,150),(210,157),(230,164),(253,172),(275,163),
                (295,159),(315,157),(335,161),(355,165),(375,166),(395,170),(412,168),
                (433,173),(457,178),(476,171),(497,169),(516,162),(535,159),(542.5,158)],
}

# Caixas conservadoras dentro de cada vidro (excluem montantes e moldura).
VIDROS = {
    'aqua': [(751,747,12,31), (773,750,9,29)],
    'ukiyoe': [(755,813,11,29), (777,816,11,27)],
    'vangogh': [(750,780,12,30), (768,781,11,28)],
}


def remapeamento(base, alvo, tamanho):
    """Mapa inverso por triângulo, recusando dobras ou áreas sem cobertura."""
    w, h = tamanho
    mx = np.full((h,w), -1, np.float32); my = mx.copy()
    triangles = Delaunay(base).simplices
    for indices in triangles:
        src = base[indices].astype(np.float32); dst = alvo[indices].astype(np.float32)
        def area(p):
            a, b = p[1]-p[0], p[2]-p[0]
            return a[0]*b[1]-a[1]*b[0]
        assert area(src)*area(dst)>0, 'Pontos dobram a composição; revisar correspondências'
        x0,y0 = np.floor(dst.min(axis=0)).astype(int)
        x1,y1 = np.ceil(dst.max(axis=0)).astype(int)+1
        x0,y0=max(x0,0),max(y0,0); x1,y1=min(x1,w),min(y1,h)
        yy,xx=np.mgrid[y0:y1,x0:x1].astype(np.float32)
        m=cv2.getAffineTransform(dst,src)
        mascara=np.zeros(xx.shape,np.uint8)
        cv2.fillConvexPoly(mascara,np.rint(dst-[x0,y0]).astype(np.int32),255)
        usar=mascara>0
        mx[y0:y1,x0:x1][usar]=(xx*m[0,0]+yy*m[0,1]+m[0,2])[usar]
        my[y0:y1,x0:x1][usar]=(xx*m[1,0]+yy*m[1,1]+m[1,2])[usar]
    assert np.all(mx>=-.01) and np.all(my>=-.01), 'Remapeamento incompleto'
    return np.maximum(mx,0),np.maximum(my,0)


def silhueta(rgb, arte):
    h,w=rgb.shape[:2]; guia=np.array(CEU[arte])*2
    linha=np.interp(np.arange(w),guia[:,0],guia[:,1])
    yy=np.arange(h)[:,None]
    # GrabCut só pode refinar uma faixa estreita de 12 px em torno do contorno
    # medido; fora dela céu e montanha são sementes definitivas.
    gc=np.where(yy<linha-12,cv2.GC_BGD,np.where(yy>linha+12,cv2.GC_FGD,
        np.where(yy<linha,cv2.GC_PR_BGD,cv2.GC_PR_FGD))).astype(np.uint8)
    cv2.setRNGSeed(170021)
    cv2.grabCut(rgb,gc,None,np.zeros((1,65),np.float64),np.zeros((1,65),np.float64),4,cv2.GC_INIT_WITH_MASK)
    fg=(gc==cv2.GC_FGD)|(gc==cv2.GC_PR_FGD)
    borda=ndi.median_filter(fg.argmax(axis=0),size=3)
    return np.where(yy>=borda,255,0).astype(np.uint8)


def faixas(agua):
    segura=ndi.binary_erosion(agua,iterations=3)
    bordas=np.diff(np.pad(segura.astype('int8'),((0,0),(1,1))),axis=1)
    ys,xs=np.where(bordas==1);yf,xf=np.where(bordas==-1)
    assert np.array_equal(ys,yf)
    return [[int(y),int(x),int(f-1)] for y,x,f in zip(ys,xs,xf) if f-x>=12]


def gerar(cache, saida, evidencia):
    indice=json.loads((ROOT/'android-app/app/src/main/assets/atmosfera/catalogo/manifest.json').read_text(encoding='utf-8'))
    ref=ROOT/'android-app/app/src/main/assets/atmosfera/ajustes_artes/enseada__pixel'
    meta_base=json.loads((ref/'ajuste.json').read_text(encoding='utf-8'))
    assert meta_base['sha256PSD']==PSD_SHA and meta_base['sha256Pack']==PIXEL_SHA
    zonas_base=np.array(Image.open(ref/'zonas.png').convert('RGBA'))
    prof_base=np.array(Image.open(ref/'profundidade.png').convert('RGBA'))
    assert zonas_base.shape==prof_base.shape==(1448,1086,4)
    # O traço branco de 1 px que delimita o céu no PSD não é uma montanha
    # próxima. Nas cópias adaptadas, recebe a distância da montanha adjacente.
    yy=np.arange(1448)[:,None]
    contorno=(prof_base[:,:,3]>0)&(prof_base[:,:,0]>230)&(yy<500)
    longe=(prof_base[:,:,3]>0)&(prof_base[:,:,0]<180)&(yy<550)
    _,perto=ndi.distance_transform_edt(~longe,return_indices=True)
    prof_base[contorno]=prof_base[perto[0][contorno],perto[1][contorno]]
    pontos=np.array([p[1:] for p in PONTOS],np.float32)*2
    evidencia.mkdir(parents=True,exist_ok=True)
    resumo=[];contato=Image.new('RGB',(543*3,724*3),'#eeeeee');draw=ImageDraw.Draw(contato)
    for i,arte in enumerate(ARTES):
        sha=indice['cenas']['enseada']['artes'][arte]['pack']['sha256']
        pack=(cache/(sha+'.zip')).read_bytes()
        assert hashlib.sha256(pack).hexdigest()==sha, f'Pack incorreto: {arte}'
        with zipfile.ZipFile(io.BytesIO(pack)) as z:
            bg=Image.open(io.BytesIO(z.read('fundo.webp'))).convert('RGB')
        assert bg.size==(1086,1448)
        rgb=np.array(bg);w,h=bg.size
        mx,my=remapeamento(pontos[:,0],pontos[:,i+1],bg.size)
        zonas=cv2.remap(zonas_base,mx,my,cv2.INTER_NEAREST,borderMode=cv2.BORDER_REPLICATE)
        prof=cv2.remap(prof_base,mx,my,cv2.INTER_NEAREST,borderMode=cv2.BORDER_REPLICATE)
        alpha=silhueta(rgb,arte)
        zonas[alpha==0]=0
        # Recompõe apenas os pixels da borda de montanha que o recorte específico
        # ganhou; usa o vizinho transferido mais próximo, sem gradiente inventado.
        validos=(prof[:,:,3]>0)&(alpha>0)
        faltam=(prof[:,:,3]==0)&(alpha>0)
        _,indices=ndi.distance_transform_edt(~validos,return_indices=True)
        prof[faltam]=prof[indices[0][faltam],indices[1][faltam]]
        prof[:,:,3]=alpha;prof[alpha==0]=0
        agua=(zonas[:,:,0]==237)&(zonas[:,:,1]==28)&(zonas[:,:,3]==255)
        luzes=[dict(x=x,y=y,w=lw,h=lh,vidro=[x,y,lw,lh],tipo='parcial') for x,y,lw,lh in VIDROS[arte]]
        meta={'sha256Pack':sha,'dimensoes':[w,h],'dimensoesCena':[w,h],
              'mapaConferido':True,'apagarVidrosDuranteDia':False,
              'origem':'Adaptação local de pixel21.psd; regiões/profundidade por correspondências e céu/vidros próprios; não é PSD independente',
              'referencia':{'cena':'enseada','arte':'pixel','sha256PSD':PSD_SHA,'sha256Pack':PIXEL_SHA},
              'sha256MapasReferencia':{n:hashlib.sha256((ref/(n+'.png')).read_bytes()).hexdigest()
                                      for n in ('zonas','profundidade')},
              'registro':'triangulação de 47 pontos por arte, sem dobras; céu refinado em faixa medida e dois vidros locais',
              'luzes':luzes,'fumaca':[],'mar':faixas(agua)}
        assert len(PONTOS)==47
        destino=saida/('enseada__'+arte);destino.mkdir(parents=True,exist_ok=True)
        for nome,im in [('silhueta',alpha),('zonas',zonas),('profundidade',prof),('distancia_clima',prof)]:
            Image.fromarray(im).save(destino/(nome+'.png'))
        (destino/'ajuste.json').write_text(json.dumps(meta,ensure_ascii=False,separators=(',',':'))+'\n',encoding='utf-8')
        cut=bg.convert('RGBA');cut.putalpha(Image.fromarray(alpha));cinza=Image.new('RGBA',bg.size,'#e837b0');cinza.alpha_composite(cut)
        overlay=bg.convert('RGBA');z=Image.fromarray(zonas);z.putalpha(z.getchannel('A').point(lambda a:round(a*.55)));overlay.alpha_composite(z)
        d=ImageDraw.Draw(overlay)
        for x,y,lw,lh in VIDROS[arte]:d.rectangle((x,y,x+lw-1,y+lh-1),outline='#00ffff',width=2)
        for row,im in enumerate([cinza.convert('RGB'),overlay.convert('RGB'),Image.fromarray(prof).convert('RGB')]):
            contato.paste(im.resize((543,724)),(i*543,row*724))
        draw.text((i*543+5,5),arte,fill='black',stroke_width=1,stroke_fill='white')
        overlay.convert('RGB').save(evidencia/(arte+'-regioes.jpg'),quality=92)
        cinza.convert('RGB').save(evidencia/(arte+'-recorte.jpg'),quality=92)
        resumo.append({'arte':arte,'sha256Pack':sha,'dimensoes':[w,h],'pontos':len(PONTOS),
                       'faixas_agua':len(meta['mar']),'luzes':luzes,'pixels_borda_recompostos':int(faltam.sum()),
                       'aceite_visual_Android':'pendente; conferência estática separada'})
    contato.save(evidencia/'contato-variantes.jpg',quality=90)
    (evidencia/'adaptacao.json').write_text(json.dumps({'referenciaPSD':PSD_SHA,'pontos_meia_resolucao':PONTOS,
        'guias_ceu_meia_resolucao':CEU,'artes':resumo},ensure_ascii=False,indent=2)+'\n',encoding='utf-8')
    print(json.dumps(resumo,ensure_ascii=False))


if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__)
    for n in ('cache','saida','evidencia'):p.add_argument('--'+n,type=Path,required=True)
    a=p.parse_args();gerar(a.cache,a.saida,a.evidencia)
