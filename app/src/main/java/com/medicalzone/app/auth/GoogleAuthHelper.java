package com.medicalzone.app.auth;

import android.app.Activity;
import android.content.Context;
import android.os.CancellationSignal;

import androidx.core.content.ContextCompat;
import androidx.credentials.ClearCredentialStateRequest;
import androidx.credentials.Credential;
import androidx.credentials.CredentialManager;
import androidx.credentials.CredentialManagerCallback;
import androidx.credentials.CustomCredential;
import androidx.credentials.GetCredentialRequest;
import androidx.credentials.GetCredentialResponse;
import androidx.credentials.exceptions.ClearCredentialException;
import androidx.credentials.exceptions.GetCredentialCancellationException;
import androidx.credentials.exceptions.GetCredentialException;
import androidx.credentials.exceptions.NoCredentialException;

import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption;
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential;
import com.medicalzone.app.R;
import com.medicalzone.app.utils.GoogleTokenUtils;

/**
 * "Continue with Google" using Android Credential Manager (the current replacement for the
 * deprecated GoogleSignInClient). Shows Google's own account picker bottom sheet and returns
 * the chosen account's id, email and name. The app's SQLite database stays the source of truth.
 */
public final class GoogleAuthHelper {

    /** Placeholder shipped in strings.xml until a real Web client ID is pasted in. */
    private static final String PLACEHOLDER_PREFIX = "YOUR_";

    public static final class GoogleAccount {
        /** Stable Google account id ("sub" claim). Never changes, even if the email does. */
        public final String googleId;
        public final String email;
        public final String name;
        public final boolean emailVerified;

        GoogleAccount(String googleId, String email, String name, boolean emailVerified) {
            this.googleId = googleId;
            this.email = email;
            this.name = name;
            this.emailVerified = emailVerified;
        }
    }

    public interface Callback {
        void onSuccess(GoogleAccount account);
        void onCancelled();
        void onError(String message);
    }

    private final Activity activity;
    private final CredentialManager credentialManager;
    private CancellationSignal cancellation;

    public GoogleAuthHelper(Activity activity) {
        this.activity = activity;
        this.credentialManager = CredentialManager.create(activity);
    }

    /** False until the Web client ID in strings.xml has been replaced with a real one. */
    public static boolean isConfigured(Context context) {
        String id = context.getString(R.string.google_web_client_id).trim();
        return !id.isEmpty() && !id.startsWith(PLACEHOLDER_PREFIX) && id.endsWith(".apps.googleusercontent.com");
    }

    public void signIn(Callback callback) {
        final String clientId = activity.getString(R.string.google_web_client_id).trim();
        final String nonce = GoogleTokenUtils.newNonce();

        GetSignInWithGoogleOption option = new GetSignInWithGoogleOption.Builder(clientId)
                .setNonce(nonce)
                .build();
        GetCredentialRequest request = new GetCredentialRequest.Builder()
                .addCredentialOption(option)
                .build();

        cancel();
        cancellation = new CancellationSignal();
        credentialManager.getCredentialAsync(activity, request, cancellation,
                ContextCompat.getMainExecutor(activity),
                new CredentialManagerCallback<GetCredentialResponse, GetCredentialException>() {
                    @Override
                    public void onResult(GetCredentialResponse result) {
                        handle(result.getCredential(), clientId, nonce, callback);
                    }

                    @Override
                    public void onError(GetCredentialException e) {

                        if (e instanceof GetCredentialCancellationException) {
                            callback.onCancelled();
                        } else if (e instanceof NoCredentialException) {
                            callback.onError("No Google account found on this phone. Add one in "
                                    + "Settings > Accounts, then try again.");
                        } else {
                            callback.onError(friendly(e.getMessage()));
                        }
                    }
                });
    }

    /** Cancels a picker that is still open (called when the screen is destroyed). */
    public void cancel() {
        if (cancellation != null && !cancellation.isCanceled()) cancellation.cancel();
        cancellation = null;
    }

    private void handle(Credential credential, String clientId, String nonce, Callback callback) {
        if (!(credential instanceof CustomCredential)
                || !GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL.equals(credential.getType())) {
            callback.onError("Google returned an unexpected credential type.");
            return;
        }
        GoogleIdTokenCredential google;
        try {
            google = GoogleIdTokenCredential.createFrom(credential.getData());
        } catch (Exception e) {
            callback.onError("Couldn't read the Google account. Please try again.");
            return;
        }

        GoogleTokenUtils.Claims claims = GoogleTokenUtils.parse(google.getIdToken());
        String problem = GoogleTokenUtils.validate(claims, clientId, nonce, System.currentTimeMillis());
        if (problem != null) {
            callback.onError(problem);
            return;
        }

        String email = claims.email != null && !claims.email.isEmpty() ? claims.email : google.getId();
        String name = google.getDisplayName() != null ? google.getDisplayName() : claims.name;
        callback.onSuccess(new GoogleAccount(claims.sub, email, name, claims.emailVerified));
    }

    /** Clears Google's remembered choice so the account picker shows again after logout. */
    public static void signOut(Context context) {
        try {
            Context app = context.getApplicationContext();
            CredentialManager.create(app).clearCredentialStateAsync(new ClearCredentialStateRequest(), null,
                    ContextCompat.getMainExecutor(app),
                    new CredentialManagerCallback<Void, ClearCredentialException>() {
                        @Override public void onResult(Void result) { }
                        @Override public void onError(ClearCredentialException e) { }
                    });
        } catch (Throwable ignored) {
            // Logout never fails because of Play services.
        }
    }

    /** Turns Play services error codes into something a student can act on. */
    private static String friendly(String raw) {
        String m = raw == null ? "" : raw;
        if (m.contains("28444") || m.toLowerCase().contains("developer console")) {
            return "Google Cloud setup doesn't match this app. Check the package name and SHA-1 on the "
                    + "Android OAuth client, and that the Web client ID is in strings.xml.";
        }
        return m.isEmpty() ? "Google sign-in failed. Check your internet connection and try again." : m;
    }
}
