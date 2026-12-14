package com.medicalzone.app.utils;

import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Reads the claims of the Google ID token returned by Credential Manager and runs the
 * checks an app without its own server can do: audience, issuer, expiry and nonce.
 *
 * Note: the token's RSA signature is not verified on the phone. In a real deployment the
 * token would be sent to a backend that verifies it with Google's public keys. For this
 * offline FYP the token comes straight from Google Play services on the same device.
 * Pure Java, so it is covered by JVM unit tests.
 */
public final class GoogleTokenUtils {
    private GoogleTokenUtils() { }

    public static final class Claims {
        public String sub, email, name, aud, iss, nonce;
        public boolean emailVerified;
        public long exp;
    }

    private static final SecureRandom RANDOM = new SecureRandom();

    /** Random value sent with the request and expected back inside the token. */
    public static String newNonce() {
        byte[] b = new byte[16];
        RANDOM.nextBytes(b);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(b);
    }

    /** @return the claims, or null when the string isn't a readable JWT. */
    public static Claims parse(String jwt) {
        if (jwt == null) return null;
        String[] parts = jwt.split("\\.");
        if (parts.length < 2) return null;
        String json;
        try {
            json = new String(Base64.getUrlDecoder().decode(parts[1]), StandardCharsets.UTF_8);
        } catch (IllegalArgumentException e) {
            return null;
        }
        Claims c = new Claims();
        c.sub = string(json, "sub");
        c.email = string(json, "email");
        c.name = string(json, "name");
        c.aud = string(json, "aud");
        c.iss = string(json, "iss");
        c.nonce = string(json, "nonce");
        String verified = raw(json, "email_verified");
        c.emailVerified = verified != null && verified.replace("\"", "").equalsIgnoreCase("true");
        String exp = raw(json, "exp");
        try {
            c.exp = exp == null ? 0 : Long.parseLong(exp.replace("\"", ""));
        } catch (NumberFormatException e) {
            c.exp = 0;
        }
        return c;
    }

    /** @return null when the token is acceptable, otherwise the reason it was rejected. */
    public static String validate(Claims c, String expectedAudience, String expectedNonce, long nowMillis) {
        if (c == null) return "Google returned an unreadable sign-in token.";
        if (c.sub == null || c.sub.isEmpty()) return "Google sign-in token has no account id.";
        if (expectedAudience != null && !expectedAudience.equals(c.aud)) {
            return "Sign-in token was issued for a different app. Check the Web client ID in strings.xml.";
        }
        if (!"accounts.google.com".equals(c.iss) && !"https://accounts.google.com".equals(c.iss)) {
            return "Sign-in token wasn't issued by Google.";
        }
        // one minute of clock skew allowed
        if (c.exp > 0 && c.exp * 1000L + 60_000L < nowMillis) return "Google sign-in expired. Please try again.";
        if (expectedNonce != null && !expectedNonce.equals(c.nonce)) return "Sign-in check failed. Please try again.";
        return null;
    }

    // ---- tiny JSON helpers (the payload is flat, so a full parser isn't needed) ----

    private static String string(String json, String key) {
        Matcher m = Pattern.compile("\"" + Pattern.quote(key) + "\"\\s*:\\s*\"((?:[^\"\\\\]|\\\\.)*)\"").matcher(json);
        return m.find() ? unescape(m.group(1)) : null;
    }

    private static String raw(String json, String key) {
        Matcher m = Pattern.compile("\"" + Pattern.quote(key) + "\"\\s*:\\s*(\"[^\"]*\"|[^,}\\s]+)").matcher(json);
        return m.find() ? m.group(1) : null;
    }

    private static String unescape(String s) {
        StringBuilder out = new StringBuilder(s.length());
        for (int i = 0; i < s.length(); i++) {
            char ch = s.charAt(i);
            if (ch != '\\' || i + 1 >= s.length()) {
                out.append(ch);
                continue;
            }
            char n = s.charAt(++i);
            switch (n) {
                case 'n': out.append('\n'); break;
                case 't': out.append('\t'); break;
                case 'r': out.append('\r'); break;
                case 'b': out.append('\b'); break;
                case 'f': out.append('\f'); break;
                case 'u':
                    if (i + 4 < s.length()) {
                        try {
                            out.append((char) Integer.parseInt(s.substring(i + 1, i + 5), 16));
                            i += 4;
                            break;
                        } catch (NumberFormatException ignored) {
                            // fall through and keep the raw text
                        }
                    }
                    out.append("\\u");
                    break;
                default: out.append(n);
            }
        }
        return out.toString();
    }
}
