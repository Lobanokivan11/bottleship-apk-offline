package com.jenissimo.bottleship;

import android.os.Bundle;
import android.webkit.ServiceWorkerClient;
import android.webkit.ServiceWorkerController;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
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
        headers.put("Cross-Origin-Embedder-Policy", "credentialless");
        headers.put("Cross-Origin-Resource-Policy", "cross-origin");

        int statusCode = response.getStatusCode();
        String reasonPhrase = response.getReasonPhrase();
        if (statusCode < 100 || statusCode > 599) {
            statusCode = 200;
            reasonPhrase = "OK";
        } else if (reasonPhrase == null || reasonPhrase.isEmpty()) {
            reasonPhrase = "OK";
        }

        return new WebResourceResponse(
            response.getMimeType(),
            response.getEncoding(),
            statusCode,
            reasonPhrase,
            headers,
            response.getData()
        );
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);

        WebView.setWebContentsDebuggingEnabled(true);
        WebView webView = this.bridge.getWebView();

        WebSettings settings = webView.getSettings();
        String userAgent = settings.getUserAgentString();
        if (userAgent != null) {
            settings.setUserAgentString(userAgent.replace("; wv", ""));
        }

        ServiceWorkerController.getInstance().setServiceWorkerClient(new ServiceWorkerClient() {
            @Override
            public WebResourceResponse shouldInterceptRequest(WebResourceRequest request) {
                if (bridge != null && bridge.getLocalServer() != null) {
                    return addIsolationHeaders(bridge.getLocalServer().shouldInterceptRequest(request));
                }
                return null;
            }
        });

        this.bridge.setWebViewClient(new BridgeWebViewClient(this.bridge) {
            @Override
            public WebResourceResponse shouldInterceptRequest(WebView view, WebResourceRequest request) {
                WebResourceResponse response = super.shouldInterceptRequest(view, request);
                return addIsolationHeaders(response);
            }
        });

        webView.reload();
    }
}
