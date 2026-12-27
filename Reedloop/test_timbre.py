"""Render a fixed four-bar drawing in both banks. Optionally supply an older editor for comparison."""
from pathlib import Path
from playwright.sync_api import sync_playwright
import base64,os
with sync_playwright() as pw:
 b=pw.chromium.launch(executable_path=os.getenv('CHROME'),args=['--no-sandbox','--autoplay-policy=no-user-gesture-required'])
 for bank in ('synth','standard'):
  p=b.new_page()
  errors=[]
  p.on('pageerror',lambda e: errors.append(str(e)))
  p.goto(Path(os.getenv('SOURCE','assets/index.html')).resolve().as_uri())
  report,encoded=p.evaluate("""async synth=>{
   const lines=[
    [8,0,320,260,435,540,365,820,302,1000,389],
    [10,0,672,290,532,424,555,639,361,780,520,1000,460],
    [4,0,660,241,635,491,582,738,710,1000,645],
    [6,0,510,160,590,430,601],[6,491,530,696,591,1000,671],
    [0,178,531,266,581,349,640],[0,665,424,794,564,898,525],
    [5,398,614,450,554],[5,880,576,933,536]
   ].map(([c,...p])=>({c,w:15,p}));
   doc={...blank(),radio:true,genre:4,seed:6102,lines,synth,levels:[72,80,71,65,64,54,76,80,58,52,112]};
   update();
   let before=performance.now();await unlock();let elapsed=performance.now()-before;
   const sr=32000;audio=new OfflineAudioContext(2,13*sr,sr);
   bus=audio.createGain();master(bus,audio.createDynamicsCompressor(),audio.destination);
   let t=.06;
   for(let k=0;k<64;k++){radioStep(k);schedule(k,t,tickLength(k));t+=tickLength(k)}
   const out=await audio.startRendering(),raw=new Int16Array(out.length*2);
   let peak=0,power=0;
   for(let c=0;c<2;c++) {
    const a=out.getChannelData(c);
    for(let j=0;j<a.length;j++){
     const v=a[j]*Math.min(1,(a.length-j)/12000);
     peak=Math.max(peak,Math.abs(v));power+=v*v;raw[2*j+c]=v*32767
    }
   }
   const bytes=new Uint8Array(raw.buffer);let str='';
   for(let j=0;j<bytes.length;j+=16384)str+=String.fromCharCode(...bytes.subarray(j,j+16384));
   return [[peak,Math.sqrt(power/raw.length),elapsed,marks.length],btoa(str)]
  }""",bank=='synth')
  print(bank,report,errors,flush=True)
  assert not errors and report[3]==64 and .005<report[1]<report[0]<.79
  if os.getenv('DEMO_PREFIX'):Path(os.environ['DEMO_PREFIX']+bank+'.pcm').write_bytes(base64.b64decode(encoded))
  p.close()
 b.close()
