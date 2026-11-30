package org.telegram.miugram;

import static org.junit.Assert.*;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.ColorDrawable;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import java.io.File;
import java.io.FileOutputStream;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.telegram.ui.LauncherIconController;
import org.telegram.ui.LaunchActivity;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.SettingsActivity;
import org.telegram.ui.Cells.ThemePreviewMessagesCell;
import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.R;

/** Runs on an empty emulator only; it does not test messaging or login. */
@RunWith(AndroidJUnit4.class)
public class VisualResourcesDeviceTest {
    @Test public void freshInstallStartsWithMiugramTheme() {
        assertEquals("Miugram", Theme.getCurrentTheme().getKey());
    }

    @Test public void renderSyntheticSettingsPreview() {
        Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        InstrumentationRegistry.getInstrumentation().runOnMainSync(() -> {
            try {
                LinearLayout root = new LinearLayout(context);
                root.setOrientation(LinearLayout.VERTICAL);
                root.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundWhite));
                int[] icons = {R.drawable.settings_account, R.drawable.settings_chat, R.drawable.settings_privacy};
                String[] titles = {"Аккаунт", "Чаты", "Конфиденциальность"};
                String[] subtitles = {"Имя и номер телефона", "Оформление и фон", "Безопасность аккаунта"};
                for (int i = 0; i < icons.length; i++) {
                    SettingsActivity.SettingCell cell = new SettingsActivity.SettingCell(context, null);
                    cell.set(0xff55aaff, 0xff2255dd, icons[i], titles[i], subtitles[i], null);
                    root.addView(cell, new LinearLayout.LayoutParams(-1, AndroidUtilities.dp(60)));
                }
                int width = AndroidUtilities.dp(360), height = AndroidUtilities.dp(180);
                root.measure(View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY),
                        View.MeasureSpec.makeMeasureSpec(height, View.MeasureSpec.EXACTLY));
                root.layout(0, 0, width, height);
                Bitmap image = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
                root.draw(new Canvas(image));
                File out = new File(context.getCacheDir(), "miugram-settings-preview.png");
                try (FileOutputStream stream = new FileOutputStream(out)) {
                    assertTrue(image.compress(Bitmap.CompressFormat.PNG, 100, stream));
                }
                image.recycle();
            } catch (Exception e) {
                throw new AssertionError("Could not render synthetic settings preview", e);
            }
        });
    }

    @Test public void renderSyntheticChatPreview() {
        Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        // Message cells initialize their content only after attachment to a real window.
        Intent intent = new Intent(context, LaunchActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        Activity activity = InstrumentationRegistry.getInstrumentation().startActivitySync(intent);
        InstrumentationRegistry.getInstrumentation().waitForIdleSync();
        InstrumentationRegistry.getInstrumentation().runOnMainSync(() -> {
            ThemePreviewMessagesCell preview = null;
            FrameLayout host = activity.findViewById(android.R.id.content);
            try {
                Theme.createChatResources(context, false);
                preview = new ThemePreviewMessagesCell(activity, null, 0);
                preview.customAnimation = true;
                preview.setOverrideBackground(new ColorDrawable(Theme.getColor(Theme.key_chat_wallpaper)));
                host.addView(preview, new FrameLayout.LayoutParams(AndroidUtilities.dp(360), AndroidUtilities.dp(380)));
                assertTrue("Preview must be attached before measuring messages", preview.isAttachedToWindow());
                int width = AndroidUtilities.dp(360);
                preview.measure(View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY),
                        View.MeasureSpec.makeMeasureSpec(AndroidUtilities.dp(380), View.MeasureSpec.AT_MOST));
                int height = preview.getMeasuredHeight();
                assertEquals("Preview must contain two synthetic messages", 2, preview.getChildCount());
                assertTrue("Synthetic messages must have a visible height: " + height, height >= AndroidUtilities.dp(90));
                preview.layout(0, 0, width, height);
                Bitmap image = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
                preview.draw(new Canvas(image));
                try (FileOutputStream stream = new FileOutputStream(new File(context.getCacheDir(), "miugram-chat-preview.png"))) {
                    assertTrue(image.compress(Bitmap.CompressFormat.PNG, 100, stream));
                }
                image.recycle();
            } catch (Exception e) {
                throw new AssertionError("Could not render synthetic chat preview", e);
            } finally {
                if (preview != null) host.removeView(preview);
            }
        });
    }

    @Test public void interfaceVectorsLoadAndTint() {
        Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        String[] names = {"msg_search", "msg_calls", "msg_settings", "msg_info", "msg_gallery", "msg_link2", "msg_pin", "msg_edit", "msg_copy", "msg_share", "msg_delete", "msg_archive", "msg_unarchive", "msg_mute", "msg_unmute", "msg_videocall", "msg_input_attach2", "msg_markread", "settings_account", "settings_chat", "settings_privacy", "settings_sounds", "settings_data", "settings_folders", "settings_devices", "settings_power", "settings_language", "settings_features", "outline_groups_24", "outline_saved_24", "settings_ask", "settings_faq", "settings_policy", "settings_group", "settings_channel", "settings_calls", "settings_invite"};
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
