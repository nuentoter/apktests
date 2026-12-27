from pathlib import Path
import os,base64
from playwright.sync_api import sync_playwright
with sync_playwright() as pw:
 b=pw.chromium.launch(executable_path=os.getenv('CHROME'),args=['--no-sandbox','--autoplay-policy=no-user-gesture-required'])
 p=b.new_page(viewport={'width':360,'height':740})
 errors=[]
 p.on('pageerror',lambda e:errors.append(str(e)))
 p.goto(Path('assets/index.html').resolve().as_uri())
 p.set_default_timeout(4000)
 p.click('#guide')
 assert p.is_checked('#gesture')
 p.uncheck('#gesture')
 assert p.evaluate('parse(atob(packageScene())).gesture===false')
 p.check("#gesture")
 assert p.evaluate("parse(atob(packageScene())).gesture===true")
 print(p.evaluate("""()=>{
 const stroke=(c,...p)=>({c,p,w:12});
 const check=(v,m)=>{if(!v)throw Error(m)};
 for(let genre=0;genre<6;genre++){
  doc={...blank(),genre,lines:[stroke(0,0,950,250,50,500,950),stroke(1,0,200,120,200),stroke(1,126,200,230,200),stroke(2,900,400),stroke(3,0,200,500,200),stroke(3,0,600,500,600),stroke(8,0,900,1000,200),stroke(9,0,200,1000,400)]};
  update();
  check(gestureAt(0,8).light>gestureAt(0,24).light,'slope');
  check(gestureAt(0,16).turn>.5,'turn');
  check(gestureAt(1,8).detached,'pen lift');
  check(gestureAt(2,57).length<.7&&!gestureAt(2,56),'dot');
  check(!gestureAt(3,4),'overlap');
  check(!gestureAt(8,4)&&!gestureAt(9,4),'drums');
  delete doc.gesture;doc=parse(JSON.stringify(doc));update();
  check(!gestureAt(0,16)&&!$('gesture').checked,'old drawing')
 }
 return 'Gesture tests passed'
 }"""))
 assert not errors,errors
