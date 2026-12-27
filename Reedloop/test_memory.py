from pathlib import Path
import os,base64
from playwright.sync_api import sync_playwright
with sync_playwright() as pw:
 b=pw.chromium.launch(executable_path=os.getenv('CHROME'),args=['--no-sandbox','--autoplay-policy=no-user-gesture-required'])
 p=b.new_page(viewport={'width':360,'height':740})
 errors=[]
 p.on('pageerror',lambda e:errors.append(str(e)))
 p.goto(Path('assets/index.html').resolve().as_uri())
 p.click('#radioBtn');p.check('#radio');p.uncheck('#memory')
 assert p.evaluate('parse(atob(packageScene())).memory===false')
 p.check('#memory');p.screenshot(path='/tmp/memory.png')
 print(p.evaluate("""()=>{
  const results=[];
  const line=c=>({c,w:15,p:[0,680,65,280,125,430,190,135,250,450,1000,500]});
  function check(condition,name){if(!condition)throw Error(name+' '+doc.genre)}
  let notes=[];
  const original=tone;
  tone=(c,m,t)=>{check(Number.isFinite(m),'pitch');notes.push([clockSlot,c,m])};
  voice=(c,m)=>check(Number.isFinite(m),'voice');
  hit=()=>{};
  for(let genre=0;genre<6;genre++){
   doc={...blank(),genre,seed:16,radio:true,lines:[0,1,2,3,4,5,6,9].map(line)};
   update();
   const logs=[];
   for(let loop=0;loop<18;loop++){
    marks=[];notes=[];
    for(let k=0;k<64;k++){
     radioStep(loop*64+k);schedule(k,k*tickLength(k),tickLength(k))
    }
    const dots=marks.map(m=>m.dots.map(d=>d[0]));
    check(dots.filter(a=>a.includes(9)).length===16,'kick count');
    check(dots.every((a,i)=>!a.includes(9)||i%4===0),'kick timing');
    check(dots.every(a=>a.filter(c=>[0,1,2,3,5].includes(c)).length<=2),'lead budget');
    const plan=arrangement(),c=plan.focus[0];
    let theme=notes.filter(([k,x])=>k<16&&x===c);
    if(loop%8===0)check(theme.length===4,'theme');
    const log={dots,theme};
    if(loop%2)check(JSON.stringify(log)===JSON.stringify(logs[loop-1]),'repeat');
    logs.push(log)
   }
   const contour=loop=>logs[loop].theme.map(([k,c,m])=>[k,m-logs[loop].theme[0][2]]);
   check(JSON.stringify(contour(0))===JSON.stringify(contour(8)),'return shape');
   check(logs[0].theme[0][1]!==logs[8].theme[0][1],'new player');
   check(logs[4].dots.flat().length<logs[0].dots.flat().length,'breath');
   results.push([genre,logs[0].dots.flat().length,logs[4].dots.flat().length]);
   doc.memory=false;check(arrangement()===null,'bypass')
  }
  doc={...blank(),seed:21,radio:true,lines:[{c:0,w:10,p:[404,300]}]};
  update();radioStep(0);marks=[];for(let k=0;k<64;k++)schedule(k,k,.15);
  check(marks.filter(m=>m.dots.length).length===1,'empty columns');
  audio={currentTime:0};doc.lines=[line(0),line(1)];pin=[line(2)];clean=true;update();
  for(let i=0;i<10;i++){cycleStep=i*64;radioBoundary(i);check(remember().theme.c===(i%8>=4?2:0),'drawing selection')}
  return results
 }"""),flush=True)
 assert not errors,errors
 b.close()
