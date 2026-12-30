package com.kings.app;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.net.Uri;
import android.webkit.*;
import android.util.Log;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

public class MainActivity extends Activity {

    private static final String APP_ORIGIN =
        "https://appassets.androidplatform.net/";

    private WebView web;
    private ValueCallback<Uri[]> pending;

    @Override
    public void onCreate(Bundle b) {
        super.onCreate(b);

        web = new WebView(this);
        setContentView(web);

        WebSettings s = web.getSettings();

        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setAllowFileAccess(true);
        s.setAllowContentAccess(true);
        s.setAllowFileAccessFromFileURLs(false);
        s.setAllowUniversalAccessFromFileURLs(false);
        s.setDatabaseEnabled(true);

        web.setWebViewClient(new WebViewClient());

        web.setWebChromeClient(new WebChromeClient() {
@Override
public boolean onJsAlert(
    WebView view,
    String url,
    String message,
    JsResult result) {

    new android.app.AlertDialog.Builder(MainActivity.this)
        .setMessage(message)
        .setPositiveButton("OK",
            (dialog, which) -> result.confirm())
        .setOnCancelListener(dialog -> result.cancel())
        .show();

    return true;
}
            @Override
            public boolean onShowFileChooser(
                WebView v,
                ValueCallback<Uri[]> cb,
                FileChooserParams p) {

                if (pending != null) {
                    pending.onReceiveValue(null);
                }

                pending = cb;

                try {
                    Intent intent = p.createIntent();

                    intent.addFlags(
                        Intent.FLAG_GRANT_READ_URI_PERMISSION
                    );

                    startActivityForResult(intent, 42);

                } catch (Exception e) {
                    pending.onReceiveValue(null);
                    pending = null;
                }

                return true;
            }
        });

        loadApp();
    }

    private void loadApp() {
        StringBuilder html = new StringBuilder();

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(
                    getAssets().open("index.html"),
                    StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                html.append(line).append('\n');
            }

            web.loadDataWithBaseURL(
                APP_ORIGIN,
                html.toString(),
                "text/html",
                "UTF-8",
                null
            );
        } catch (IOException error) {
            Log.e("Kings", "Unable to load bundled app", error);
            web.loadDataWithBaseURL(
                APP_ORIGIN,
                "<html><body>Unable to load Kings app.</body></html>",
                "text/html",
                "UTF-8",
                null
            );
        }
    }

    @Override
    protected void onActivityResult(
        int req, int res, Intent data) {

        super.onActivityResult(req, res, data);

        if (req == 42 && pending != null) {
            pending.onReceiveValue(
                WebChromeClient.FileChooserParams
                .parseResult(res, data)
            );
            pending = null;
        }
    }

    @Override
    public void onBackPressed() {
        if (web.canGoBack()) {
            web.goBack();
        } else {
            super.onBackPressed();
        }
    }
}
