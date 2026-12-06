package com.chesscoach.app;

import android.app.Activity;
import android.os.Bundle;
import android.speech.tts.TextToSpeech;
import android.webkit.JavascriptInterface;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import java.util.Locale;

/** Hosts the Chess Coach web game and gives it a native voice for the coach. */
public class MainActivity extends Activity {
    private WebView web;
    private TextToSpeech tts;
    private boolean ttsReady = false;

    @Override
    protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        web = new WebView(this);
        setContentView(web);

        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);                 // keeps levels, lessons and settings
        s.setMediaPlaybackRequiresUserGesture(false); // lets the intro "boom" play
        web.setWebViewClient(new WebViewClient());

        tts = new TextToSpeech(this, status -> ttsReady = status == TextToSpeech.SUCCESS);
        web.addJavascriptInterface(new Voice(), "AndroidTTS");

        if (saved != null) web.restoreState(saved);
        else web.loadUrl("file:///android_asset/index.html");
    }

    /** Called from the game: AndroidTTS.speak(text, "en" | "he"). */
    class Voice {
        @JavascriptInterface
        public void speak(String text, String lang) {
            if (!ttsReady) return;
            tts.setLanguage("he".equals(lang) ? new Locale("he", "IL") : Locale.US);
            tts.speak(text, TextToSpeech.QUEUE_ADD, null, "cc" + System.nanoTime());
        }

        @JavascriptInterface
        public void stop() {
            if (tts != null) tts.stop();
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        web.saveState(out);
    }

    /** Back button: return to the home menu first, then leave the app. */
    @Override
    @SuppressWarnings("deprecation")
    public void onBackPressed() {
        web.evaluateJavascript(
            "(function(){var s=document.querySelector('.screen.on');" +
            "if(document.getElementById('ov').classList.contains('on')){document.getElementById('ov').classList.remove('on');return '1'}" +
            "if(s&&s.id!=='home'){s.querySelector('[data-home]').click();return '1'}return '0'})()",
            v -> { if (!v.contains("1")) MainActivity.super.onBackPressed(); });
    }

    @Override
    protected void onDestroy() {
        if (tts != null) { tts.stop(); tts.shutdown(); }
        web.destroy();
        super.onDestroy();
    }
}
