package org.telegram.miugram;

import static org.junit.Assert.*;

import android.content.Context;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.telegram.ui.ActionBar.Theme;

/** Uses a synthetic old-theme preference on an empty emulator, never an account. */
@RunWith(AndroidJUnit4.class)
public class ThemeMigrationDeviceTest {
    @Test public void existingChoiceIsNotOverwritten() {
        Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        assertEquals("Blue", Theme.getCurrentTheme().getKey());
        assertEquals("Blue", context.getSharedPreferences("mainconfig", Context.MODE_PRIVATE).getString("theme", null));
        assertTrue(context.getSharedPreferences("mainconfig", Context.MODE_PRIVATE).getBoolean("miugramThemeInitialized", false));
    }
}
