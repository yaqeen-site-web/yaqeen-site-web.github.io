package com.yaqeen.trade;
import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Message;
import android.webkit.*;

public class MainActivity extends Activity {
  WebView w;
  boolean external(String u){
    if(u==null||u.startsWith("file:///android_asset/")) return false;
    try{ startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(u))); }catch(Exception e){}
    return true;
  }
  @Override protected void onCreate(Bundle b){
    super.onCreate(b);
    w=new WebView(this);
    w.setBackgroundColor(0xFF080C16);
    setContentView(w);
    WebSettings s=w.getSettings();
    s.setJavaScriptEnabled(true); s.setDomStorageEnabled(true);
    s.setAllowFileAccess(true); s.setAllowFileAccessFromFileURLs(true); s.setAllowUniversalAccessFromFileURLs(true);
    s.setSupportMultipleWindows(true); s.setJavaScriptCanOpenWindowsAutomatically(true);
    s.setBlockNetworkLoads(true);
    w.setWebViewClient(new WebViewClient(){
      @Override public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r){ return external(r.getUrl().toString()); }
    });
    w.setWebChromeClient(new WebChromeClient(){
      @Override public boolean onCreateWindow(WebView v, boolean d, boolean g, Message m){
        WebView t=new WebView(MainActivity.this);
        t.setWebViewClient(new WebViewClient(){
          @Override public boolean shouldOverrideUrlLoading(WebView x, WebResourceRequest r){ external(r.getUrl().toString()); return true; }
        });
        ((WebView.WebViewTransport)m.obj).setWebView(t); m.sendToTarget(); return true;
      }
    });
    if(b==null) w.loadUrl("file:///android_asset/index.html"); else w.restoreState(b);
  }
  @Override protected void onSaveInstanceState(Bundle o){ super.onSaveInstanceState(o); w.saveState(o); }
  @Override public void onBackPressed(){ if(w.canGoBack()) w.goBack(); else super.onBackPressed(); }
}
