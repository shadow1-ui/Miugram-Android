package org.telegram.miugram;

import static org.junit.Assert.*;

import android.Manifest;
import android.app.Activity;
import android.app.Instrumentation;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.os.SystemClock;
import android.view.View;
import android.view.ViewGroup;
import android.view.accessibility.AccessibilityNodeInfo;
import java.util.List;
import android.widget.EditText;
import android.widget.TextView;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import androidx.test.runner.lifecycle.ActivityLifecycleMonitorRegistry;
import androidx.test.runner.lifecycle.Stage;
import java.io.File;
import java.io.FileOutputStream;
import java.util.concurrent.atomic.AtomicReference;
import org.telegram.messenger.LocaleController;
import org.telegram.messenger.R;
import org.junit.Test;
import org.junit.runner.RunWith;

/** Navigates only to the empty login form; never enters or sends a phone number. */
@RunWith(AndroidJUnit4.class)
public class LoginScreenDeviceTest {
    private static View find(View view, boolean findLogin) {
        if (view.isShown() && (findLogin ? view instanceof EditText
                : view instanceof TextView && "Start Messaging".contentEquals(((TextView) view).getText()))) {
            return view;
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                View result = find(group.getChildAt(i), findLogin);
                if (result != null) return result;
            }
        }
        return null;
    }

    private static View awaitView(Instrumentation inst, boolean login) {
        AtomicReference<View> found = new AtomicReference<>();
        long deadline = SystemClock.uptimeMillis() + 30000;
        while (found.get() == null && SystemClock.uptimeMillis() < deadline) {
            inst.runOnMainSync(() -> {
                for (Activity a : ActivityLifecycleMonitorRegistry.getInstance().getActivitiesInStage(Stage.RESUMED)) {
                    View view = find(a.getWindow().getDecorView(), login);
                    if (view != null) { found.set(view); break; }
                }
            });
            if (found.get() == null) SystemClock.sleep(200);
        }
        return found.get();
    }

    private static boolean clickText(Instrumentation inst, String text) {
        AccessibilityNodeInfo root = inst.getUiAutomation().getRootInActiveWindow();
        if (root == null) return false;
        List<AccessibilityNodeInfo> nodes = root.findAccessibilityNodeInfosByText(text);
        for (AccessibilityNodeInfo node : nodes) {
            if (!node.isVisibleToUser()) continue;
            for (AccessibilityNodeInfo target = node; target != null; target = target.getParent()) {
                if (target.isClickable() && target.performAction(AccessibilityNodeInfo.ACTION_CLICK)) return true;
            }
        }
        return false;
    }

    private static boolean hasText(Instrumentation inst, String text) {
        AccessibilityNodeInfo root = inst.getUiAutomation().getRootInActiveWindow();
        if (root == null) return false;
        for (AccessibilityNodeInfo node : root.findAccessibilityNodeInfosByText(text)) {
            if (node.isVisibleToUser()) return true;
        }
        return false;
    }

    private static View findPhoneField(View view, CharSequence description) {
        if (view.isShown() && view instanceof EditText
                && description != null && description.equals(view.getContentDescription())) {
            return view;
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                View result = findPhoneField(group.getChildAt(i), description);
                if (result != null) return result;
            }
        }
        return null;
    }

    /** Do not upload a screenshot if a virtual SIM or another source filled a phone number. */
    private static void assertPhoneNumberEmpty(Instrumentation inst) {
        AtomicReference<EditText> phone = new AtomicReference<>();
        AtomicReference<Boolean> empty = new AtomicReference<>(false);
        inst.runOnMainSync(() -> {
            CharSequence description = LocaleController.getString(R.string.PhoneNumber);
            for (Activity a : ActivityLifecycleMonitorRegistry.getInstance().getActivitiesInStage(Stage.RESUMED)) {
                View found = findPhoneField(a.getWindow().getDecorView(), description);
                if (found != null) {
                    EditText field = (EditText) found;
                    phone.set(field);
                    empty.set(field.getText() == null || field.getText().toString().trim().isEmpty());
                    break;
                }
            }
        });
        assertNotNull("The phone-number field must be visible", phone.get());
        assertTrue("Phone-number field must be empty before saving a screenshot", empty.get());
    }

    @Test public void welcomeOpensEmptyLoginScreen() throws Exception {
        Instrumentation inst = InstrumentationRegistry.getInstrumentation();
        Context context = inst.getTargetContext();
        context.startActivity(new Intent(Intent.ACTION_MAIN)
                .addCategory(Intent.CATEGORY_LAUNCHER)
                .setClassName(context.getPackageName(), "org.telegram.ui.LaunchActivity")
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP));
        View start = awaitView(inst, false);
        assertNotNull("Start Messaging must be visible", start);
        inst.runOnMainSync(start::performClick);
        View field = awaitView(inst, true);
        assertNotNull("The login form must present an editable field", field);
        // The transition can show a rationale only after its animation finishes,
        // followed by several system dialogs. Check repeatedly rather than only
        // once, and identify the rationale by its message, not a generic button.
        final String rationale = LocaleController.getString(R.string.MiugramAllowFillNumber);
        final String proceed = LocaleController.getString(R.string.Continue);
        for (int i = 0; i < 20; i++) {
            SystemClock.sleep(500);
            if (hasText(inst, rationale)) {
                clickText(inst, proceed);
            } else {
                clickText(inst, "Don't allow");
            }
        }
        assertFalse("Permission rationale is still visible", hasText(inst, rationale));
        assertFalse("System permission dialog is still visible", hasText(inst, "Don't allow"));
        assertEquals("Phone state permission must remain denied", PackageManager.PERMISSION_DENIED,
                context.checkSelfPermission(Manifest.permission.READ_PHONE_STATE));
        assertEquals("Phone number permission must remain denied", PackageManager.PERMISSION_DENIED,
                context.checkSelfPermission(Manifest.permission.READ_PHONE_NUMBERS));
        assertNotNull("Login field remains visible after the dialog", awaitView(inst, true));
        // A visible EditText in the app does not prove the active window is the
        // app: a system permission dialog can obscure the form above it.
        AccessibilityNodeInfo active = inst.getUiAutomation().getRootInActiveWindow();
        assertNotNull("Active window must be accessible", active);
        assertEquals("The login form must be the active window", context.getPackageName(),
                String.valueOf(active.getPackageName()));
        assertPhoneNumberEmpty(inst);
        Bitmap image = inst.getUiAutomation().takeScreenshot();
        assertNotNull("Login screenshot", image);
        try (FileOutputStream out = new FileOutputStream(new File(context.getCacheDir(), "miugram-empty-login.png"))) {
            assertTrue(image.compress(Bitmap.CompressFormat.PNG, 100, out));
        } finally { image.recycle(); }
    }
}
