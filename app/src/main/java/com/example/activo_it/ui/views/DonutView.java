package com.example.activo_it.ui.views;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

/** Dona con dos porciones: activos (verde) e inactivos (rojo). */
public class DonutView extends View {

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF oval = new RectF();
    private int activos = 0;
    private int inactivos = 0;

    public DonutView(Context c) { super(c); init(); }
    public DonutView(Context c, AttributeSet a) { super(c, a); init(); }
    public DonutView(Context c, AttributeSet a, int s) { super(c, a, s); init(); }

    private void init() {
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeCap(Paint.Cap.BUTT);
    }

    public void setDatos(int activos, int inactivos) {
        this.activos = activos;
        this.inactivos = inactivos;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float grosor = 10f * getResources().getDisplayMetrics().density;
        paint.setStrokeWidth(grosor);

        float lado = Math.min(getWidth(), getHeight()) - grosor;
        float cx = getWidth() / 2f, cy = getHeight() / 2f;
        oval.set(cx - lado / 2f, cy - lado / 2f, cx + lado / 2f, cy + lado / 2f);

        int total = activos + inactivos;
        if (total == 0) {
            paint.setColor(Color.parseColor("#33FFFFFF"));
            canvas.drawArc(oval, 0, 360, false, paint);
            return;
        }

        float angActivos = 360f * activos / total;
        paint.setColor(Color.parseColor("#22C55E"));
        canvas.drawArc(oval, -90, angActivos, false, paint);

        paint.setColor(Color.parseColor("#F43F5E"));
        canvas.drawArc(oval, -90 + angActivos, 360f - angActivos, false, paint);
    }
}