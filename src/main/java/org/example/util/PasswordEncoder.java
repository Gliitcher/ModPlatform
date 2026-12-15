package org.example.util;

public class PasswordEncoder {
    public String encode(String raw) {
        return Integer.toHexString(raw.hashCode());
    }

    public boolean matches(String raw, String hash) {
        return encode(raw).equals(hash);
    }
}
