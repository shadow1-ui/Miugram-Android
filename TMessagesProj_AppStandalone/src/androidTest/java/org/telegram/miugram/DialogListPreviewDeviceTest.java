package org.telegram.miugram;

import static org.junit.Assert.*;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import java.io.File;
import java.io.FileOutputStream;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.telegram.messenger.AndroidUtilities;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Cells.DialogCell;

/** Synthetic dialogs only; no account or real messages are accessed. */
@RunWith(AndroidJUnit4.class)
public class DialogListPreviewDeviceTest {
    @Test public void renderSyntheticDialogs() {
        Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        Intent intent = new Intent().setClassName(context.getPackageName(), "org.telegram.miugram.VisualTestActivity")
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        Activity activity = InstrumentationRegistry.getInstrumentation().startActivitySync(intent);
        InstrumentationRegistry.getInstrumentation().waitForIdleSync();
        InstrumentationRegistry.getInstrumentation().runOnMainSync(() -> {
            FrameLayout host = activity.findViewById(android.R.id.content);
            LinearLayout list = new LinearLayout(activity);
            try {
                list.setOrientation(LinearLayout.VERTICAL);
                list.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundWhite));
                String[] names = {"Мира", "Тёплый чат", "Луна", "Заметки"};
                String[] messages = {"До встречи!", "Сегодня был хороший день", "Отправила фотографию", "Не забыть про планы"};
                int now = (int) (System.currentTimeMillis() / 1000);
                for (int i = 0; i < names.length; i++) {
                    DialogCell.CustomDialog sample = new DialogCell.CustomDialog();
                    sample.name = names[i]; sample.message = messages[i]; sample.id = i + 1;
                    sample.date = now - i * 3600; sample.unread_count = i == 1 ? 3 : 0;
                    sample.pinned = i == 0; sample.muted = i == 2;
                    sample.sent = i == 0 ? DialogCell.SENT_STATE_READ : DialogCell.SENT_STATE_NOTHING;
                    DialogCell cell = new DialogCell(null, activity, false, false);
                    cell.setDialog(sample);
                    list.addView(cell, new LinearLayout.LayoutParams(-1, -2));
                }
                host.addView(list, new FrameLayout.LayoutParams(AndroidUtilities.dp(360), -2));
                assertTrue("Dialog preview must attach to a window", list.isAttachedToWindow());
                int width = AndroidUtilities.dp(360);
                list.measure(View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY),
                        View.MeasureSpec.makeMeasureSpec(AndroidUtilities.dp(500), View.MeasureSpec.AT_MOST));
                int height = list.getMeasuredHeight();
                assertEquals(4, list.getChildCount());
                assertTrue("Dialog rows must have visible height", height >= AndroidUtilities.dp(200));
                list.layout(0, 0, width, height);
                Bitmap image = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
                list.draw(new Canvas(image));
                try (FileOutputStream out = new FileOutputStream(new File(context.getCacheDir(), "miugram-dialog-list-preview.png"))) {
                    assertTrue(image.compress(Bitmap.CompressFormat.PNG, 100, out));
                }
                image.recycle();
            } catch (Exception e) {
                throw new AssertionError("Could not render synthetic dialog list", e);
            } finally {
                host.removeView(list);
                activity.finish();
            }
        });
    }
}
