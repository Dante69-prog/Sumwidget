package cz.sumwidget;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private EditText[] inputs = new EditText[7];
    private TextView liveSum;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Inicializace vstupních polí
        int[] ids = {R.id.input1, R.id.input2, R.id.input3, R.id.input4,
                     R.id.input5, R.id.input6, R.id.input7};
        for (int i = 0; i < 7; i++) {
            inputs[i] = findViewById(ids[i]);
        }
        liveSum = findViewById(R.id.live_sum);

        // Načíst uložená čísla
        loadSavedValues();

        // Live update součtu při psaní
        TextWatcher watcher = new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                updateLiveSum();
            }
            @Override public void afterTextChanged(Editable s) {}
        };
        for (EditText input : inputs) {
            input.addTextChangedListener(watcher);
        }

        // Tlačítko uložit
        Button btnSave = findViewById(R.id.btn_save);
        btnSave.setOnClickListener(v -> saveAndUpdateWidget());
    }

    private void updateLiveSum() {
        long sum = calculateSum();
        liveSum.setText(String.valueOf(sum));
    }

    private long calculateSum() {
        long sum = 0;
        for (EditText input : inputs) {
            String text = input.getText().toString().trim();
            if (!text.isEmpty() && !text.equals("-")) {
                try {
                    sum += Long.parseLong(text);
                } catch (NumberFormatException ignored) {}
            }
        }
        return sum;
    }

    private void saveAndUpdateWidget() {
        long sum = calculateSum();

        // Uložit čísla i součet do SharedPreferences
        SharedPreferences.Editor editor = getSharedPreferences(
                SumWidgetProvider.PREFS_NAME, MODE_PRIVATE).edit();
        editor.putInt(SumWidgetProvider.PREF_SUM, (int) sum);
        for (int i = 0; i < 7; i++) {
            editor.putString("input_" + i, inputs[i].getText().toString());
        }
        editor.apply();

        // Aktualizovat widget
        SumWidgetProvider.updateAllWidgets(this);

        Toast.makeText(this, "Součet " + sum + " uložen na widget!", Toast.LENGTH_SHORT).show();
    }

    private void loadSavedValues() {
        SharedPreferences prefs = getSharedPreferences(SumWidgetProvider.PREFS_NAME, MODE_PRIVATE);
        for (int i = 0; i < 7; i++) {
            String saved = prefs.getString("input_" + i, "");
            if (!saved.isEmpty()) {
                inputs[i].setText(saved);
            }
        }
        updateLiveSum();
    }
}
