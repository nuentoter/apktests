from pathlib import Path
import os
from playwright.sync_api import sync_playwright
with sync_playwright() as pw:
 b=pw.chromium.launch(executable_path=os.getenv('CHROME'),args=['--no-sandbox','--autoplay-policy=no-user-gesture-required'])
 p=b.new_page(viewport=dict(width=360,height=740),has_touch=True)
 errors=[]
 p.on('pageerror',lambda e:errors.append(str(e)))
 p.goto(Path('assets/index.html').resolve().as_uri())
 p.set_default_timeout(5000)
 ev=p.evaluate
 for genre,name in [(8,'Under the lake'),(2,'Speed lines')]:
  ev('g=>{doc={...example(),genre:g,feel:2};update()}',genre)
  p.tap('#menu');p.fill('#drawingName',name);p.tap('#storeDrawing')
  p.wait_for_function("!busy&&$('feedback').textContent.startsWith('Saved')")
  p.tap('#galleryDone')
 p.tap('#new')
 original=ev('localStorage.vibe')
 p.tap('#menu');p.tap('#galleryLists')
 p.fill('#listTitle','Late night')
 p.tap('.addTrack >> nth=0');p.tap('.addTrack >> nth=1')
 p.tap('#listOrder button >> nth=1')
 assert ev('queue[0].genre')=='Dark ambient'
 p.tap('#listOrder button >> nth=1')
 p.select_option('#listLoops','2');p.tap('#storeList')
 p.reload();p.tap('#radioBtn');p.tap('#radioLists')
 p.wait_for_function('queue.length===2')
 assert ev("queue[0].name==='Speed lines'&&$('listLoops').value==='2'")
 p.screenshot(path='/tmp/lists43.png')
 ev('smooth=true')
 p.tap('#playList');p.wait_for_function('running&&session&&cycleStep>4')
 ev("window.clock=audio;window.out=monitor.output")
 assert ev('doc.genre===2&&clean&&doc.radio&&session.index===0')
 p.tap('#trackDip');p.tap('#trackMute')
 assert ev('muted&&dipped')
 p.tap('#trackMute');p.tap('#trackDip')
 p.wait_for_function("session.index===1",timeout=18000)
 print('Auto',ev('[cycleStep,doc.genre,renderCount,skipped,missed,session.base]'))
 assert ev('session.base===128&&doc.genre===8&&audio===clock&&monitor.output===out&&skipped===0')
 p.wait_for_function('cycleStep>144&&monitor.data.some(x=>Math.abs(x)>.001)',timeout=8000)
 p.tap('#nextTrack')
 p.wait_for_function('session.index===0',timeout=7000)
 assert ev('session.round===1&&doc.genre===2&&skipped===0')
 p.tap('#prevTrack');p.wait_for_function('session.index===1',timeout=6000)
 p.tap('#endList')
 assert ev('!session&&!clean&&!running&&JSON.stringify(doc)===localStorage.vibe')
 assert ev('localStorage.vibe')==original
 p.tap('#radioBtn');p.tap('#radioLists');p.tap('#dropList');p.tap('#dropList')
 assert ev('lists.length===0&&library.length===2')
 assert not errors,errors
 print('Saved order, wraparound, controls, recovery and deletion passed')
