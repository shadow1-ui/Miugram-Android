package org.telegram.miugram;

import static org.junit.Assert.*;

import android.app.Activity;
import android.app.Instrumentation;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.os.SystemClock;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import androidx.test.runner.lifecycle.ActivityLifecycleMonitorRegistry;
import androidx.test.runner.lifecycle.Stage;
import androidx.viewpager.widget.ViewPager;
import java.io.File;
import java.io.FileOutputStream;
import java.util.concurrent.atomic.AtomicReference;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.Test;
import org.junit.runner.RunWith;

/** Logged-out emulator only. Tests the native pager, never a Telegram account. */
@RunWith(AndroidJUnit4.class)
public class IntroPagerDeviceTest {
    private static ViewPager findPager(View view) {
        if (view instanceof ViewPager) return (ViewPager) view;
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                ViewPager found = findPager(group.getChildAt(i));
                if (found != null) return found;
            }
        }
        return null;
    }

    private static int currentPage(Instrumentation inst, ViewPager pager) {
        AtomicInteger result = new AtomicInteger(-1);
        inst.runOnMainSync(() -> result.set(pager.getCurrentItem()));
        return result.get();
    }

    private static void gesture(Instrumentation inst, int x1, int x2, int y) {
        long down = SystemClock.uptimeMillis();
        MotionEvent event = MotionEvent.obtain(down, down, MotionEvent.ACTION_DOWN, x1, y, 0);
        inst.sendPointerSync(event); event.recycle();
        for (int i = 1; i <= 20; i++) {
            SystemClock.sleep(16);
            float x = x1 + (x2 - x1) * i / 20f;
            event = MotionEvent.obtain(down, SystemClock.uptimeMillis(), MotionEvent.ACTION_MOVE, x, y, 0);
            inst.sendPointerSync(event); event.recycle();
        }
        event = MotionEvent.obtain(down, SystemClock.uptimeMillis(), MotionEvent.ACTION_UP, x2, y, 0);
        inst.sendPointerSync(event); event.recycle();
        SystemClock.sleep(1200);
    }

    @Test public void renderAllPagesAndCheckRealSwipe() throws Exception {
        Instrumentation inst = InstrumentationRegistry.getInstrumentation();
        Context context = inst.getTargetContext();
        // Launch asynchronously: the welcome screen continuously animates and
        // startActivitySync waits for an idle message queue that may never occur.
        Intent intent = new Intent(Intent.ACTION_MAIN)
                .addCategory(Intent.CATEGORY_LAUNCHER)
                .setClassName(context.getPackageName(), "org.telegram.ui.LaunchActivity")
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        context.startActivity(intent);
        AtomicReference<ViewPager> pagerRef = new AtomicReference<>();
        long deadline = SystemClock.uptimeMillis() + 30000;
        while (pagerRef.get() == null && SystemClock.uptimeMillis() < deadline) {
            inst.runOnMainSync(() -> {
                for (Activity activity : ActivityLifecycleMonitorRegistry.getInstance().getActivitiesInStage(Stage.RESUMED)) {
                    ViewPager found = findPager(activity.getWindow().getDecorView());
                    if (found != null) { pagerRef.set(found); break; }
                }
            });
            if (pagerRef.get() == null) SystemClock.sleep(200);
        }
        ViewPager pager = pagerRef.get();
        assertNotNull("The welcome pager must be present on a fresh install", pager);
        assertNotNull(pager.getAdapter());
        assertEquals("The welcome screen has six pages", 6, pager.getAdapter().getCount());
        File output = new File(context.getCacheDir(), "miugram-intro-pages");
        assertTrue(output.isDirectory() || output.mkdirs());
        for (int page = 0; page < 6; page++) {
            final int selected = page;
            inst.runOnMainSync(() -> pager.setCurrentItem(selected, false));
            SystemClock.sleep(650);
            assertEquals("Programmatic page selection", page, currentPage(inst, pager));
            Bitmap bitmap = inst.getUiAutomation().takeScreenshot();
            assertNotNull("Screen capture", bitmap);
            try (FileOutputStream stream = new FileOutputStream(new File(output, String.format(java.util.Locale.US, "%02d.png", page + 1)))) {
                assertTrue(bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream));
            } finally { bitmap.recycle(); }
        }
        inst.runOnMainSync(() -> pager.setCurrentItem(0, false));
        SystemClock.sleep(500);
        AtomicInteger touchCount = new AtomicInteger();
        AtomicInteger downCount = new AtomicInteger();
        inst.runOnMainSync(() -> pager.setOnTouchListener((view, event) -> {
            touchCount.incrementAndGet();
            if (event.getActionMasked() == MotionEvent.ACTION_DOWN) downCount.incrementAndGet();
            return false; // Observe only; native ViewPager handles the gesture.
        }));
        int[] location = new int[2];
        inst.runOnMainSync(() -> pager.getLocationOnScreen(location));
        int x1 = location[0] + pager.getWidth() * 9 / 10;
        int x2 = location[0] + pager.getWidth() / 10;
        int y = location[1] + pager.getHeight() * 3 / 5;
        gesture(inst, x1, x2, y);
        assertEquals("A real left swipe should advance one page; pager observed "
                + touchCount.get() + " events and " + downCount.get() + " downs", 1, currentPage(inst, pager));
        gesture(inst, x2, x1, y);
        assertEquals("A real right swipe should return to the first page", 0, currentPage(inst, pager));
    }
}
