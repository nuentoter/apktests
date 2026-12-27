from pathlib import Path
from playwright.sync_api import sync_playwright
import os
with sync_playwright() as pw:
 b=pw.chromium.launch(executable_path=os.getenv('CHROME'),args=['--no-sandbox','--autoplay-policy=no-user-gesture-required'])
 p=b.new_page(viewport={'width':360,'height':740})
 errors=[]
 p.on('pageerror',lambda e:errors.append(str(e)))
 p.goto(Path('assets/index.html').resolve().as_uri())
 print(p.evaluate("""()=>{
  for(let genre=0;genre<6;genre++)for(let radio of [false,true]){
   doc={...example(),genre,radio};update();
   const start=radio?0:7;
   next=.1;step=start;cycleStep=0;
   for(let j=1;j<=7200;j++){
    const deadline=j*.5+(j%3)*.013;
    recoverClock(deadline);
    const grid=.1+Math.floor(cycleStep/2)*30/tempo()+(cycleStep%2)*tickLength(start);
    if(Math.abs(next-grid)>1e-7||next<deadline||next-tickLength((step+63)%64)>deadline+1e-7||
       step!==(start+cycleStep)%64)throw Error('Drift at '+[genre,radio,j,next,grid])
   }
  }
  return 'One simulated hour per genre and mode passed'
 }"""))
 p.evaluate("""async()=>{
  smooth=true;doc={...example(),radio:true,genre:2,feel:2};update();await unlock();
  window.active=window.total=window.peak=0;
  for(const key of ['createOscillator','createBufferSource']){
   const f=audio[key].bind(audio);
   audio[key]=()=>{let o=f();total++;peak=Math.max(peak,++active);o.addEventListener('ended',()=>active--);return o}
  }
  await start();window.originTime=next-cycleStep*15/tempo()-(cycleStep%2)*15/tempo()*band().swing;
 }""")
 for n in range(int(os.getenv('BLOCKS','6'))):
  p.wait_for_timeout(10000)
  stats=p.evaluate("""()=>[audio.currentTime,cycleStep,active,peak,total,missed,skipped,rebuilds,marks.length,monitor.expected.length,
    Math.abs(next-originTime-cycleStep*15/tempo()-(cycleStep%2)*15/tempo()*band().swing)]""")
  print(stats,flush=True)
  assert max(stats[5:8])==0 and max(stats[8:10])<=32 and stats[-1]<1e-6 and stats[2]<500
 p.evaluate('halt()')
 assert not errors,errors
