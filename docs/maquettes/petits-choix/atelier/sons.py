"""Bruitages à l'essai. B : le calame (bois et papier, sans instrument). C : les cordes de l'oud."""
import sys, wave
import numpy as np
R = 44100
rng = np.random.default_rng(7)
def t(d): return np.arange(int(R*d))/R
def pose(out, s, a, g=1.0):
    # chaque son s'éteint en douceur : coupé net, il ferait un petit clic
    s = s.copy(); k = min(int(R*.09), len(s)//2); s[-k:] *= np.cos(np.linspace(0, np.pi/2, k))**2
    i = int(R*a); n = min(len(s), len(out)-i); out[i:i+n] += g*s[:n]
def biquad(x, f, q, genre):
    from math import sin, cos, pi
    w = 2*pi*f/R; al = sin(w)/(2*q); c = cos(w)
    if genre == 'bp': b = (al, 0, -al)
    elif genre == 'lp': b = ((1-c)/2, 1-c, (1-c)/2)
    else: b = ((1+c)/2, -(1+c), (1+c)/2)
    a0, a1, a2 = 1+al, -2*c, 1-al
    y = np.zeros_like(x); x1=x2=y1=y2=0.0
    b0,b1,b2 = (k/a0 for k in b); a1/=a0; a2/=a0
    for n in range(len(x)):
        v = b0*x[n]+b1*x1+b2*x2-a1*y1-a2*y2
        x2,x1 = x1,x[n]; y2,y1 = y1,v; y[n]=v
    return y
# --- le bois : quelques modes qui s'éteignent vite, et le petit choc du début
def bois(f, d=0.35, chaud=1.0, choc=0.35):
    x = t(d); s = np.zeros_like(x)
    for k, a, tau in ((1, 1.0, .085*chaud), (2.76, .30, .030*chaud), (3.98, .22, .020), (5.4, .12, .012), (9.8, .05, .006)):
        s += a*np.sin(2*np.pi*f*k*x+rng.uniform(0, .4))*np.exp(-x/tau)
    c = rng.normal(size=len(x))*np.exp(-x/.0022)
    c = biquad(c, min(3200, f*4), .8, 'bp')
    c /= np.max(np.abs(c))+1e-9
    s = s/np.max(np.abs(s)) + choc*c
    s[:44] *= np.linspace(0, 1, 44)
    return s
# --- la plume sur le papier : un souffle filtré dont la hauteur suit le geste, avec le grain du papier
def trait(d, f0, f1, grain=.5, attaque=.12, fin=.45):
    n = int(R*d); b = rng.normal(size=n); y = np.zeros(n); bloc = 512
    # filtre passe-bande glissant, par blocs qui se recouvrent
    fen = np.hanning(2*bloc)
    for i in range(0, n-2*bloc, bloc):
        u = i/n; f = f0*(f1/f0)**u
        y[i:i+2*bloc] += np.real(np.fft.irfft(np.fft.rfft(b[i:i+2*bloc]*fen)*filtre(f, 2*bloc)))
    g = np.repeat(rng.uniform(1-grain, 1, n//160+2), 160)[:n]
    g = np.convolve(g, np.ones(90)/90, 'same')
    u = np.linspace(0, 1, n); env = np.minimum(1, u/attaque)*np.minimum(1, (1-u)/fin)**1.4
    y = y*g*env; return y/np.max(np.abs(y))
def filtre(f, N):
    q = np.fft.rfftfreq(N, 1/R); return np.exp(-.5*((np.log(np.maximum(q, 20)/f))/.42)**2)
# --- une corde pincée (Karplus-Strong), en double comme sur l'oud, dans une caisse de bois
def corde(f, d, brillant=.5, tenue=.996, mute=0.0):
    out = np.zeros(int(R*d))
    for det, g in ((1.0, 1.0), (1.0022, .75)):
        P = R/(f*det); N = int(P); fr = P-N
        b = rng.uniform(-1, 1, N); b = np.convolve(np.r_[b, b, b], np.ones(3)/3, 'same')[N:2*N]
        pic = int(N*.18); b = b-np.roll(b, pic)            # le plectre pince près du chevalet
        y = np.zeros(len(out)); y[:N] = b
        s = .5+.5*brillant; k = tenue-mute
        for n in range(N, len(y)):
            a = y[n-N]; c = y[n-N-1] if n > N else 0.0
            dd = y[n-N-2] if n > N+1 else 0.0
            v = (1-fr)*a+fr*c; w = (1-fr)*c+fr*dd
            y[n] = k*(s*v+(1-s)*w)
        out += g*y
    corps = out + .55*biquad(out, 115, 1.6, 'bp') + .5*biquad(out, 230, 2.2, 'bp') + .35*biquad(out, 420, 2.4, 'bp')
    corps = biquad(corps, 5200, .7, 'lp')
    corps[:30] *= np.linspace(0, 1, 30)
    return corps/np.max(np.abs(corps))
def salle(s, g=.10, d=.16):
    # une petite pièce : quelques échos très courts, pour que le son ne soit pas sec
    n = int(R*d); r = np.random.default_rng(3).normal(size=n)*np.exp(-np.arange(n)/(R*d/5)); r = biquad(r, 3500, .7, 'lp'); r[:int(R*.004)] = 0
    r /= np.sqrt(np.sum(r**2)); m = np.convolve(s, r)[:len(s)]
    return s + g*m
def fini(s, pic, fondu=.03):
    s = salle(s)
    s = s-np.mean(s); s = s/np.max(np.abs(s))*pic; k = int(R*fondu); s[-k:] *= np.linspace(1, 0, k); return s
def ecrire(nom, s):
    with wave.open(nom, 'wb') as w:
        w.setnchannels(1); w.setsampwidth(2); w.setframerate(R); w.writeframes((np.clip(s, -1, 1)*32767).astype('<i2').tobytes())
def lot_b():
    # Juste : le geste de la coche (un trait court, un trait long qui monte), posé sur deux coups de bois clairs.
    o = np.zeros(int(R*.62)); pose(o, bois(784, .3), 0, .8); pose(o, bois(1175, .42, 1.25), .105, 1); pose(o, trait(.085, 2600, 2000), .0, .10); pose(o, trait(.26, 2100, 4600), .105, .16); ecrire('b_juste.wav', fini(o, .62))
    # Faux : deux coups de bois sourds qui descendent, sans rien de sec.
    o = np.zeros(int(R*.55)); pose(o, bois(262, .3, .75, .12), 0, .9); pose(o, bois(196, .4, .95, .10), .15, 1); ecrire('b_faux.wav', fini(o, .56))
    # Paire trouvée : un seul petit coup.
    o = np.zeros(int(R*.22)); pose(o, bois(988, .22, .8), 0, 1); ecrire('b_paire.wav', fini(o, .45))
    # Fin de leçon : trois traits de plume, puis le sceau posé sur la page.
    o = np.zeros(int(R*1.75))
    for i, (f, a) in enumerate(((587, 0), (784, .13), (988, .26), (1175, .39))): pose(o, bois(f, .4, 1.15), a, .62+.06*i)
    pose(o, trait(.42, 1700, 4200), .33, .16); pose(o, trait(.20, 3800, 2200), .74, .08)
    pose(o, bois(196, .6, 1.8, .5), .98, 1.0); pose(o, bois(392, .5, 1.6, .2), .98, .55); pose(o, bois(784, .6, 2.2, .1), .985, .5); pose(o, bois(1175, .7, 2.4, .05), .99, .42)
    ecrire('b_fin.wav', fini(o, .62, .08))
def lot_c():
    D3, G3, A3, C4, D4, G4 = 146.83, 196.0, 220.0, 261.63, 293.66, 392.0
    o = np.zeros(int(R*.85)); pose(o, corde(G3, .5), 0, .8); pose(o, corde(D4, .8), .12, 1); ecrire('c_juste.wav', fini(o, .62, .12))
    o = np.zeros(int(R*.6)); pose(o, corde(A3*.5*1.06, .4, .15, .985), 0, .9); pose(o, corde(98.0, .5, .1, .985), .16, 1); ecrire('c_faux.wav', fini(o, .56, .1))
    o = np.zeros(int(R*.3)); pose(o, corde(G4, .3, .5, .99), 0, 1); ecrire('c_paire.wav', fini(o, .45, .08))
    # Mode rast sur do : do ré mi(demi-bémol) fa sol, puis l'accord ouvert.
    E = 261.63*2**(3.5/12)
    o = np.zeros(int(R*2.1))
    for i, f in enumerate((130.81, 146.83, E/2, 174.61, 196.0)): pose(o, corde(f*1.0, .6), i*.115, .62+.05*i)
    for i, f in enumerate((130.81, 196.0, 261.63, 392.0)): pose(o, corde(f, 1.4), .66+i*.022, .8)
    ecrire('c_fin.wav', fini(o, .62, .35))
if __name__ == '__main__':
    lot_b(); lot_c()
