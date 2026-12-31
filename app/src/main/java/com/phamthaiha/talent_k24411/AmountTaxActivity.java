package com.phamthaiha.talent_k24411;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.os.Bundle;
import android.text.InputType;
import android.text.method.DigitsKeyListener;
import android.util.TypedValue;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ScrollView;
import android.widget.TextView;

import java.text.NumberFormat;
import java.util.Locale;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;

public class AmountTaxActivity extends AppCompatActivity {

    EditText edtSalary;
    TextView txtNetSalary;
    TextView txtAmountTax;
    TextView txtInsurance;
    Button btnClose;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_amount_tax);
        WindowInsetsControllerCompat bars = WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
        bars.setAppearanceLightStatusBars(true);
        bars.setAppearanceLightNavigationBars(true);
        addViews();
        addEvents();
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars()
                    | WindowInsetsCompat.Type.displayCutout() | WindowInsetsCompat.Type.ime());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    private void addEvents() {
        findViewById(R.id.btnTaxBack).setOnClickListener(v -> getOnBackPressedDispatcher().onBackPressed());
        // Edit raw digits so deleting a separator never moves the cursor unexpectedly.
        edtSalary.addOnLayoutChangeListener((v, l, t, r, b, oldL, oldT, oldR, oldB) -> {
            if (r - l != oldR - oldL) fitSalary();
        });
        formatSalary(false);
        edtSalary.setOnFocusChangeListener((view, focused) -> formatSalary(focused));
        btnClose.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                processCloseActivity();
            }
        });
    }

    private void formatSalary(boolean editing) {
        String digits = edtSalary.getText().toString().replace(".", "");
        edtSalary.setKeyListener(DigitsKeyListener.getInstance(editing ? "0123456789" : "0123456789."));
        edtSalary.setRawInputType(InputType.TYPE_CLASS_NUMBER);
        if (editing) {
            edtSalary.setText(digits);
        } else {
            try {
                NumberFormat format = NumberFormat.getIntegerInstance(Locale.forLanguageTag("vi-VN"));
                edtSalary.setText(format.format(Integer.parseInt(digits)));
            } catch (NumberFormatException ignored) {
                // Keep empty or out-of-range input for readAmount to validate.
            }
        }
        fitSalary();
    }

    private void fitSalary() {
        int available = edtSalary.getWidth() - edtSalary.getCompoundPaddingLeft()
                - edtSalary.getCompoundPaddingRight();
        if (available <= 0) return;
        float size = getResources().getDimension(R.dimen.tax_salary_size);
        float width = edtSalary.getPaint().measureText(edtSalary.getText().toString());
        if (width > 0) size = Math.min(size, edtSalary.getTextSize() * (available - 2) / width);
        edtSalary.setTextSize(TypedValue.COMPLEX_UNIT_PX,
                Math.max(getResources().getDimension(R.dimen.tax_salary_min_size), size));
    }

    private void processCloseActivity() {
        AlertDialog.Builder builder=new AlertDialog.Builder(this);
        builder.setMessage(R.string.ask_for_close);
        builder.setPositiveButton(R.string.ask_say_yes, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                finish();
            }
        });
        builder.setNegativeButton(R.string.ask_say_no, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.cancel();
            }
        });
        builder.setIcon(android.R.drawable.ic_dialog_alert);
        AlertDialog dialog=builder.create();
        dialog.setCanceledOnTouchOutside(false);
        dialog.show();
    }

    private void addViews() {
        btnClose = findViewById(R.id.btnClose);
        txtInsurance = findViewById(R.id.txtInsurance);
        edtSalary = findViewById(R.id.edtSalary);
        txtNetSalary = findViewById(R.id.edtTextNetSalary);
        txtAmountTax = findViewById(R.id.edtTextTaxAmount);
    }

    public void doTaxSimple(View view) {
        int salary = readAmount(edtSalary, false);
        if (salary >= 0) showResult(salary, getAmountTaxSimple(salary), 0);
    }

    public void doTaxFullTopping(View view) {
        int salary = readAmount(edtSalary, false);
        if (salary < 0) return;

        int dependents = readAmount(findViewById(R.id.edtDependents), true);
        if (dependents < 0) return;
        int insurance = getEmployeeInsurance(salary);
        int tax = getAmountTaxFullTopping(salary, dependents, insurance);
        showResult(salary, tax, insurance);
    }

    // Lao động vùng I, từ 01/07/2026. Giả định lương gộp là căn cứ đóng trước khi áp trần.
    static int getEmployeeInsurance(int salary) {
        int socialHealthBase = Math.min(salary, 20 * 2_530_000);
        int unemploymentBase = Math.min(salary, 20 * 5_310_000);
        long social = (socialHealthBase * 8L + 50) / 100;
        long health = (socialHealthBase * 15L + 500) / 1000;
        long unemployment = (unemploymentBase + 50L) / 100;
        return (int) (social + health + unemployment);
    }

    static int getAmountTaxFullTopping(int salary, int dependents, int insurance) {
        long familyDeduction = 15_500_000L + 6_200_000L * dependents;
        long taxable = salary - insurance - familyDeduction;
        return getAmountTaxSimple((int) Math.max(0L, taxable));
    }

    private int readAmount(EditText field, boolean optional) {
        String input = field.getText().toString().trim();
        if (field == edtSalary) input = input.replace(".", "");
        field.setError(null);
        if (optional && input.isEmpty()) return 0;
        try {
            int value = Integer.parseInt(input);
            if (value >= 0) return value;
        } catch (NumberFormatException ignored) {
            // Ô bắt buộc để trống hoặc số vượt phạm vi int.
        }
        showError(field, optional ? R.string.invalid_number : R.string.invalid_monthly_salary);
        return -1;
    }

    private void showError(EditText field, int message) {
        txtInsurance.setVisibility(View.GONE);
        field.requestFocus();
        field.setError(getString(message));
        txtNetSalary.setText(R.string.pending_tax);
        txtAmountTax.setText(R.string.pending_tax);
    }

    private void showResult(int salary, int tax, int insurance) {
        WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView()).hide(WindowInsetsCompat.Type.ime());
        ScrollView scroll = findViewById(R.id.main);
        scroll.requestFocus();
        scroll.post(() -> scroll.fullScroll(View.FOCUS_DOWN));
        NumberFormat format = NumberFormat.getIntegerInstance(Locale.forLanguageTag("vi-VN"));
        txtInsurance.setVisibility(insurance > 0 ? View.VISIBLE : View.GONE);
        txtInsurance.setText(getString(R.string.insurance, format.format(insurance)));
        txtAmountTax.setText(format.format(tax) + " VNĐ");
        txtNetSalary.setText(format.format(salary - insurance - tax) + " VNĐ");
    }

    // Thu nhập tính thuế tháng và tiền thuế đều tính bằng đồng, chưa áp dụng giảm trừ.
    static int getAmountTaxSimple(int salary) {
        if (salary <= 0) return 0;

        // Biểu lũy tiến từng phần 2026. Dùng long để tránh tràn khi nhân.
        long tax;
        if (salary <= 10_000_000) {
            tax = salary * 5L;
        } else if (salary <= 30_000_000) {
            tax = 500_000L * 100 + (salary - 10_000_000) * 10L;
        } else if (salary <= 60_000_000) {
            tax = 2_500_000L * 100 + (salary - 30_000_000) * 20L;
        } else if (salary <= 100_000_000) {
            tax = 8_500_000L * 100 + (salary - 60_000_000) * 30L;
        } else {
            tax = 20_500_000L * 100 + (salary - 100_000_000) * 35L;
        }
        return (int) ((tax + 50) / 100); // Làm tròn đến đồng gần nhất.
    }
}