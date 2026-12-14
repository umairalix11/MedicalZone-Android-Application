package com.medicalzone.app.utils;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

/** JVM tests for reading and checking Google ID token claims. */
public class GoogleTokenUtilsTest {
    private static final String CLIENT = "1234-abc.apps.googleusercontent.com";

    private static String jwt(String payloadJson) {
        Base64.Encoder enc = Base64.getUrlEncoder().withoutPadding();
        return enc.encodeToString("{\"alg\":\"RS256\"}".getBytes(StandardCharsets.UTF_8)) + "."
                + enc.encodeToString(payloadJson.getBytes(StandardCharsets.UTF_8)) + ".c2ln";
    }

    private static String payload(String aud, String iss, long exp, String nonce) {
        return "{\"iss\":\"" + iss + "\",\"azp\":\"android-client\",\"aud\":\"" + aud + "\","
                + "\"sub\":\"110169484474386276334\",\"email\":\"umair.ali@gmail.com\",\"email_verified\":true,"
                + "\"nonce\":\"" + nonce + "\",\"name\":\"Umair \\u0041li\",\"exp\":" + exp + "}";
    }

    @Test
    public void parsesClaims() {
        GoogleTokenUtils.Claims c = GoogleTokenUtils.parse(jwt(payload(CLIENT, "https://accounts.google.com", 2000000000L, "n1")));
        assertNotNull(c);
        assertEquals("110169484474386276334", c.sub);
        assertEquals("umair.ali@gmail.com", c.email);
        assertEquals("Umair Ali", c.name);
        assertTrue(c.emailVerified);
        assertEquals(2000000000L, c.exp);
    }

    @Test
    public void acceptsValidToken() {
        GoogleTokenUtils.Claims c = GoogleTokenUtils.parse(jwt(payload(CLIENT, "accounts.google.com", 2000000000L, "n1")));
        assertNull(GoogleTokenUtils.validate(c, CLIENT, "n1", 1_900_000_000_000L));
    }

    @Test
    public void rejectsWrongAudienceIssuerNonceOrExpiry() {
        long now = 1_900_000_000_000L;
        assertNotNull(GoogleTokenUtils.validate(
                GoogleTokenUtils.parse(jwt(payload("other.apps.googleusercontent.com", "accounts.google.com", 2000000000L, "n1"))), CLIENT, "n1", now));
        assertNotNull(GoogleTokenUtils.validate(
                GoogleTokenUtils.parse(jwt(payload(CLIENT, "evil.example.com", 2000000000L, "n1"))), CLIENT, "n1", now));
        assertNotNull(GoogleTokenUtils.validate(
                GoogleTokenUtils.parse(jwt(payload(CLIENT, "accounts.google.com", 2000000000L, "n2"))), CLIENT, "n1", now));
        assertNotNull(GoogleTokenUtils.validate(
                GoogleTokenUtils.parse(jwt(payload(CLIENT, "accounts.google.com", 1800000000L, "n1"))), CLIENT, "n1", now));
    }

    @Test
    public void handlesGarbage() {
        assertNull(GoogleTokenUtils.parse(null));
        assertNull(GoogleTokenUtils.parse("not-a-token"));
        assertNotNull(GoogleTokenUtils.validate(null, CLIENT, "n1", 0));
        GoogleTokenUtils.Claims c = GoogleTokenUtils.parse(jwt("{\"sub\":\"1\",\"email_verified\":\"false\"}"));
        assertFalse(c.emailVerified);
    }

    @Test
    public void noncesAreRandom() {
        assertNotEquals(GoogleTokenUtils.newNonce(), GoogleTokenUtils.newNonce());
    }
}
