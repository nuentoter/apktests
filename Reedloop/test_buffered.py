"""Smooth Radio through loop 14 with post-gain signal checks."""
from playwright.sync_api import sync_playwright
from pathlib import Path
import os
with sync_playwright() as pw:
 b=pw.chromium.launch(executable_path=os.getenv('CHROME'),args=['--no-sandbox','--autoplay-policy=no-user-gesture-required'])
 p=b.new_page(viewport={'width':360,'height':740})
 errors=[]
 p.on('pageerror',lambda e:errors.append(str(e)))
 p.goto(Path('assets/index.html').resolve().as_uri())
 p.evaluate("""async()=>{
  smooth=true;doc={...example(),genre:2,feel:2,radio:true};update();
  window.peaks=[];await start();
  const a=new Float32Array(4096);
  window.probe=setInterval(()=>{
   if(!monitor)return;
   const i=Math.floor(Math.max(0,audio.currentTime-.095)/(960/tempo()));
   monitor.meter.getFloatTimeDomainData(a);
   for(let x of a)peaks[i]=Math.max(peaks[i]||0,Math.abs(x))
  },100)
 }""")
 p.click('#radioBtn')
 for n in [2,8,12,14]:
  p.wait_for_function('peaks.length>'+str(n),timeout=55000)
  data=p.evaluate('[renderCount,fallbacks,missed,skipped,rebuilds,peaks.slice()]')
  print(n,data,flush=True)
  assert data[0]>=n*4-2 and max(data[1:5])==0 and min(data[5][:n])>.001 and not errors
 p.click('#quiet');p.wait_for_timeout(2000)
 assert 'Muted' in p.inner_text('#health')
 p.click('#audition')
 assert p.is_visible('#copyStats') and 'Loop' in p.inner_text('#health')
 b.close()
