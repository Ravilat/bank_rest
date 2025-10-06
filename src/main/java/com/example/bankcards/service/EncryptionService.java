package com.example.bankcards.service;

import com.example.bankcards.config.EncryptionProperties;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.crypto.*;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;

@Service
@Slf4j
public class EncryptionService {

    private SecretKey secretKey;
    private final EncryptionProperties encryptionProperties;
    private IvParameterSpec iv;

    public EncryptionService(EncryptionProperties encryptionProperties) {
        this.encryptionProperties = encryptionProperties;
    }

    @PostConstruct
    private void init() {
        byte[] decodedKey = Base64.getDecoder().decode(encryptionProperties.getKey());
        this.secretKey = new SecretKeySpec(decodedKey, "AES");
        this.iv = new IvParameterSpec(encryptionProperties.getIv().getBytes(StandardCharsets.UTF_8));
        log.info("EncryptionService initialized, algorithm {}", encryptionProperties.getAlgorithm());
    }

    public static SecretKey generateKey() {
        try {
            KeyGenerator keyGenerator = KeyGenerator.getInstance("AES");
            keyGenerator.init(256);
            return keyGenerator.generateKey();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
    }

    public String encrypt(String data) {
        try {
            log.debug("Start encrypt");
            Cipher cipher = Cipher.getInstance(encryptionProperties.getAlgorithm());
            cipher.init(Cipher.ENCRYPT_MODE, secretKey, iv);
            log.debug("cipher init");
            byte[] encrypted = cipher.doFinal(data.getBytes(StandardCharsets.UTF_8));
            log.debug("Encrypted success");
            return Base64.getEncoder().encodeToString(encrypted);
        } catch (Exception e) {
            log.error("Ошибка при шифровании данных", e);
            throw new RuntimeException("Encryption error", e);
        }
    }

    public String decrypt(String data) {
        try {
            log.debug("Start decrypt");
            Cipher cipher = Cipher.getInstance(encryptionProperties.getAlgorithm());
            cipher.init(Cipher.DECRYPT_MODE, secretKey, iv);
            log.debug("cipher init");
            byte[] decoded = Base64.getDecoder().decode(data);
            log.debug("Decrypted success");
            return new String(cipher.doFinal(decoded), StandardCharsets.UTF_8);
        } catch (Exception e) {
            log.error("Ошибка при дешифровании данных", e);
            throw new RuntimeException("Decryption error", e);
        }
    }
}
