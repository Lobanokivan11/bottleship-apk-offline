package com.jenissimo.bottleship;

import android.os.Bundle;
import android.webkit.ServiceWorkerClient;
import android.webkit.ServiceWorkerController;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebView;
import androidx.activity.EdgeToEdge;
import com.getcapacitor.BridgeActivity;
import com.getcapacitor.BridgeWebViewClient;
import java.util.HashMap;
import java.util.Map;

public class MainActivity extends BridgeActivity {

    private WebResourceResponse addIsolationHeaders(WebResourceResponse response) {
        if (response == null) return null;

        Map<String, String> headers = response.getResponseHeaders();
        headers = (headers == null) ? new HashMap<>() : new HashMap<>(headers);

        headers.put("Cross-Origin-Opener-Policy", "same-origin");
        headers.put("Cross-Origin-Embedder-Policy", "require-corp");
        headers.put("Cross-Origin-Resource-Policy", "cross-origin");

        return new WebResourceResponse(
            response.getMimeType(),
            response.getEncoding(),
            response.getStatusCode() > 0 ? response.getStatusCode() : 200,
            response.getReasonPhrase() != null ? response.getReasonPhrase() : "OK",
            headers,
            response.getData()
        );
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);

        WebView.setWebContentsDebuggingEnabled(true);

        // Hook ServiceWorker requests if any exist
        ServiceWorkerController.getInstance().setServiceWorkerClient(new ServiceWorkerClient() {
            @Override
            public WebResourceResponse shouldInterceptRequest(WebResourceRequest request) {
                return addIsolationHeaders(bridge.getLocalServer().shouldInterceptRequest(request));
            }
        });

        WebView webView = this.bridge.getWebView();
        webView.stopLoading();

        this.bridge.setWebViewClient(new BridgeWebViewClient(this.bridge) {
            @Override
            public WebResourceResponse shouldInterceptRequest(WebView view, WebResourceRequest request) {
                return addIsolationHeaders(super.shouldInterceptRequest(view, request));
            }
        });

        webView.loadUrl(this.bridge.getAppUrl());
    }
}
