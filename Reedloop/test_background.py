import os
from pathlib import Path
from playwright.sync_api import sync_playwright
with sync_playwright() as pw:
 b=pw.chromium.launch(executable_path=os.getenv('CHROME'),args=['--no-sandbox','--autoplay-policy=no-user-gesture-required'])
 p=b.new_page(viewport={'width':360,'height':740})
 p.set_default_timeout(4500)
 errors=[]
 p.on('pageerror',lambda e:errors.append(str(e)))
 p.add_init_script('window.events=[];window.Device={awake(v){},background(v){events.push(v)},playRadio(){mediaPause(false)}}')
 p.goto((Path(__file__).parent/'assets/index.html').resolve().as_uri())
 ev=p.evaluate
 p.click('#play');ev('leaveEditor()');assert ev('!running')
 p.click('#radioBtn');p.check('#radio');p.check('#screenOff');p.click('#done')
 p.click('#play');p.wait_for_function('cycleStep>=4')
 assert ev('serviceActive&&events.at(-1)')
 ev('leaveEditor();clearInterval(timer)')
 for _ in range(14):
  p.wait_for_timeout(100);ev('backgroundTick()')
 assert ev('cycleStep>8&&running&&monitor.data.some(x=>Math.abs(x)>.001)')
 ev('mediaPause(true)');p.wait_for_function('audio.state==="suspended"')
 step=ev('cycleStep');ev('backgroundTick()');p.wait_for_timeout(450)
 assert ev('cycleStep')==step
 p.click('#radioBtn');p.click('#continueRadio')
 p.wait_for_function('audio.state==="running"');p.wait_for_timeout(600);ev('backgroundTick()')
 assert ev('cycleStep')>step
 p.uncheck('#screenOff');assert ev('!serviceActive&&!events.at(-1)')
 ev('leaveEditor()');assert ev('!running')
 p.check('#screenOff');p.click('#done');p.reload()
 assert ev('screenOff&&!running&&!serviceActive')
 p.click('#play');p.wait_for_function('serviceActive&&!!bus')
 ev('mediaPause(true);halt()');assert ev('!running&&!serviceActive&&!mediaPaused&&!events.at(-1)')
 assert not errors,errors
 print('Background handoff, native timer, suspend, resume, stop and persistence passed')
 b.close()
