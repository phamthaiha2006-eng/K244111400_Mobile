package com.phamthaiha.talent_k24411;

import android.app.Instrumentation;
import android.graphics.Bitmap;
import android.os.SystemClock;
import android.view.MotionEvent;
import android.view.View;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.EditText;
import android.widget.ScrollView;

import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.Lifecycle;
import androidx.test.core.app.ActivityScenario;
import androidx.test.platform.app.InstrumentationRegistry;

import org.junit.Test;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.List;

import static org.junit.Assert.*;

public class AmountTaxActivityTest {
    private final Instrumentation runner = InstrumentationRegistry.getInstrumentation();

    private void capture(String name) throws IOException {
        if (!"true".equals(InstrumentationRegistry.getArguments().getString("screenshots"))) return;
        SystemClock.sleep(800);
        Bitmap bitmap = runner.getUiAutomation().takeScreenshot();
        File file = new File(runner.getTargetContext().getCacheDir(), "tax-" + name + ".png");
        try (FileOutputStream out = new FileOutputStream(file)) {
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out);
        }
    }

    private void tap(ActivityScenario<AmountTaxActivity> scenario, int id) {
        runner.waitForIdleSync();
        int[] point = new int[2];
        scenario.onActivity(activity -> {
            View key = activity.findViewById(id);
            ScrollView scroll = activity.findViewById(R.id.main);
            int[] origin = new int[2];
            scroll.getLocationOnScreen(origin);
            key.getLocationOnScreen(point);
            int bottom = origin[1] + scroll.getHeight() - scroll.getPaddingBottom();
            int top = origin[1] + scroll.getPaddingTop();
            if (point[1] < top || point[1] + key.getHeight() > bottom) {
                scroll.scrollBy(0, point[1] - (top + bottom - key.getHeight()) / 2);
            }
            key.getLocationOnScreen(point);
            point[0] += key.getWidth() / 2;
            point[1] += key.getHeight() / 2;
        });
        SystemClock.sleep(100);
        long start = SystemClock.uptimeMillis();
        for (int action : new int[]{MotionEvent.ACTION_DOWN, MotionEvent.ACTION_UP}) {
            MotionEvent event = MotionEvent.obtain(start, SystemClock.uptimeMillis(),
                    action, point[0], point[1], 0);
            runner.sendPointerSync(event);
            event.recycle();
        }
        runner.waitForIdleSync();
    }

    @Test
    public void calculateAndClose() throws IOException {
        try (ActivityScenario<AmountTaxActivity> scenario = ActivityScenario.launch(AmountTaxActivity.class)) {
            capture("initial");
            tap(scenario, R.id.btnTaxSimple);
            scenario.onActivity(a -> {
                assertEquals("65.500.000 VNĐ", a.txtNetSalary.getText().toString());
                assertEquals("14.500.000 VNĐ", a.txtAmountTax.getText().toString());
                assertEquals(View.GONE, a.txtInsurance.getVisibility());
            });
            capture("simple");
            tap(scenario, R.id.edtSalary);
            scenario.onActivity(a -> {
                assertEquals("80000000", a.edtSalary.getText().toString());
                a.edtSalary.setText("80000000");
            });
            SystemClock.sleep(600);
            tap(scenario, R.id.edtDependents);
            scenario.onActivity(a -> {
                assertEquals("80.000.000", a.edtSalary.getText().toString());
                EditText input = a.findViewById(R.id.edtDependents);
                input.setText("2");
                input.setSelection(1);
            });
            capture("keyboard");
            if ("true".equals(InstrumentationRegistry.getArguments().getString("screenshots"))) {
                scenario.onActivity(a -> assertTrue(ViewCompat.getRootWindowInsets(a.edtSalary)
                        .isVisible(WindowInsetsCompat.Type.ime())));
            }
            tap(scenario, R.id.btnTaxFullTopping);
            scenario.onActivity(a -> {
                assertEquals("68.594.400 VNĐ", a.txtNetSalary.getText().toString());
                assertEquals("5.798.600 VNĐ", a.txtAmountTax.getText().toString());
                assertTrue(a.txtInsurance.getText().toString().contains("5.607.000"));
            });
            capture("full");
            scenario.onActivity(a -> {
                a.edtSalary.requestFocus();
                a.edtSalary.setText("2147483647");
                a.findViewById(R.id.btnTaxSimple).performClick();
                assertEquals("1.410.364.371 VNĐ", a.txtNetSalary.getText().toString());
            });
            capture("long");
            tap(scenario, R.id.btnClose);
            SystemClock.sleep(500);
            String yes = runner.getTargetContext().getString(R.string.ask_say_yes);
            List<AccessibilityNodeInfo> buttons = runner.getUiAutomation().getRootInActiveWindow()
                    .findAccessibilityNodeInfosByText(yes);
            assertFalse(buttons.isEmpty());
            assertTrue(buttons.get(0).performAction(AccessibilityNodeInfo.ACTION_CLICK));
            long timeout = SystemClock.uptimeMillis() + 5000;
            while (scenario.getState() != Lifecycle.State.DESTROYED && SystemClock.uptimeMillis() < timeout) {
                SystemClock.sleep(100);
            }
            assertEquals(Lifecycle.State.DESTROYED, scenario.getState());
        }
    }
}
