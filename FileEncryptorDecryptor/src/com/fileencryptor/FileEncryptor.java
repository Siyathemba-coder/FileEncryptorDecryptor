package com.fileencryptor;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.IvParameterSpec;
import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.SecureRandom;

/**
 * Provides AES-128-CBC encryption and decryption for arbitrary files.
 *
 * File format (encrypted):
 *   [16 bytes IV] [N bytes AES-CBC ciphertext with PKCS5 padding]
 *
 * A fresh random IV is generated for every encryption operation and
 * prepended to the output so decryption can recover it without storing
 * it separately.
 */
public class FileEncryptor {

    private static final String CIPHER_ALGORITHM = "AES/CBC/PKCS5Padding";
    private static final int    IV_LENGTH_BYTES  = 16;
    private static final int    BUFFER_SIZE      = 8192; // 8 KB streaming buffer

    // ------------------------------------------------------------------ //
    //  Public API                                                          //
    // ------------------------------------------------------------------ //

    /**
     * Encrypts {@code inputPath} and writes the result to {@code outputPath}.
     *
     * @param inputPath  path to the plaintext source file
     * @param outputPath path where the encrypted file will be written
     * @param password   user password used to derive the AES key
     * @throws Exception on any I/O or cryptographic error
     */
    public static void encryptFile(String inputPath,
                                   String outputPath,
                                   String password) throws Exception {

        validateInputFile(inputPath);
        validateOutputPath(outputPath);

        SecretKey key = KeyDerivation.deriveKey(password);

        // Generate a random 16-byte IV for this encryption session
        byte[] iv = generateIV();
        Cipher cipher = buildCipher(Cipher.ENCRYPT_MODE, key, iv);

        try (InputStream  in  = new BufferedInputStream(
                                     new FileInputStream(inputPath), BUFFER_SIZE);
             OutputStream out = new BufferedOutputStream(
                                     new FileOutputStream(outputPath), BUFFER_SIZE)) {

            // Write IV first so the decryptor can read it back
            out.write(iv);

            processStream(cipher, in, out);
        }
    }

    /**
     * Decrypts {@code inputPath} (previously encrypted by this tool) and
     * writes the plaintext to {@code outputPath}.
     *
     * @param inputPath  path to the encrypted source file
     * @param outputPath path where the decrypted file will be written
     * @param password   user password used to derive the AES key
     * @throws Exception on any I/O or cryptographic error
     */
    public static void decryptFile(String inputPath,
                                   String outputPath,
                                   String password) throws Exception {

        validateInputFile(inputPath);
        validateOutputPath(outputPath);

        SecretKey key = KeyDerivation.deriveKey(password);

        try (InputStream  in  = new BufferedInputStream(
                                     new FileInputStream(inputPath), BUFFER_SIZE);
             OutputStream out = new BufferedOutputStream(
                                     new FileOutputStream(outputPath), BUFFER_SIZE)) {

            // Read the IV that was prepended during encryption
            byte[] iv = readIV(in, inputPath);
            Cipher cipher = buildCipher(Cipher.DECRYPT_MODE, key, iv);

            processStream(cipher, in, out);
        }
    }

    // ------------------------------------------------------------------ //
    //  Internal helpers                                                    //
    // ------------------------------------------------------------------ //

    private static byte[] generateIV() {
        byte[] iv = new byte[IV_LENGTH_BYTES];
        new SecureRandom().nextBytes(iv);
        return iv;
    }

    private static Cipher buildCipher(int mode, SecretKey key, byte[] iv)
            throws Exception {
        Cipher cipher = Cipher.getInstance(CIPHER_ALGORITHM);
        cipher.init(mode, key, new IvParameterSpec(iv));
        return cipher;
    }

    /**
     * Streams data through {@code cipher}, writing output blocks to {@code out}.
     * Uses a manual buffer so large files are never loaded into memory.
     */
    private static void processStream(Cipher cipher, InputStream in, OutputStream out)
            throws Exception {

        byte[] inputBuffer  = new byte[BUFFER_SIZE];
        byte[] outputBuffer;
        int    bytesRead;

        while ((bytesRead = in.read(inputBuffer)) != -1) {
            outputBuffer = cipher.update(inputBuffer, 0, bytesRead);
            if (outputBuffer != null) {
                out.write(outputBuffer);
            }
        }

        // Finalize – flushes any remaining buffered bytes and applies padding
        outputBuffer = cipher.doFinal();
        if (outputBuffer != null) {
            out.write(outputBuffer);
        }
    }

    /**
     * Reads exactly {@link #IV_LENGTH_BYTES} bytes from the beginning of the
     * encrypted file and returns them as the IV.
     */
    private static byte[] readIV(InputStream in, String filePath) throws IOException {
        byte[] iv = new byte[IV_LENGTH_BYTES];
        int    totalRead = 0;

        while (totalRead < IV_LENGTH_BYTES) {
            int n = in.read(iv, totalRead, IV_LENGTH_BYTES - totalRead);
            if (n == -1) {
                throw new IllegalArgumentException(
                    "File is too short to contain a valid IV: " + filePath +
                    " (may not have been encrypted by this tool)");
            }
            totalRead += n;
        }
        return iv;
    }

    // ------------------------------------------------------------------ //
    //  Validation                                                          //
    // ------------------------------------------------------------------ //

    private static void validateInputFile(String path) {
        if (path == null || path.isBlank()) {
            throw new IllegalArgumentException("Input file path must not be empty.");
        }
        Path p = Paths.get(path);
        if (!Files.exists(p)) {
            throw new IllegalArgumentException("Input file not found: " + path);
        }
        if (!Files.isRegularFile(p)) {
            throw new IllegalArgumentException("Input path is not a regular file: " + path);
        }
        if (!Files.isReadable(p)) {
            throw new IllegalArgumentException("Input file is not readable: " + path);
        }
    }

    private static void validateOutputPath(String path) {
        if (path == null || path.isBlank()) {
            throw new IllegalArgumentException("Output file path must not be empty.");
        }
        Path parent = Paths.get(path).toAbsolutePath().getParent();
        if (parent != null && !Files.isDirectory(parent)) {
            throw new IllegalArgumentException(
                "Output directory does not exist: " + parent);
        }
    }
}
