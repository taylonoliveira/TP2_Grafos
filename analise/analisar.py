"""Analise reproduzivel da coleta de 10 repeticoes.
Uso: python analise/analisar.py [pasta_coleta] [pasta_saida]
Por padrao, escreve em build/analise sem alterar a coleta ou o artigo entregues.
"""
from pathlib import Path
import sys, itertools
import numpy as np
import pandas as pd
import matplotlib
matplotlib.use('Agg')
import matplotlib.pyplot as plt
from matplotlib.ticker import FuncFormatter
from matplotlib.patches import Patch

HERE=Path(__file__).resolve().parent
ROOT=HERE.parent
SOURCE=Path(sys.argv[1]).resolve() if len(sys.argv)>1 else ROOT/'resultados/coleta_final'
OUT=Path(sys.argv[2]).resolve() if len(sys.argv)>2 else ROOT/'build/analise'
FIG=OUT/'figuras'; FIG.mkdir(parents=True, exist_ok=True)
times=pd.read_csv(SOURCE/'resultados.csv')
graphs=pd.read_csv(SOURCE/'grafos.csv')
mem=pd.read_csv(SOURCE/'memoria_grafos.csv')
assert len(graphs)==15 and len(times)==600 and len(mem)==150
keys=['vertices','densidade_nominal','densidade_efetiva','algoritmo','representacao']
assert times.groupby(keys).size().eq(10).all() and times.groupby(keys).ngroups==60
assert mem.groupby(['arquivo','representacao']).size().eq(5).all()
assert times.tempo_ns.gt(0).all() and times.bytes_alocados_algoritmo.gt(0).all()
assert mem.memoria_grafo_estimada_bytes.gt(0).all()
assert times.groupby('arquivo').checksum_distancias.nunique().eq(1).all()
assert times.groupby(['arquivo','repeticao']).ordem.nunique().eq(4).all()
assert mem.groupby(['arquivo','representacao']).memoria_grafo_estimada_bytes.nunique().eq(1).all()
times['tempo_ms']=times.tempo_ns/1e6
summary=times.groupby(keys,as_index=False).agg(n=('tempo_ms','size'),media_ms=('tempo_ms','mean'),
    mediana_ms=('tempo_ms','median'),desvio_padrao_ms=('tempo_ms','std'),
    minimo_ms=('tempo_ms','min'),q1_ms=('tempo_ms',lambda x:x.quantile(.25)),
    q3_ms=('tempo_ms',lambda x:x.quantile(.75)),maximo_ms=('tempo_ms','max'),
    media_bytes_alocados=('bytes_alocados_algoritmo','mean'),mediana_bytes_alocados=('bytes_alocados_algoritmo','median'))
summary['cv_pct']=100*summary.desvio_padrao_ms/summary.media_ms
summary.to_csv(OUT/'resumo_tempos.csv',index=False,float_format='%.9f')
memsum=mem.groupby(['vertices','densidade_nominal','densidade_efetiva','representacao'],as_index=False).agg(
    n=('memoria_grafo_estimada_bytes','size'),mediana_bytes=('memoria_grafo_estimada_bytes','median'),
    min_bytes=('memoria_grafo_estimada_bytes','min'),max_bytes=('memoria_grafo_estimada_bytes','max'))
memsum['mediana_MiB']=memsum.mediana_bytes/2**20
memsum.to_csv(OUT/'resumo_memoria.csv',index=False,float_format='%.6f')

# Tests of difference of means, exact integer sums (two-sided).
# A: paired by repetition within a graph; B: independent timing samples (exploratory).
signs=np.array(list(itertools.product([-1,1],repeat=10)),dtype=np.int64)
comb=np.array(list(itertools.combinations(range(20),10)),dtype=np.int64)
def paired(a,b):
    d=np.asarray(b,dtype=np.int64)-np.asarray(a,dtype=np.int64)
    return float(np.mean(np.abs(signs@d)>=abs(d.sum())))
def independent(a,b):
    z=np.concatenate([a,b]).astype(np.int64)
    sums=z[comb].sum(axis=1)
    return float(np.mean(np.abs(2*sums-z.sum())>=abs(int(np.sum(b))-int(np.sum(a)))))
def holm(values):
    p=np.asarray(values); order=np.argsort(p); adjusted=np.empty(len(p))
    adjusted[order]=np.minimum(1,np.maximum.accumulate(p[order]*(len(p)-np.arange(len(p)))))
    return adjusted
def series(n,d,algo,rep):
    return times[(times.vertices==n)&(times.densidade_nominal==d)&(times.algoritmo==algo)&
                 (times.representacao==rep)].sort_values('repeticao').tempo_ns.to_numpy()
A=[]; B=[]
for a in ['Dijkstra','Bellman-Ford']:
    for n in [100,200,500]:
        for d in [.2,.4,.6,.8,1.]:
            la,ma=series(n,d,a,'LA'),series(n,d,a,'MA')
            de=float(graphs.query('vertices==@n and densidade_nominal==@d').densidade_efetiva.iloc[0])
            A.append(dict(algoritmo=a,vertices=n,densidade_nominal=d,densidade_efetiva=de,
                          media_LA_ms=la.mean()/1e6,media_MA_ms=ma.mean()/1e6,
                          diferenca_MA_menos_LA_ms=(ma.mean()-la.mean())/1e6,
                          razao_MA_LA=ma.mean()/la.mean(),
                          reducao_LA_pct=100*(1-la.mean()/ma.mean()),p_exato=paired(la,ma)))
        for rep in ['LA','MA']:
            lo,hi=series(n,.2,a,rep),series(n,1.,a,rep)
            B.append(dict(algoritmo=a,vertices=n,representacao=rep,densidade_nominal_menor=.2,
                          densidade_nominal_maior=1.,media_menor_ms=lo.mean()/1e6,media_maior_ms=hi.mean()/1e6,
                          diferenca_maior_menos_menor_ms=(hi.mean()-lo.mean())/1e6,
                          razao_maior_menor=hi.mean()/lo.mean(),p_exato=independent(lo,hi)))
A=pd.DataFrame(A); B=pd.DataFrame(B)
for df,name in [(A,'hipotese_A'),(B,'hipotese_B')]:
    # A pergunta do enunciado e avaliada separadamente para cada algoritmo.
    # Sensibilidade adicional: ajuste conjunto para os dois algoritmos.
    df['p_holm_conjunto']=holm(df.p_exato)
    df['p_holm']=df.groupby('algoritmo').p_exato.transform(lambda x: holm(x.to_numpy()))
    df['rejeita_H0_alpha_005']=df.p_holm<.05
    df['rejeita_H0_ajuste_conjunto']=df.p_holm_conjunto<.05
    df.to_csv(OUT/(name+'.csv'),index=False,float_format='%.9f')
print('H0 A:',A.rejeita_H0_alpha_005.sum(),'/',len(A))
print('H0 B:',B.rejeita_H0_alpha_005.sum(),'/',len(B))
print(A.groupby('algoritmo').agg(n=('rejeita_H0_alpha_005','sum'),min_razao=('razao_MA_LA','min'),max_razao=('razao_MA_LA','max'),mediana_razao=('razao_MA_LA','median')))
print(B.to_string(index=False))
# Plotting: both representations consistently use teal / purple.
plt.rcParams.update({'font.family':'DejaVu Sans','font.size':10.5,'axes.titlesize':13,
    'axes.labelsize':10.5,'axes.spines.top':False,'axes.spines.right':False,
    'axes.edgecolor':'#aab9c6','xtick.color':'#34475a','ytick.color':'#34475a',
    'text.color':'#172b42','axes.labelcolor':'#34475a','figure.facecolor':'white'})
C={'LA':'#007F82','MA':'#7A4EAB'}; DS=[.2,.4,.6,.8,1.]; NS=[100,200,500]
labels=[f'{d:.1f}'.replace('.',',') for d in DS]
def finish(fig,name):
    fig.savefig(FIG/(name+'.pdf'),bbox_inches='tight',facecolor='white')
    plt.close(fig)
def boxplot(ax,a,n):
    for i,d in enumerate(DS):
        for rep,offset in [('LA',-.18),('MA',.18)]:
            arr=series(n,d,a,rep)/1e6
            b=ax.boxplot(arr,positions=[i+offset],widths=.31,patch_artist=True,
                        showfliers=True,medianprops=dict(color='#101820',linewidth=1.6),
                        boxprops=dict(edgecolor=C[rep],linewidth=1.2),
                        whiskerprops=dict(color=C[rep]),capprops=dict(color=C[rep]),
                        flierprops=dict(marker='o',markersize=3.5,markerfacecolor=C[rep],markeredgecolor=C[rep],alpha=.85))
            b['boxes'][0].set_facecolor(C[rep]);b['boxes'][0].set_alpha(.53)
    ax.set_xticks(range(5),labels);ax.set_title(f'{n} vértices',loc='left',fontweight='bold')
    ax.set_xlabel('Densidade nominal');ax.set_ylabel('Tempo (ms)')
    ax.grid(axis='y',color='#e5eaf0');ax.set_axisbelow(True);ax.set_xlim(-.6,4.6)
    ax.set_ylim(bottom=0)
    ax.yaxis.set_major_formatter(FuncFormatter(lambda x,_:f'{x:g}'.replace('.',',')))
legend=[Patch(facecolor=C[r],edgecolor=C[r],alpha=.65,label=r) for r in C]
fig,axs=plt.subplots(1,3,figsize=(12.5,4.05),layout='constrained')
for ax,n in zip(axs,NS):
    for rep in C:
        t=memsum[(memsum.vertices==n)&(memsum.representacao==rep)].sort_values('densidade_nominal')
        ax.plot(DS,t.mediana_MiB,marker='o',lw=2,color=C[rep],label=rep)
    ax.set_title(f'{n} vértices',loc='left',fontweight='bold');ax.set_xticks(DS,labels)
    ax.set_xlabel('Densidade nominal');ax.set_ylabel('Memória do grafo (MiB)')
    ax.grid(axis='y',color='#e5eaf0');ax.set_ylim(bottom=0)
fig.legend(handles=legend,loc='outside upper center',ncol=2,frameon=False)
finish(fig,'memoria_grafo')
fig,ax=plt.subplots(figsize=(7.8,4.2),layout='constrained')
ax.plot([0,1],[0,1],ls='--',c='#b3bec8',label='Igualdade nominal/efetiva')
for n,c in zip(NS,['#007F82','#7A4EAB','#C15E24']):
    sub=graphs[graphs.vertices==n].sort_values('densidade_nominal')
    ax.plot(sub.densidade_nominal,sub.densidade_efetiva,marker='o',lw=2,color=c,label=f'{n} vértices')
ax.set(xlim=(0,1.03),ylim=(0,1.03),xlabel='Densidade nominal',ylabel='Densidade efetiva')
ax.grid(color='#e5eaf0');ax.legend(frameon=False,loc='upper left')
finish(fig,'densidade_efetiva')
# Allocation: means by size, algorithm, and density, for each representation.
fig,axes=plt.subplots(2,3,figsize=(12.2,6.3),layout='constrained',sharex=True)
for row,a in enumerate(['Dijkstra','Bellman-Ford']):
    for col,n in enumerate(NS):
        ax=axes[row,col]
        for rep in C:
            t=summary[(summary.algoritmo==a)&(summary.vertices==n)&(summary.representacao==rep)].sort_values('densidade_nominal')
            ax.plot(DS,t.media_bytes_alocados/1024,marker='o',lw=2,color=C[rep],label=rep)
        ax.set_title(f'{a} · {n} vértices',loc='left',fontsize=11,fontweight='bold')
        ax.set_xticks(DS,labels);ax.grid(axis='y',color='#e5eaf0');ax.set_ylim(bottom=0)
        ax.set_ylabel('Alocação média (KiB)')
        if row==1:ax.set_xlabel('Densidade nominal')
fig.legend(handles=legend,loc='outside upper center',ncol=2,frameon=False)
finish(fig,'alocacao_algoritmo')

fig,axs=plt.subplots(3,2,figsize=(7.7,8.3),layout='constrained')
for i,n in enumerate(NS):
    for j,a in enumerate(['Dijkstra','Bellman-Ford']):
        boxplot(axs[i,j],a,n)
        axs[i,j].set_title(f'{a} · {n} vértices',loc='left',fontweight='bold',fontsize=11)
        if i<2: axs[i,j].set_xlabel('')
fig.legend(handles=legend,loc='outside upper center',ncol=2,frameon=False)
finish(fig,'boxplots_artigo')

# A tabela usada no artigo, reproduzida a partir do resumo numerico.
summary_tabela=pd.read_csv(OUT/'resumo_tempos.csv')
with (OUT/'tabela_tempos.tex').open('w', encoding='utf-8') as tabela:
    for n in NS:
        for d in DS:
            cells=summary_tabela[(summary_tabela.vertices==n)&(summary_tabela.densidade_nominal==d)]
            de=cells.densidade_efetiva.iloc[0]
            values=[str(n),f'{d:.1f}',f'{de:.4f}']
            for a in ['Dijkstra','Bellman-Ford']:
                for r in ['LA','MA']:
                    mean=cells[(cells.algoritmo==a)&(cells.representacao==r)].media_ms.iloc[0]
                    values.append(f'{mean:.4f}')
            tabela.write(' & '.join(x.replace('.',',') for x in values)+r' \\'+'\n')
    tabela.write(r'\bottomrule'+'\n')
print(f'Arquivos da analise: {OUT}')
