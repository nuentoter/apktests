package org.nuentoter.forest;
import android.app.Activity;
import android.os.Bundle;
import android.graphics.*;
import android.view.*;
import java.util.*;
public class MainActivity extends Activity {
 Aquarium aquarium; String history=""; void record(String event){history="Day "+(int)(ageHours/24)+": "+event+"\n"+history;if(history.length()>12000)history=history.substring(0,12000);} void backup(){persist();org.json.JSONObject j=new org.json.JSONObject(save.getAll());android.content.Intent i=new android.content.Intent(android.content.Intent.ACTION_CREATE_DOCUMENT).setType("application/json").putExtra(android.content.Intent.EXTRA_TITLE,"octopus-save.json");pendingBackup=j.toString();startActivityForResult(i,91);} boolean restoring=false; String pendingBackup=""; void restoreBackup(){startActivityForResult(new android.content.Intent(android.content.Intent.ACTION_OPEN_DOCUMENT).setType("application/json").addCategory(android.content.Intent.CATEGORY_OPENABLE),92);} @Override protected void onActivityResult(int req,int result,android.content.Intent data){super.onActivityResult(req,result,data);if(result!=RESULT_OK||data==null||data.getData()==null)return;try{if(req==91){try(java.io.OutputStream out=getContentResolver().openOutputStream(data.getData())){out.write(pendingBackup.getBytes(java.nio.charset.StandardCharsets.UTF_8));}message="Backup exported.";}else if(req==92){java.io.ByteArrayOutputStream bytes=new java.io.ByteArrayOutputStream();try(java.io.InputStream in=getContentResolver().openInputStream(data.getData())){byte[] buf=new byte[4096];int n;while((n=in.read(buf))!=-1){bytes.write(buf,0,n);if(bytes.size()>65536)throw new Exception("Large backup");}}org.json.JSONObject j=new org.json.JSONObject(bytes.toString("UTF-8"));if(!j.has("personality")||!j.has("hunger"))throw new Exception("Invalid backup");android.content.SharedPreferences.Editor ed=save.edit();for(java.util.Map.Entry<String,?> e:save.getAll().entrySet()){String k=e.getKey();if(!j.has(k))continue;Object v=e.getValue();if(v instanceof Integer){int x=j.getInt(k);if(k.equals("location")&&(x<0||x>4)||k.equals("personality")&&(x<0||x>3)||k.equals("arms")&&(x<6||x>12)||k.equals("extraEyes")&&(x<0||x>3))throw new Exception("Invalid trait");ed.putInt(k,x);}else if(v instanceof Float){double x=j.getDouble(k);if(!Double.isFinite(x)||Math.abs(x)>10000000)throw new Exception("Invalid number");ed.putFloat(k,(float)x);}else if(v instanceof Long)ed.putLong(k,j.getLong(k));else if(v instanceof Boolean)ed.putBoolean(k,j.getBoolean(k));else if(v instanceof String)ed.putString(k,j.getString(k));}new android.app.AlertDialog.Builder(this).setTitle("Replace current pet?").setMessage("Importing replaces your current progress.").setNegativeButton("Cancel",null).setPositiveButton("Restore",(d,w)->{advance();persist();ed.commit();restoring=true;recreate();}).show();}}catch(Exception ex){message="Backup operation failed.";}} int discoveries=0,adaptations=0; long eventUntil=0; int encounter=-1; String[] mysteries={"Moon jelly","Ghost ray","Lantern fish","Ancient signal","Living crystal","Pearl nautilus","Abyssal visitor","Alien glyph"}; boolean sound=false; android.media.AudioTrack ocean; int audioScene=-1; boolean audioAlien=false; void stopOcean(){if(ocean!=null){ocean.release();ocean=null;}} void updateOcean(){if(!sound){stopOcean();return;}if(ocean!=null&&audioScene==location&&audioAlien==artifact)return;stopOcean();audioScene=location;audioAlien=artifact;try{int rate=16000,n=rate*8;short[] pcm=new short[n];Random r=new Random(82+location);double low=0;for(int i=0;i<n;i++){double t=i/(double)rate;low=.985*low+.015*(r.nextDouble()*2-1);double wave=low*6500+Math.sin(2*Math.PI*(45+location*8)*t)*180+Math.sin(2*Math.PI*110*t)*90;if(artifact)wave+=Math.sin(2*Math.PI*220*t)*180*(1+Math.sin(2*Math.PI*.5*t));double fade=Math.min(1,Math.min(i,n-1-i)/800.0);pcm[i]=(short)(wave*fade);}ocean=new android.media.AudioTrack.Builder().setAudioAttributes(new android.media.AudioAttributes.Builder().setUsage(android.media.AudioAttributes.USAGE_GAME).setContentType(android.media.AudioAttributes.CONTENT_TYPE_MUSIC).build()).setAudioFormat(new android.media.AudioFormat.Builder().setSampleRate(rate).setEncoding(android.media.AudioFormat.ENCODING_PCM_16BIT).setChannelMask(android.media.AudioFormat.CHANNEL_OUT_MONO).build()).setTransferMode(android.media.AudioTrack.MODE_STATIC).setBufferSizeInBytes(n*2).build();ocean.write(pcm,0,n);ocean.setLoopPoints(0,n,-1);ocean.setVolume(.45f);ocean.play();}catch(Exception ex){stopOcean();}} int location=0,decor=0,expeditions=0; long nextSearch=0; String[] places={"Home Aquarium","Coral Gardens","Sunken Wreck","Abyssal Trench","Alien Ruins"}; int[] odds={0,12,25,40,65}; float ageHours=0,development=0,armLength=1,bodyWidth=1,metabolism=1,swimGene=1; int mutations=0,geneColor=0,extraEyes=0,arms=8,pattern=0; boolean artifact=false; long nextArtifact=0; Random genes=new Random(); String stage(){return development<12?"Hatchling":development<48?"Juvenile":development<120?"Adolescent":"Adult";} float size(){return .55f+.45f*Math.min(1,development/120f);} void evolve(){if(!artifact)return;artifact=false;mutations++;adaptations|=1<<genes.nextInt(4);geneColor=Color.HSVToColor(new float[]{genes.nextFloat()*360,.45f+genes.nextFloat()*.4f,.65f+genes.nextFloat()*.35f});armLength=Math.max(.7f,Math.min(1.5f,armLength+(genes.nextFloat()-.5f)*.45f));bodyWidth=Math.max(.75f,Math.min(1.25f,bodyWidth+(genes.nextFloat()-.5f)*.3f));metabolism=Math.max(.55f,Math.min(1.5f,metabolism+(genes.nextFloat()-.5f)*.4f));swimGene=Math.max(.6f,Math.min(1.6f,swimGene+(genes.nextFloat()-.5f)*.5f));extraEyes=Math.min(3,extraEyes+genes.nextInt(2));arms=Math.max(6,Math.min(12,arms+genes.nextInt(3)-1));pattern=1+genes.nextInt(3);nextArtifact=System.currentTimeMillis()+86400000L;message="Xenolith absorbed. Evolution "+mutations;record("Evolution "+mutations+": "+arms+" arms, "+(2+extraEyes)+" eyes, color #"+Integer.toHexString(geneColor));persist();} float trust=0; int shells=0, visits=0; long lastVisit=0; int personality; float mood=75; long startled=0; String[] traits={"Curious","Shy","Mischievous","Affectionate"}; String emotion(){return sleeping?"Sleepy":health<35?"Unwell":hunger<30?"Hungry":clean<30?"Uncomfortable":energy<25?"Tired":android.os.SystemClock.uptimeMillis()<startled?"Startled":mood>80?"Delighted":mood<35?"Lonely":"Content";} int tint(int normal){String e=emotion();int dest=e.equals("Delighted")?0xffedac65:e.equals("Startled")?0xffd34d62:e.equals("Unwell")||e.equals("Lonely")?0xff7189b5:e.equals("Sleepy")?0xff8574b1:e.equals("Hungry")?0xffc69b62:normal;if(mutations>0)normal=Color.rgb((Color.red(normal)+Color.red(geneColor))/2,(Color.green(normal)+Color.green(geneColor))/2,(Color.blue(normal)+Color.blue(geneColor))/2);return Color.rgb((Color.red(normal)+Color.red(dest))/2,(Color.green(normal)+Color.green(dest))/2,(Color.blue(normal)+Color.blue(dest))/2);} android.content.SharedPreferences save; float hunger=80,clean=85,energy=90,health=100; boolean sleeping=false; long last; String message="Your little octopus is happy."; float foodX=160,foodY=250; long fed=0;
 @Override public void onCreate(Bundle b){super.onCreate(b);save=getSharedPreferences("octopus",0);history=save.getString("history","");discoveries=save.getInt("discoveries",0);adaptations=save.getInt("adaptations",0);sound=save.getBoolean("sound",false);location=save.getInt("location",0);decor=save.getInt("decor",0);expeditions=save.getInt("expeditions",0);nextSearch=save.getLong("nextSearch",0);ageHours=save.getFloat("ageHours",0);development=save.getFloat("development",0);armLength=save.getFloat("armLength",1);bodyWidth=save.getFloat("bodyWidth",1);metabolism=save.getFloat("metabolism",1);swimGene=save.getFloat("swimGene",1);mutations=save.getInt("mutations",0);geneColor=save.getInt("geneColor",0);extraEyes=save.getInt("extraEyes",0);arms=save.getInt("arms",8);pattern=save.getInt("pattern",0);artifact=save.getBoolean("artifact",false);nextArtifact=save.getLong("nextArtifact",System.currentTimeMillis()+600000);trust=save.getFloat("trust",0);shells=save.getInt("shells",0);visits=save.getInt("visits",0);lastVisit=save.getLong("lastVisit",0);if(System.currentTimeMillis()-lastVisit>1800000){visits++;lastVisit=System.currentTimeMillis();}personality=save.getInt("personality",new Random().nextInt(4));mood=save.getFloat("mood",75);hunger=save.getFloat("hunger",80);clean=save.getFloat("clean",85);energy=save.getFloat("energy",90);health=save.getFloat("health",100);sleeping=save.getBoolean("sleeping",false);last=save.getLong("last",System.currentTimeMillis());advance();persist();aquarium=new Aquarium();if(trust>=30)message="Your octopus recognizes you!";setContentView(aquarium);}
 @Override protected void onResume(){super.onResume();if(aquarium!=null){advance();persist();aquarium.active=true;aquarium.invalidate();updateOcean();}}
 @Override protected void onPause(){aquarium.active=false;stopOcean();if(!restoring){advance();persist();}super.onPause();}
 float clamp(float v){return Math.max(0,Math.min(100,v));}
 void advance(){long now=System.currentTimeMillis();float h=Math.min(72,Math.max(0,now-last)/3600000f);last=now;String previousStage=stage();while(h>0){float step=Math.min(h,.25f);simulate(step);h-=step;}if(!previousStage.equals(stage()))record("Reached "+stage());} void simulate(float h){ageHours+=h;development+=h*(hunger>45&&clean>40&&health>50?1:.2f);mood=clamp(mood+h*(hunger>50&&clean>50&&energy>30?0.4f:-2));hunger=clamp(hunger-h*2*metabolism*((adaptations&8)!=0?.8f:1f));clean=clamp(clean-h*1.5f*((adaptations&2)!=0?.7f:1f));energy=clamp(energy+h*(sleeping?12:((adaptations&4)!=0?-2:-3)));if(sleeping&&energy>=100)sleeping=false;health=clamp(health+h*(hunger<20||clean<20||energy<10?-2:1));}
 void persist(){save.edit().putString("history",history).putInt("discoveries",discoveries).putInt("adaptations",adaptations).putBoolean("sound",sound).putInt("location",location).putInt("decor",decor).putInt("expeditions",expeditions).putLong("nextSearch",nextSearch).putFloat("ageHours",ageHours).putFloat("development",development).putFloat("armLength",armLength).putFloat("bodyWidth",bodyWidth).putFloat("metabolism",metabolism).putFloat("swimGene",swimGene).putInt("mutations",mutations).putInt("geneColor",geneColor).putInt("extraEyes",extraEyes).putInt("arms",arms).putInt("pattern",pattern).putBoolean("artifact",artifact).putLong("nextArtifact",nextArtifact).putFloat("trust",trust).putInt("shells",shells).putInt("visits",visits).putLong("lastVisit",lastVisit).putInt("personality",personality).putFloat("mood",mood).putFloat("hunger",hunger).putFloat("clean",clean).putFloat("energy",energy).putFloat("health",health).putBoolean("sleeping",sleeping).putLong("last",last).apply();}
 String journal(){StringBuilder b=new StringBuilder("Rare discoveries: "+Integer.bitCount(discoveries)+"/8");for(int i=0;i<mysteries.length;i++)b.append("\n").append((discoveries&(1<<i))!=0?mysteries[i]:"???");b.append("\n\nAdaptations:");String[] a={"Bioluminescence","Water resilience","Energy efficiency","Efficient metabolism"};for(int i=0;i<4;i++)if((adaptations&(1<<i))!=0)b.append("\n").append(a[i]);return b.toString();}
 void travel(){new android.app.AlertDialog.Builder(this).setTitle("Explore the ocean").setItems(places,(d,w)->{if(w!=0&&(sleeping||energy<15)){message="Rest before exploring.";return;}if(w!=location&&w!=0){energy=clamp(energy-5);expeditions++;}location=w;record("Visited "+places[w]);encounter=-1;aquarium.makeBackground();message="Arrived: "+places[w];persist();aquarium.invalidate();}).show();}
 void search(){advance();long now=System.currentTimeMillis();if(location==0){new android.app.AlertDialog.Builder(this).setTitle("Decorate your aquarium").setItems(new String[]{"Natural","Crystal garden","Shell garden"},(d,w)->{decor=w;message="Aquarium decoration updated.";aquarium.makeBackground();persist();}).show();return;}if(sleeping||energy<10){message="Too tired to search.";return;}if(now<nextSearch){message="Search again in "+((nextSearch-now+59999)/60000)+" min.";return;}energy=clamp(energy-5);nextSearch=now+120000;if(!artifact&&now>=nextArtifact&&genes.nextInt(100)<odds[location]){artifact=true;message="A Xenolith glows on the seabed!";}else if(genes.nextInt(100)<35){encounter=(location-1)*2+genes.nextInt(2);eventUntil=android.os.SystemClock.uptimeMillis()+45000;message="Something unusual approaches...";}else{shells++;message="Found an unusual shell.";}persist();}
 void care(int action){advance();switch(action){case 0:if(sleeping){message="Let your pet sleep first.";break;}if(hunger>=95){message="Your pet is full.";break;}hunger=clamp(hunger+24);mood=clamp(mood+8);trust=clamp(trust+1);clean=clamp(clean-5);fed=android.os.SystemClock.uptimeMillis();foodX=aquarium.x;foodY=aquarium.y-45;message="A tasty shrimp!";break;case 1:clean=clamp(clean+35);mood=clamp(mood+5);trust=clamp(trust+1);message="Fresh, clear seawater.";break;case 2:sleeping=!sleeping;message=sleeping?"Time for a little nap.":"Good morning, little one!";break;case 3:if(hunger>40&&clean>40&&energy>30){health=clamp(health+12);message=health>=100?"Your pet is healthy.":"Your pet is recovering.";}else message="Food, clean water and rest come first.";break;}persist();aquarium.invalidate();}
    /** The activity owns the simulation; the renderer owns presentation and world-space hit testing. */
    class Aquarium extends View {
        final InkScene scene=new InkScene(MainActivity.this);
        final InkCreature creature=new InkCreature();
        final InkInterface ui=new InkInterface();
        final InkBrush b=new InkBrush();
        final Random rng=new Random(77);
        final float surfaceY=InkScene.SURFACE;
        float cameraY=0, targetX=160,targetY=218,x=160,y=218,vx=0,vy=0;
        float scale=1, offsetX=0,offsetY=0,logicalHeight=710,viewH=470;
        boolean active=true, shellVisible=true, worldGesture=false;
        int toy=0,pressed=-1,sceneLocation=location;
        float toyX=160,toyY=200;
        long start=android.os.SystemClock.uptimeMillis(),touched=start,lastTick=0,lastSave=0,
                toyUntil=0,lastPlay=0,nextShell=0,previousFrame=0;
        Aquarium(){
            super(MainActivity.this);
            setContentDescription("Octopus. Tap or drag in the water to swim. Care and exploration controls are in the frame.");
            setFocusable(true);setClickable(true);
        }
        void makeBackground(){
            if(sceneLocation!=location){
                sceneLocation=location;
                x=targetX=160;y=targetY=218;cameraY=0;
                vx=vy=0;toyUntil=0;touched=android.os.SystemClock.uptimeMillis();
            }
            invalidate();
        }
        @Override protected void onSizeChanged(int w,int h,int oldW,int oldH){
            super.onSizeChanged(w,h,oldW,oldH);
            // Fill a phone's portrait screen; guard square/foldable displays against a cramped viewport.
            scale=Math.min(w/320f,h/520f);
            if(scale<=0)scale=1;
            logicalHeight=h/scale;viewH=logicalHeight-InkInterface.TOP-InkInterface.BOTTOM;
            offsetX=(w-320*scale)/2;offsetY=0;
            ui.layout(logicalHeight);
        }
        float screenScale(){return scale;}
        float cameraLimit(){return Math.max(surfaceY,InkScene.FLOOR-viewH);}
        float bound(float v,float min,float max){return Math.max(min,Math.min(max,v));}
        private void step(long now,float t){
            float dt=previousFrame==0?1f/60f:bound((now-previousFrame)/1000f,0,.055f);
            previousFrame=now;
            if(sleeping){targetX=259;targetY=350;}
            else if(now<toyUntil){
                targetX=toyX;targetY=toyY+12;
                if(Math.hypot(x-targetX,y-targetY)<13&&now-lastPlay>2500){
                    lastPlay=now;energy=clamp(energy-2);mood=clamp(mood+4);trust=clamp(trust+1);
                    toyUntil=0;message="Your octopus caught the toy!";persist();
                }
            }else if(now-touched>8000){
                targetX=160+InkBrush.sin(t*(personality==2?.48f:.24f))*(personality==1?30:65);
                targetY=bound(y+InkBrush.cos(t*.35f)*12,surfaceY+63,365);
            }
            float stiffness=(sleeping?1.2f:2.2f)*bound(swimGene,.6f,1.6f);
            float weight=1-(float)Math.exp(-stiffness*dt);
            float dx=(targetX-x)*weight,dy=(targetY-y)*weight;
            if(dt>0){vx+=(dx/dt-vx)*Math.min(1,dt*6);vy+=(dy/dt-vy)*Math.min(1,dt*6);}
            x+=dx;y+=dy;
            float desired=bound(y-viewH*.48f,surfaceY,cameraLimit());
            cameraY=bound(cameraY+(desired-cameraY)*(1-(float)Math.exp(-6*dt)),surfaceY,cameraLimit());
            if(!shellVisible&&now>=nextShell)shellVisible=true;
            if(now-lastTick>=1000){
                lastTick=now;advance();updateOcean();
                if(now-lastSave>=30000){lastSave=now;persist();}
            }
        }
        @Override protected void onDraw(Canvas canvas){
            super.onDraw(canvas);
            canvas.drawColor(InkBrush.PAPER);
            long now=android.os.SystemClock.uptimeMillis();float t=(now-start)/1000f;
            step(now,t);
            canvas.save();canvas.translate(offsetX,offsetY);canvas.scale(scale,scale);
            canvas.save();canvas.clipRect(0,InkInterface.TOP,320,InkInterface.TOP+viewH);
            canvas.translate(0,InkInterface.TOP-cameraY);
            scene.background(canvas,location,t,cameraY,viewH);
            if(encounter>=0&&now<eventUntil)scene.encounter(canvas,encounter,262,190,t);
            if(artifact)scene.crystal(canvas,160,365,10,t,true);
            if(shellVisible)scene.shell(canvas,52,378,.68f);
            if(now<toyUntil)scene.toy(canvas,toy,toyX,toyY,t);
            creature.draw(canvas,MainActivity.this,x,y,t,vx,vy);
            if(fed>0&&now-fed<1800){
                float f=(now-fed)/1800f;
                scene.shrimp(canvas,foodX+(x-foodX)*f,foodY+(y-foodY)*f,t);
            }
            scene.foreground(canvas,location,decor,t,cameraY,viewH);
            if(clean<60)b.box(canvas,0,cameraY,320,cameraY+viewH,InkBrush.alpha(0xff687144,(int)((60-clean)*.9f)));
            if(sleeping)b.box(canvas,0,cameraY,320,cameraY+viewH,0x33202e41);
            canvas.restore();
            ui.draw(canvas,MainActivity.this,logicalHeight,(y-surfaceY)/20,pressed);
            canvas.restore();
            if(active)postInvalidateOnAnimation();
        }
        void journalDialog(){
            new android.app.AlertDialog.Builder(MainActivity.this).setTitle("Discovery journal")
                .setMessage(journal()+"\nShells found: "+shells+"\nVisits: "+visits+"\nTrust: "+(int)trust+"%")
                .setNeutralButton("History",(d,w)->new android.app.AlertDialog.Builder(MainActivity.this)
                    .setTitle("Life history").setMessage(history.isEmpty()?"Your story is just beginning.":history)
                    .setPositiveButton("Close",null).show())
                .setNegativeButton("Backup",(d,w)->new android.app.AlertDialog.Builder(MainActivity.this)
                    .setTitle("Save portability").setItems(new String[]{"Export save","Import save"},
                        (dd,ww)->{if(ww==0)backup();else restoreBackup();}).show())
                .setPositiveButton("Close",null).show();
        }
        void performAction(int id){
            switch(id){
                case InkInterface.SOUND:
                    sound=!sound;message=sound?"Ocean ambience on.":"Ocean ambience off.";persist();updateOcean();break;
                case InkInterface.FEED:care(0);break;
                case InkInterface.CLEAN:care(1);break;
                case InkInterface.SLEEP:care(2);break;
                case InkInterface.CARE:care(3);break;
                case InkInterface.TRAVEL:travel();break;
                case InkInterface.SEARCH:search();break;
                case InkInterface.JOURNAL:journalDialog();break;
                case InkInterface.BUBBLE:case InkInterface.BALL:
                    if(!sleeping&&energy>10){
                        toy=id==InkInterface.BUBBLE?0:1;
                        toyX=85+rng.nextInt(150);
                        toyY=bound(y-35+rng.nextInt(71),surfaceY+75,349);
                        toyUntil=android.os.SystemClock.uptimeMillis()+12000;
                        message="Watch your octopus chase the toy.";
                    }else message="Your pet needs rest.";
                    break;
            }
            invalidate();
        }
        boolean inWater(float xx,float yy){
            return xx>=0&&xx<=320&&yy>=InkInterface.TOP&&yy<logicalHeight-InkInterface.BOTTOM;
        }
        void swimTo(float xx,float yy){
            if(sleeping)return;
            targetX=bound(xx,58,262);
            targetY=bound(yy-InkInterface.TOP+cameraY,surfaceY+63,365);
            touched=android.os.SystemClock.uptimeMillis();
            toyUntil=0;
        }
        void tapWorld(float xx,float yy){
            float wy=yy-InkInterface.TOP+cameraY;
            long now=android.os.SystemClock.uptimeMillis();
            if(encounter>=0&&now<eventUntil&&Math.abs(xx-262)<28&&Math.abs(wy-190)<32){
                discoveries|=1<<encounter;message="Discovered: "+mysteries[encounter];record(message);
                encounter=-1;persist();return;
            }
            if(artifact&&Math.abs(xx-160)<24&&Math.abs(wy-365)<25){
                new android.app.AlertDialog.Builder(MainActivity.this).setTitle("Xenolith discovered")
                    .setMessage("Absorb this alien artifact? Your pet will permanently evolve unpredictable physical and biological traits.")
                    .setPositiveButton("Evolve",(d,w)->evolve()).setNegativeButton("Not now",null).show();return;
            }
            if(shellVisible&&Math.abs(xx-52)<19&&Math.abs(wy-378)<18){
                shells++;shellVisible=false;nextShell=now+120000;
                message="A new shell for your collection.";persist();return;
            }
            if(sleeping){message="Your pet is sleeping. Tap Wake first.";return;}
            if(personality==1&&now-touched<500){startled=now+3500;mood=clamp(mood-3);}
            else{
                mood=clamp(mood+(personality==3?3:1));
                if(now-touched>2500)trust=clamp(trust+(personality==3?1.5f:.5f));
            }
            persist();swimTo(xx,yy);worldGesture=true;
        }
        @Override public boolean onTouchEvent(MotionEvent e){
            if(scale<=0)return true;
            float xx=(e.getX()-offsetX)/scale,yy=(e.getY()-offsetY)/scale;
            switch(e.getActionMasked()){
                case MotionEvent.ACTION_DOWN:
                    pressed=ui.hit(xx,yy);worldGesture=false;
                    if(pressed<0&&inWater(xx,yy))tapWorld(xx,yy);
                    invalidate();return true;
                case MotionEvent.ACTION_MOVE:
                    if(worldGesture&&inWater(xx,yy))swimTo(xx,yy);
                    if(pressed>=0&&pressed!=ui.hit(xx,yy)){pressed=-1;invalidate();}
                    return true;
                case MotionEvent.ACTION_UP:
                    int id=pressed;pressed=-1;worldGesture=false;
                    if(id>=0&&ui.hit(xx,yy)==id){performClick();performAction(id);}
                    invalidate();return true;
                case MotionEvent.ACTION_CANCEL:
                    pressed=-1;worldGesture=false;invalidate();return true;
            }
            return true;
        }
        @Override public boolean performClick(){super.performClick();return true;}
    }
}
