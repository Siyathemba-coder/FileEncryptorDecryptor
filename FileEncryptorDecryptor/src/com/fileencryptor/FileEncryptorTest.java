package com.fileencryptor;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;

/**
 * Lightweight self-contained test suite (no JUnit dependency).
 *
 * Run via:
 *   javac -d out src/com/fileencryptor/*.java
 *   java -cp out com.fileencryptor.FileEncryptorTest
 */
public class FileEncryptorTest {

    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) throws Exception {
        System.out.println("=== Running FileEncryptor Tests ===\n");

        testTextFileRoundTrip();
        testBinaryFileRoundTrip();
        testWrongPasswordFails();
        testEmptyPasswordRejected();
        testMissingInputFileRejected();
        testEmptyFileRoundTrip();

        System.out.printf("\n=== Results: %d passed, %d failed ===%n", passed, failed);
        if (failed > 0) System.exit(1);
    }

    // ------------------------------------------------------------------ //
    //  Test cases                                                          //
    // ------------------------------------------------------------------ //

    static void testTextFileRoundTrip() throws Exception {
        String content  = "Hello, AES-128 CBC encryption! Special chars: äöü 中文 🔐";
        String password = "SecureP@ssw0rd";

        Path original  = writeTemp("original.txt",  content.getBytes(StandardCharsets.UTF_8));
        Path encrypted = tempPath("encrypted.bin");
        Path decrypted = tempPath("decrypted.txt");

        try {
            FileEncryptor.encryptFile(original.toString(), encrypted.toString(), password);
            FileEncryptor.decryptFile(encrypted.toString(), decrypted.toString(), password);

            String result = Files.readString(decrypted, StandardCharsets.UTF_8);
            assertEqual("testTextFileRoundTrip", content, result);
        } finally {
            cleanup(original, encrypted, decrypted);
        }
    }

    static void testBinaryFileRoundTrip() throws Exception {
        byte[] binaryData = new byte[256];
        for (int i = 0; i < 256; i++) binaryData[i] = (byte) i;

        Path original  = writeTemp("original.bin",  binaryData);
        Path encrypted = tempPath("encrypted.bin");
        Path decrypted = tempPath("decrypted.bin");

        try {
            FileEncryptor.encryptFile(original.toString(), encrypted.toString(), "binaryPass");
            FileEncryptor.decryptFile(encrypted.toString(), decrypted.toString(), "binaryPass");

            assertArrayEqual("testBinaryFileRoundTrip",
                             binaryData, Files.readAllBytes(decrypted));
        } finally {
            cleanup(original, encrypted, decrypted);
        }
    }

    static void testWrongPasswordFails() throws Exception {
        Path original  = writeTemp("secret.txt", "sensitive data".getBytes());
        Path encrypted = tempPath("encrypted.bin");
        Path decrypted = tempPath("decrypted.txt");

        try {
            FileEncryptor.encryptFile(original.toString(), encrypted.toString(), "correctPass");

            boolean threw = false;
            try {
                FileEncryptor.decryptFile(encrypted.toString(), decrypted.toString(), "wrongPass");
            } catch (Exception e) {
                threw = true; // accept any crypto exception for wrong password
            }
            assertTrue("testWrongPasswordFails", threw);
        } finally {
            cleanup(original, encrypted, decrypted);
        }
    }

    static void testEmptyPasswordRejected() {
        boolean threw = false;
        try {
            KeyDerivation.deriveKey("");
        } catch (IllegalArgumentException e) {
            threw = true;
        }
        assertTrue("testEmptyPasswordRejected", threw);
    }

    static void testMissingInputFileRejected() {
        boolean threw = false;
        try {
            FileEncryptor.encryptFile("/nonexistent/path/file.txt",
                                     "/tmp/out.bin", "pass");
        } catch (IllegalArgumentException e) {
            threw = true;
        } catch (Exception e) {
            threw = true;
        }
        assertTrue("testMissingInputFileRejected", threw);
    }

    static void testEmptyFileRoundTrip() throws Exception {
        Path original  = writeTemp("empty.txt",  new byte[0]);
        Path encrypted = tempPath("enc_empty.bin");
        Path decrypted = tempPath("dec_empty.txt");

        try {
            FileEncryptor.encryptFile(original.toString(), encrypted.toString(), "pass");
            FileEncryptor.decryptFile(encrypted.toString(), decrypted.toString(), "pass");

            assertArrayEqual("testEmptyFileRoundTrip",
                             new byte[0], Files.readAllBytes(decrypted));
        } finally {
            cleanup(original, encrypted, decrypted);
        }
    }

    // ------------------------------------------------------------------ //
    //  Assertion helpers                                                   //
    // ------------------------------------------------------------------ //

    static void assertEqual(String name, String expected, String actual) {
        if (expected.equals(actual)) {
            System.out.println("[PASS] " + name);
            passed++;
        } else {
            System.out.println("[FAIL] " + name);
            System.out.println("       expected: " + expected);
            System.out.println("       actual  : " + actual);
            failed++;
        }
    }

    static void assertArrayEqual(String name, byte[] expected, byte[] actual) {
        if (java.util.Arrays.equals(expected, actual)) {
            System.out.println("[PASS] " + name);
            passed++;
        } else {
            System.out.println("[FAIL] " + name + " (byte arrays differ)");
            failed++;
        }
    }

    static void assertTrue(String name, boolean condition) {
        if (condition) {
            System.out.println("[PASS] " + name);
            passed++;
        } else {
            System.out.println("[FAIL] " + name + " (expected true, got false)");
            failed++;
        }
    }

    // ------------------------------------------------------------------ //
    //  File helpers                                                        //
    // ------------------------------------------------------------------ //

    static Path writeTemp(String name, byte[] data) throws IOException {
        Path p = Files.createTempFile("fed_test_", "_" + name);
        Files.write(p, data);
        return p;
    }

    static Path tempPath(String suffix) throws IOException {
        Path p = Files.createTempFile("fed_test_", "_" + suffix);
        Files.delete(p); // we want the path, not the file
        return p;
    }

    static void cleanup(Path... paths) {
        for (Path p : paths) {
            try { Files.deleteIfExists(p); } catch (IOException ignored) {}
        }
    }
}

// Needed for catch clause compilation without full javax.crypto import
class IllegalBlockSizeException extends Exception {
    IllegalBlockSizeException(String msg) { super(msg); }
}
