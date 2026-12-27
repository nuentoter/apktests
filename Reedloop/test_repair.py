from playwright.sync_api import sync_playwright
from pathlib import Path
import os
with sync_playwright() as pw:
 b=pw.chromium.launch(executable_path=os.getenv('CHROME'),args=['--no-sandbox','--autoplay-policy=no-user-gesture-required'])
 p=b.new_page()
 p.goto((Path(__file__).parent/'assets/index.html').resolve().as_uri())
 p.evaluate('async()=>{doc.radio=true;update();await start(4)}')
 p.wait_for_function('cycleStep>260')
 p.evaluate('window.oldContext=audio;monitor.meter.disconnect()')
 p.click('#radioBtn')
 p.click('#repair')
 p.wait_for_function('audio!==oldContext&&oldContext.state==="closed"&&cycleStep>258&&monitor.data.some(v=>Math.abs(v)>.001)')
 print(p.evaluate('[cycleStep,pass,running]'))
 assert p.evaluate('pass===2')
 p.evaluate('bus.disconnect()')
 p.wait_for_function('rebuilds===1 && monitor.data.some(v=>Math.abs(v)>.001)')
 print('Restored audio')
 p.evaluate('doc.levels=Array(11).fill(0);update()')
 p.wait_for_timeout(12000)
 assert p.evaluate('rebuilds===1&&!monitor.data.some(v=>Math.abs(v)>.001)')
 print('Mute preserved')
 b.close()
