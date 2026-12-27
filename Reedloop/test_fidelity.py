"""Render a fixed four-bar drawing in both banks. Optionally supply an older editor for comparison."""
from pathlib import Path
from playwright.sync_api import sync_playwright
import base64,os
with sync_playwright() as pw:
 b=pw.chromium.launch(executable_path=os.getenv('CHROME'),args=['--no-sandbox','--autoplay-policy=no-user-gesture-required'])
 for bank in ('kit','bow','analog','pipes','rotor'):
  p=b.new_page()
  errors=[]
  p.on('pageerror',lambda e: errors.append(str(e)))
  p.goto(Path(os.getenv('SOURCE','assets/index.html')).resolve().as_uri())
  report,encoded=p.evaluate("""async bank=>{
   const [c,genre,organ]={kit:[8,4,0],bow:[10,4,0],analog:[7,0,1],pipes:[7,5,6],rotor:[7,4,5]}[bank];
   const lines=[{c,w:15,p:[0,530,125,245,250,540,380,370,510,680,1000,330]}];
   doc={...blank(),genre,organ,seed:6102,lines,synth:false};
   update();
   let before=performance.now();await unlock();let elapsed=performance.now()-before;
   const sr=32000;audio=new OfflineAudioContext(2,4*sr,sr);
   bus=audio.createGain();master(bus,audio.createDynamicsCompressor(),audio.destination);
   let t=.06;
   for(let k=0;k<24;k++){radioStep(k);schedule(k,t,tickLength(k));t+=tickLength(k)}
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
  assert not errors and report[3]==24 and .0005<report[1]<report[0]<.79
  if os.getenv('DEMO_PREFIX'):Path(os.environ['DEMO_PREFIX']+bank+'.pcm').write_bytes(base64.b64decode(encoded))
  p.close()
 b.close()
