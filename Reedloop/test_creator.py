from pathlib import Path
from playwright.sync_api import sync_playwright
import os,tempfile
with sync_playwright() as pw,tempfile.TemporaryDirectory() as tmp:
 b=pw.chromium.launch(executable_path=os.getenv('CHROME'),args=['--no-sandbox','--autoplay-policy=no-user-gesture-required'])
 p=b.new_page(viewport={'width':360,'height':740})
 p.set_default_timeout(6000)
 errors=[]
 p.on('pageerror',lambda e:errors.append(str(e)))
 source=Path('assets/index.html').resolve()
 p.goto(source.as_uri())
 p.click('#play');p.wait_for_function('step>2')
 p.click('#radioBtn');p.check('#radio');p.check('#synth')
 p.wait_for_function('modeled&&bus&&running')
 p.screenshot(path='/tmp/creator.png')
 packed=p.evaluate('packageScene()')
 with p.expect_download() as ev:p.click('#saveScene')
 scene=Path(os.getenv('DEMO',tmp+'/browser.html'))
 ev.value.save_as(scene)
 android=Path(tmp)/'android.html'
 html=source.read_text()
 a=html.index('/*BANK_BEGIN*/');z=html.index('/*BANK_END*/')+len('/*BANK_END*/')
 android.write_text((html[:a]+'const pcm=[],stringBank=[];'+html[z:]).replace('data-show=""','data-show="'+packed+'"'))
 p.uncheck('#synth');p.wait_for_function('!modeled&&bus&&running')
 p.close()
 for f in [android,scene]:
  body=f.read_text()
  assert 'MIT License' in body and len(body)<800000 and '/*BANK_BEGIN*/' not in body
  q=b.new_page();q.set_default_timeout(6000)
  q.on('pageerror',lambda e:errors.append(str(e)))
  q.goto(f.resolve().as_uri())
  q.wait_for_function('running&&step>4&&monitor.data.some(x=>Math.abs(x)>.001)')
  assert q.evaluate('modeled&&pcm.length===0&&stringBank.length===0&&activeStrings.length===7&&kitBuffers.length===72')
  print(f.name,f.stat().st_size,errors,flush=True)
  q.close()
 assert not errors
 b.close()
