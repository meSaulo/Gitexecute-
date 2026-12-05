package com.gitexecute.gitexecute.security;

import org.junit.jupiter.api.Test;

import java.security.SecureRandom;
import java.util.Base64;

import static org.junit.jupiter.api.Assertions.*;

class TokenCipherTest {

    private static String newKey() {
        byte[] key = new byte[32];
        new SecureRandom().nextBytes(key);
        return Base64.getEncoder().encodeToString(key);
    }

    private final String key = newKey();
    private final TokenCipher cipher = new TokenCipher(key);
    private final String token = "gho_exemplo1234567890";

    @Test
    void valorGuardadoNaoContemOToken() {
        String stored = cipher.encrypt(token);
        assertTrue(stored.startsWith("enc:"));
        assertFalse(stored.contains(token));
    }

    @Test
    void descriptografarDevolveOOriginal() {
        assertEquals(token, cipher.decrypt(cipher.encrypt(token)));
        assertEquals("ação ✓ ".repeat(200), cipher.decrypt(cipher.encrypt("ação ✓ ".repeat(200))));
    }

    @Test
    void cadaGravacaoUsaUmIvNovo() {
        assertNotEquals(cipher.encrypt(token), cipher.encrypt(token));
    }

    @Test
    void valorAntigoEmTextoPuroContinuaLegivel() {
        assertEquals(token, cipher.decrypt(token));
    }

    @Test
    void naoCifraDuasVezes() {
        String stored = cipher.encrypt(token);
        assertEquals(stored, cipher.encrypt(stored));
    }

    @Test
    void nuloPassaDireto() {
        assertEquals(null, cipher.encrypt(null));
        assertEquals(null, cipher.decrypt(null));
    }

    @Test
    void valorAlteradoEhRejeitado() {
        char[] chars = cipher.encrypt(token).toCharArray();
        int i = chars.length - 6;
        chars[i] = chars[i] == 'A' ? 'B' : 'A';
        String tampered = new String(chars);
        assertThrows(IllegalStateException.class, () -> cipher.decrypt(tampered));
    }

    @Test
    void chaveErradaEhRejeitada() {
        String stored = cipher.encrypt(token);
        TokenCipher other = new TokenCipher(newKey());
        assertThrows(IllegalStateException.class, () -> other.decrypt(stored));
    }

    @Test
    void chaveComTamanhoErradoImpedeSubir() {
        String curta = Base64.getEncoder().encodeToString(new byte[16]);
        assertThrows(IllegalStateException.class, () -> new TokenCipher(curta));
    }
}
