package it.radura.mindfulness;
import android.app.Activity;
import android.content.Intent;
import android.content.ActivityNotFoundException;
import android.widget.Toast;
import android.os.Bundle;
import android.os.Build;
import android.view.*;
import android.webkit.*;
public class MainActivity extends Activity {
 private static final java.util.Set<String> SOURCES = new java.util.HashSet<>(java.util.Arrays.asList(
  "https://doi.org/10.1016/j.cpr.2023.102370",
  "https://doi.org/10.1111/acps.13225",
  "https://doi.org/10.1590/2237-6089-2016-0051",
  "https://doi.org/10.3390/ijerph192316101",
  "https://pmc.ncbi.nlm.nih.gov/articles/PMC10872959/",
  "https://pmc.ncbi.nlm.nih.gov/articles/PMC9737922/",
  "https://pure.coventry.ac.uk/ws/files/37614063/Binder4.pdf",
  "https://www.nice.org.uk/guidance/cg185",
  "https://www.nice.org.uk/guidance/ng222",
  "https://www.scielo.br/j/trends/a/VvY3qDh5VDJmHVkGCTZbRjr/?lang=en",
  "https://www.who.int/publications/i/item/9789240003927"));
 WebView page;
 public void onCreate(Bundle state){
  super.onCreate(state);
  if(Build.VERSION.SDK_INT>=30) getWindow().setDecorFitsSystemWindows(true);
  getWindow().setStatusBarColor(0xfffaf8f1);
  getWindow().setNavigationBarColor(0xfffaf8f1);
  getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR|View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
  page=new WebView(this);
  page.setBackgroundColor(0xfffaf8f1);
  android.widget.FrameLayout frame=new android.widget.FrameLayout(this);
  frame.addView(page);
  if(Build.VERSION.SDK_INT>=35) {
   frame.setOnApplyWindowInsetsListener((v,i)->{
    android.graphics.Insets a=i.getInsets(WindowInsets.Type.systemBars()|WindowInsets.Type.displayCutout()|WindowInsets.Type.ime());
    v.setPadding(a.left,a.top,a.right,a.bottom);return WindowInsets.CONSUMED;
   });
  }
  setContentView(frame);
  WebSettings s=page.getSettings();
  s.setJavaScriptEnabled(true);s.setDomStorageEnabled(true);s.setAllowFileAccess(false);s.setAllowContentAccess(false);s.setBlockNetworkLoads(true);
  page.setWebViewClient(new WebViewClient(){
   public boolean shouldOverrideUrlLoading(WebView w,WebResourceRequest r){
    if(r.isForMainFrame() && r.hasGesture() && SOURCES.contains(r.getUrl().toString())){
     try {
      startActivity(new Intent(Intent.ACTION_VIEW,r.getUrl()).addCategory(Intent.CATEGORY_BROWSABLE));
     } catch(ActivityNotFoundException | SecurityException e){
      Toast.makeText(MainActivity.this,"Impossibile aprire il link. Controlla che sia disponibile un browser.",Toast.LENGTH_LONG).show();
     }
     return true;
    }
    if(r.isForMainFrame() && r.hasGesture() && "mailto:paradiso.giovanni914@gmail.com".equals(r.getUrl().toString())){
     try {
      startActivity(new Intent(Intent.ACTION_SENDTO,r.getUrl()));
     } catch(ActivityNotFoundException | SecurityException e){
      Toast.makeText(MainActivity.this,"Impossibile aprire la posta. Tieni premuto sull’indirizzo per copiarlo.",Toast.LENGTH_LONG).show();
     }
    }
    return true;
   }
  });
  page.addJavascriptInterface(new Object(){
   @JavascriptInterface public void awake(boolean on){page.post(()->page.setKeepScreenOn(on));}
  },"Radura");
  page.loadUrl("file:///android_asset/index.html");
 }
 public void onBackPressed(){page.evaluateJavascript("window.backApp && backApp()",r->{if(!"true".equals(r))moveTaskToBack(true);});}
 protected void onPause(){page.evaluateJavascript("window.rest && rest()",null);super.onPause();}
}
