package org.telegram.miugram;

import static org.junit.Assert.*;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.drawable.ColorDrawable;
import android.view.View;
import android.widget.FrameLayout;
import java.io.File;
import java.io.FileOutputStream;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.MessageObject;
import org.telegram.ui.Cells.ChatMessageCell;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Cells.ThemePreviewMessagesCell;

/** Synthetic data only; this does not authenticate or test real conversations. */
@RunWith(AndroidJUnit4.class)
public class ChatPreviewDeviceTest {
    @Test public void renderSyntheticChatPreview() {
        Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        Intent intent = new Intent().setClassName(context.getPackageName(), "org.telegram.miugram.VisualTestActivity")
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        Activity activity = InstrumentationRegistry.getInstrumentation().startActivitySync(intent);
        InstrumentationRegistry.getInstrumentation().waitForIdleSync();
        InstrumentationRegistry.getInstrumentation().runOnMainSync(() -> {
            ThemePreviewMessagesCell preview = null;
            FrameLayout host = activity.findViewById(android.R.id.content);
            try {
                Theme.createChatResources(activity, false);
                preview = new ThemePreviewMessagesCell(activity, null, 0);
                // This is an unauthenticated fixture: give its synthetic reply an
                // explicit name instead of showing an unresolved user as Loading… .
                for (ChatMessageCell cell : preview.getCells()) {
                    MessageObject message = cell.getMessageObject();
                    if (message != null && message.replyMessageObject != null) {
                        message.customReplyName = "Miugram";
                    }
                }
                preview.customAnimation = true;
                preview.setOverrideBackground(new ColorDrawable(Theme.getColor(Theme.key_chat_wallpaper)));
                host.addView(preview, new FrameLayout.LayoutParams(AndroidUtilities.dp(360), AndroidUtilities.dp(380)));
                assertTrue("Preview must attach to the test window", preview.isAttachedToWindow());
                int width = AndroidUtilities.dp(360);
                preview.measure(View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY),
                        View.MeasureSpec.makeMeasureSpec(AndroidUtilities.dp(380), View.MeasureSpec.AT_MOST));
                int height = preview.getMeasuredHeight();
                assertEquals("Two synthetic message cells", 2, preview.getChildCount());
                assertTrue("Messages need visible height, got " + height, height >= AndroidUtilities.dp(90));
                for (int i = 0; i < 2; i++) assertTrue("Message " + i + " has no height", preview.getChildAt(i).getMeasuredHeight() > 0);
                preview.layout(0, 0, width, height);
                Bitmap image = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
                preview.draw(new Canvas(image));
                try (FileOutputStream out = new FileOutputStream(new File(context.getCacheDir(), "miugram-chat-preview.png"))) {
                    assertTrue(image.compress(Bitmap.CompressFormat.PNG, 100, out));
                }
                image.recycle();
            } catch (Exception e) {
                throw new AssertionError("Could not render synthetic chat preview", e);
            } finally {
                if (preview != null) host.removeView(preview);
                activity.finish();
            }
        });
    }
}
