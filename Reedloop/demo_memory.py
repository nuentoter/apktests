from pathlib import Path
import os,base64
from playwright.sync_api import sync_playwright
with sync_playwright() as pw:
 b=pw.chromium.launch(executable_path=os.getenv('CHROME'),args=['--no-sandbox','--autoplay-policy=no-user-gesture-required'])
 out=Path(os.getenv('DEMO_DIR','.'))
 p=b.new_page()
 p.goto(Path('assets/index.html').resolve().as_uri())
 p.evaluate("""async()=>{const lines=[
 [0,0,670,47,270,125,440,160,220,250,570,500,630,750,400,1000,680],
 [1,0,430,245,660,500,360,750,440,1000,570],
 [2,0,660,280,410,500,630,1000,490],
 [4,0,670,300,640,550,350,1000,610],
 [6,0,590,280,480,510,555,1000,550],
 [10,0,580,260,610,500,520,1000,630],
 [8,0,485,500,520,1000,410]].map(([c,...p])=>({c,w:16,p}));
 doc={...blank(),genre:4,seed:4210,radio:true,synth:true,lines,levels:[110,110,63,65,63,63,64,70,39,42,72]};update();await unlock()}""")
 p.click('#radioBtn')
 with p.expect_download(timeout=4000) as d:p.click('#saveScene')
 d.value.save_as(out/'Reedloop-Vibe-3.7-OBS.html')
 p.click('#done')
 import subprocess
 raw=bytearray()
 for turn in range(5):
    result=p.evaluate("""async turn=>{
     const sr=32000;audio=new OfflineAudioContext(2,sr*6,sr);bus=audio.createGain();master(bus,audio.createDynamicsCompressor(),audio.destination);marks=[];
     let t=.025; for(let k=0;k<32;k++){radioStep(turn*128+k);schedule(k,t,tickLength(k));t+=tickLength(k)}
     let out=await audio.startRendering(),raw=new Int16Array(2*out.length);
     for(let c=0;c<2;c++){let a=out.getChannelData(c);for(let j=0;j<a.length;j++)raw[2*j+c]=a[j]*32767*Math.min(1,(a.length-j)/4800)}
     let bytes=new Uint8Array(raw.buffer),str='';for(let j=0;j<bytes.length;j+=16384)str+=String.fromCharCode(...bytes.subarray(j,j+16384));
     return [arrangement().focus,marks.reduce((n,m)=>n+m.dots.length,0),btoa(str)]}""",turn)
    print(result[:2]);raw.extend(base64.b64decode(result[2]))
 subprocess.run(['ffmpeg','-y','-loglevel','error','-f','s16le','-ar','32000','-ac','2','-i','pipe:0','-b:a','192k',str(out/'Reedloop-Vibe-3.7-Memory.mp3')],input=raw,check=True)
