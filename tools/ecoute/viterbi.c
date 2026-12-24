#include <float.h>
#include <string.h>
#include <stdlib.h>
/* ll : T x S (log-vraisemblance par état) ; seq : L états ; opt[s]=1 : l'état s peut être sauté */
static float vit(const float*ll,int T,int S,const int*seq,const unsigned char*opt,int L,int*path){
  float*a=malloc(2*L*sizeof(float)),*b=a+L; unsigned char*bp=path?malloc((size_t)T*L):0; int s,t;
  for(s=0;s<L;s++)a[s]=-FLT_MAX;
  a[0]=ll[seq[0]]; for(s=1;s<L&&opt[s-1];s++)a[s]=ll[seq[s]];
  for(t=1;t<T;t++){ const float*f=ll+(size_t)t*S; float*n=(t&1)?b:a,*p=(t&1)?a:b;
    for(s=0;s<L;s++){ float m=p[s]; int k=0; 
      if(s>0&&p[s-1]>m){m=p[s-1];k=1;}
      if(s>1&&opt[s-1]&&p[s-2]>m){m=p[s-2];k=2;}
      if(s>2&&opt[s-1]&&opt[s-2]&&p[s-3]>m){m=p[s-3];k=3;}
      n[s]=m<=-FLT_MAX/2?-FLT_MAX:m+f[seq[s]]; if(bp)bp[(size_t)t*L+s]=k; } }
  float*e=((T-1)&1)?b:a; int fin=L-1; float best=e[L-1]; for(s=L-2;s>=0&&opt[s+1];s--)if(e[s]>best){best=e[s];fin=s;}
  if(path){ s=fin; for(t=T-1;t>=0;t--){path[t]=s; if(t)s-=bp[(size_t)t*L+s];} free(bp);} 
  free(a); return best; }
/* n phrases ; chaque phrase i a K_i variantes : voff donne le début de chaque variante dans seq/opt, vutt sa phrase */
void lot(const float*ll,int S,const long*foff,const int*seq,const unsigned char*opt,const long*voff,const int*vutt,long nv,float*score,int*path,const long*poff){
  #pragma omp parallel for schedule(dynamic,16)
  for(long v=0;v<nv;v++){ int u=vutt[v]; long f0=foff[u]; int T=(int)(foff[u+1]-f0); int L=(int)(voff[v+1]-voff[v]);
    score[v]=(T<1||L<1)?-FLT_MAX:vit(ll+f0*S,T,S,seq+voff[v],opt+voff[v],L,path?path+poff[v]:0); } }
