package com.yjorimhdok.pephan;

import android.os.Bundle;
import android.speech.tts.TextToSpeech;
import android.speech.tts.UtteranceProgressListener;
import android.webkit.JavascriptInterface;
import android.webkit.WebView;
import com.getcapacitor.BridgeActivity;
import java.util.Locale;
import org.json.JSONObject;

public class MainActivity extends BridgeActivity implements TextToSpeech.OnInitListener {

    private TextToSpeech tts;
    private volatile boolean ttsReady = false;
    private String pendingText = null;
    private float pendingRate = 1.0f;
    private String pendingUtteranceId = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        tts = new TextToSpeech(this, this);

        if (getBridge() != null && getBridge().getWebView() != null) {
            getBridge().getWebView().addJavascriptInterface(new TtsBridge(), "AndroidTTS");
        }
    }

    @Override
    public void onInit(int status) {
        if (status == TextToSpeech.SUCCESS && tts != null) {
            int langResult = tts.setLanguage(Locale.forLanguageTag("vi-VN"));
            if (langResult == TextToSpeech.LANG_MISSING_DATA || langResult == TextToSpeech.LANG_NOT_SUPPORTED) {
                tts.setLanguage(Locale.getDefault());
            }

            tts.setOnUtteranceProgressListener(new UtteranceProgressListener() {
                @Override
                public void onStart(String utteranceId) {}

                @Override
                public void onDone(String utteranceId) {
                    notifyJsEnd(utteranceId);
                }

                @Override
                @Deprecated
                public void onError(String utteranceId) {
                    notifyJsEnd(utteranceId);
                }

                @Override
                public void onError(String utteranceId, int errorCode) {
                    notifyJsEnd(utteranceId);
                }
            });

            ttsReady = true;

            String text;
            float rate;
            String uttId;
            synchronized (this) {
                text = pendingText;
                rate = pendingRate;
                uttId = pendingUtteranceId;
                pendingText = null;
                pendingUtteranceId = null;
            }
            if (text != null && uttId != null) {
                speakInternal(text, rate, uttId);
            }
        } else {
            ttsReady = false;
            String uttId;
            synchronized (this) {
                uttId = pendingUtteranceId;
                pendingText = null;
                pendingUtteranceId = null;
            }
            if (uttId != null) {
                notifyJsEnd(uttId);
            }
        }
    }

    private void speakInternal(String text, float rate, String utteranceId) {
        if (tts == null || !ttsReady) {
            notifyJsEnd(utteranceId);
            return;
        }
        float clampedRate = Math.max(0.5f, Math.min(2.0f, rate));
        try {
            tts.setSpeechRate(clampedRate);
            int res = tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, utteranceId);
            if (res == TextToSpeech.ERROR) {
                notifyJsEnd(utteranceId);
            }
        } catch (Exception e) {
            notifyJsEnd(utteranceId);
        }
    }

    private void notifyJsEnd(final String utteranceId) {
        if (utteranceId == null) return;
        runOnUiThread(() -> {
            if (getBridge() == null) return;
            WebView webView = getBridge().getWebView();
            if (webView == null) return;
            String js = "window.__onAndroidTTSEnd && window.__onAndroidTTSEnd(" + JSONObject.quote(utteranceId) + ");";
            webView.evaluateJavascript(js, null);
        });
    }

    @Override
    public void onDestroy() {
        if (tts != null) {
            try {
                tts.stop();
                tts.shutdown();
            } catch (Exception ignored) {}
            tts = null;
            ttsReady = false;
        }
        super.onDestroy();
    }

    private class TtsBridge {
        @JavascriptInterface
        public boolean isAvailable() {
            return tts != null;
        }

        @JavascriptInterface
        public void speak(String text, float rate, String utteranceId) {
            if (text == null || text.trim().isEmpty()) {
                notifyJsEnd(utteranceId);
                return;
            }
            if (!ttsReady) {
                synchronized (MainActivity.this) {
                    pendingText = text;
                    pendingRate = rate;
                    pendingUtteranceId = utteranceId;
                }
                return;
            }
            speakInternal(text, rate, utteranceId);
        }

        @JavascriptInterface
        public void stop() {
            synchronized (MainActivity.this) {
                pendingText = null;
                pendingUtteranceId = null;
            }
            if (tts != null) {
                try {
                    tts.stop();
                } catch (Exception ignored) {}
            }
        }
    }
}
