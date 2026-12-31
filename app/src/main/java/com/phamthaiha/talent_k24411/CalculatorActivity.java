package com.phamthaiha.talent_k24411;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;
import java.math.BigDecimal;
import java.math.MathContext;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

public class CalculatorActivity extends AppCompatActivity {

    private TextView txtFormula;
    private TextView txtResult;
    private String displayText = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_calculator);
        WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView())
                .setAppearanceLightStatusBars(true);
        WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView())
                .setAppearanceLightNavigationBars(true);
        View main = findViewById(R.id.main);
        int padding = main.getPaddingLeft();
        ViewCompat.setOnApplyWindowInsetsListener(main, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout());
            v.setPadding(padding + systemBars.left, padding + systemBars.top,
                    padding + systemBars.right, padding + systemBars.bottom);
            return insets;
        });
        addViews();
        if (savedInstanceState != null) {
            memory = new BigDecimal(savedInstanceState.getString("memory", "0"));
            render(savedInstanceState.getString("formula", ""));
            replaceEntry = savedInstanceState.getBoolean("replaceEntry");
        }
        showMemory();
    }

    @Override
    protected void onSaveInstanceState(Bundle state) {
        super.onSaveInstanceState(state);
        state.putString("memory", memory.toString());
        state.putString("formula", displayText);
        state.putBoolean("replaceEntry", replaceEntry);
    }

    private void addViews() {
        txtFormula = findViewById(R.id.txtFormula);
        txtResult = findViewById(R.id.txtResult);
        txtMemoryValue = findViewById(R.id.txtMemoryValue);
        int[] keys = {R.id.txtMC, R.id.txtMR, R.id.txtMPlus, R.id.txtMMinus, R.id.txtMS, R.id.txtM};
        for (int key : keys) {
            findViewById(key).setOnClickListener(this::memoryAction);
        }
    }

    private static final MathContext PRECISION = MathContext.DECIMAL64;
    private static final Pattern NUMBER = Pattern.compile("-?[0-9]+(?:[.][0-9]*)?");
    private TextView txtMemoryValue;
    private boolean replaceEntry;
    private BigDecimal memory = BigDecimal.ZERO;

    // Keep the original expression syntax for the calculator and saved state.
    private void render(String text) {
        displayText = text;
        int equals = text.lastIndexOf('=');
        String expression = equals >= 0 ? text.substring(0, equals + 1) : text;
        String result = equals >= 0 ? formula() : text.substring(entryStart(text));
        txtFormula.setText(expression.replace("X", " × ").replace(":", " ÷ ")
                .replace("+", " + ").replace("-", "−").replace("=", " ="));
        txtResult.setText(result.isEmpty() ? "0" : result.replace("-", "−"));
    }

    private String formula() {
        String text = displayText;
        return text.substring(text.lastIndexOf('=') + 1);
    }

    private static String format(BigDecimal value) {
        return value.stripTrailingZeros().toPlainString();
    }

    // Dấu trừ đầu số thuộc về toán hạng, kể cả sau X hoặc dấu chia.
    private static int entryStart(String text) {
        int start = 0;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c == '-' && i == start) continue;
            if ("+-X:".indexOf(c) >= 0) start = i + 1;
        }
        return start;
    }

    public void inputData(View view) {
        String key = ((Button) view).getText().toString()
                .replace('×', 'X').replace('÷', ':').replace('−', '-');
        String text = formula();
        if ("+-X:".contains(key)) {
            if (text.isEmpty()) {
                if (key.equals("-")) render("-");
                return;
            }
            int start = entryStart(text);
            if (start == text.length() || text.substring(start).equals("-")) {
                if (start == 0) return;
                text = text.substring(0, start - 1);
            }
        } else {
            if (displayText.contains("=")) text = "";
            if (replaceEntry) text = text.substring(0, entryStart(text));
            String entry = text.substring(entryStart(text));
            if (key.equals(".")) {
                if (entry.contains(".")) return;
                if (entry.isEmpty() || entry.equals("-")) text += "0";
            }
        }
        replaceEntry = false;
        render(text + key);
    }

    public void clearData(View view) {
        replaceEntry = false;
        render("");
    }

    public void clearEntry(View view) {
        replaceEntry = false;
        String text = formula();
        render(text.substring(0, entryStart(text)));
    }

    public void deleteData(View view) {
        replaceEntry = false;
        String text = formula();
        if (!text.isEmpty()) render(text.substring(0, text.length() - 1));
    }

    private static BigDecimal divide(BigDecimal a, BigDecimal b) {
        if (b.signum() == 0) throw new ArithmeticException("Không thể chia cho 0");
        return a.divide(b, PRECISION);
    }

    private static BigDecimal evaluate(String text) {
        BigDecimal sum = BigDecimal.ZERO;
        BigDecimal term = BigDecimal.ZERO;
        Matcher number = NUMBER.matcher(text);
        char operation = '+';
        int i = 0;
        while (true) {
            if (!number.region(i, text.length()).lookingAt())
                throw new ArithmeticException("Biểu thức chưa đầy đủ");
            BigDecimal value = new BigDecimal(number.group());
            switch (operation) {
                case '+': sum = sum.add(term); term = value; break;
                case '-': sum = sum.add(term); term = value.negate(); break;
                case 'X': term = term.multiply(value); break;
                case ':': term = divide(term, value); break;
                default: throw new ArithmeticException("Phép tính không hợp lệ");
            }
            i = number.end();
            if (i == text.length()) return sum.add(term);
            operation = text.charAt(i++);
        }
    }

    private void message(String text) {
        Toast.makeText(this, text, Toast.LENGTH_SHORT).show();
    }

    public void calculate(View view) {
        replaceEntry = false;
        String text = formula();
        if (text.isEmpty() || displayText.contains("=")) return;
        try {
            render(text + "=" + format(evaluate(text)));
        } catch (ArithmeticException error) {
            message(error.getMessage());
        }
    }

    public void applyUnary(View view) {
        replaceEntry = false;
        String text = formula();
        int start = entryStart(text);
        String prefix = text.substring(0, start);
        String entry = text.substring(start);
        int id = view.getId();
        if (id == R.id.btnPlus_Minus) {
            render(prefix + (entry.startsWith("-") ? entry.substring(1) : "-" + entry));
            return;
        }
        try {
            BigDecimal value = evaluate(entry);
            if (id == R.id.btn1_x) value = divide(BigDecimal.ONE, value);
            else if (id == R.id.btnx_2) value = value.multiply(value);
            else if (id == R.id.btnPercent) value = value.movePointLeft(2);
            else if (id == R.id.btnsqrt) {
                if (value.signum() < 0) throw new ArithmeticException("Không thể lấy căn bậc hai của số âm");
                double root = Math.sqrt(value.doubleValue());
                if (Double.isInfinite(root) || (root == 0 && value.signum() != 0))
                    throw new ArithmeticException("Số vượt phạm vi tính căn");
                value = BigDecimal.valueOf(root);
            }
            render(prefix + format(value));
        } catch (ArithmeticException error) {
            message(error.getMessage());
        }
    }

    private void showMemory() {
        txtMemoryValue.setText("M = " + format(memory));
    }

    private void memoryAction(View view) {
        int id = view.getId();
        if (id == R.id.txtM) {
            message("M = " + format(memory));
            return;
        }
        if (id == R.id.txtMC) {
            memory = BigDecimal.ZERO;
        } else if (id == R.id.txtMR) {
            String text = formula();
            render(text.substring(0, entryStart(text)) + format(memory));
            replaceEntry = true;
            return;
        } else {
            try {
                BigDecimal value = evaluate(formula());
                if (id == R.id.txtMS) memory = value;
                else if (id == R.id.txtMPlus) memory = memory.add(value);
                else if (id == R.id.txtMMinus) memory = memory.subtract(value);
                replaceEntry = true;
            } catch (ArithmeticException error) {
                message(error.getMessage());
                return;
            }
        }
        showMemory();
    }
}
