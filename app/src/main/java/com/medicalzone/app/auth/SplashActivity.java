package com.medicalzone.app.auth;

import android.animation.ObjectAnimator;
import android.animation.PropertyValuesHolder;
import android.animation.ValueAnimator;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;

import androidx.appcompat.app.AppCompatActivity;

import com.medicalzone.app.R;
import com.medicalzone.app.admin.AdminDashboardActivity;
import com.medicalzone.app.database.DBHelperUtils;
import com.medicalzone.app.doctor.DoctorDashboard;
import com.medicalzone.app.patient.PatientHomeActivity;
import com.medicalzone.app.utils.SessionManager;

/** Animated brand intro, then routes to the right portal for the saved session. */
public class SplashActivity extends AppCompatActivity {
    private final Handler handler = new Handler(Looper.getMainLooper());
    private ObjectAnimator pulse;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        View logo = findViewById(R.id.ivLogo);
        View ring = findViewById(R.id.pulseRing);
        View name = findViewById(R.id.tvAppName);
        View tagline = findViewById(R.id.tvTagline);

        logo.setScaleX(0.5f);
        logo.setScaleY(0.5f);
        logo.setAlpha(0f);
        logo.animate().scaleX(1f).scaleY(1f).alpha(1f).setDuration(650)
                .setInterpolator(new OvershootInterpolator(1.6f)).start();

        for (View v : new View[]{name, tagline}) {
            v.setAlpha(0f);
            v.setTranslationY(28f);
        }
        name.animate().alpha(1f).translationY(0f).setStartDelay(250).setDuration(500)
                .setInterpolator(new DecelerateInterpolator(2f)).start();
        tagline.animate().alpha(1f).translationY(0f).setStartDelay(380).setDuration(500)
                .setInterpolator(new DecelerateInterpolator(2f)).start();

        // Quiet heartbeat: a ring breathes out from the logo like a pulse.
        pulse = ObjectAnimator.ofPropertyValuesHolder(ring,
                PropertyValuesHolder.ofFloat(View.SCALE_X, 1f, 1.5f),
                PropertyValuesHolder.ofFloat(View.SCALE_Y, 1f, 1.5f),
                PropertyValuesHolder.ofFloat(View.ALPHA, 0.9f, 0f));
        pulse.setDuration(1100);
        pulse.setRepeatCount(ValueAnimator.INFINITE);
        pulse.setInterpolator(new DecelerateInterpolator());
        pulse.start();

        // Create and seed the database off the main thread while the intro plays.
        new Thread(() -> DBHelperUtils.getInstance(getApplicationContext()).getWritableDatabase()).start();

        handler.postDelayed(this::route, 1800);
    }

    private void route() {
        SessionManager session = new SessionManager(this);
        Class<?> target;
        if (!session.isLoggedIn()) {
            target = LoginRegisterActivity.class;
        } else if (session.is(SessionManager.ROLE_DOCTOR)) {
            target = DoctorDashboard.class;
        } else if (session.is(SessionManager.ROLE_ADMIN)) {
            target = AdminDashboardActivity.class;
        } else {
            target = PatientHomeActivity.class;
        }
        startActivity(new Intent(this, target));
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        finish();
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacksAndMessages(null);
        if (pulse != null) pulse.cancel();
        super.onDestroy();
    }
}
