package com.v.waBug;

import android.os.Bundle;
import android.webkit.JavascriptInterface;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.janeasystems.rn_nodejs_mobile.NodeJS;

public class MainActivity extends AppCompatActivity {
    private WebView web;
    private TextView log;
    private EditText target, phone, count, delay, kind;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_main);

        target = findViewById(R.id.target);
        phone  = findViewById(R.id.phone);
        count  = findViewById(R.id.count);
        delay  = findViewById(R.id.delay);
        kind   = findViewById(R.id.kind);
        log    = findViewById(R.id.log);
        web    = findViewById(R.id.web);

        // Node bridge — engine sudah start otomatis dari NodeJS.startEngine()
        web.getSettings().setJavaScriptEnabled(true);
        web.addJavascriptInterface(new Bridge(), "AndroidBridge");
        web.loadData("<html><body>bridge</body></html>", "text/html", "utf-8");

        // NodeJS dengan callback event
        NodeJS.startEngine(this, getFilesDir().getAbsolutePath(), event -> {
            final String json = event.toString();
            runOnUiThread(() -> log.append(json + "\n"));
            // teruskan ke JS di WebView juga
            web.post(() -> web.evaluateJavascript(
                "window.__waBridge && window.__waBridge.onEvent(" + json + ")", null));
        });

        // inject __waBridge ke Node
        web.post(() -> web.evaluateJavascript(
            "window.__waBridge = { onEvent: function(o){ AndroidBridge.onNodeEvent(JSON.stringify(o)); } };",
            null));

        findViewById(R.id.btnPair).setOnClickListener(v ->
            callNode("__v.pair('" + phone.getText() + "')"));

        findViewById(R.id.btnSend).setOnClickListener(v ->
            callNode("__v.send('" + target.getText() + "','" + kind.getText()
                    + "'," + count.getText() + "," + delay.getText() + ")"));

        findViewById(R.id.btnStatus).setOnClickListener(v ->
            callNode("__v.status()"));
    }

    private void callNode(String expr) {
        web.post(() -> web.evaluateJavascript(
            "window.__waBridge && window.__waBridge.onEvent({type:'log',msg:'call " + expr + "'});" +
            "try { " + expr + "; } catch(e){ window.__waBridge.onEvent({type:'error',msg:String(e)}); }",
            null));
    }

    // JS → Android
    class Bridge {
        @JavascriptInterface
        public void onNodeEvent(String json) {
            runOnUiThread(() -> log.append(json + "\n"));
        }
    }
}
