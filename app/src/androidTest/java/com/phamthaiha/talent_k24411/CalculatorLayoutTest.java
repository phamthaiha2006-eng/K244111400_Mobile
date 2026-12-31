package com.phamthaiha.talent_k24411;

import android.app.Instrumentation;
import android.graphics.Bitmap;
import android.widget.TextView;
import androidx.test.core.app.ActivityScenario;
import androidx.test.platform.app.InstrumentationRegistry;
import org.junit.Test;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import static org.junit.Assert.assertEquals;

public class CalculatorLayoutTest {

    private void capture(String name) throws IOException {
        if (!"true".equals(InstrumentationRegistry.getArguments().getString("screenshots"))) return;
        Instrumentation runner = InstrumentationRegistry.getInstrumentation();
        runner.waitForIdleSync();
        android.os.SystemClock.sleep(1500); // Wait for touch ripples to finish.
        Bitmap image = runner.getUiAutomation().takeScreenshot();
        File file = new File(runner.getTargetContext().getCacheDir(), name + ".png");
        try (FileOutputStream output = new FileOutputStream(file)) {
            image.compress(Bitmap.CompressFormat.PNG, 100, output);
        }
    }

    @Test
    public void expressionAndLongResult() throws IOException {
        try (ActivityScenario<CalculatorActivity> scenario = ActivityScenario.launch(CalculatorActivity.class)) {
            CalculatorScreen screen = new CalculatorScreen(scenario);
            screen.tap(R.id.btn8, R.id.txtMS, R.id.btn1, R.id.btn2, R.id.btn5, R.id.btnMultiply,
                    R.id.txtMR, R.id.btnPl, R.id.btn2, R.id.btn4, R.id.btnEqual);
            screen.check(R.id.txtResult, "1024");
            screen.check(R.id.txtFormula, "125 × 8 + 24 =");
            capture("calculator");
            screen.tap(R.id.btn1, R.id.btnivide, R.id.btn7, R.id.btnEqual);
            screen.check(R.id.txtResult, "0.1428571428571429");
            scenario.onActivity(activity -> {
                TextView result = activity.findViewById(R.id.txtResult);
                assertEquals(0, result.getLayout().getEllipsisCount(0));
                assertEquals(1, result.getLineCount());
            });
            capture("calculator-long");
        }
    }

    @Test
    public void arithmeticAndEditing() {
        try (ActivityScenario<CalculatorActivity> scenario = ActivityScenario.launch(CalculatorActivity.class)) {
            CalculatorScreen screen = new CalculatorScreen(scenario);
            screen.tap(R.id.btn9, R.id.btnsqrt, R.id.btnx_2, R.id.btnMinus, R.id.btn2, R.id.btnMultiply,
                    R.id.btn3, R.id.btnEqual);
            screen.check(R.id.txtResult, "3");
            screen.tap(R.id.btn4, R.id.btn1_x, R.id.btnPlus_Minus);
            screen.check(R.id.txtResult, "−0.25");
            screen.tap(R.id.btnC, R.id.btn5, R.id.btn0, R.id.btnPercent);
            screen.check(R.id.txtResult, "0.5");
            screen.tap(R.id.btnPl, R.id.btn6, R.id.btnCE, R.id.btnPoint, R.id.btn8, R.id.btn,
                    R.id.btn5, R.id.btnEqual);
            screen.check(R.id.txtResult, "1");
        }
    }
}
