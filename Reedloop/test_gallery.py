from playwright.sync_api import sync_playwright
from pathlib import Path
import tempfile,os
with sync_playwright() as pw,tempfile.TemporaryDirectory() as tmp:
 errors=[]
 def launch():
  global ctx,p
  ctx=pw.chromium.launch_persistent_context(tmp,executable_path=os.getenv('CHROME'),args=['--no-sandbox'],viewport={'width':360,'height':740},has_touch=True)
  p=ctx.pages[0]
  p.set_default_timeout(4500)
  p.on('pageerror',lambda e:errors.append(str(e)))
  p.goto(Path('assets/index.html').resolve().as_uri())
 def gallery():
  p.tap('#menu');p.wait_for_function("!busy&&gallery.open")
 def save(name):
  gallery();p.fill('#drawingName',name);p.tap('#storeDrawing')
  p.wait_for_function("!busy&&$('feedback').textContent.startsWith('Saved')")
 def ready():p.wait_for_function('!busy')
 launch()
 p.evaluate('doc={...example(),radio:true,genre:6,scene:3,levels:defaultLevels.slice(),fx:Array(9).fill(64)};doc.lines.push({c:11,w:12,p:[60,860,475,680,842,735]});update()')
 original=p.evaluate('JSON.stringify(doc)')
 save('Evening tide')
 p.tap('.star');ready();p.tap('#galleryDone')
 p.evaluate('doc={...example(),genre:7,lines:[{c:4,w:22,p:[0,640,300,220,525,610,775,380,1000,640]},{c:8,w:12,p:[0,820,1000,820]},{c:5,w:85,p:[560,195]}]};update()')
 save('The northern pass');p.tap('#galleryDone')
 p.evaluate('doc={...example(),genre:8,lines:Array.from({length:6},(_,j)=>({c:[3,2,4,11,10,0][j],w:18,p:Array.from({length:61},(_,i)=>[Math.round(i*16.66),Math.round(245+100*j+112*Math.sin(i/9+j*.5))]).flat()}))};update()')
 save('Undertow');p.tap('#galleryDone')
 p.evaluate('doc={...example(),genre:0,lines:Array.from({length:8},(_,i)=>({c:i%2?3:4,w:22,p:[80,810,460+i*27,140,910,810-i*50]}))};update()')
 draft=p.evaluate('JSON.stringify(doc)')
 save('Neon ridge');ctx.close()
 launch();gallery()
 assert p.locator('.tile').count()==4
 p.wait_for_function("[...document.querySelectorAll('.tile img')].every(x=>x.naturalWidth===320)")
 p.screenshot(path='/tmp/gallery.png')
 p.tap('#favorites');assert p.locator('.tile').count()==1
 p.tap('#favorites');p.fill('#findDrawing','lo-fi');assert p.locator('.tile').count()==1
 p.tap('.tile');p.wait_for_function('!gallery.open')
 assert p.evaluate('JSON.stringify(doc)')==original
 p.tap('#undo');assert p.evaluate('JSON.stringify(doc)')==draft
 p.tap('#redo');p.reload();gallery();p.tap('#recover');p.wait_for_function('!gallery.open')
 assert p.evaluate('JSON.stringify(doc)')==draft
 gallery();p.tap('.manage >> nth=0');p.fill('#editName','<test>');p.tap('#renameEntry');ready()
 assert p.inner_text('.tile b >> nth=0')=='<test>'
 p.tap('.manage >> nth=0');p.tap('#deleteEntry');p.tap('#cancelEdit')
 assert p.locator('.tile').count()==4
 p.tap('.manage >> nth=0');p.tap('#deleteEntry');p.tap('#deleteEntry');ready()
 p.reload();gallery();assert p.locator('.tile').count()==3
 p.tap('#galleryFiles');assert p.is_visible('#save')
 assert not errors,errors
 print('Restart, thumbnails, music settings, search, favorites, recovery, undo/redo, rename, delete, files passed')
 ctx.close()
