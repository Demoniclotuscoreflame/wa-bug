package com.v.waBug;

import android.os.Bundle;
import android.webkit.JavascriptInterface;
import android.webkit.WebView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import org.nodejs.android.NodeMobile; // Import library Node.js

public class MainActivity extends AppCompatActivity {
    private TextView log;
    private EditText target, phone, count, delay, kind;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_main);

        // 1. Inisialisasi UI
        target = findViewById(R.id.target);
        phone  = findViewById(R.id.phone);
        count  = findViewById(R.id.count);
        delay  = findViewById(R.id.delay);
        kind   = findViewById(R.id.kind);
        log    = findViewById(R.id.log);

        // 2. Inisialisasi Node.js
        // (Taruh kode yang kamu tanyain di sini)
        try {
            NodeMobile.init(this, "nodejs-project/index.js");

            // Listener untuk nerima pesan dari Node.js (misal: dapet pairing code)
            NodeMobile.setMessageListener(message -> {
                runOnUiThread(() -> log.append(message.toString() + "\n"));
            });
        } catch (Exception e) {
            log.append("Gagal start Node.js: " + e.getMessage() + "\n");
        }

        // 3. Tombol Aksi
        Button btnPair = findViewById(R.id.btnPair);
        Button btnSend = findViewById(R.id.btnSend);
        Button btnStatus = findViewById(R.id.btnStatus);

        btnPair.setOnClickListener(v -> {
            String nomor = phone.getText().toString();
            log.append("Minta kode pairing untuk: " + nomor + "\n");
            // Kirim perintah ke Node.js
            NodeMobile.send("pair", nomor);
        });

        btnSend.setOnClickListener(v -> {
            String t = target.getText().toString();
            String k = kind.getText().toString();
            String c = count.getText().toString();
            String d = delay.getText().toString();
            log.append("Kirim burst ke: " + t + "\n");
            
            // Kirim perintah ke Node.js (format JSON biar rapi)
            String payload = String.format("{\"target\":\"%s\",\"kind\":\"%s\",\"count\":%s,\"delay\":%s}", t, k, c, d);
            NodeMobile.send("send", payload);
        });

        btnStatus.setOnClickListener(v -> {
            NodeMobile.send("status", "");
        });
    }
}
