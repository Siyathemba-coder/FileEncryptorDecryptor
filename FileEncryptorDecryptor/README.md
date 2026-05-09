# File Encryptor / Decryptor

A command-line Java application that encrypts and decrypts files using **AES-128-CBC** with a password-derived key.

---

## Features

| Feature | Detail |
|---|---|
| Encryption algorithm | AES-128 in CBC mode (PKCS5 padding) |
| Key derivation | SHA-256 hash of password → first 16 bytes |
| IV handling | Random 16-byte IV generated per encryption; prepended to output |
| File support | All file types (text, images, PDFs, binaries, …) |
| Streaming | 8 KB buffer — handles arbitrarily large files without loading into RAM |
| Error handling | Friendly messages for wrong password, missing files, bad paths |

---

## Requirements

- Java 17 or higher (`java -version` to check)

---

## Build & Run

### Quick start (bash)

```bash
chmod +x build.sh
./build.sh        # compiles, packages JAR, runs tests
java -jar FileEncryptorDecryptor.jar
```

### Manual compile

```bash
mkdir out
find src -name "*.java" | xargs javac -d out
java -cp out com.fileencryptor.Main
```

### Run tests only

```bash
java -cp out com.fileencryptor.FileEncryptorTest
```

---

## CLI Usage

```
========================================
     File Encryptor / Decryptor
     AES-128 | Password-Based Key
========================================

Select an option:
  [1] Encrypt a file
  [2] Decrypt a file
  [3] Exit
Enter choice:
```

### Example session — encrypt

```
Enter choice: 1
Enter path of file to encrypt: /home/user/report.pdf
Enter path for encrypted output file: /home/user/report.pdf.enc
Enter encryption password: ••••••••••
[✓] File encrypted successfully -> /home/user/report.pdf.enc
```

### Example session — decrypt

```
Enter choice: 2
Enter path of encrypted file: /home/user/report.pdf.enc
Enter path for decrypted output file: /home/user/report_recovered.pdf
Enter decryption password: ••••••••••
[✓] File decrypted successfully -> /home/user/report_recovered.pdf
```

---

## Encrypted File Format

```
[ 16 bytes — random IV ] [ N bytes — AES-CBC ciphertext ]
```

The IV is unique per encryption session and stored in the file header automatically.

---

## Security Notes

- The password is **never stored** — only its SHA-256 hash (truncated to 16 bytes) is used as the AES key.
- A new random IV is generated for **every** encryption, so two encryptions of the same file with the same password produce different output.
- Using a **wrong password** during decryption will raise a `BadPaddingException` (detected and reported clearly).
- **Future upgrade (recommended):** Replace SHA-256 key derivation with `PBKDF2WithHmacSHA256` + salt for resistance against brute-force attacks.

---

## Project Structure

```
FileEncryptorDecryptor/
├── src/
│   └── com/fileencryptor/
│       ├── Main.java               ← CLI entry point
│       ├── FileEncryptor.java      ← AES encrypt/decrypt logic
│       ├── KeyDerivation.java      ← Password → AES key (SHA-256)
│       └── FileEncryptorTest.java  ← Self-contained test suite
├── build.sh                        ← Build + test script
└── README.md
```

---

## License

MIT — free to use and modify.
