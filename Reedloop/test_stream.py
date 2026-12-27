import os,tempfile
from pathlib import Path
from playwright.sync_api import sync_playwright
with sync_playwright() as pw, tempfile.TemporaryDirectory() as tmp:
 b=pw.chromium.launch(executable_path=os.getenv('CHROME'),args=['--no-sandbox','--disable-gpu','--autoplay-policy=no-user-gesture-required'])
 p=b.new_page(viewport={'width':360,'height':740}); p.set_default_timeout(4000)
 errs=[];p.on('pageerror',lambda e:errs.append(str(e)[:120]))
 source=(Path(__file__).parent/'assets/index.html').resolve()
 p.goto(source.as_uri())
 print(errs);p.click('#radioBtn');p.check('#radio');p.select_option('#scene',index=2);p.select_option('#background',index=1)
 p.screenshot(path='/tmp/stream.png')
 # Compare actual note, rhythm and mix decisions across 32 pairs per genre.
 assert p.evaluate('''()=>{
  const g=doc.genre;
  for(let genre=0;genre<6;genre++){
   doc.genre=genre;
   let last;
   for(let loop=0;loop<64;loop++){
    radioStep(loop*64);
    const signature=JSON.stringify(score.map((s,k)=>[phrase(0,k,500),band()?maskFor(0,k):null,radioLevel(0),drumEvents(k,300,false)]));
    if(loop&&((signature===last)!==!!(loop%2)))return false;
    last=signature
   }
  }
  doc.genre=g;radioStep(0);return true
 }''')
 p.click('#pair summary');p.click('#pin')
 p.evaluate('commit({...doc,lines:doc.lines.filter(l=>l.c!==0&&l.c!==1&&l.c!==2&&l.c!==3)})')
 assert p.evaluate('pairReady')
 p.click('#pair summary')
 packed=p.evaluate('packageScene()')
 with p.expect_download() as event:p.click('#saveScene')
 target=Path(os.environ.get('DEMO',tmp+'/station.html'));event.value.save_as(target)
 p.click('#showStage');p.wait_for_timeout(450);assert p.evaluate('clean&&running');p.click('#paper');assert p.evaluate('!clean');p.click('#play')
 android=Path(tmp)/'android.html'
 android.write_text(source.read_text().replace('data-show=""','data-show="'+packed+'"'))
 for file in [target,android]:
  q=b.new_page(viewport={'width':960,'height':540});q.on('pageerror',lambda e:errs.append(str(e)[:140]))
  q.goto(file.resolve().as_uri());q.wait_for_timeout(850)
  print(errs,q.evaluate('[!!embedded,clean,running,audio?.state,step,doc.scene]'))
  assert not errs and q.evaluate('!!embedded&&clean&&running&&audio.state==="running"&&step>1&&doc.scene===2&&doc.radio&&doc.background===1')
  assert q.evaluate("""()=>{
   if(!pairReady)return false;
   for(let i=0;i<10;i++){
    cycleStep=i*64;radioBoundary(audio.currentTime);
    if(second!==(i%8>=4))return false
   }
   halt();return !second
  }""")
  q.screenshot(path='/tmp/obs.png')
 b.close()
