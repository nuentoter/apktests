import os,tempfile
from pathlib import Path
from playwright.sync_api import sync_playwright
with sync_playwright() as pw,tempfile.TemporaryDirectory() as temp:
 b=pw.chromium.launch(executable_path=os.getenv('CHROME'),args=['--no-sandbox','--autoplay-policy=no-user-gesture-required'])
 p=b.new_page(viewport={'width':360,'height':740})
 p.set_default_timeout(6000)
 errors=[]
 p.on('pageerror',lambda e:errors.append(str(e)))
 p.goto(Path('assets/index.html').resolve().as_uri())
 ev=p.evaluate
 ev('doc.levels=defaultLevels.slice();doc.levels[3]=0;update()')
 p.click('#radioBtn');p.check('#radio');p.check('#synth');p.click('#audition')
 p.wait_for_function('running&&cycleStep>4')
 ev('window.initial=bus;window.first=cycleStep;window.inkCopy=JSON.stringify(doc.lines);window.faders=JSON.stringify(doc.levels)')
 for i in (1,2,3,4,5,0,4):
  p.click('#scene'+str(i))
  assert ev('doc.scene')==i
  assert ev('initial===bus&&running&&JSON.stringify(doc.lines)===inkCopy&&JSON.stringify(doc.levels)===faders')
 assert ev('cycleStep>first&&valueFor(3)===0')
 p.click('#dip');p.wait_for_function('monitor.output.gain.value<.26')
 p.click('#quiet');p.wait_for_timeout(2400)
 assert ev('monitor.output.gain.value<.00001&&rebuilds===0&&skipped===0&&initial===bus')
 with p.expect_download() as download:p.click('#saveScene')
 target=Path(os.environ.get('DEMO',temp+'/show.html'))
 download.value.save_as(target)
 p.click('#quiet');p.wait_for_function('Math.abs(monitor.output.gain.value-.25)<.01')
 p.click('#dip');p.wait_for_function('monitor.output.gain.value>.99')
 p.click('#audition')
 assert ev('!running&&!dipped&&!muted&&parse(localStorage.vibe).scene===4')
 for width,height in [(320,640),(360,740),(740,360)]:
  p.set_viewport_size(dict(width=width,height=height))
  assert ev('station.scrollWidth<=station.clientWidth+1')
 p.goto(target.resolve().as_uri())
 p.wait_for_function('running&&cycleStep>3')
 assert ev('doc.scene===4&&doc.synth&&!muted&&!dipped&&clean')
 for key in '123456':
  p.keyboard.press(key);assert ev('doc.scene')==int(key)-1
 p.keyboard.press('m');p.wait_for_function('monitor.output.gain.value<.001')
 p.keyboard.press('m');p.keyboard.press('d')
 p.wait_for_function('Math.abs(monitor.output.gain.value-.25)<.015')
 assert not errors,errors
 print('Six live presets • faders • output gain • uninterrupted clock • clean export • shortcuts passed')
 b.close()
