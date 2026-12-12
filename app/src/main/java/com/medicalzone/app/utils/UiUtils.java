package com.medicalzone.app.utils;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.ColorRes;
import androidx.annotation.DrawableRes;
import androidx.appcompat.app.AlertDialog;
import androidx.core.content.ContextCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsControllerCompat;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.medicalzone.app.R;
import com.medicalzone.app.models.Appointment;

import java.text.NumberFormat;
import java.util.Locale;

/** Small view helpers shared by every screen. */
public final class UiUtils {
    private UiUtils() { }

    /** Pastel avatar pairs: background, foreground. Picked by name so a person keeps their colour. */
    private static final int[][] AVATAR_COLORS = {
            {R.color.tint_teal_bg, R.color.tint_teal},
            {R.color.tint_blue_bg, R.color.tint_blue},
            {R.color.tint_violet_bg, R.color.tint_violet},
            {R.color.tint_pink_bg, R.color.tint_pink},
            {R.color.tint_amber_bg, R.color.tint_amber},
            {R.color.tint_green_bg, R.color.tint_green}
    };

    public static int dp(Context c, float value) {
        return Math.round(value * c.getResources().getDisplayMetrics().density);
    }

    public static int color(Context c, @ColorRes int res) {
        return ContextCompat.getColor(c, res);
    }

    public static String initials(String name) {
        if (name == null) return "?";
        String clean = name.replaceFirst("(?i)^dr\\.?\\s*", "").trim();
        if (clean.isEmpty()) return "?";
        String[] parts = clean.split("\\s+");
        StringBuilder sb = new StringBuilder();
        sb.append(Character.toUpperCase(parts[0].charAt(0)));
        if (parts.length > 1) sb.append(Character.toUpperCase(parts[parts.length - 1].charAt(0)));
        return sb.toString();
    }

    public static void bindAvatar(TextView tv, String name) {
        Context c = tv.getContext();
        int idx = Math.abs((name == null ? "" : name).hashCode()) % AVATAR_COLORS.length;
        GradientDrawable g = new GradientDrawable();
        g.setShape(GradientDrawable.OVAL);
        g.setColor(color(c, AVATAR_COLORS[idx][0]));
        tv.setBackground(g);
        tv.setTextColor(color(c, AVATAR_COLORS[idx][1]));
        tv.setText(initials(name));
    }

    /** Tints a rounded or oval background drawable. */
    public static void tintBackground(View v, @ColorRes int colorRes) {
        v.setBackgroundTintList(ColorStateList.valueOf(color(v.getContext(), colorRes)));
    }

    public static void tintIcon(ImageView iv, @ColorRes int colorRes) {
        iv.setImageTintList(ColorStateList.valueOf(color(iv.getContext(), colorRes)));
    }

    public static String statusLabel(String status) {
        if (status == null || status.isEmpty()) return "";
        String s = status.toLowerCase(Locale.ROOT);
        return Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }

    public static void bindStatus(TextView tv, String status) {
        int fg;
        int bg;
        if (Appointment.CONFIRMED.equals(status) || "PLACED".equals(status) || "BOOKED".equals(status)) {
            fg = R.color.status_confirmed; bg = R.color.status_confirmed_bg;
        } else if (Appointment.COMPLETED.equals(status) || "DELIVERED".equals(status) || "READY".equals(status)) {
            fg = R.color.status_completed; bg = R.color.status_completed_bg;
        } else if (Appointment.CANCELLED.equals(status)) {
            fg = R.color.status_cancelled; bg = R.color.status_cancelled_bg;
        } else {
            fg = R.color.status_pending; bg = R.color.status_pending_bg;
        }
        Context c = tv.getContext();
        GradientDrawable g = new GradientDrawable();
        g.setCornerRadius(dp(c, 100));
        g.setColor(color(c, bg));
        tv.setBackground(g);
        tv.setTextColor(color(c, fg));
        tv.setText(statusLabel(status));
    }

    /** Colour pair {icon, background} for a medicine category. */
    public static int[] categoryColors(String category) {
        if (category == null) category = "";
        switch (category) {
            case "Pain Relief": return new int[]{R.color.tint_pink, R.color.tint_pink_bg};
            case "Antibiotics": return new int[]{R.color.tint_violet, R.color.tint_violet_bg};
            case "Gastro": return new int[]{R.color.tint_amber, R.color.tint_amber_bg};
            case "Allergy": return new int[]{R.color.tint_green, R.color.tint_green_bg};
            case "Vitamins": return new int[]{R.color.tint_amber, R.color.tint_amber_bg};
            case "Diabetes": return new int[]{R.color.tint_blue, R.color.tint_blue_bg};
            case "Cardiac": return new int[]{R.color.tint_red, R.color.tint_red_bg};
            case "Respiratory": return new int[]{R.color.tint_blue, R.color.tint_blue_bg};
            default: return new int[]{R.color.tint_teal, R.color.tint_teal_bg};
        }
    }

    /** Applies the category colours to an icon and its rounded container. */
    public static void bindCategoryIcon(View wrap, ImageView icon, String category) {
        int[] c = categoryColors(category);
        tintBackground(wrap, c[1]);
        tintIcon(icon, c[0]);
    }

    public static String money(double value) {
        return "Rs. " + NumberFormat.getIntegerInstance(Locale.US).format(Math.round(value));
    }

    public static void setupEmpty(View emptyRoot, @DrawableRes int icon, String title, String subtitle) {
        ((ImageView) emptyRoot.findViewById(R.id.ivEmptyIcon)).setImageResource(icon);
        ((TextView) emptyRoot.findViewById(R.id.tvEmptyTitle)).setText(title);
        ((TextView) emptyRoot.findViewById(R.id.tvEmptySubtitle)).setText(subtitle);
    }

    public static void toggleEmpty(View emptyRoot, View content, boolean isEmpty) {
        emptyRoot.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
        content.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
        if (isEmpty) {
            emptyRoot.setAlpha(0f);
            emptyRoot.animate().alpha(1f).setDuration(250).start();
        }
    }

    /** Starts a portal and removes everything behind it (used after login / logout). */
    public static void openFresh(Activity activity, Class<?> target) {
        Intent i = new Intent(activity, target);
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        activity.startActivity(i);
        activity.finish();
    }

    public static void statusBar(Activity a, @ColorRes int colorRes, boolean darkIcons) {
        a.getWindow().setStatusBarColor(color(a, colorRes));
        WindowInsetsControllerCompat c = WindowCompat.getInsetsController(a.getWindow(), a.getWindow().getDecorView());
        c.setAppearanceLightStatusBars(darkIcons);
    }

    public static void hideKeyboard(Activity a) {
        View v = a.getCurrentFocus();
        if (v == null) return;
        InputMethodManager imm = (InputMethodManager) a.getSystemService(Context.INPUT_METHOD_SERVICE);
        if (imm != null) imm.hideSoftInputFromWindow(v.getWindowToken(), 0);
    }

    /** Items of one kind arrive one after another, 40 ms apart. */
    public static void staggerIn(View... views) {
        for (int i = 0; i < views.length; i++) {
            View v = views[i];
            if (v == null) continue;
            v.setAlpha(0f);
            v.setTranslationY(dp(v.getContext(), 16));
            v.animate().alpha(1f).translationY(0f)
                    .setStartDelay(60L + i * 40L).setDuration(380)
                    .setInterpolator(new DecelerateInterpolator(2f)).start();
        }
    }

    /** Springy "pop" used for badges and counters that change. */
    public static void pop(View v) {
        v.setScaleX(0.6f);
        v.setScaleY(0.6f);
        v.animate().scaleX(1f).scaleY(1f).setDuration(320)
                .setInterpolator(new OvershootInterpolator(3f)).start();
    }

    public static void confirm(Context c, String title, String message, String positive, Runnable onYes) {
        new MaterialAlertDialogBuilder(c)
                .setTitle(title)
                .setMessage(message)
                .setNegativeButton("Not now", null)
                .setPositiveButton(positive, (d, w) -> onYes.run())
                .show();
    }

    /** Animated success sheet: the check springs in, then the user continues. */
    public static void showSuccess(Activity a, String title, String message, Runnable onDone) {
        View v = LayoutInflater.from(a).inflate(R.layout.dialog_success, null, false);
        ((TextView) v.findViewById(R.id.tvSuccessTitle)).setText(title);
        ((TextView) v.findViewById(R.id.tvSuccessMessage)).setText(message);
        final View icon = v.findViewById(R.id.successIconWrap);
        final AlertDialog dialog = new MaterialAlertDialogBuilder(a)
                .setView(v)
                .setCancelable(false)
                .create();
        MaterialButton done = v.findViewById(R.id.btnSuccessDone);
        done.setOnClickListener(x -> {
            dialog.dismiss();
            if (onDone != null) onDone.run();
        });
        dialog.setOnShowListener(d -> {
            icon.setScaleX(0f);
            icon.setScaleY(0f);
            icon.setRotation(-30f);
            icon.animate().scaleX(1f).scaleY(1f).rotation(0f).setStartDelay(80).setDuration(520)
                    .setInterpolator(new OvershootInterpolator(2.2f)).start();
        });
        dialog.show();
    }
}
