package app.dinnerdial;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.view.WindowManager;
import android.webkit.JavascriptInterface;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;

/**
 * Shows the app bundled in assets/index.html. Everything is on the phone and works offline.
 * The internet is used for one thing: opening a recipe link the person pastes in.
 */
public class MainActivity extends Activity {
    private WebView web;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        // Keep the screen on so cooking timers can sound.
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        web = new WebView(this);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setMediaPlaybackRequiresUserGesture(false);
        web.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r) {
                if (!"https".equals(r.getUrl().getScheme())) return false;
                try {
                    startActivity(new Intent(Intent.ACTION_VIEW, r.getUrl()));
                } catch (ActivityNotFoundException ignored) { }
                return true;
            }
        });
        // Only the bundled page ever loads in this WebView (links open in the browser), so only it can call this.
        web.addJavascriptInterface(new Phone(s.getUserAgentString()), "Phone");
        setContentView(web);
        web.loadUrl("file:///android_asset/index.html");
    }

    /** window.Phone in index.html. The answer goes back through window.gotPage(ok, blocks or reason). */
    private class Phone {
        private final String agent;

        Phone(String agent) { this.agent = agent; }

        /** Matches the strip behind the clock to the look picked in Settings. */
        @JavascriptInterface
        public void bars(String color, boolean darkIcons) {
            final int c;
            try {
                c = Color.parseColor(color);
            } catch (IllegalArgumentException e) {
                return;
            }
            runOnUiThread(() -> {
                if (isDestroyed()) return;
                getWindow().setStatusBarColor(c);
                View v = getWindow().getDecorView();
                int f = v.getSystemUiVisibility();
                v.setSystemUiVisibility(darkIcons ? f | View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR : f & ~View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
            });
        }

        @JavascriptInterface
        public void fetch(String url) {
            new Thread(() -> {
                String js;
                try {
                    js = "true," + new JSONArray(RecipePage.blocks(RecipePage.get(url, agent)));
                } catch (java.net.UnknownHostException e) {
                    js = "false,\"offline\"";
                } catch (IOException | RuntimeException e) {
                    js = "false," + JSONObject.quote(String.valueOf(e.getMessage()));
                }
                final String call = "window.gotPage&&window.gotPage(" + js + ")";
                runOnUiThread(() -> { if (!isDestroyed()) web.evaluateJavascript(call, null); });
            }).start();
        }
    }

    @Override
    public void onBackPressed() {
        if (web.canGoBack()) web.goBack(); else super.onBackPressed();
    }

    @Override
    protected void onDestroy() {
        web.destroy();
        super.onDestroy();
    }
}
