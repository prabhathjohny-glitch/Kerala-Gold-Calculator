package com.prabhathjohny.keralagoldrate;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.ClipData;
import android.content.ContentValues;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.print.PrintManager;
import android.provider.MediaStore;
import android.util.Base64;
import android.view.Gravity;
import android.view.View;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.core.content.FileProvider;
import androidx.webkit.WebViewCompat;
import androidx.webkit.WebViewFeature;
import org.json.JSONObject;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Collections;

public final class MainActivity extends Activity {
    private static final String ORIGIN = "https://kerala-gold-rate-prabhath-johny.foldedberry128.chatgpt.site";
    private static final String PNG_NAME = "Kerala_Gold_Rate_Estimate.png";
    private static final String CSV_NAME = "Kerala_Gold_Jewellery_Estimate.csv";
    private static final int MAX_BYTES = 5 * 1024 * 1024;
    private WebView web;
    private LinearLayout retryPanel;
    private String layoutScript;
    private boolean documentStartSupported;

    @Override
    public void onCreate(Bundle state) {
        super.onCreate(state);
        web = new WebView(this);
        FrameLayout content = new FrameLayout(this);
        content.addView(web, new FrameLayout.LayoutParams(-1, -1));

        retryPanel = new LinearLayout(this);
        retryPanel.setOrientation(LinearLayout.VERTICAL);
        retryPanel.setGravity(Gravity.CENTER);
        retryPanel.setPadding(28, 28, 28, 28);
        retryPanel.setBackgroundColor(Color.rgb(48, 23, 70));
        TextView message = new TextView(this);
        message.setText("Could not open the calculator. Check your internet connection and try again.");
        message.setTextColor(Color.WHITE);
        message.setGravity(Gravity.CENTER);
        message.setTextSize(18);
        retryPanel.addView(message);
        Button retry = new Button(this);
        retry.setText("Try again");
        retry.setOnClickListener(view -> loadCalculator());
        retryPanel.addView(retry);
        retryPanel.setVisibility(View.GONE);
        content.addView(retryPanel, new FrameLayout.LayoutParams(-1, -1));
        setContentView(content);

        WebSettings settings = web.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setAllowFileAccess(false);
        settings.setAllowContentAccess(false);
        settings.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
        settings.setSupportMultipleWindows(false);
        web.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                Uri url = request.getUrl();
                if (trusted(url)) return false;
                if (request.isForMainFrame() && "https".equals(url.getScheme())) {
                    try {
                        startActivity(new Intent(Intent.ACTION_VIEW, url));
                    } catch (ActivityNotFoundException ignored) {
                        notifyUser("No browser is available to open this link.");
                    }
                }
                return true;
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                if (!documentStartSupported && layoutScript != null && trusted(Uri.parse(url))) {
                    view.evaluateJavascript(layoutScript, null);
                }
            }

            @Override
            public void onReceivedError(WebView view, WebResourceRequest request, WebResourceError error) {
                if (request.isForMainFrame()) retryPanel.setVisibility(View.VISIBLE);
            }

            @Override
            public void onReceivedHttpError(WebView view, WebResourceRequest request, WebResourceResponse error) {
                if (request.isForMainFrame()) retryPanel.setVisibility(View.VISIBLE);
            }
        });
        installWebScripts();
        if (state == null || web.restoreState(state) == null) loadCalculator();
    }

    private void loadCalculator() {
        retryPanel.setVisibility(View.GONE);
        web.loadUrl(ORIGIN + "/");
    }

    private static boolean trusted(Uri uri) {
        return "https".equals(uri.getScheme()) && Uri.parse(ORIGIN).getHost().equals(uri.getHost())
                && (uri.getPort() == -1 || uri.getPort() == 443) && uri.getUserInfo() == null;
    }

    private static byte[] readBytes(InputStream input) throws IOException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        byte[] buffer = new byte[4096];
        for (int count; (count = input.read(buffer)) != -1; ) bytes.write(buffer, 0, count);
        return bytes.toByteArray();
    }

    private String readAsset(String file) throws IOException {
        try (InputStream input = getAssets().open(file)) {
            return new String(readBytes(input), StandardCharsets.UTF_8);
        }
    }

    private void installWebScripts() {
        try (InputStream icon = getResources().openRawResource(R.drawable.gold_pj_launcher_art)) {
            String iconUrl = "data:image/png;base64," + Base64.encodeToString(readBytes(icon), Base64.NO_WRAP);
            String css = readAsset("android-layout.css").replace("__ANDROID_ICON__", iconUrl);
            layoutScript = readAsset("android-layout.js").replace("__ANDROID_CSS__", JSONObject.quote(css));
            if (!WebViewFeature.isFeatureSupported(WebViewFeature.DOCUMENT_START_SCRIPT)) return;
            WebViewCompat.addDocumentStartJavaScript(web, layoutScript, Collections.singleton(ORIGIN));
            documentStartSupported = true;

            if (WebViewFeature.isFeatureSupported(WebViewFeature.WEB_MESSAGE_LISTENER)) {
                String nativeActions = readAsset("android.js");
                WebViewCompat.addWebMessageListener(web, "GoldAndroid", Collections.singleton(ORIGIN),
                        (view, message, origin, mainFrame, reply) -> {
                            if (mainFrame && trusted(origin)) handleAction(message.getData());
                        });
                WebViewCompat.addDocumentStartJavaScript(web, nativeActions, Collections.singleton(ORIGIN));
            }
        } catch (IOException error) {
            notifyUser("Some Android features could not start.");
        }
    }

    private void handleAction(String json) {
        if (json == null || json.length() > MAX_BYTES * 4 / 3 + 32768) return;
        try {
            JSONObject payload = new JSONObject(json);
            String action = payload.getString("action");
            if ("print".equals(action)) {
                getSystemService(PrintManager.class).print("Kerala Gold Rate Estimate",
                        web.createPrintDocumentAdapter("Kerala Gold Rate Estimate"), null);
                return;
            }
            byte[] data = Base64.decode(payload.getString("data"), Base64.DEFAULT);
            if (data.length == 0 || data.length > MAX_BYTES) return;
            if ("share".equals(action) && isPng(data)) {
                String text = payload.optString("text");
                shareEstimate(data, text.substring(0, Math.min(text.length(), 8000)));
            } else if ("download".equals(action)) {
                String name = payload.getString("name");
                if (CSV_NAME.equals(name)) saveDownload(name, "text/csv", data);
                if (PNG_NAME.equals(name) && isPng(data)) saveDownload(name, "image/png", data);
            }
        } catch (Exception error) {
            notifyUser("Could not complete this action. Please try again.");
        }
    }

    private static boolean isPng(byte[] bytes) {
        byte[] signature = {(byte) 137, 80, 78, 71, 13, 10, 26, 10};
        if (bytes.length < signature.length) return false;
        for (int i = 0; i < signature.length; i++) {
            if (bytes[i] != signature[i]) return false;
        }
        return true;
    }

    private void shareEstimate(byte[] png, String text) throws IOException {
        File folder = new File(getCacheDir(), "estimates");
        if (!folder.isDirectory() && !folder.mkdirs()) throw new IOException("Estimate folder unavailable");
        File file = new File(folder, PNG_NAME);
        Files.write(file.toPath(), png);
        Uri uri = FileProvider.getUriForFile(this, getPackageName() + ".files", file);
        Intent send = new Intent(Intent.ACTION_SEND);
        send.setType("image/png");
        send.putExtra(Intent.EXTRA_STREAM, uri);
        send.putExtra(Intent.EXTRA_TEXT, text);
        send.setClipData(ClipData.newUri(getContentResolver(), "Gold estimate", uri));
        send.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        startActivity(Intent.createChooser(send, "Share estimate"));
    }

    private void saveDownload(String name, String mime, byte[] data) throws IOException {
        ContentValues metadata = new ContentValues();
        metadata.put(MediaStore.Downloads.DISPLAY_NAME, name);
        metadata.put(MediaStore.Downloads.MIME_TYPE, mime);
        metadata.put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS);
        metadata.put(MediaStore.Downloads.IS_PENDING, 1);
        Uri uri = getContentResolver().insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, metadata);
        if (uri == null) throw new IOException("Downloads unavailable");
        try {
            try (OutputStream output = getContentResolver().openOutputStream(uri)) {
                if (output == null) throw new IOException("Cannot open download");
                output.write(data);
            }
            metadata.clear();
            metadata.put(MediaStore.Downloads.IS_PENDING, 0);
            getContentResolver().update(uri, metadata, null, null);
        } catch (IOException | RuntimeException error) {
            getContentResolver().delete(uri, null, null);
            throw error;
        }
        notifyUser("Saved to Downloads.");
    }

    private void notifyUser(String text) {
        Toast.makeText(this, text, Toast.LENGTH_LONG).show();
    }

    @Override
    protected void onSaveInstanceState(Bundle state) {
        web.saveState(state);
        super.onSaveInstanceState(state);
    }

    @Override
    protected void onDestroy() {
        ((FrameLayout) web.getParent()).removeView(web);
        web.destroy();
        super.onDestroy();
    }
}
