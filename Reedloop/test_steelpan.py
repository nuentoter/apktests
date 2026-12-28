from pathlib import Path
from playwright.sync_api import sync_playwright
import os,base64
with sync_playwright() as pw:
 b=pw.chromium.launch(executable_path=os.getenv('CHROME'),args=['--no-sandbox','--autoplay-policy=no-user-gesture-required'])
 p=b.new_page(viewport=dict(width=360,height=740),has_touch=True)
 p.set_default_timeout(6000)
 errors=[]
 p.on('pageerror',lambda e:errors.append(str(e)))
 p.goto(Path('assets/index.html').resolve().as_uri())
 p.evaluate("doc=parse(JSON.stringify({...blank(),levels:defaultLevels.slice(0,11),fx:Array(5).fill(53)}));update()")
 p.tap('#pens button:nth-child(12)')
 p.mouse.move(32,225);p.mouse.down();p.mouse.move(290,300,steps=12);p.mouse.up()
 p.select_option('#genre',index=7)
 p.click('#guide');p.locator('#depth').fill('42');p.locator('#depth').dispatch_event('change');p.click('#close')
 p.click('#mixBtn');p.locator('#fader11').fill('88');p.locator('#fader11').dispatch_event('change');p.click('#mixDone')
 p.reload()
 assert p.evaluate("doc.fx[3]===53&&doc.fx[7]===42&&doc.levels[11]===88&&doc.lines[0].c===11&&parse(atob(packageScene())).genre===7")
 for g in [6,7,8]:
  p.evaluate('''async genre=>{smooth=true;doc={...example(),genre,radio:true};doc.lines.push({c:11,w:12,p:[0,650,1000,310]});update();await start()}''',g)
  p.wait_for_function('renderCount>0',timeout=10000)
  assert p.evaluate('!skipped&&!fallbacks&&monitor.data.some(x=>Math.abs(x)>.001)')
  p.evaluate('halt()')
 for g in range(9):
  result=p.evaluate("""async genre=>{
   const line=c=>({c,w:12,p:[0,650,1000,310]});
   const peaks=[];
   for(const [kit,steel] of [[0,0],[0,80],[50,0]]){
    doc={...blank(),genre,levels:defaultLevels.slice(),lines:[line(11),line(8)]};
    doc.levels[8]=kit;doc.levels[9]=0;doc.levels[11]=steel;update();
    audio=new OfflineAudioContext(2,40000,32000);bus=audio.createGain();bus.connect(audio.destination);
    let t=0;for(let k=0;k<16;k++){
     if(band()&&!chord(k).some(m=>(m-steelPitch(k,300))%12===0))throw Error('pitch');
     schedule(k,t,tickLength(k));t+=tickLength(k)
    }
    const o=await audio.startRendering();peaks.push(o.getChannelData(0).reduce((n,x)=>Math.max(n,Math.abs(x)),0))
   }
   return peaks
  }""",g)
  print(g,result,flush=True)
  assert result[0]<.00001 and min(result[1:])>.001
 assert not errors,errors
