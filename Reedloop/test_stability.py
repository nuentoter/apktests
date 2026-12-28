from playwright.sync_api import sync_playwright
from pathlib import Path
import os
with sync_playwright() as pw:
 b=pw.chromium.launch(executable_path=os.getenv('CHROME'),args=['--no-sandbox','--autoplay-policy=no-user-gesture-required'])
 p=b.new_page()
 errors=[]
 p.on("pageerror",lambda e:errors.append(str(e)))
 src=Path(os.getenv('SOURCE',Path(__file__).parent/'assets/index.html'))
 p.goto(src.resolve().as_uri())
 result=p.evaluate("""async()=>{
  if(typeof smooth!=='undefined')smooth=true;
  doc={...example(),radio:true,genre:2,feel:2};update();
  let scheduled=[],orig=radioColumn;
  radioColumn=(k,t,b)=>{scheduled.push([k,t-audio.currentTime]);orig(k,t,b)};
  await start();
  await new Promise(r=>setTimeout(r,1000));
  tick();
  const startTime=performance.now();
  while(performance.now()-startTime<265){}
  tick();
  await new Promise(r=>setTimeout(r,400));
  halt();radioColumn=orig;
  let lost=scheduled.filter(([k],i)=>k!==i%64).length;
  return [lost,Math.min(...scheduled.map(a=>a[1]))]
 }""")
 print('Out of sequence, minimum scheduling lead',result,flush=True)
 if not os.getenv('SOURCE'):assert result[0]==0 and result[1]>0
 for g in range(6):
  peak,rms,nodes=p.evaluate("""async genre=>{
   doc={...blank(),genre,radio:true,seed:4210,levels:Array(11).fill(120),
     lines:names.map((_,c)=>({c,w:17,p:[0,c*92,500,990-c*97,1000,c*92]}))};
   update();let sr=32000,t=.04,nodes=0;
   audio=new OfflineAudioContext(2,Math.ceil(sr*(32*15/tempo()+.25)),sr);
   for(const type of ['createOscillator','createBufferSource']){
    const make=audio[type].bind(audio);
    audio[type]=()=>{nodes++;return make()}
   }
   bus=audio.createGain();master(bus,audio.createDynamicsCompressor(),audio.destination);
   for(let k=0;k<32;k++){let b=tickLength(k);schedule(k,t,b);t+=b}
   const out=await audio.startRendering();
   let peak=0,power=0;
   for(let ch=0;ch<2;ch++)for(let x of out.getChannelData(ch)){peak=Math.max(peak,Math.abs(x));power+=x*x}
   return [peak,Math.sqrt(power/(out.length*2)),nodes]
  }""",g)
  print(g,peak,rms,nodes,flush=True)
  assert 0.005<rms and 0<peak<.8
 assert not errors,errors
 b.close()
