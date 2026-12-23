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
    }

    @Override
    public void onStart() {
        super.onStart();
        // Force a clean reload without cache once the custom WebViewClient is bound
        WebView webView = this.bridge.getWebView();
        if (webView != null) {
            webView.clearCache(true);
            webView.reload();
        }
    }
}
