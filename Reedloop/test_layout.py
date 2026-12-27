from playwright.sync_api import sync_playwright
from pathlib import Path
import os
with sync_playwright() as pw:
 b=pw.chromium.launch(executable_path=os.getenv('CHROME'),args=['--no-sandbox'])
 p=b.new_page(has_touch=True)
 p.set_default_timeout(2500)
 errors=[]
 p.on('pageerror',lambda e:errors.append(str(e)))
 p.goto(Path('assets/index.html').resolve().as_uri())
 for w,h in [(360,740),(320,568),(390,844),(412,915),(640,360),(780,530),(1366,768),(568,320),(740,360),(820,1180)]:
  p.set_viewport_size(dict(width=w,height=h));p.wait_for_timeout(100)
  p.screenshot(path=f'/tmp/editor{w}.png')
  print(w,p.evaluate('[document.body.scrollWidth,document.body.scrollHeight,art.clientWidth,art.clientHeight]'))
  for i in [7,10,0]:
   p.tap('#pens button:nth-child(%d)'%(i+1))
   assert p.evaluate('ink')==i
   assert p.evaluate('document.body.scrollWidth<=innerWidth&&document.body.scrollHeight<=innerHeight'),(w,i)
  area=p.evaluate('art.clientHeight*art.clientWidth')
  p.tap('#focus')
  assert p.evaluate('art.clientHeight*art.clientWidth')>area,w
  p.tap('#focus')
  assert p.is_visible('#genre')
 assert not errors,errors
