package com.fileencryptor;

import java.util.Scanner;

/**
 * Main entry point for the File Encryptor/Decryptor CLI application.
 */
public class Main {

    public static void main(String[] args) {
        System.out.println("========================================");
        System.out.println("     File Encryptor / Decryptor         ");
        System.out.println("     AES-128 | Password-Based Key       ");
        System.out.println("========================================");

        Scanner scanner = new Scanner(System.in);

        while (true) {
            System.out.println("\nSelect an option:");
            System.out.println("  [1] Encrypt a file");
            System.out.println("  [2] Decrypt a file");
            System.out.println("  [3] Exit");
            System.out.print("Enter choice: ");

            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    handleEncrypt(scanner);
                    break;
                case "2":
                    handleDecrypt(scanner);
                    break;
                case "3":
                    System.out.println("Goodbye!");
                    scanner.close();
                    return;
                default:
                    System.out.println("[!] Invalid option. Please enter 1, 2, or 3.");
            }
        }
    }

    private static void handleEncrypt(Scanner scanner) {
        System.out.print("\nEnter path of file to encrypt: ");
        String inputPath = scanner.nextLine().trim();

        System.out.print("Enter path for encrypted output file: ");
        String outputPath = scanner.nextLine().trim();

        System.out.print("Enter encryption password: ");
        String password = scanner.nextLine();

        if (password.isEmpty()) {
            System.out.println("[!] Password cannot be empty.");
            return;
        }

        try {
            FileEncryptor.encryptFile(inputPath, outputPath, password);
            System.out.println("[✓] File encrypted successfully -> " + outputPath);
        } catch (IllegalArgumentException e) {
            System.out.println("[!] Input error: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("[!] Encryption failed: " + e.getMessage());
        }
    }

    private static void handleDecrypt(Scanner scanner) {
        System.out.print("\nEnter path of encrypted file: ");
        String inputPath = scanner.nextLine().trim();

        System.out.print("Enter path for decrypted output file: ");
        String outputPath = scanner.nextLine().trim();

        System.out.print("Enter decryption password: ");
        String password = scanner.nextLine();

        if (password.isEmpty()) {
            System.out.println("[!] Password cannot be empty.");
            return;
        }

        try {
            FileEncryptor.decryptFile(inputPath, outputPath, password);
            System.out.println("[✓] File decrypted successfully -> " + outputPath);
        } catch (IllegalArgumentException e) {
            System.out.println("[!] Input error: " + e.getMessage());
        } catch (javax.crypto.BadPaddingException e) {
            System.out.println("[!] Decryption failed: Incorrect password or corrupted file.");
        } catch (Exception e) {
            System.out.println("[!] Decryption failed: " + e.getMessage());
        }
    }
}
