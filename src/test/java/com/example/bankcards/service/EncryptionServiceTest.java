package com.example.bankcards.service;

import com.example.bankcards.config.EncryptionProperties;
import org.junit.jupiter.api.Test;

import java.util.Base64;

import static org.junit.jupiter.api.Assertions.*;

class EncryptionServiceTest {

    @Test
    void encryptAndDecrypt_ShouldReturnOriginalData() {
        EncryptionProperties props = new EncryptionProperties();
        props.setAlgorithm("AES/CBC/PKCS5Padding");
        props.setKey(Base64.getEncoder().encodeToString(EncryptionService.generateKey().getEncoded()));
        props.setIv("1234567890123456");

        EncryptionService service = new EncryptionService(props);
        service.init();

        String data = "test";
        String encrypted = service.encrypt(data);
        String decrypted = service.decrypt(encrypted);

        assertNotEquals(data, encrypted);
        assertEquals(data, decrypted);
    }

    @Test
    void encryptAndDecrypt_ShouldThrowException_WhenEncryptDataIsNull() {
        EncryptionProperties props = new EncryptionProperties();
        props.setAlgorithm("AES/CBC/PKCS5Padding");
        props.setKey(Base64.getEncoder().encodeToString(EncryptionService.generateKey().getEncoded()));
        props.setIv("1234567890123456");

        EncryptionService service = new EncryptionService(props);
        service.init();

        String data = null;
        RuntimeException ex = assertThrows(RuntimeException.class, () -> service.encrypt(data));

        assertTrue(ex.getMessage().contains("Encryption error"));
    }

    @Test
    void encryptAndDecrypt_ShouldThrowException_WhenKeyIsWrong() {
        EncryptionProperties props = new EncryptionProperties();
        props.setAlgorithm("AES/CBC/PKCS5Padding");
        props.setKey("testKey1234");
        props.setIv("1234567890123456");

        EncryptionService service = new EncryptionService(props);
        service.init();

        String data = "test";
        RuntimeException ex = assertThrows(RuntimeException.class, () -> service.encrypt(data));

        assertTrue(ex.getMessage().contains("Encryption error"));
    }
}