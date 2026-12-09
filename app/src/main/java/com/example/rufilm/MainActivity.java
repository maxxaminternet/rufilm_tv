package com.example.rufilm;

import android.app.Activity;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;

public class MainActivity extends Activity {
    private static final String HOME = "https://rufilmtv.tv";
    private WebView web;
    private FrameLayout root;
    private View fullView;
    private WebChromeClient.CustomViewCallback fullCallback;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        root = new FrameLayout(this);
        web = new WebView(this);
        root.addView(web);
        setContentView(root);

        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setMediaPlaybackRequiresUserGesture(false);
        s.setMixedContentMode(WebSettings.MIXED_CONTENT_ALWAYS_ALLOW);
        s.setUserAgentString(s.getUserAgentString().replace("; wv", ""));
        android.webkit.CookieManager.getInstance()
                .setAcceptThirdPartyCookies(web, true);
        web.setWebViewClient(new WebViewClient() {              
            @Override
            public void onPageFinished(WebView v, String url) {
                v.evaluateJavascript(
                    "setInterval(function(){"
                    + "if(document.fullscreenElement)return;"
                    + "document.querySelectorAll('body *').forEach(function(e){"
                    + "if(getComputedStyle(e).position==='fixed'"
                    + "&&(e.matches('iframe,video')||e.querySelector('iframe,video')))"
                    + "e.remove();"
                    + "});},1500);", null);
            }          
            @Override
            public android.webkit.WebResourceResponse shouldInterceptRequest(
                    WebView v, WebResourceRequest r) {
                String host = r.getUrl().getHost();
                String[] ads = {"doubleclick.net", "googlesyndication.com",
                        "googleadservices.com", "an.yandex.ru",
                        "yandexadexchange.net", "adfox.ru", "adriver.ru",
                        "mgid.com", "marketgid.com"};
                for (String ad : ads) {
                    if (host != null && (host.equals(ad) || host.endsWith("." + ad))) {
                        return new android.webkit.WebResourceResponse(
                                "text/plain", "utf-8",
                                new java.io.ByteArrayInputStream(new byte[0]));
                    }
                }
                return null;
            }
            @Override
            public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r) {
                // Переходы на чужие сайты (обычно реклама) блокируются
                String host = r.getUrl().getHost();
                boolean own = host != null
                        && (host.equals("rufilmtv.tv") || host.endsWith(".rufilmtv.tv"));
                return r.isForMainFrame() && !own;
            }
        });

        web.setWebChromeClient(new WebChromeClient() {
            @Override
            public void onShowCustomView(View view, CustomViewCallback callback) {
                if (fullView != null) { callback.onCustomViewHidden(); return; }
                fullView = view;
                fullCallback = callback;
                root.addView(view, new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT));
                web.setVisibility(View.GONE);
                getWindow().getDecorView().setSystemUiVisibility(
                        View.SYSTEM_UI_FLAG_FULLSCREEN
                        | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                        | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY);
            }

            @Override
            public void onHideCustomView() { exitFullscreen(); }
        });

        if (state == null || web.restoreState(state) == null) web.loadUrl(HOME);
    }

    private void exitFullscreen() {
        if (fullView == null) return;
        root.removeView(fullView);
        fullView = null;
        web.setVisibility(View.VISIBLE);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_VISIBLE);
        fullCallback.onCustomViewHidden();
    }

    @Override
    public void onBackPressed() {
        if (fullView != null) exitFullscreen();
        else if (web.canGoBack()) web.goBack();
        else super.onBackPressed();
    }

    @Override
    protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        web.saveState(out);
    }

    @Override
    protected void onPause() { super.onPause(); web.onPause(); }

    @Override
    protected void onResume() { super.onResume(); web.onResume(); }
}
