# Cryptoffeine

Simple Java CLI tool to encrypt and decrypt files using AES-GCM with a password-derived key.

## Overview

Cryptoffeine encrypts any file into a new `.enc` file and can decrypt it back with the same password.

- **Encryption:** `AES/GCM/NoPadding`
- **Key derivation:** `PBKDF2WithHmacSHA256`
- **Key size:** `256-bit`
- **PBKDF2 iterations:** `100,000`
- **Per-file random values:** `16-byte salt` and `12-byte IV`

During encryption, output bytes are written in this order:

`[salt (16)] [iv (12)] [ciphertext+tag (...)]`

## Features

- Encrypt file content using password-based key derivation.
- Decrypt `.enc` files back to original content.
- Input validation for empty file path/password.
- Wrong password or tampered file detection (`AEADBadTagException` mapped to a friendly error).
- Basic CLI menu for encrypt/decrypt/exit.

## Requirements

- Java `25` (as configured in `pom.xml`)
- Maven `3.9+`

## Project Structure

```text
src/main/java/tech/seifmthabet/
  Main.java         # CLI flow and user interaction
  CryptoUtils.java  # Encryption/decryption and key derivation
```

## Build

From the project root:

```bash
mvn clean package
```

## Run

### Current code note

`Main.java` currently defines:

```java
static void main()
```

This is **not** the JVM standard entrypoint signature (`public static void main(String[] args)`).

So at the moment, you can:

- Run it from an IDE by invoking `Main.main()` directly, or
- Update the signature to standard Java main if you want to run from command line with `java ...`.

## Usage Flow

1. Start the application.
2. Choose:
   - `1` Encrypt file
   - `2` Decrypt file
   - `0` Exit
3. Enter file path.
4. Enter password.
5. Confirm whether to continue.

### Encrypt

- Input: any file path (example: `src/main/java/tech/seifmthabet/test.txt`)
- Output: `<original>.enc` (example: `test.txt.enc`)

### Decrypt

- Input: encrypted file path ending with `.enc`
- Output: original filename restored by removing `.enc`

## Error Handling

The CLI catches and prints clear messages for:

- Invalid numeric menu input
- File not found / I/O errors
- Empty path/password
- Wrong password or corrupted encrypted file

## Security Notes

- AES-GCM provides confidentiality + integrity.
- A fresh random salt and IV are generated for each encryption operation.
- Password strength still matters: use long, unique passphrases.

## Future Improvements

- Add proper Java entrypoint signature in `Main.java`.
- Add automated unit tests.
- Support large-file streaming (instead of reading full file into memory).
- Optionally add authenticated metadata/version header.
