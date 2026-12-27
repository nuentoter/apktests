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
        if(state!=null) pending=state.getString("export");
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
        @JavascriptInterface public void open(){
            runOnUiThread(()->choose(new Intent(Intent.ACTION_OPEN_DOCUMENT),2));
        }
    }
    void choose(Intent i,int code){
        try{startActivityForResult(i.addCategory(Intent.CATEGORY_OPENABLE).setType(code==1?"application/json":"*/*"),code);}
        catch(Exception e){toast("No document picker available");}
    }
    void toast(String msg){Toast.makeText(this,msg,Toast.LENGTH_SHORT).show();}
    protected void onSaveInstanceState(Bundle b){super.onSaveInstanceState(b);b.putString("export",pending);}
    protected void onActivityResult(int code,int result,Intent i){
        super.onActivityResult(code,result,i);
        if(result!=RESULT_OK || i==null)return;
        try{
            if(code==1){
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
    protected void onPause(){page.evaluateJavascript("halt()",null);super.onPause();}
    protected void onDestroy(){page.destroy();super.onDestroy();}
}
