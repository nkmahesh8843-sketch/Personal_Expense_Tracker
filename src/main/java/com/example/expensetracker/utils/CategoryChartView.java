package com.example.expensetracker.utils;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.View;

import androidx.core.content.ContextCompat;

import com.example.expensetracker.R;

import java.util.ArrayList;
import java.util.Map;

/**
 * A simple custom horizontal bar chart drawn with Canvas (no external library needed).
 * Call setData(map) with category -> amount.
 */
public class CategoryChartView extends View {

    private final Paint labelPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint valuePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint trackPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint barPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();

    private final ArrayList<String> labels = new ArrayList<>();
    private final ArrayList<Double> values = new ArrayList<>();
    private double total = 0;

    private final int[] palette = {
            Color.parseColor("#2F80FF"), Color.parseColor("#00C2FF"),
            Color.parseColor("#7C5CFF"), Color.parseColor("#FF5C6C"),
            Color.parseColor("#FFB020"), Color.parseColor("#2ECC71"),
            Color.parseColor("#FF7AC6"), Color.parseColor("#9AA7C7")
    };

    public CategoryChartView(Context context) {
        this(context, null);
    }

    public CategoryChartView(Context context, AttributeSet attrs) {
        super(context, attrs);
        labelPaint.setColor(ContextCompat.getColor(context, R.color.text_primary));
        labelPaint.setTextSize(sp(14));
        valuePaint.setColor(ContextCompat.getColor(context, R.color.text_secondary));
        valuePaint.setTextSize(sp(13));
        valuePaint.setTextAlign(Paint.Align.RIGHT);
        trackPaint.setColor(ContextCompat.getColor(context, R.color.navy_surface_alt));
    }

    public void setData(Map<String, Double> data) {
        labels.clear();
        values.clear();
        total = 0;
        for (Map.Entry<String, Double> entry : data.entrySet()) {
            labels.add(entry.getKey());
            values.add(entry.getValue());
            total += entry.getValue();
        }
        requestLayout();
        invalidate();
    }

    private float dp(float value) {
        return TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value,
                getResources().getDisplayMetrics());
    }

    private float sp(float value) {
        return TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, value,
                getResources().getDisplayMetrics());
    }

    private float rowHeight() {
        return dp(54);
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int width = MeasureSpec.getSize(widthMeasureSpec);
        int height = (int) (rowHeight() * Math.max(1, labels.size()));
        setMeasuredDimension(width, height);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float width = getWidth();
        float rowH = rowHeight();

        for (int i = 0; i < labels.size(); i++) {
            float top = i * rowH;
            float baseline = top + dp(18);
            double value = values.get(i);
            double percent = total > 0 ? value / total * 100 : 0;

            canvas.drawText(labels.get(i), 0, baseline, labelPaint);
            String valueText = CurrencyUtils.format(value, false) + "  (" + Math.round(percent) + "%)";
            canvas.drawText(valueText, width, baseline, valuePaint);

            float barTop = top + dp(28);
            float barBottom = barTop + dp(10);
            rect.set(0, barTop, width, barBottom);
            canvas.drawRoundRect(rect, dp(5), dp(5), trackPaint);

            float fillWidth = total > 0 ? (float) (width * value / total) : 0;
            fillWidth = Math.max(fillWidth, dp(10));
            barPaint.setColor(palette[i % palette.length]);
            rect.set(0, barTop, fillWidth, barBottom);
            canvas.drawRoundRect(rect, dp(5), dp(5), barPaint);
        }
    }
}
