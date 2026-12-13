"""Original mono noise effects. Run from repository root."""
from pathlib import Path
import numpy as np
import soundfile as sf

out=Path('src/main/resources/assets/phongloixi/sounds')
out.mkdir(parents=True,exist_ok=True)
rng=np.random.default_rng(583217)
rate=44100
def band(lo,hi):
    freq=np.fft.rfftfreq(len(t),1/rate)
    shape=1/np.sqrt(1+(lo/(freq+1))**6+(freq/hi)**6)
    y=np.fft.irfft(np.fft.rfft(rng.normal(size=len(t)))*shape,n=len(t))
    return y/y.std()

def decay(at,rel,attack=.003):
    x=np.maximum(0,t-at)
    return np.exp(-x/rel)*(1-np.exp(-x/attack))

def sparks(count):
    y=np.zeros_like(t)
    for at in rng.uniform(0,t[-1]*.77,count):
        y+=decay(at,rng.uniform(.002,.017),.0004)*rng.uniform(.1,1)
    return band(2400,10500)*y

for name,seconds in dict(deploy=.85,retract=.73,hum=2.6,wind=.83,blink=.65,shot=.52,
                         impact=1.33,thunder=3.45,debris=.32,charge=1.48).items():
    t=np.arange(round(rate*seconds))/rate
    u=t/seconds
    air=band(220,1900)
    bass=band(32,140)
    if name in ('deploy','retract'):
        f=u if name=='deploy' else 1-u
        y=band(70,500)*np.exp(-((f-.34)/.22)**2)+.4*air*np.exp(-((f-.52)/.21)**2)
        for k in range(7):
            y+=band(700,5500)*.22*decay(.04+k*.044,.065)
        y+=.44*sparks(31)+bass*decay(.24,.18)
    elif name=='hum':
        y=(band(68,117)+.18*band(290,355)+.23*sparks(110))*(.65+.16*band(1,4))*np.sin(np.pi*u)**.45
    elif name=='wind':
        y=(.88*band(42,310)+.24*air+.12*sparks(18))*np.sin(np.pi*u)**.55
    elif name=='charge':
        y=(bass+air*u+sparks(140))*u**1.6
    elif name=='debris':
        y=(air+band(70,410))*decay(0,.072)+sparks(21)
    else:
        at=dict(blink=.175,shot=.043,impact=.025,thunder=.118)[name]
        y=.55*air*np.exp(-((t-at)/at)**2)+band(430,8300)*decay(at,.047,.0003)
        y+=1.5*bass*decay(at+.024,.17*seconds)+.33*sparks(int(20*seconds))
        if name in ('thunder','impact'):
            for offset in rng.uniform(.02,seconds*.54,18):
                y+=(band(28,180)+.13*air)*decay(offset,.14*seconds,.014)*.27*(1-offset/seconds)
        if name=='blink':
            y+=band(1100,6200)*decay(.211,.045)+.7*band(180,1200)*decay(.27,.055)
    y=np.tanh(y*.56)*np.minimum(1,t*550)*np.minimum(1,(seconds-t)*12)
    sf.write(out/(name+'.ogg'),.71*y/max(abs(y)),rate,format='OGG',subtype='VORBIS')
    data,sr=sf.read(out/(name+'.ogg'))
    assert sr==rate and len(data)==len(t) and .01<np.std(data) and max(abs(data))<1.0
    print(name,len(data),round(max(abs(data)),3),round(np.std(data),3))

