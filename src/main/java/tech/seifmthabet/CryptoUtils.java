package tech.seifmthabet;

import javax.crypto.AEADBadTagException;
import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;
import java.io.ByteArrayOutputStream;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.security.SecureRandom;
import java.security.spec.KeySpec;
import java.util.Arrays;

public class CryptoUtils {
    private static final int SALT_LENGTH = 16;
    private static final int IV_LENGTH = 12;
    private static final int ITERATIONS = 100000;
    private static final int KEY_LENGTH = 256;

    public static void encryptFile(String filePath, String password)throws Exception{
        if (filePath == null || filePath.isBlank()) {
            throw new IllegalArgumentException("File path cannot be empty.");
        }
        if (password == null || password.isEmpty()) {
            throw new IllegalArgumentException("Password cannot be empty.");
        }

        byte[] file = Files.readAllBytes(Paths.get(filePath));

        SecureRandom random = new SecureRandom();
        byte[] salt = new byte[SALT_LENGTH];
        random.nextBytes(salt);

        byte[] iv = new byte[IV_LENGTH];
        random.nextBytes(iv);

        SecretKey key = generateKey(password,  salt);

        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        GCMParameterSpec spec = new GCMParameterSpec(128, iv);
        cipher.init(Cipher.ENCRYPT_MODE, key, spec);
        byte[] encrypted = cipher.doFinal(file);

        try (ByteArrayOutputStream output = new ByteArrayOutputStream()){
            output.write(salt);
            output.write(iv);
            output.write(encrypted);

            Files.write(Paths.get(filePath + ".enc"), output.toByteArray());
        }

    }

    public static void decryptFile(String filePath, String password) throws Exception{
        if (filePath == null || filePath.isBlank()) {
            throw new IllegalArgumentException("File path cannot be empty.");
        }
        if (password == null || password.isEmpty()) {
            throw new IllegalArgumentException("Password cannot be empty.");
        }

        byte[] file = Files.readAllBytes(Paths.get(filePath));

        byte[] salt = Arrays.copyOfRange(file, 0, SALT_LENGTH);
        byte[] iv = Arrays.copyOfRange(file, SALT_LENGTH, IV_LENGTH + SALT_LENGTH);
        byte[] encrypted = Arrays.copyOfRange(file, SALT_LENGTH + IV_LENGTH, file.length);

        SecretKey key = generateKey(password,  salt);

        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        GCMParameterSpec spec = new GCMParameterSpec(128, iv);
        cipher.init(Cipher.DECRYPT_MODE, key, spec);
        byte[] decrypted;
        try {
            decrypted = cipher.doFinal(encrypted);
        } catch (AEADBadTagException e) {
            throw new SecurityException("Wrong password or file is corrupted.");
        }

        Files.write(Paths.get(filePath.replace(".enc", "")), decrypted);

    }

    public static SecretKey generateKey(String password, byte[] salt) throws Exception{
        SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");

        KeySpec spec = new PBEKeySpec(
                password.toCharArray(),
                salt,
                ITERATIONS,
                KEY_LENGTH
        );

        SecretKey key = factory.generateSecret(spec);

        return new SecretKeySpec(key.getEncoded(), "AES");
    }
}
