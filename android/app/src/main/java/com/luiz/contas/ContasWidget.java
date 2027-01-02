package com.luiz.contas;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import android.widget.RemoteViews;

import org.json.JSONObject;

import java.text.NumberFormat;
import java.util.Locale;

/**
 * Widget 4x2 da tela inicial: quanto já saiu no mês, quanto sobrou, uma barra
 * de progresso e o "+" para lançar um gasto.
 *
 * Os números vêm do próprio app: a página grava um resumo em SharedPreferences
 * pela ponte "AndroidApp" (ver MainActivity) sempre que algo muda, e então
 * manda redesenhar o widget.
 */
public class ContasWidget extends AppWidgetProvider {

    static final String PREFS = "widget_contas";
    static final String CHAVE_RESUMO = "resumo";
    static final String EXTRA_NOVO_GASTO = "novo_gasto";

    @Override
    public void onUpdate(Context ctx, AppWidgetManager gerente, int[] ids) {
        for (int id : ids) desenhar(ctx, gerente, id);
    }

    /** Chamado pelo app quando os valores mudam. */
    static void atualizarTodos(Context ctx) {
        try {
            AppWidgetManager g = AppWidgetManager.getInstance(ctx);
            int[] ids = g.getAppWidgetIds(new ComponentName(ctx, ContasWidget.class));
            for (int id : ids) desenhar(ctx, g, id);
        } catch (Exception e) {
            // o widget não pode derrubar o app
        }
    }

    private static void desenhar(Context ctx, AppWidgetManager gerente, int id) {
        RemoteViews v = new RemoteViews(ctx.getPackageName(), R.layout.widget_contas);

        SharedPreferences p = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        String json = p.getString(CHAVE_RESUMO, null);

        if (json != null) {
            try {
                JSONObject o = new JSONObject(json);
                double pago = o.optDouble("pago", 0);
                double falta = o.optDouble("falta", 0);
                double total = o.optDouble("total", 0);
                double sobrou = o.optDouble("sobrou", 0);
                boolean temSalario = o.optBoolean("temSalario", false);

                v.setTextViewText(R.id.mes, o.optString("mes", "CONTAS DO MÊS").toUpperCase(brasil()));
                v.setTextViewText(R.id.gastei, reais(pago));
                v.setTextViewText(R.id.sobrou, temSalario ? reais(sobrou) : "—");
                v.setTextColor(R.id.sobrou, !temSalario ? 0xFFE8ECF8 : (sobrou < 0 ? 0xFFFF8098 : 0xFF4FD3A0));
                v.setProgressBar(R.id.barra, 100, total > 0 ? (int) Math.round(pago / total * 100) : 0, false);
                v.setTextViewText(R.id.falta, falta > 0.004
                        ? "ainda falta " + reais(falta)
                        : (total > 0 ? "tudo pago neste mês" : "nenhum gasto lançado"));
            } catch (Exception e) {
                v.setTextViewText(R.id.falta, "Abra o app para atualizar os valores");
            }
        }

        v.setOnClickPendingIntent(R.id.cartao, abrir(ctx, 1, false));
        v.setOnClickPendingIntent(R.id.mais, abrir(ctx, 2, true));
        gerente.updateAppWidget(id, v);
    }

    private static PendingIntent abrir(Context ctx, int codigo, boolean novoGasto) {
        Intent i = new Intent(ctx, MainActivity.class)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        if (novoGasto) i.putExtra(EXTRA_NOVO_GASTO, true);
        int flags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) flags |= PendingIntent.FLAG_IMMUTABLE;
        return PendingIntent.getActivity(ctx, codigo, i, flags);
    }

    private static Locale brasil() {
        return new Locale("pt", "BR");
    }

    private static String reais(double valor) {
        NumberFormat f = NumberFormat.getCurrencyInstance(brasil());
        return f.format(valor).replace("\u00A0", " ");
    }
}
