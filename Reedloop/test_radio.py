from playwright.sync_api import sync_playwright
from pathlib import Path
import os
with sync_playwright() as pw:
 b=pw.chromium.launch(executable_path=os.getenv('CHROME'),args=['--no-sandbox','--autoplay-policy=no-user-gesture-required'])
 pages=[]
 errors=[]
 for genre in range(6):
  p=b.new_page(viewport={'width':360,'height':640})
  pages.append(p)
  p.on('pageerror',lambda e:errors.append(str(e)))
  p.goto((Path(__file__).parent/'assets/index.html').resolve().as_uri())
  p.evaluate("""async g=>{
   doc={...example(),genre:g,radio:true};update();stage(true);await start();
   window.levels=[];
   setInterval(()=>{
    if(!monitor)return;
    let samples=new Float32Array(monitor.meter.fftSize);monitor.meter.getFloatTimeDomainData(samples);
    let i=Math.floor((cycleStep-1)/64);levels[i]=Math.max(levels[i]||0,...samples.map(Math.abs))
   },100)
  }""",genre)
 for loops in (2,4,6):
  for g,p in enumerate(pages):
   p.wait_for_function('cycleStep>'+str(loops*64),timeout=60000)
   levels,repairs,skips=p.evaluate('[levels,rebuilds,skipped]')
   print(g,loops,levels,repairs,skips,errors,flush=True)
   assert min(levels[:loops])>.001 and not errors and not repairs and not skips
 p=pages[0]
 p.evaluate('bus.disconnect()')
 p.wait_for_function('rebuilds===1',timeout=12000)
 p.wait_for_function('monitor.data.some(x=>Math.abs(x)>.001)',timeout=8000)
 print('Recovered after output disconnect')
 p.evaluate('doc.levels=Array(11).fill(0);update()')
 p.wait_for_timeout(13000)
 assert p.evaluate('rebuilds===1 && !monitor.data.some(x=>Math.abs(x)>.001)')
 print('Intentional mute preserved')
 b.close()
