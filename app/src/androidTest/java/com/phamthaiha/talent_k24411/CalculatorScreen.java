package com.phamthaiha.talent_k24411;

import android.app.Instrumentation;
import android.os.SystemClock;
import android.view.MotionEvent;
import android.view.View;
import android.widget.TextView;
import androidx.test.core.app.ActivityScenario;
import androidx.test.platform.app.InstrumentationRegistry;

import static org.junit.Assert.assertEquals;

final class CalculatorScreen {
    private final ActivityScenario<CalculatorActivity> scenario;
    private final Instrumentation runner = InstrumentationRegistry.getInstrumentation();

    CalculatorScreen(ActivityScenario<CalculatorActivity> scenario) {
        this.scenario = scenario;
    }

    // Use public touch injection APIs on API 37.
    void tap(int... keys) {
        for (int key : keys) {
            runner.waitForIdleSync();
            int[] center = new int[2];
            scenario.onActivity(activity -> {
                View view = activity.findViewById(key);
                view.getLocationOnScreen(center);
                center[0] += view.getWidth() / 2;
                center[1] += view.getHeight() / 2;
            });
            long start = SystemClock.uptimeMillis();
            for (int action : new int[]{MotionEvent.ACTION_DOWN, MotionEvent.ACTION_UP}) {
                MotionEvent event = MotionEvent.obtain(start, SystemClock.uptimeMillis(),
                        action, center[0], center[1], 0);
                runner.sendPointerSync(event);
                event.recycle();
            }
            runner.waitForIdleSync();
        }
    }

    void check(int id, String expected) {
        scenario.onActivity(activity -> {
            TextView text = activity.findViewById(id);
            assertEquals(expected, text.getText().toString());
        });
    }
}
