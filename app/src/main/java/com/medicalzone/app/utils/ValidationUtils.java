package com.medicalzone.app.utils;

import android.text.Editable;
import android.text.TextWatcher;
import android.util.Patterns;
import android.widget.EditText;

import com.google.android.material.textfield.TextInputLayout;

/** Form helpers built around Material TextInputLayout error states. */
public final class ValidationUtils {
    private ValidationUtils() { }

    public static String text(TextInputLayout til) {
        EditText e = til.getEditText();
        return e == null || e.getText() == null ? "" : e.getText().toString().trim();
    }

    public static void setText(TextInputLayout til, String value) {
        EditText e = til.getEditText();
        if (e != null) e.setText(value == null ? "" : value);
    }

    public static boolean required(TextInputLayout til, String message) {
        if (text(til).isEmpty()) {
            til.setError(message);
            return false;
        }
        til.setError(null);
        return true;
    }

    public static boolean email(TextInputLayout til) {
        String v = text(til);
        if (!Patterns.EMAIL_ADDRESS.matcher(v).matches()) {
            til.setError("Enter a valid email address");
            return false;
        }
        til.setError(null);
        return true;
    }

    public static boolean phone(TextInputLayout til) {
        String digits = text(til).replaceAll("[^0-9]", "");
        if (digits.length() < 10 || digits.length() > 13) {
            til.setError("Enter a valid phone number");
            return false;
        }
        til.setError(null);
        return true;
    }

    public static boolean password(TextInputLayout til) {
        if (text(til).length() < 6) {
            til.setError("Use at least 6 characters");
            return false;
        }
        til.setError(null);
        return true;
    }

    public static boolean positiveNumber(TextInputLayout til, String message) {
        if (doubleOf(text(til), -1) <= 0) {
            til.setError(message);
            return false;
        }
        til.setError(null);
        return true;
    }

    /** Clears the error as soon as the user starts fixing the field. */
    public static void clearErrorsOnType(TextInputLayout... fields) {
        for (final TextInputLayout til : fields) {
            EditText e = til.getEditText();
            if (e == null) continue;
            e.addTextChangedListener(new TextWatcher() {
                @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) { }
                @Override public void onTextChanged(CharSequence s, int a, int b, int c) {
                    if (til.getError() != null) til.setError(null);
                }
                @Override public void afterTextChanged(Editable s) { }
            });
        }
    }

    public static int intOf(String s, int fallback) {
        try {
            return Integer.parseInt(s.trim());
        } catch (Exception e) {
            return fallback;
        }
    }

    public static double doubleOf(String s, double fallback) {
        try {
            return Double.parseDouble(s.trim());
        } catch (Exception e) {
            return fallback;
        }
    }
}
