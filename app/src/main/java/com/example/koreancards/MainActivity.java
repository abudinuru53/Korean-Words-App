package com.example.koreancards;

import android.app.Activity;
import android.os.Bundle;
import android.speech.tts.TextToSpeech;
import android.webkit.JavascriptInterface;
import android.webkit.WebView;
import android.widget.Toast;
import java.util.Locale;

public class MainActivity extends Activity {
    private TextToSpeech tts;
    private volatile boolean ready;
    private WebView web;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        tts = new TextToSpeech(this, status -> {
            if (status == TextToSpeech.SUCCESS) {
                ready = tts.setLanguage(Locale.KOREAN) >= TextToSpeech.LANG_AVAILABLE;
            }
        });
        web = new WebView(this);
        web.getSettings().setJavaScriptEnabled(true);
        web.getSettings().setDomStorageEnabled(true);
        web.addJavascriptInterface(new Speaker(), "AndroidTTS");
        web.loadUrl("file:///android_asset/index.html");
        setContentView(web);
    }

    private class Speaker {
        @JavascriptInterface
        public void speak(String text, float rate) {
            if (!ready) {
                runOnUiThread(() -> Toast.makeText(MainActivity.this,
                    "Korean voice not ready. Install Korean in Text-to-speech settings, then reopen the app.",
                    Toast.LENGTH_LONG).show());
                return;
            }
            tts.setSpeechRate(rate);
            tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "word");
        }
    }

    @Override
    protected void onDestroy() {
        if (tts != null) tts.shutdown();
        if (web != null) web.destroy();
        super.onDestroy();
    }
}
