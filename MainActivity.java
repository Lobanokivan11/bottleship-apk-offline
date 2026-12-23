package com.jenissimo.bottleship;

import android.os.Bundle;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebView;
import androidx.activity.EdgeToEdge;
import com.getcapacitor.BridgeActivity;
import com.getcapacitor.BridgeWebViewClient;
import java.util.HashMap;
import java.util.Map;

public class MainActivity extends BridgeActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);

        // 1. Enable remote debugging to check window.crossOriginIsolated in chrome://inspect
        WebView.setWebContentsDebuggingEnabled(true);

        // 2. Stop the initial load triggered by super.onCreate()
        WebView webView = this.bridge.getWebView();
        webView.stopLoading();

        // 3. Attach the custom WebViewClient with COOP/COEP headers
        this.bridge.setWebViewClient(new BridgeWebViewClient(this.bridge) {
            @Override
            public WebResourceResponse shouldInterceptRequest(WebView view, WebResourceRequest request) {
                WebResourceResponse response = super.shouldInterceptRequest(view, request);
                if (response != null) {
                    Map<String, String> headers = response.getResponseHeaders();
                    headers = (headers == null) ? new HashMap<>() : new HashMap<>(headers);

                    headers.put("Cross-Origin-Opener-Policy", "same-origin");
                    headers.put("Cross-Origin-Embedder-Policy", "require-corp");
                    headers.put("Cross-Origin-Resource-Policy", "cross-origin");

                    response.setResponseHeaders(headers);
                }
                return response;
            }
        });

        // 4. Load the app URL fresh now that the client is bound
        webView.loadUrl(this.bridge.getAppUrl());
    }
}
