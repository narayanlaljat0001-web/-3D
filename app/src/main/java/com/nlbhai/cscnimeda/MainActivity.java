package com.nlbhai.cscnimeda;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.util.Base64;
import android.view.Gravity;
import android.view.View;
import android.webkit.DownloadListener;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import java.io.File;
import java.io.FileOutputStream;

public class MainActivity extends AppCompatActivity {

    private WebView webView;
    private LinearLayout splashLayout, offlineLayout;
    private ValueCallback<Uri[]> fileUploadCallback;
    private long backPressedTime = 0;
    private static final String PORTAL_URL = "https://nlbhaidigital.blogspot.com/?m=0";

    private final ActivityResultLauncher<Intent> fileChooserLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (fileUploadCallback == null) return;
                Uri[] results = null;
                if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                    String dataString = result.getData().getDataString();
                    if (dataString != null) {
                        results = new Uri[]{Uri.parse(dataString)};
                    }
                }
                fileUploadCallback.onReceiveValue(results);
                fileUploadCallback = null;
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        FrameLayout root = new FrameLayout(this);

        webView = new WebView(this);
        WebSettings ws = webView.getSettings();
        ws.setJavaScriptEnabled(true);
        ws.setDomStorageEnabled(true);
        ws.setAllowFileAccess(true);
        ws.setAllowContentAccess(true);
        ws.setMediaPlaybackRequiresUserGesture(false);
        ws.setUserAgentString("Mozilla/5.0 (Linux; Android 14; Mobile) AppleWebKit/537.36 Chrome/125.0.0.0 Mobile Safari/537.36");

        webView.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                String url = request.getUrl().toString();
                if (url.contains("nlbhaidigital.blogspot.com")) {
                    return false;
                }
                try {
                    Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
                    startActivity(intent);
                } catch (Exception e) {
                    Toast.makeText(MainActivity.this, "लिंक खुल रहा है...", Toast.LENGTH_SHORT).show();
                }
                return true;
            }

            @Override
            public void onReceivedError(WebView view, WebResourceRequest request, WebResourceError error) {
                if (request.isForMainFrame()) {
                    offlineLayout.setVisibility(View.VISIBLE);
                }
            }
        });

        webView.setWebChromeClient(new WebChromeClient() {
            @Override
            public boolean onShowFileChooser(WebView webView, ValueCallback<Uri[]> filePathCallback, FileChooserParams fileChooserParams) {
                if (fileUploadCallback != null) {
                    fileUploadCallback.onReceiveValue(null);
                }
                fileUploadCallback = filePathCallback;
                Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
                intent.addCategory(Intent.CATEGORY_OPENABLE);
                intent.setType("image/*");
                fileChooserLauncher.launch(Intent.createChooser(intent, "ग्राहक की फोटो चुनें"));
                return true;
            }
        });

        webView.setDownloadListener(new DownloadListener() {
            @Override
            public void onDownloadStart(String url, String userAgent, String contentDisposition, String mimetype, long contentLength) {
                if (url.startsWith("data:")) {
                    saveBase64File(url, mimetype);
                } else {
                    Intent i = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
                    startActivity(i);
                }
            }
        });

        root.addView(webView);

        offlineLayout = new LinearLayout(this);
        offlineLayout.setOrientation(LinearLayout.VERTICAL);
        offlineLayout.setGravity(Gravity.CENTER);
        offlineLayout.setBackgroundColor(Color.parseColor("#0F172A"));
        offlineLayout.setPadding(40, 40, 40, 40);
        offlineLayout.setVisibility(View.GONE);

        TextView offTxt = new TextView(this);
        offTxt.setText("📡 इंटरनेट कनेक्शन बंद है\n\nCSC नारायण लाल जाट (भाकल)\nकृपया मोबाइल डेटा चालू करके पुनः प्रयास करें।");
        offTxt.setTextColor(Color.WHITE);
        offTxt.setTextSize(17);
        offTxt.setGravity(Gravity.CENTER);

        Button retryBtn = new Button(this);
        retryBtn.setText("🔄 पुनः प्रयास करें");
        retryBtn.setBackgroundColor(Color.parseColor("#22C55E"));
        retryBtn.setTextColor(Color.WHITE);
        retryBtn.setOnClickListener(v -> {
            offlineLayout.setVisibility(View.GONE);
            webView.loadUrl(PORTAL_URL);
        });

        offlineLayout.addView(offTxt);
        offlineLayout.addView(retryBtn);
        root.addView(offlineLayout);

        splashLayout = new LinearLayout(this);
        splashLayout.setOrientation(LinearLayout.VERTICAL);
        splashLayout.setGravity(Gravity.CENTER);
        splashLayout.setBackgroundColor(Color.parseColor("#0C4A6E"));
        splashLayout.setPadding(30, 30, 30, 30);

        TextView spTitle = new TextView(this);
        spTitle.setText("🙏 जय श्री बालाजी महाराज 🙏\n\n🇮🇳 CSC नारायण लाल जाट (भाकल)\nई-मित्र व डिजिटल सेवा केंद्र\nसदर बाजार, निमेड़ा");
        spTitle.setTextColor(Color.parseColor("#FDE047"));
        spTitle.setTextSize(20);
        spTitle.setGravity(Gravity.CENTER);
        splashLayout.addView(spTitle);
        root.addView(splashLayout);

        setContentView(root);
        webView.loadUrl(PORTAL_URL);

        new Handler(Looper.getMainLooper()).postDelayed(() -> splashLayout.setVisibility(View.GONE), 2000);

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                webView.evaluateJavascript(
                    "(function(){ var v=document.getElementById('postViewer'); if(v && v.style.display==='block'){ closePostViewer(); return 'CLOSED'; } return 'HOME'; })()",
                    value -> {
                        if (value != null && value.contains("CLOSED")) {
                            return;
                        }
                        if (webView.canGoBack()) {
                            webView.goBack();
                        } else {
                            if (backPressedTime + 2000 > System.currentTimeMillis()) {
                                finish();
                            } else {
                                Toast.makeText(MainActivity.this, "ऐप बंद करने के लिए एक बार और बैक दबाएं", Toast.LENGTH_SHORT).show();
                                backPressedTime = System.currentTimeMillis();
                            }
                        }
                    }
                );
            }
        });
    }

    private void saveBase64File(String dataUrl, String mimeType) {
        try {
            String ext = dataUrl.contains("application/pdf") ? ".pdf" : ".png";
            String fileName = "CSC_Nimeda_" + System.currentTimeMillis() + ext;
            String base64Data = dataUrl.substring(dataUrl.indexOf(",") + 1);
            byte[] bytes = Base64.decode(base64Data, Base64.DEFAULT);

            File dir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
            File file = new File(dir, fileName);
            FileOutputStream fos = new FileOutputStream(file);
            fos.write(bytes);
            fos.close();

            Toast.makeText(this, "✅ Downloads में सेव हो गया: " + fileName, Toast.LENGTH_LONG).show();
        } catch (Exception e) {
            Toast.makeText(this, "फ़ाइल सेव करने में त्रुटि: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }
}
