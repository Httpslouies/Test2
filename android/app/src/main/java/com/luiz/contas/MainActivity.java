package com.luiz.contas;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.ViewGroup;
import android.webkit.JavascriptInterface;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

public class MainActivity extends Activity {

    private WebView web;
    private boolean paginaPronta = false;
    private boolean abrirNovoGasto = false;

    @SuppressLint("SetJavaScriptEnabled")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        web = new WebView(this);
        web.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setDatabaseEnabled(true);
        s.setLoadWithOverviewMode(true);
        s.setUseWideViewPort(true);
        web.setBackgroundColor(0xFF0B0F1C);
        web.addJavascriptInterface(new Ponte(this), "AndroidApp");
        web.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageFinished(WebView view, String url) {
                paginaPronta = true;
                talvezAbrirNovoGasto();
            }
        });

        abrirNovoGasto = getIntent() != null
                && getIntent().getBooleanExtra(ContasWidget.EXTRA_NOVO_GASTO, false);

        web.loadUrl("file:///android_asset/index.html");
        setContentView(web);
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        if (intent != null && intent.getBooleanExtra(ContasWidget.EXTRA_NOVO_GASTO, false)) {
            abrirNovoGasto = true;
            talvezAbrirNovoGasto();
        }
    }

    /** O "+" do widget abre o app já na tela de novo gasto. */
    private void talvezAbrirNovoGasto() {
        if (!paginaPronta || !abrirNovoGasto || web == null) return;
        abrirNovoGasto = false;
        try {
            web.evaluateJavascript("window.novoGastoRapido&&window.novoGastoRapido()", null);
        } catch (Exception e) {
            // se a página mudar, o app segue normal
        }
    }

    /** A página chama isto a cada mudança, para o widget ter os números do mês. */
    static class Ponte {
        private final Context ctx;

        Ponte(Context c) {
            ctx = c.getApplicationContext();
        }

        @JavascriptInterface
        public void resumo(String json) {
            try {
                ctx.getSharedPreferences(ContasWidget.PREFS, Context.MODE_PRIVATE)
                        .edit().putString(ContasWidget.CHAVE_RESUMO, json).apply();
                ContasWidget.atualizarTodos(ctx);
            } catch (Exception e) {
                // nunca derrubar o app por causa do widget
            }
        }
    }
}
