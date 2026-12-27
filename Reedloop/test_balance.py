"""Compare the same sketch and seed across the three mixer modes."""
import os,base64
from pathlib import Path
from playwright.sync_api import sync_playwright
with sync_playwright() as pw:
 b=pw.chromium.launch(executable_path=os.getenv('CHROME'),args=['--no-sandbox','--autoplay-policy=no-user-gesture-required'])
 p=b.new_page(viewport={'width':360,'height':740})
 p.set_default_timeout(5000)
 errors=[]
 p.on('pageerror',lambda e:errors.append(str(e)))
 p.goto((Path(__file__).parent/'assets/index.html').resolve().as_uri())
 p.click('#mixBtn')
 assert p.input_value('#balance')=='Balanced'
 p.select_option('#balance',index=2)
 assert p.evaluate('parse(atob(packageScene())).balance===2')
 p.reload()
 assert p.evaluate('doc.balance===2')
 p.click('#mixBtn')
 p.screenshot(path='/tmp/mix33.png')
 p.click('#mixDone')
 p.evaluate("""async()=>{
  await start();halt();
  doc={...example(),genre:0,radio:true,seed:4210};
  window.original=doc.lines;
  for(let mode=0;mode<3;mode++){
   doc.balance=mode;
   doc.lines=names.map((_,c)=>({c,w:15,p:[0,500,1000,500]}));
   update();
   let full=mixPlan(0);
   if(!full.settings.every(x=>[x.gain,x.eq,x.hz].every(Number.isFinite)))throw Error('invalid target');
   if(mode===0&&!full.settings.every(x=>x.gain===1))throw Error('manual');
   if(mode&&full.settings[10].hz<=cuts[10])throw Error('strings');
   doc.levels=Array(11).fill(0);
   if(mixPlan(0).mass!==0)throw Error('muted');
   delete doc.levels
  }
 }""")
 for sparse in [False,True]:
  values=[]
  for mode in range(3):
   result=p.evaluate("""async ([mode,sparse])=>{
    doc.balance=mode;
    doc.lines=sparse?[{c:6,w:12,p:[0,500,1000,500]}]:original;
    update();
    const sr=32000;
    audio=new OfflineAudioContext(2,Math.ceil(sr*(64*15/tempo()+.4)),sr);
    bus=audio.createGain();master(bus,audio.createDynamicsCompressor(),audio.destination);
    let t=.04;
    for(let k=0;k<64;k++){radioStep(k);schedule(k,t,tickLength(k));t+=tickLength(k)}
    const out=await audio.startRendering(),raw=new Int16Array(out.length*2);
    let energy=0,peak=0;
    for(let c=0;c<2;c++){
     const samples=out.getChannelData(c);
     for(let j=0;j<samples.length;j++){
      let x=samples[j];
      energy+=x*x;peak=Math.max(peak,Math.abs(x));
      raw[2*j+c]=x*32767*Math.min(1,(out.length-j)/4000)
     }
    }
    let str='';
    if(!sparse){
     let bytes=new Uint8Array(raw.buffer);
     for(let i=0;i<bytes.length;i+=16384)str+=String.fromCharCode(...bytes.subarray(i,i+16384))
    }
    return [Math.sqrt(energy/raw.length),peak,btoa(str)]
   }""",[mode,sparse])
   rms,peak,encoded=result
   print(sparse,mode,rms,peak,flush=True)
   assert 0<rms<peak<.79
   values.append(rms)
   if not sparse and os.getenv('MIX_DEMO'):
    Path(os.environ['MIX_DEMO']+str(mode)+'.pcm').write_bytes(base64.b64decode(encoded))
  assert values[2]<values[1]
  assert (values[1]>values[0])==sparse
 assert not errors,errors
 b.close()
