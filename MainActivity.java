package com.kings.app;
import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.net.Uri;
import android.webkit.*;
public class MainActivity extends Activity {
 WebView web; ValueCallback<Uri[]> pending;
 public void onCreate(Bundle b){super.onCreate(b); web=new WebView(this); setContentView(web); WebSettings s=web.getSettings(); s.setJavaScriptEnabled(true); s.setDomStorageEnabled(true); s.setAllowFileAccess(true); s.setAllowContentAccess(true); s.setAllowFileAccessFromFileURLs(false); s.setAllowUniversalAccessFromFileURLs(false); s.setDatabaseEnabled(true); web.setWebViewClient(new WebViewClient(){public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest r){if(r.getUrl().getScheme().equals("file"))return false; if(r.getUrl().getScheme().equals("https")||r.getUrl().getScheme().equals("http")){try{startActivity(new Intent(Intent.ACTION_VIEW,r.getUrl()));}catch(Exception ignored){}} return true;}}); web.setWebChromeClient(new WebChromeClient(){public boolean onShowFileChooser(WebView v,ValueCallback<Uri[]> cb,FileChooserParams p){if(pending!=null)pending.onReceiveValue(null);pending=cb;try{startActivityForResult(p.createIntent(),42);}catch(Exception e){pending.onReceiveValue(null);pending=null;}return true;}}); web.loadUrl("file:///android_asset/index.html");}
 protected void onActivityResult(int req,int res,Intent data){super.onActivityResult(req,res,data);if(req==42&&pending!=null){pending.onReceiveValue(WebChromeClient.FileChooserParams.parseResult(res,data));pending=null;}}
 public void onBackPressed(){if(web.canGoBack())web.goBack();else super.onBackPressed();}
}
