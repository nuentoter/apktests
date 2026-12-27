package org.nuentoter.reedloop;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.webkit.*;
import android.widget.Toast;
import java.io.*;
import org.json.JSONObject;

public class Main extends Activity {
    WebView page;
    String pending;
    static final String URL="https://reedloop.invalid/editor";
    public void onCreate(Bundle state){
        super.onCreate(state);
        
        if(state!=null&&state.getBoolean("saved")){
            try(InputStream f=openFileInput("pending")){pending=readStream(f);}
            catch(IOException ex){toast("Please export again");}
        }
        page=new WebView(this);
        page.setBackgroundColor(0xff151721);
        android.widget.FrameLayout frame=new android.widget.FrameLayout(this); frame.addView(page);
        frame.setOnApplyWindowInsetsListener((v,i)->{
            if(android.os.Build.VERSION.SDK_INT>=30){
                android.graphics.Insets a=i.getInsets(android.view.WindowInsets.Type.systemBars()|android.view.WindowInsets.Type.displayCutout());
                v.setPadding(a.left,a.top,a.right,a.bottom);
            }
            return i;
        });
        WebSettings s=page.getSettings();
        s.setAllowFileAccess(false);
        s.setAllowContentAccess(false);
        s.setJavaScriptEnabled(true);
        s.setMediaPlaybackRequiresUserGesture(false);
        s.setDomStorageEnabled(true);
        page.setWebViewClient(new WebViewClient(){
            public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest r){return true;}
        });
        page.addJavascriptInterface(new Files(),"Device");
        setContentView(frame);
        try(InputStream in=getAssets().open("index.html")){
            ByteArrayOutputStream out=new ByteArrayOutputStream();
            byte[] buffer=new byte[4096];
            int n;
            while((n=in.read(buffer))!=-1)out.write(buffer,0,n);
            page.loadDataWithBaseURL(URL,out.toString("UTF-8"),"text/html","UTF-8",null);
        }catch(IOException e){toast("Editor unavailable");}
    }
    public class Files {
        @JavascriptInterface public void save(String json){
            runOnUiThread(()->{
                pending=json;
                choose(new Intent(Intent.ACTION_CREATE_DOCUMENT).putExtra(Intent.EXTRA_TITLE,"Reedloop-Vibe.json"),1);
            });
        }
        @JavascriptInterface public void awake(boolean on){
            runOnUiThread(()->page.setKeepScreenOn(on));
        }
        @JavascriptInterface public void playRadio(){
            runOnUiThread(()->{
                if(radio&&!hidden)startService(new Intent(Main.this,RadioService.class).setAction("play"));
            });
        }
        @JavascriptInterface public void background(boolean on){
            runOnUiThread(()->setRadio(on));
        }
        @JavascriptInterface public void scene(String packed){
            if(packed.length()>700000||!packed.matches("[A-Za-z0-9+/=]+"))return;
            runOnUiThread(()->{
                pending=packed;
                choose(new Intent(Intent.ACTION_CREATE_DOCUMENT).putExtra(Intent.EXTRA_TITLE,"Reedloop-Station.html"),3);
            });
        }
        @JavascriptInterface public void open(){
            runOnUiThread(()->choose(new Intent(Intent.ACTION_OPEN_DOCUMENT),2));
        }
    }
    void choose(Intent i,int code){
        try{startActivityForResult(i.addCategory(Intent.CATEGORY_OPENABLE).setType(code==1?"application/json":code==3?"text/html":"*/*"),code);}
        catch(Exception e){toast("No document picker available");}
    }
    void toast(String msg){Toast.makeText(this,msg,Toast.LENGTH_SHORT).show();}
    protected void onSaveInstanceState(Bundle b){
        super.onSaveInstanceState(b);
        if(pending==null)return;
        try(FileOutputStream file=openFileOutput("pending",MODE_PRIVATE)){
            file.write(pending.getBytes("UTF-8"));
            b.putBoolean("saved",true);
        }catch(IOException e){toast("Please export again");}
    }
    String readStream(InputStream in)throws IOException{
        ByteArrayOutputStream bytes=new ByteArrayOutputStream();
        byte[] buf=new byte[8192];
        int n;
        while((n=in.read(buf))!=-1)bytes.write(buf,0,n);
        return bytes.toString("UTF-8");
    }
    protected void onActivityResult(int code,int result,Intent i){
        super.onActivityResult(code,result,i);
        if(result!=RESULT_OK || i==null)return;
        try{
            if(code==3){
                if(pending==null)throw new IOException();
                try(InputStream in=getAssets().open("index.html")){
                    String html=readStream(in);
                    JSONObject snapshot=new JSONObject(new String(android.util.Base64.decode(pending,0),"UTF-8"));
                    if(snapshot.optBoolean("synth",false)){
                        int a=html.indexOf("/*BANK_BEGIN*/"),z=html.indexOf("/*BANK_END*/");
                        if(a<0||z<a)throw new IOException();
                        html=html.substring(0,a)+"const pcm=[],stringBank=[];"+html.substring(z+"/*BANK_END*/".length());
                    }
                    String scene=html.replace("data-show=\"\"","data-show=\""+pending+"\"");
                    try(OutputStream out=getContentResolver().openOutputStream(i.getData(),"wt")){
                        out.write(scene.getBytes("UTF-8"));
                    }
                }
                pending=null;deleteFile("pending");toast("OBS source exported");
            }else if(code==1){
                if(pending==null)throw new IOException();
                try(OutputStream out=getContentResolver().openOutputStream(i.getData(),"wt")){
                    out.write(pending.getBytes("UTF-8"));
                }
                pending=null;toast("Project exported");
            }else if(code==2){
                try(InputStream in=getContentResolver().openInputStream(i.getData())){
                    ByteArrayOutputStream b=new ByteArrayOutputStream();
                    byte[] buf=new byte[4096];
                    int n;
                    while((n=in.read(buf))!=-1){
                        if(b.size()+n>524288)throw new IOException();
                        b.write(buf,0,n);
                    }
                    page.evaluateJavascript("restoreProject("+JSONObject.quote(b.toString("UTF-8"))+")",null);
                }
            }
        }catch(Exception e){toast("Could not read or write project");}
    }
    boolean radio,hidden;
    void setRadio(boolean on){
        if(on==radio||isDestroyed())return;
        radio=on;
        Intent intent=new Intent(this,RadioService.class);
        if(!on){
            if(RadioService.owner.get()==this){
                RadioService.owner.clear();
                stopService(intent);
            }
            return;
        }
        RadioService.owner=new java.lang.ref.WeakReference<>(this);
        try{startForegroundService(intent);}
        catch(RuntimeException e){radioUnavailable();}
    }
    void radioUnavailable(){
        setRadio(false);
        page.evaluateJavascript("backgroundUnavailable()",null);
        toast("Background audio unavailable. Open Radio to retry.");
    }
    protected void onPause(){
        hidden=true;
        page.evaluateJavascript("leaveEditor()",null);
        super.onPause();
    }
    protected void onResume(){super.onResume();hidden=false;}
    public void onBackPressed(){
        if(radio)moveTaskToBack(true);else super.onBackPressed();
    }
    protected void onDestroy(){setRadio(false);page.destroy();super.onDestroy();}
}
