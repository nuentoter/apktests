import os
from pathlib import Path
from playwright.sync_api import sync_playwright
with sync_playwright() as pw:
 b=pw.chromium.launch(executable_path=os.getenv('CHROME'),args=['--no-sandbox','--disable-gpu'])
 p=b.new_page(viewport=dict(width=360,height=740),has_touch=True)
 errors=[]
 p.on('pageerror',lambda e: errors.append(str(e)))
 p.goto((Path(__file__).parent/'assets/index.html').resolve().as_uri())
 p.wait_for_timeout(200)
 print(errors)
 p.screenshot(path='/tmp/check.png')
 ev=p.evaluate
 assert ev('score.every(s=>!!s[8])')
 p.click('#play')
 p.wait_for_timeout(700)
 print(errors,ev('[running,step,audio.state]'))
 assert ev('running&&step>2')
 p.click('#mixBtn')
 p.locator('#fader8').fill('0')
 p.locator('#fader8').dispatch_event('change')
 assert ev('parse(localStorage.vibe).levels[8]===0 && valueFor(9)===46')
 p.locator('#calm').uncheck()
 assert ev('!doc.calm')
 p.click('#resetMix')
 assert ev('doc.calm && valueFor(8)===42')
 p.click('#mixDone')
 p.click('#guide')
 p.locator('#evolve').uncheck()
 assert ev('parse(localStorage.vibe).evolve===false')
 p.locator('#evolve').check()
 p.locator('#depth').fill('39')
 p.locator('#depth').dispatch_event('change')
 assert ev('doc.fx[0]===39')
 p.click('#close')
 p.select_option('#genre',index=5)
 assert ev('!band() && $("panel").hidden')
 p.select_option('#genre',index=0)
 assert ev('$("depth").value==="39"')
 p.click('#remix')
 assert ev('doc.seed!==4210')
 p.click('#undo')
 assert ev('doc.seed===4210')
 p.click('#new')
 p.tap('#pens button:nth-child(8)')
 p.select_option('#organMenu',index=6)
 assert ev('organId()===5 && parse(localStorage.vibe).organ===6')
 p.click('#undo')
 assert ev('organId()===0')
 p.select_option('#organMenu',index=7)
 assert ev('organId()===6')
 p.select_option('#organMenu',index=0)
 p.tap('#pens button:nth-child(11)')
 for i,label in enumerate(['Bow','Pluck','Stab']):
  p.select_option('#bowStyle',label=label)
  p.mouse.move(30,180+75*i);p.mouse.down();p.mouse.move(310,180+75*i,steps=16);p.mouse.up()
 assert ev('parse(localStorage.vibe).lines.map(l=>l.style).join()==="1,2,3"')
 p.reload()
 assert ev('stringColumns[25].length===3')
 p.click('#new')
 p.tap('#pens button:nth-child(9)')
 p.mouse.move(20,145);p.mouse.down();p.mouse.move(338,515,steps=25);p.mouse.up()
 assert ev('doc.lines[0].c===8 && score.filter(s=>s[8]).length>55')
 p.reload()
 p.wait_for_timeout(200)
 assert ev('doc.lines.length===1')
 p.tap('#erase');p.touchscreen.tap(20,145)
 assert ev('doc.lines.length===0')
 p.click('#undo')
 ev('restoreProject(JSON.stringify(example()))')
 assert ev('doc.lines.length>20')
 for w,h in [(320,570),(740,360),(412,900)]:
  p.set_viewport_size(dict(width=w,height=h))
  assert ev('document.body.scrollWidth<=innerWidth && document.body.scrollHeight<=innerHeight')
 assert not errors,errors
 levels=ev("""async()=>{
 await start();halt();audio=new OfflineAudioContext(1,44100*12,44100);bus=audio.createGain();bus.connect(audio.destination);
 for(let i=0;i<64;i++)schedule(i,i*.15,.15);
 let data=(await audio.startRendering()).getChannelData(0);
 return Array.from({length:4},(_,j)=>Math.sqrt(data.slice(j*105840,(j+1)*105840).reduce((s,x)=>s+x*x,0)/105840))
 }""")
 print('Bar RMS',levels)
 assert min(levels)>.005
 solo=ev("""async()=>{
 doc={...blank(),genre:5,lines:[{c:9,w:12,p:[0,900,1000,0]}]};update();
 audio=new OfflineAudioContext(1,32000*9,32000);bus=audio.createGain();bus.connect(audio.destination);
 for(let k=0;k<64;k++)schedule(k,k*.125,.125);
 let a=(await audio.startRendering()).getChannelData(0);
 return Array.from({length:16},(_,i)=>a.slice(i*16000,i*16000+4800).reduce((s,x)=>Math.max(s,Math.abs(x)),0))
 }""")
 assert min(solo)>.05 and solo[-1]>solo[0],solo
 strings=ev("""async()=>{
 let report=[];
 for(let mode=1;mode<=3;mode++){
  doc={...blank(),genre:4,seed:4210,lines:[{c:10,w:12,p:[0,810,500,120,1000,525],style:mode}]};update();
  audio=new OfflineAudioContext(2,32000*13,32000);bus=audio.createGain();bus.connect(audio.destination);
  let t=0;
  for(let i=0;i<64;i++){schedule(i,t,tickLength(i));t+=tickLength(i)}
  let a=(await audio.startRendering()).getChannelData(0);
  if(!a.every(Number.isFinite))throw Error('invalid output');
  report.push(a.reduce((z,x)=>z+x*x,0)/a.length)
 }
 return report
 }""")
 print('String articulation power',strings)
 assert min(strings)>.000001 and len(set(strings))==3
 organs=ev("""async()=>{
  const levels=[];
  for(let genre=0;genre<6;genre++){
   doc={...blank(),genre,seed:4210,lines:[{c:7,w:17,p:[0,720,247,450]}]};update();
   audio=new OfflineAudioContext(2,32000*5,32000);bus=audio.createGain();bus.connect(audio.destination);
   let t=0;
   for(let i=0;i<16;i++){schedule(i,t,tickLength(i));t+=tickLength(i)}
   let data=(await audio.startRendering()).getChannelData(0);
   levels.push(data.reduce((s,x)=>s+x*x,0)/data.length);
   if(genre===5&&!data.slice(108800).some(v=>Math.abs(v)>.0001))throw Error('hall tail')
  }
  return levels
 }""")
 assert min(organs)>.00001 and len(set(organs))==6,organs
 print('Organ power',organs)
 isolation=ev("""async()=>{
 let results=[];
 for(let [kit,kick] of [[0,0],[0,46],[42,0]]){
  doc={...blank(),genre:2,levels:defaultLevels.slice(),lines:[8,9].map(c=>({c,w:7,p:[0,500,1000,510]}))};
  doc.levels[8]=kit;doc.levels[9]=kick;update();
  audio=new OfflineAudioContext(2,48000,24000);bus=audio.createGain();bus.connect(audio.destination);
  for(let k=0;k<16;k++)schedule(k,k*.1,.1);
  let data=(await audio.startRendering()).getChannelData(0);
  results.push(data.reduce((s,x)=>Math.max(s,Math.abs(x)),0))
 }
 return results
 }""")
 print('Muted, kick only, kit only',isolation)
 assert isolation[0]<.00001 and min(isolation[1:])>.01
 counts=ev("""()=>{
 const out=[];
 for(let genre=0;genre<9;genre++){
  doc={...blank(),genre,seed:42};
  let totals=[];
  for(let h=0;h<=100;h++){
   let events=Array.from({length:64},(_,k)=>drumEvents(k,1000-10*h,k===0));
   if(h<87&&events.flat().includes('roll'))throw Error('premature fill');
   totals.push(events.flat().length)
  }
  if(totals[0]!==8||totals[100]<64||totals.some((x,i)=>i&&x<totals[i-1]))throw Error('drum density');
  out.push([0,25,50,75,100].map(h=>totals[h]))
 }
 return out
 }""")
 print('Drum events per four bars',counts)
 results=ev("""async()=>{
 const old=blank();delete old.genre;
 if(parse(JSON.stringify(old)).genre!==5)throw Error('2.0 migration');
 let report=[];
 for(let genre=0;genre<9;genre++){
  doc={...blank(),genre,seed:4210,lines:names.map((_,c)=>({c,w:17,p:[0,c*84,500,990-c*86,1000,c*84]}))};
  update();
  let sr=32000,b=15/tempo(),t=0;
  audio=new OfflineAudioContext(2,Math.ceil(sr*(b*64+1)),sr);bus=audio.createGain();
  let comp=audio.createDynamicsCompressor();comp.threshold.value=-13;comp.ratio.value=5;master(bus,comp,audio.destination);
  marks=[];
  let kicks=[];
  let createSource=audio.createBufferSource.bind(audio);
  audio.createBufferSource=()=>{
   let src=createSource(),begin=src.start.bind(src);
   src.start=(...args)=>{
    let index=kitBuffers.indexOf(src.buffer);
    if(index>=0&&index%36<6)kicks.push([clockSlot,index]);
    return begin(...args)
   };return src
  };
  if(band()){
   let shapes=new Set();
   for(phase=0;phase<4;phase++)shapes.add(JSON.stringify(names.slice(0,8).map((_,c)=>maskFor(c,48))));
   if(shapes.size<2)throw Error('variation');
   phase=0
  }
  for(let k=0;k<64;k++){
   if(band())for(let c=0;c<8;c++)for(let y of [0,240,670,1000]){
    let m=phrase(c,k,y);
    if(!m.length||m.some(v=>!chord(k).some(n=>(v-n)%12===0)))throw Error('pitch '+[genre,k,c,m]);
   }
   let len=b*(1+(k%2?-1:1)*(band()?.swing||0));
   schedule(k,t,len);t+=len
  }
  if(kicks.length!==16||kicks.some(([k,i],n)=>k!==n*4||i%2!==n%2))throw Error('kick alignment '+JSON.stringify(kicks));
  let output=await audio.startRendering(),data=output.getChannelData(0),right=output.getChannelData(1);
  if(band()&&!data.some((v,i)=>Math.abs(v-right[i])>.0001))throw Error('no stereo');
  if(right.some(x=>!Number.isFinite(x)||Math.abs(x)>.95))throw Error('right channel');
  let counts=names.map((_,c)=>marks.filter(m=>m.dots.some(([v])=>v===c)).length);
  let peak=data.reduce((a,x)=>Math.max(a,Math.abs(x)),0);
  let rms=Math.sqrt(data.reduce((a,x)=>a+x*x,0)/data.length);
  if(!(peak<.95&&rms>.02&&counts.every(n=>n>0)))throw Error('mix '+[genre,peak,rms,counts]);
  report.push([band()?.name||"Classic",counts,peak,rms])
 }
 return report
 }""")
 print(results)
 assert not errors,errors
 b.close()
