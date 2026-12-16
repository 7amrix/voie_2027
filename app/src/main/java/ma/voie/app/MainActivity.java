package ma.voie.app;
import android.app.Activity;
import android.os.*;
import android.webkit.*;
public class MainActivity extends Activity {
  @Override public void onCreate(Bundle b) {
    super.onCreate(b);
    WebView w = new WebView(this);
    w.getSettings().setJavaScriptEnabled(true);
    w.getSettings().setDomStorageEnabled(true);
    w.addJavascriptInterface(new Object() {
      @JavascriptInterface public void sync(String json) { Reminders.save(getApplicationContext(), json); }
    }, "Android");
    setContentView(w);
    w.loadUrl("file:///android_asset/index.html");
    if (Build.VERSION.SDK_INT >= 33) requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"}, 1);
  }
}
