package com.example.mobileapplication;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.Locale;

public class MainActivity extends AppCompatActivity {
    
    TextView titleText;
    TextView rateText;
    TextView resultText;
    EditText dollarInput;
    Button convertButton;
    ImageView sideImage, sendImage, receiveImage;
    Spinner sendSpinner, receiveSpinner;
    
    double exchangeRate = 15.0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        
        View mainView = findViewById(R.id.main);
        ViewCompat.setOnApplyWindowInsetsListener(mainView, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Bind Views
        titleText = findViewById(R.id.mainText);
        rateText = findViewById(R.id.rateText);
        resultText = findViewById(R.id.receiveAmount);
        dollarInput = findViewById(R.id.amountInput);
        convertButton = findViewById(R.id.converterButton);
        sideImage = findViewById(R.id.sideImage);
        sendImage = findViewById(R.id.sendImage);
        receiveImage = findViewById(R.id.receiveImage);
        sendSpinner = findViewById(R.id.sendSpinner);
        receiveSpinner = findViewById(R.id.receiveSpinner);

        // Set default selections
        sendSpinner.setSelection(0); // USD
        receiveSpinner.setSelection(1); // GHS

        // Set initial rate text
        updateRateText();

        // Listeners for Spinners
        AdapterView.OnItemSelectedListener spinnerListener = new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String currency = parent.getItemAtPosition(position).toString();
                ImageView targetImage = (parent.getId() == R.id.sendSpinner) ? sendImage : receiveImage;
                
                updateCurrencyImage(currency, targetImage);
                updateRateText();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        };

        sendSpinner.setOnItemSelectedListener(spinnerListener);
        receiveSpinner.setOnItemSelectedListener(spinnerListener);

        // Real-time validation
        dollarInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                dollarInput.setError(null);
                if (s.length() == 0) {
                    resultText.setText(R.string.default_result);
                }
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        convertButton.setOnClickListener(v -> {
            String input = dollarInput.getText().toString().trim();
            if (input.isEmpty()) {
                dollarInput.setError("Amount is required");
                return;
            }

            try {
                double amount = Double.parseDouble(input);
                if (amount <= 0) {
                    dollarInput.setError("Enter a positive value");
                    return;
                }

                // In a real app, you'd fetch dynamic rates. Here we use a static one.
                double result = amount * exchangeRate;
                String targetCurrency = receiveSpinner.getSelectedItem().toString();
                resultText.setText(String.format(Locale.getDefault(), "%.2f %s", result, targetCurrency));
                
            } catch (NumberFormatException e) {
                dollarInput.setError("Invalid number");
            }
        });
    }

    private void updateCurrencyImage(String currency, ImageView imageView) {
        switch (currency) {
            case "USD":
                imageView.setImageResource(R.drawable.american_dollar);
                break;
            case "GHS":
                imageView.setImageResource(R.drawable.ghana_cedis);
                break;
            case "EUR":
                imageView.setImageResource(R.drawable.euro_curreny);
                break;
        }
    }

    private void updateRateText() {
        if (sendSpinner != null && receiveSpinner != null) {
            String from = sendSpinner.getSelectedItem().toString();
            String to = receiveSpinner.getSelectedItem().toString();
            
            // Just for demonstration, let's vary the rate if it's GHS to USD
            if (from.equals("USD") && to.equals("GHS")) exchangeRate = 15.0;
            else if (from.equals("GHS") && to.equals("USD")) exchangeRate = 0.067;
            else exchangeRate = 1.0; // Same currency or unhandled
            
            rateText.setText(String.format(Locale.getDefault(), "1 %s = %.2f %s", from, exchangeRate, to));
        }
    }
}
