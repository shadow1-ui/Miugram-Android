package org.telegram.miugram;

import static org.junit.Assert.*;

import android.content.Context;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.telegram.ui.LauncherIconController;
import org.telegram.ui.ActionBar.Theme;

/** Runs on an empty emulator only; it does not test messaging or login. */
@RunWith(AndroidJUnit4.class)
public class VisualResourcesDeviceTest {
    @Test public void freshInstallStartsWithMiugramTheme() {
        assertEquals("Miugram", Theme.getCurrentTheme().getKey());
    }

    @Test public void interfaceVectorsLoadAndTint() {
        Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        String[] names = {"msg_search", "msg_calls", "msg_settings", "msg_info", "msg_gallery", "msg_link2", "msg_pin"};
        for (String name : names) {
            int id = context.getResources().getIdentifier(name, "drawable", context.getPackageName());
            assertNotEquals(name, 0, id);
            Drawable drawable = context.getDrawable(id).mutate();
            assertNotNull(name, drawable);
            assertEquals(name, 24, Math.round(drawable.getIntrinsicWidth() / context.getResources().getDisplayMetrics().density));
            drawable.setTint(Color.MAGENTA);
            Bitmap bitmap = Bitmap.createBitmap(96, 96, Bitmap.Config.ARGB_8888);
            drawable.setBounds(0, 0, 96, 96);
            drawable.draw(new Canvas(bitmap));
            int visible = 0;
            for (int y = 0; y < 96; y++) for (int x = 0; x < 96; x++) {
                if (Color.alpha(bitmap.getPixel(x, y)) > 32) visible++;
            }
            assertTrue(name + " should draw visible pixels", visible > 60);
            bitmap.recycle();
        }
    }

    @Test public void allFourLauncherAliasesCanBeSelected() throws Exception {
        Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        LauncherIconController.LauncherIcon[] icons = {
            LauncherIconController.LauncherIcon.DEFAULT, LauncherIconController.LauncherIcon.VINTAGE,
            LauncherIconController.LauncherIcon.AQUA, LauncherIconController.LauncherIcon.PREMIUM
        };
        try {
            for (LauncherIconController.LauncherIcon icon : icons) {
                assertFalse("Miugram icon must not require Premium", icon.premium);
                assertNotNull(context.getPackageManager().getActivityInfo(icon.getComponentName(context), PackageManager.MATCH_DISABLED_COMPONENTS));
                LauncherIconController.setIcon(icon);
                for (LauncherIconController.LauncherIcon candidate : icons) {
                    assertEquals("Only the selected alias should be enabled", candidate == icon, LauncherIconController.isEnabled(candidate));
                }
            }
        } finally {
            LauncherIconController.setIcon(LauncherIconController.LauncherIcon.DEFAULT);
        }
    }
}
