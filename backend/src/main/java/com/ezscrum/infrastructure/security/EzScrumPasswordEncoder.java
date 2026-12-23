package com.ezscrum.infrastructure.security;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.ezscrum.infrastructure.util.EncryptUtil;

/**
 * Spring Security {@link PasswordEncoder} backed by ezScrum's {@link EncryptUtil}.
 * Encodes new passwords with salted PBKDF2-HMAC-SHA256 while still verifying legacy MD5 hashes
 * and signaling {@link #upgradeEncoding(String)} for transparent re-hashing upon login.
 */
@Component
public class EzScrumPasswordEncoder implements PasswordEncoder {

    @Override
    public String encode(CharSequence rawPassword) {
        if (rawPassword == null) {
            return "";
        }
        return EncryptUtil.hashPassword(rawPassword.toString());
    }

    @Override
    public boolean matches(CharSequence rawPassword, String encodedPassword) {
        if (rawPassword == null || encodedPassword == null || encodedPassword.isEmpty()) {
            return false;
        }
        return EncryptUtil.verifyPassword(rawPassword.toString(), encodedPassword);
    }

    @Override
    public boolean upgradeEncoding(String encodedPassword) {
        return EncryptUtil.needsRehash(encodedPassword);
    }
}
