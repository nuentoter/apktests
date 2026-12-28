"""Steelpan solo and three interpretations of one original sketch."""
from pathlib import Path
from playwright.sync_api import sync_playwright
import base64,os,subprocess
raw=bytearray()
with sync_playwright() as pw:
 b=pw.chromium.launch(executable_path=os.getenv('CHROME'),args=['--no-sandbox','--autoplay-policy=no-user-gesture-required'])
 for bank in ('steel','lofi','dungeon','ambient'):
  p=b.new_page()
  errors=[]
  p.on('pageerror',lambda e: errors.append(str(e)))
  p.goto(Path(os.getenv('SOURCE','assets/index.html')).resolve().as_uri())
  report,encoded=p.evaluate("""async bank=>{
   const genre=({steel:5,lofi:6,dungeon:7,ambient:8})[bank];
   const lines=[
    [11,0,750,92,520,172,290,260,530,350,360,420,590,500,340,675,540,800,270,1000,550],
    [8,0,660,250,530,1000,670],[4,0,700,400,515,1000,650],
    [6,0,640,260,490,550,690,1000,380],[10,0,710,300,620,620,490,1000,655],
    [0,248,485,320,340,470,575],[7,516,490,1000,710]
   ].slice(0,bank==='steel'?1:7).map(([c,...p])=>({c,w:15,p}));
   doc={...blank(),genre,seed:6102,lines,levels:[55,80,71,65,60,66,67,55,39,46,60,114]};
   update();
   let before=performance.now();await unlock();let elapsed=performance.now()-before;
   const sr=32000;audio=new OfflineAudioContext(2,8*sr,sr);
   bus=audio.createGain();master(bus,audio.createDynamicsCompressor(),audio.destination);
   let t=.06;
   for(let k=0;k<64;k++){radioStep(k);schedule(k,t,tickLength(k));t+=tickLength(k)}
   const out=await audio.startRendering(),raw=new Int16Array(out.length*2);
   let peak=0,power=0;
   for(let c=0;c<2;c++) {
    const a=out.getChannelData(c);
    for(let j=0;j<a.length;j++){
     if(!Number.isFinite(a[j]))throw Error(bank);const v=a[j]*Math.min(1,(a.length-j)/12000);
     peak=Math.max(peak,Math.abs(v));power+=v*v;raw[2*j+c]=v*32767
    }
   }
   const bytes=new Uint8Array(raw.buffer);let str='';
   for(let j=0;j<bytes.length;j+=16384)str+=String.fromCharCode(...bytes.subarray(j,j+16384));
   return [[peak,Math.sqrt(power/raw.length),elapsed,marks.length],btoa(str)]
  }""",bank)
  print(bank,report,errors,flush=True)
  assert not errors and report[3]==64 and .0005<report[1]<report[0]<.79
  raw.extend(base64.b64decode(encoded))
  p.close()
 b.close()
subprocess.run(['ffmpeg','-y','-loglevel','error','-f','s16le','-ar','32000','-ac','2','-i','pipe:0','-b:a','192k',str(Path(os.getenv('DEMO_DIR','.'))/'Reedloop-Vibe-4.1-Preview.mp3')],input=raw,check=True)
