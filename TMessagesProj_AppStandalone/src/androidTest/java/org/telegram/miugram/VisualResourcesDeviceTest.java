package org.telegram.miugram;

import static org.junit.Assert.*;

import android.animation.ValueAnimator;
import android.content.Context;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.view.View;
import android.widget.LinearLayout;
import java.io.File;
import java.io.FileOutputStream;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.telegram.ui.LauncherIconController;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.SettingsActivity;
import org.telegram.ui.Components.ProfileActionsView;
import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.R;

/** Runs on an empty emulator only; it does not test messaging or login. */
@RunWith(AndroidJUnit4.class)
public class VisualResourcesDeviceTest {
    @Test public void freshInstallStartsWithMiugramTheme() {
        assertEquals("Miugram", Theme.getCurrentTheme().getKey());
        Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        assertEquals("Miugram", context.getSharedPreferences("themeconfig", Context.MODE_PRIVATE).getString("lastDarkTheme", null));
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

    @Test public void interfaceVectorsLoadAndTint() {
        Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        String[] names = {"msg_search", "msg_calls", "msg_settings", "msg_info", "msg_gallery", "msg_link2", "msg_pin", "msg_edit", "msg_copy", "msg_share", "msg_delete", "msg_archive", "msg_unarchive", "msg_mute", "msg_unmute", "msg_videocall", "msg_input_attach2", "msg_markread", "settings_account", "settings_chat", "settings_privacy", "settings_sounds", "settings_data", "settings_folders", "settings_devices", "settings_power", "settings_language", "settings_features", "outline_groups_24", "outline_saved_24", "settings_ask", "settings_faq", "settings_policy", "settings_group", "settings_channel", "settings_calls", "settings_invite", "msg_addfolder", "msg_removefolder", "msg_clear", "msg_block", "msg_markunread", "msg_unpin", "msg_customize", "outline_header_lock_24", "outline_fab_story_24", "menu_day_mode_24", "menu_night_mode_24", "outline_header_search", "msg_settings_old", "msg_help", "msg_fave", "msg_unfave", "msg_download", "msg_pinnedlist", "msg_report", "msg_home", "msg_leave", "msg_callback", "msg_openprofile", "msg_addcontact", "msg_discussion", "msg_background", "msg_forward", "msg_message", "msg_select", "msg_calendar2", "msg_zoomin", "msg_zoomout", "msg_video", "msg_gif", "tabs_link_24", "msg_shareout", "msg_close", "msg_arrowright", "msg_arrow_back", "msg_cancel", "msg_add", "msg_remove", "msg_openin", "msg_addphoto", "msg_retry", "msg_user_remove", "msg_channel", "msg_contact_add", "msg_block2", "msg_link", "msg_notifications", "msg_groups", "miugram_profile_message", "miugram_profile_mute", "miugram_profile_unmute", "miugram_profile_call", "miugram_profile_gift", "miugram_profile_video", "miugram_profile_member", "miugram_profile_edit", "miugram_profile_settings", "miugram_profile_photo", "miugram_profile_story", "miugram_profile_stop", "miugram_profile_voice", "miugram_settings_sticker", "miugram_header_more", "miugram_menu_secret", "miugram_menu_translate", "miugram_menu_replies", "miugram_menu_topic", "miugram_menu_premium", "miugram_menu_tag_add", "miugram_menu_tag_edit", "miugram_menu_admins", "miugram_menu_mention"};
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

    @Test public void notificationTransitionKeepsThemedIcons() {
        Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        InstrumentationRegistry.getInstrumentation().runOnMainSync(() -> {
            try {
                ProfileActionsView view = new ProfileActionsView(context, AndroidUtilities.dp(80));
                Class<?> actionClass = Class.forName("org.telegram.ui.Components.ProfileActionsView$Action");
                java.lang.reflect.Constructor<?> constructor = actionClass.getDeclaredConstructor(ProfileActionsView.class);
                constructor.setAccessible(true);
                Object action = constructor.newInstance(view);
                java.lang.reflect.Method update = ProfileActionsView.class.getDeclaredMethod("updateNotification", actionClass, boolean.class);
                update.setAccessible(true);
                java.lang.reflect.Field enabled = ProfileActionsView.class.getDeclaredField("isNotificationsEnabled");
                enabled.setAccessible(true);
                java.lang.reflect.Field icon = actionClass.getDeclaredField("drawableFilled");
                java.lang.reflect.Field previous = actionClass.getDeclaredField("previousNotificationIcon");
                java.lang.reflect.Field lottie = actionClass.getDeclaredField("drawableAnimated");
                icon.setAccessible(true);
                previous.setAccessible(true);
                lottie.setAccessible(true);
                enabled.setBoolean(view, true);
                update.invoke(view, action, false);
                Drawable oldIcon = (Drawable) icon.get(action);
                assertNotNull(oldIcon);
                enabled.setBoolean(view, false);
                update.invoke(view, action, true);
                Drawable newIcon = (Drawable) icon.get(action);
                assertNotNull(newIcon);
                assertNull("The default Telegram Lottie must not replace our themed bell", lottie.get(action));
                if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O || ValueAnimator.areAnimatorsEnabled()) {
                    assertSame("Transition should crossfade the preceding themed icon", oldIcon, previous.get(action));
                } else {
                    assertNull("Disabled system animations must be respected", previous.get(action));
                }
                Bitmap a = Bitmap.createBitmap(96, 96, Bitmap.Config.ARGB_8888);
                Bitmap b = Bitmap.createBitmap(96, 96, Bitmap.Config.ARGB_8888);
                oldIcon.setBounds(0, 0, 96, 96);
                newIcon.setBounds(0, 0, 96, 96);
                oldIcon.draw(new Canvas(a));
                newIcon.draw(new Canvas(b));
                assertFalse("Muted and unmuted icons must remain visibly distinct", a.sameAs(b));
                a.recycle();
                b.recycle();
            } catch (Exception e) {
                throw new AssertionError("Could not test notification transition", e);
            }
        });
    }

    @Test public void recordingIconsHaveDistinctVisibleStates() {
        Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        int[] ids = {R.drawable.input_mic, R.drawable.input_mic_pressed,
                     R.drawable.input_video, R.drawable.input_video_pressed};
        Bitmap[] states = new Bitmap[ids.length];
        for (int i = 0; i < ids.length; i++) {
            Drawable icon = context.getDrawable(ids[i]).mutate();
            assertEquals(28, Math.round(icon.getIntrinsicWidth() / context.getResources().getDisplayMetrics().density));
            icon.setTint(Color.MAGENTA);
            states[i] = Bitmap.createBitmap(84, 84, Bitmap.Config.ARGB_8888);
            icon.setBounds(0, 0, 84, 84);
            icon.draw(new Canvas(states[i]));
            int visible = 0;
            for (int y = 0; y < 84; y++) for (int x = 0; x < 84; x++) {
                if (Color.alpha(states[i].getPixel(x, y)) > 32) visible++;
            }
            assertTrue("Recording icon must be visible", visible > 100);
        }
        for (int pair = 0; pair < 4; pair += 2) {
            int different = 0;
            for (int y = 0; y < 84; y++) for (int x = 0; x < 84; x++) {
                if (states[pair].getPixel(x, y) != states[pair + 1].getPixel(x, y)) different++;
            }
            assertTrue("Pressed and normal icons must remain distinct", different > 100);
        }
        for (Bitmap state : states) state.recycle();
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
