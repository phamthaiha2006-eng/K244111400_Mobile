package com.phamthaiha.talent_k24411;

import androidx.test.core.app.ActivityScenario;

import org.junit.Test;

public class CalculatorMemoryTest {

    @Test
    public void storeAddSubtractRecallAndClear() {
        try (ActivityScenario<CalculatorActivity> scenario =
                     ActivityScenario.launch(CalculatorActivity.class)) {
            CalculatorScreen screen = new CalculatorScreen(scenario);
            screen.tap(R.id.btn5, R.id.txtMS, R.id.btn3);
            screen.check(R.id.txtFormula, "3");
            screen.tap(R.id.txtMPlus, R.id.txtM);
            screen.check(R.id.txtMemoryValue, "M = 8");
            screen.tap(R.id.btn2, R.id.txtMMinus, R.id.btnC);
            scenario.recreate();
            screen.tap(R.id.btn7, R.id.btnPl, R.id.txtMR, R.id.btnEqual);
            screen.check(R.id.txtFormula, "7 + 6 =");
            screen.check(R.id.txtResult, "13");
            screen.tap(R.id.txtMC, R.id.txtMR);
            screen.check(R.id.txtFormula, "0");
        }
    }
}
