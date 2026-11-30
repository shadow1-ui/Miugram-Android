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
import android.util.Log;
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

    // Android's permission controller can localize button text independently
    // of the app. Match only its known deny-button resource, never an allow button.
    private static boolean systemPermissionDeny(Instrumentation inst, boolean click) {
        AccessibilityNodeInfo root = inst.getUiAutomation().getRootInActiveWindow();
        if (root == null || root.getPackageName() == null) return false;
        String owner = root.getPackageName().toString();
        if (!"com.android.permissioncontroller".equals(owner)
                && !"com.google.android.permissioncontroller".equals(owner)) return false;
        for (String id : new String[]{"com.android.permissioncontroller:id/permission_deny_button",
                "com.google.android.permissioncontroller:id/permission_deny_button"}) {
            for (AccessibilityNodeInfo node : root.findAccessibilityNodeInfosByViewId(id)) {
                if (!node.isVisibleToUser()) continue;
                if (!click) return true;
                for (AccessibilityNodeInfo target = node; target != null; target = target.getParent()) {
                    if (target.isClickable() && target.performAction(AccessibilityNodeInfo.ACTION_CLICK)) return true;
                }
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

    private static int countEditTexts(View view, boolean shownOnly) {
        int count = view instanceof EditText && (!shownOnly || view.isShown()) ? 1 : 0;
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                count += countEditTexts(group.getChildAt(i), shownOnly);
            }
        }
        return count;
    }

    /** Diagnostic counts only: never print field contents or accessibility text. */
    private static void logWindowState(Instrumentation inst, Context context, String stageName) {
        AccessibilityNodeInfo root = inst.getUiAutomation().getRootInActiveWindow();
        String active = root == null ? "none" : root.getPackageName() != null
                && context.getPackageName().contentEquals(root.getPackageName()) ? "app" : "other";
        Log.i("MiugramLoginTest", stageName + " active=" + active);
        if (root != null && "other".equals(active)) {
            String packageName = String.valueOf(root.getPackageName());
            String category = "other";
            for (String known : new String[]{"android", "com.android.permissioncontroller",
                    "com.google.android.permissioncontroller", "com.google.android.gms",
                    "com.android.systemui", "com.android.settings", "com.google.android.inputmethod.latin"}) {
                if (known.equals(packageName)) { category = known; break; }
            }
            Log.i("MiugramLoginTest", "activeSystem=" + category);
            // Only framework-owned resource names, never labels, descriptions or values.
            if (!"other".equals(category)) logSystemNodeIds(root, 0);
            for (String label : new String[]{"Don't allow", "Deny", "Not now", "Cancel", "No thanks"}) {
                Log.i("MiugramLoginTest", "knownButton=" + label + " present=" + hasText(inst, label));
            }
        }
        inst.runOnMainSync(() -> {
            for (Stage stage : new Stage[]{Stage.RESUMED, Stage.PAUSED, Stage.STOPPED}) {
                for (Activity activity : ActivityLifecycleMonitorRegistry.getInstance().getActivitiesInStage(stage)) {
                    View decor = activity.getWindow().getDecorView();
                    Log.i("MiugramLoginTest", "stage=" + stage
                            + " editable=" + countEditTexts(decor, false)
                            + " shownEditable=" + countEditTexts(decor, true));
                }
            }
        });
    }

    private static void logSystemNodeIds(AccessibilityNodeInfo node, int depth) {
        if (node == null || depth > 12) return;
        String id = node.getViewIdResourceName();
        if (id != null && id.matches("(?:android|com\\.android\\.permissioncontroller|com\\.google\\.android\\.permissioncontroller|com\\.google\\.android\\.gms|com\\.android\\.systemui|com\\.android\\.settings):id/[A-Za-z0-9_]{1,80}")) {
            Log.i("MiugramLoginTest", "systemResource=" + id);
        }
        for (int i = 0; i < node.getChildCount() && i < 30; i++) logSystemNodeIds(node.getChild(i), depth + 1);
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
        int rationaleClicks = 0, denialClicks = 0;
        for (int i = 0; i < 20; i++) {
            SystemClock.sleep(500);
            if (hasText(inst, rationale)) {
                if (clickText(inst, proceed)) rationaleClicks++;
            } else {
                if (systemPermissionDeny(inst, true)) denialClicks++;
            }
        }
        Log.i("MiugramLoginTest", "rationaleClicks=" + rationaleClicks + " denialClicks=" + denialClicks);
        logWindowState(inst, context, "after_permission_dialogs");
        assertFalse("Permission rationale is still visible", hasText(inst, rationale));
        assertFalse("System permission dialog is still visible", systemPermissionDeny(inst, false));
        assertEquals("Phone state permission must remain denied", PackageManager.PERMISSION_DENIED,
                context.checkSelfPermission(Manifest.permission.READ_PHONE_STATE));
        assertEquals("Phone number permission must remain denied", PackageManager.PERMISSION_DENIED,
                context.checkSelfPermission(Manifest.permission.READ_PHONE_NUMBERS));
        View visibleField = awaitView(inst, true);
        if (visibleField == null) logWindowState(inst, context, "login_field_missing");
        assertNotNull("Login field remains visible after the dialog", visibleField);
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
