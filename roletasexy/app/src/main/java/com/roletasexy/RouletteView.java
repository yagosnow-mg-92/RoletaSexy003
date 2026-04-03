package com.roletasexy;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.util.AttributeSet;
import android.view.View;
import android.animation.ValueAnimator;
import android.view.animation.DecelerateInterpolator;
import java.util.List;

public class RouletteView extends View {

    private List<GameData.Item> items;
    private float currentAngle = 0f;
    private Paint sectorPaint;
    private Paint borderPaint;
    private Paint textPaint;
    private Paint centerPaint;
    private Paint pointerPaint;
    private ValueAnimator spinAnimator;
    private OnSpinCompleteListener listener;

    public interface OnSpinCompleteListener {
        void onComplete(int selectedIndex);
    }

    public RouletteView(Context context) {
        super(context);
        init();
    }

    public RouletteView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {
        sectorPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

        borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        borderPaint.setStyle(Paint.Style.STROKE);
        borderPaint.setColor(0xFFFF6B9D);
        borderPaint.setStrokeWidth(3f);

        textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        textPaint.setColor(Color.WHITE);
        textPaint.setTextAlign(Paint.Align.CENTER);
        textPaint.setTypeface(Typeface.DEFAULT_BOLD);

        centerPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        centerPaint.setColor(0xFF1A0A2E);

        pointerPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        pointerPaint.setColor(0xFFFF6B9D);
        pointerPaint.setStyle(Paint.Style.FILL);
    }

    public void setItems(List<GameData.Item> items) {
        this.items = items;
        invalidate();
    }

    public void setOnSpinCompleteListener(OnSpinCompleteListener listener) {
        this.listener = listener;
    }

    public void spin(float targetAngle) {
        if (spinAnimator != null && spinAnimator.isRunning()) return;

        float totalRotation = 360f * 6 + targetAngle;
        float startAngle = currentAngle % 360f;
        float endAngle = startAngle + totalRotation;

        spinAnimator = ValueAnimator.ofFloat(startAngle, endAngle);
        spinAnimator.setDuration(4000);
        spinAnimator.setInterpolator(new DecelerateInterpolator(3f));
        spinAnimator.addUpdateListener(animation -> {
            currentAngle = (float) animation.getAnimatedValue();
            invalidate();
        });
        spinAnimator.addListener(new android.animation.AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(android.animation.Animator animation) {
                currentAngle = endAngle % 360f;
                if (listener != null && items != null) {
                    float anglePerItem = 360f / items.size();
                    // pointer is at top (270 deg in standard math)
                    float normalized = (360f - currentAngle % 360f) % 360f;
                    int index = (int) (normalized / anglePerItem) % items.size();
                    listener.onComplete(index);
                }
            }
        });
        spinAnimator.start();
    }

    public boolean isSpinning() {
        return spinAnimator != null && spinAnimator.isRunning();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (items == null || items.isEmpty()) return;

        int w = getWidth();
        int h = getHeight();
        float size = Math.min(w, h) - 20f;
        float cx = w / 2f;
        float cy = h / 2f;
        float r = size / 2f;

        // Draw pointer triangle at top
        float px = cx;
        float py = cy - r + 5f;
        Path pointer = new Path();
        pointer.moveTo(px, py - 28f);
        pointer.lineTo(px - 14f, py + 8f);
        pointer.lineTo(px + 14f, py + 8f);
        pointer.close();
        canvas.drawPath(pointer, pointerPaint);

        // Draw wheel sectors
        canvas.save();
        canvas.translate(cx, cy);
        canvas.rotate(currentAngle);

        int n = items.size();
        float sweep = 360f / n;
        RectF rect = new RectF(-r + 6, -r + 6, r - 6, r - 6);

        // Sector colors - alternating shades
        int[] colors = {
            0xFFFF6B9D, 0xFFFF4785, 0xFFE91E8C, 0xFFC2185B,
            0xFF9C27B0, 0xFF673AB7, 0xFF3F51B5, 0xFF2196F3,
            0xFF009688, 0xFFFF5722, 0xFFFFC107, 0xFF8BC34A,
            0xFF00BCD4, 0xFFFF7043, 0xFFFF1744, 0xFFAD1457
        };

        for (int i = 0; i < n; i++) {
            float startAngle = i * sweep - 90f;
            sectorPaint.setColor(colors[i % colors.length]);
            canvas.drawArc(rect, startAngle, sweep, true, sectorPaint);

            // Draw separator line
            borderPaint.setStrokeWidth(1.5f);
            borderPaint.setColor(0x44000000);
            double rad = Math.toRadians(startAngle);
            canvas.drawLine(0, 0, (float)(r * Math.cos(rad)), (float)(r * Math.sin(rad)), borderPaint);

            // Draw emoji text
            float midAngle = startAngle + sweep / 2f;
            float textR = r * 0.62f;
            float tx = (float)(textR * Math.cos(Math.toRadians(midAngle)));
            float ty = (float)(textR * Math.sin(Math.toRadians(midAngle)));

            canvas.save();
            canvas.translate(tx, ty);
            canvas.rotate(midAngle + 90f);
            textPaint.setTextSize(n > 12 ? r * 0.13f : r * 0.15f);
            canvas.drawText(items.get(i).emoji, 0, textPaint.getTextSize() / 3f, textPaint);
            canvas.restore();
        }

        // Outer ring
        borderPaint.setColor(0xFFFF6B9D);
        borderPaint.setStrokeWidth(3f);
        canvas.drawCircle(0, 0, r - 6, borderPaint);

        // Center circle
        canvas.drawCircle(0, 0, r * 0.12f, centerPaint);
        borderPaint.setColor(0xFFFF6B9D);
        borderPaint.setStrokeWidth(2.5f);
        canvas.drawCircle(0, 0, r * 0.12f, borderPaint);

        // Center emoji
        textPaint.setTextSize(r * 0.13f);
        canvas.drawText("🔥", 0, textPaint.getTextSize() / 3f, textPaint);

        canvas.restore();
    }
}
