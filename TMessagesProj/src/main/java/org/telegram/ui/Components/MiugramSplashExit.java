package org.telegram.ui.Components;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.os.Build;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.LinearInterpolator;
import android.window.SplashScreenView;

import androidx.annotation.RequiresApi;

/** A short, cancellable exit from the actual Android 12+ system splash. */
@RequiresApi(Build.VERSION_CODES.S)
public final class MiugramSplashExit {
    private MiugramSplashExit() {}

    public static void animate(SplashScreenView splash) {
        if (!ValueAnimator.areAnimatorsEnabled()) {
            splash.remove();
            return;
        }
        final View icon = splash.getIconView();
        final Sparkles sparkles = new Sparkles(splash.getContext(), icon);
        splash.addView(sparkles, new ViewGroup.LayoutParams(-1, -1));
        ValueAnimator animation = ValueAnimator.ofFloat(0f, 1f);
        animation.setDuration(460);
        animation.setInterpolator(new LinearInterpolator());
        animation.addUpdateListener(a -> {
            float t = (float) a.getAnimatedValue();
            float ease = CubicBezierInterpolator.EASE_OUT_QUINT.getInterpolation(t);
            if (icon != null) {
                icon.setScaleX(1f + .035f * ease);
                icon.setScaleY(1f + .035f * ease);
                icon.setTranslationY(-sparkles.density * 2.5f * ease);
                // Fade the centred mark before the new screen is revealed.
                // Otherwise its logo can visibly overlap the welcome logo.
                float iconFade = Math.max(0f, Math.min(1f, (t - .25f) / .35f));
                iconFade = iconFade * iconFade * (3f - 2f * iconFade);
                icon.setAlpha(1f - iconFade);
            }
            sparkles.progress = t;
            sparkles.invalidate();
            float fade = Math.max(0f, Math.min(1f, (t - .60f) / .40f));
            fade = fade * fade * (3f - 2f * fade);
            splash.setAlpha(1f - fade);
        });
        animation.addListener(new AnimatorListenerAdapter() {
            private boolean removed;
            private void removeOnce() {
                if (!removed) {
                    removed = true;
                    splash.remove();
                }
            }
            @Override public void onAnimationEnd(Animator animator) { removeOnce(); }
            @Override public void onAnimationCancel(Animator animator) { removeOnce(); }
        });
        animation.start();
    }

    /** Two quiet rose glints follow the paper plane, without a continuous loop. */
    private static final class Sparkles extends View {
        private final View icon;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final float density;
        private final int[] iconLocation = new int[2];
        private final int[] ownLocation = new int[2];
        private float progress;

        Sparkles(Context context, View icon) {
            super(context);
            this.icon = icon;
            density = getResources().getDisplayMetrics().density;
            setClickable(false);
            setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        }

        @Override protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            if (icon == null || icon.getWidth() <= 0 || icon.getHeight() <= 0) return;
            icon.getLocationOnScreen(iconLocation);
            getLocationOnScreen(ownLocation);
            float size = Math.min(icon.getWidth(), icon.getHeight());
            float cx = iconLocation[0] - ownLocation[0] + icon.getWidth() / 2f;
            float cy = iconLocation[1] - ownLocation[1] + icon.getHeight() / 2f;
            float t = progress;
            float alpha = (float) Math.sin(Math.PI * t);
            paint.setColor(0xffe8b9c7);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setStrokeWidth(1.25f * density);
            paint.setAlpha(Math.round(190f * alpha));
            glint(canvas, cx + size * .31f + 3f * density * t,
                cy - size * .24f - 4f * density * t, 3.3f * density * alpha);
            paint.setAlpha(Math.round(145f * alpha));
            glint(canvas, cx + size * .21f + 2f * density * t,
                cy - size * .34f - 3f * density * t, 2f * density * alpha);
        }

        private void glint(Canvas c, float x, float y, float radius) {
            c.drawLine(x - radius, y, x + radius, y, paint);
            c.drawLine(x, y - radius, x, y + radius, paint);
        }
    }
}
