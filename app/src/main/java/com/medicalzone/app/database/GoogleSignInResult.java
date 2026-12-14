package com.medicalzone.app.database;

/** Outcome of a "Continue with Google" attempt for one role. */
public class GoogleSignInResult {
    /** Row id in the patients or doctors table, or -1 when {@link #error} is set. */
    public final long id;
    public final String name;
    /** True when a brand new account was registered with Google. */
    public final boolean created;
    /** True when Google was just linked to an account that already used email and password. */
    public final boolean linked;
    /** Human readable reason the sign-in was refused, or null on success. */
    public final String error;

    private GoogleSignInResult(long id, String name, boolean created, boolean linked, String error) {
        this.id = id;
        this.name = name;
        this.created = created;
        this.linked = linked;
        this.error = error;
    }

    static GoogleSignInResult existing(long id, String name, boolean linked) {
        return new GoogleSignInResult(id, name, false, linked, null);
    }

    static GoogleSignInResult created(long id, String name) {
        return new GoogleSignInResult(id, name, true, false, null);
    }

    static GoogleSignInResult failed(String error) {
        return new GoogleSignInResult(-1, null, false, false, error);
    }

    public boolean ok() { return error == null; }
}
