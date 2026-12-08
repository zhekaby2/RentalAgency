package service.security;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;
import java.util.Base64;

/**
 * Хеширование паролей алгоритмом PBKDF2 (HMAC-SHA256) с уникальной солью у каждого пользователя.
 * Пароль нельзя восстановить из хеша, а большое число итераций делает перебор дорогим.
 */
public class PasswordHasher {
    private static final String ALGORITHM = "PBKDF2WithHmacSHA256";
    private static final int ITERATIONS = 310_000;
    private static final int KEY_LENGTH_BITS = 256;
    private static final int SALT_LENGTH_BYTES = 16;

    private final SecureRandom secureRandom = new SecureRandom();

    // Новая случайная соль в Base64. Для каждого пользователя генерируется своя
    public String generateSalt() {
        byte[] salt = new byte[SALT_LENGTH_BYTES];
        secureRandom.nextBytes(salt);
        return Base64.getEncoder().encodeToString(salt);
    }

    public String hash(String password, String base64Salt) {
        byte[] salt = Base64.getDecoder().decode(base64Salt);
        PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, ITERATIONS, KEY_LENGTH_BITS);
        try {
            SecretKeyFactory factory = SecretKeyFactory.getInstance(ALGORITHM);
            return Base64.getEncoder().encodeToString(factory.generateSecret(spec).getEncoded());
        } catch (NoSuchAlgorithmException | InvalidKeySpecException exception) {
            throw new IllegalStateException("Password hashing is not available", exception);
        } finally {
            spec.clearPassword();
        }
    }

    // Сравнение за постоянное время: по скорости ответа нельзя понять, сколько первых байт хеша совпало
    public boolean matches(String password, String base64Salt, String expectedBase64Hash) {
        byte[] actual = Base64.getDecoder().decode(hash(password, base64Salt));
        byte[] expected = Base64.getDecoder().decode(expectedBase64Hash);
        return MessageDigest.isEqual(actual, expected);
    }
}
