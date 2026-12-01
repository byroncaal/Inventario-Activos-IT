package com.example.activo_it.ui.views;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

import java.util.ArrayList;
import java.util.List;

/** Barras simples: una por tipo de equipo (máx. 5). */
public class BarChartView extends View {

    private static final int[] COLORES = {
            Color.parseColor("#22D3EE"), Color.parseColor("#3B82F6"),
            Color.parseColor("#7C4DFF"), Color.parseColor("#A78BFA"),
            Color.parseColor("#2DD4BF")
    };

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();
    private List<Integer> valores = new ArrayList<>();

    public BarChartView(Context c) { super(c); }
    public BarChartView(Context c, AttributeSet a) { super(c, a); }
    public BarChartView(Context c, AttributeSet a, int s) { super(c, a, s); }

    public void setDatos(List<Integer> datos) {
        valores = new ArrayList<>(datos);
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (valores.isEmpty()) return;

        float dp = getResources().getDisplayMetrics().density;
        int max = 1;
        for (int v : valores) max = Math.max(max, v);

        int n = valores.size();
        float gap = 10f * dp;
        float radio = 6f * dp;
        float barW = Math.min(28f * dp, (getWidth() - gap * (n - 1)) / n);
        float total = n * barW + gap * (n - 1);
        float inicio = (getWidth() - total) / 2f;   // barras centradas

        for (int i = 0; i < n; i++) {
            float alto = Math.max(getHeight() * 0.2f, getHeight() * valores.get(i) / (float) max);
            float left = inicio + i * (barW + gap);
            rect.set(left, getHeight() - alto, left + barW, getHeight());
            paint.setColor(COLORES[i % COLORES.length]);
            canvas.drawRoundRect(rect, radio, radio, paint);
        }
    }
}