package com.example.aptiai_project;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.View;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class WaveformView extends View {
    private Paint paint;
    private List<Float> amplitudes = new ArrayList<>();
    private int maxBars = 30;
    private Random random = new Random();
    private int barColor;

    public WaveformView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {
        paint = new Paint();
        barColor = ContextCompat.getColor(getContext(), R.color.blue_600);
        paint.setColor(barColor);
        paint.setStyle(Paint.Style.FILL);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setAntiAlias(true);
    }

    public void updateAmplitude(float rmsdB) {
        // Convert RMS dB (typically -2 to 10+) to a usable scale
        float normalized = Math.max(10, (rmsdB + 2) * 5);
        amplitudes.add(normalized);
        
        if (amplitudes.size() > maxBars) {
            amplitudes.remove(0);
        }
        invalidate(); // Redraw the view
    }

    public void clear() {
        amplitudes.clear();
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (amplitudes.isEmpty()) return;

        float width = getWidth();
        float height = getHeight();
        float barWidth = width / (maxBars * 2);
        float centerX = width / 2;
        float centerY = height / 2;

        for (int i = 0; i < amplitudes.size(); i++) {
            float amplitude = amplitudes.get(i);
            // Draw mirrored bars from center
            float x = (i * barWidth * 2);
            float top = centerY - (amplitude / 2);
            float bottom = centerY + (amplitude / 2);
            
            canvas.drawRoundRect(x, top, x + barWidth, bottom, barWidth/2, barWidth/2, paint);
        }
    }
}
