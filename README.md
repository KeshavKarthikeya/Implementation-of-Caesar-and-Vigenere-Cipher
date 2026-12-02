# 🔐 CipherLab

> **Implementation and Cryptanalysis of Caesar and Vigenère Ciphers**  
> College Research Project · Cryptography

---

## Project Structure

```
Crpy/
├── backend/                          ← Spring Boot (Java 21, Maven)
│   ├── pom.xml
│   └── src/
│       ├── main/java/com/cipher/project/
│       │   ├── CipherApplication.java
│       │   ├── config/
│       │   │   └── CorsConfig.java
│       │   ├── controller/
│       │   │   ├── CaesarController.java
│       │   │   ├── VigenereController.java
│       │   │   └── GlobalExceptionHandler.java
│       │   ├── model/
│       │   │   ├── ApiResponse.java
│       │   │   ├── CaesarRequest.java
│       │   │   └── VigenereRequest.java
│       │   └── service/
│       │       ├── CaesarCipher.java
│       │       ├── VigenereCipher.java
│       │       ├── CaesarCracker.java
│       │       └── VigenereCracker.java
│       └── test/java/com/cipher/project/
│           ├── CaesarCipherTest.java    (13 tests)
│           ├── VigenereCipherTest.java  (10 tests)
│           ├── CaesarCrackerTest.java   (6 tests)
│           └── VigenereCrackerTest.java (5 tests)
│
├── frontend/
│   ├── index.html                    ← Single-page application
│   ├── css/style.css                 ← Complete design system
│   └── js/
│       ├── canvas.js                 ← Hero background animation
│       ├── tabula.js                 ← Vigenère tabula recta
│       ├── api.js                    ← API client
│       └── main.js                  ← All UI logic
│
└── start.sh                          ← One-click launcher
```

---

## Quick Start

### Prerequisites
- Java 21 or later
- Apache Maven 3.x (or use the bundled Maven at `/tmp/apache-maven-3.9.9`)

### 1. Start the backend

```bash
cd backend
export JAVA_HOME=/path/to/your/jdk
mvn clean package -DskipTests
java -jar target/cipher-project-1.0.0.jar
```

Or simply run the provided script from the project root:

```bash
chmod +x start.sh && ./start.sh
```

The API server starts on **http://localhost:8080**.

### 2. Open the frontend

Open `frontend/index.html` in any modern browser (Chrome, Firefox, Edge, Safari).

---

## REST API Reference

All endpoints: `POST`, `Content-Type: application/json`

### Caesar Cipher

| Endpoint | Body | Description |
|---|---|---|
| `POST /api/caesar/encrypt` | `{text, shift}` | Encrypt text with shift 1–25 |
| `POST /api/caesar/decrypt` | `{text, shift}` | Decrypt text with shift 1–25 |
| `POST /api/caesar/bruteforce` | `{text}` | All 25 decryptions with χ² scores |
| `POST /api/caesar/crack` | `{text}` | Best shift via chi-squared analysis |

### Vigenère Cipher

| Endpoint | Body | Description |
|---|---|---|
| `POST /api/vigenere/encrypt` | `{text, key}` | Encrypt text with keyword |
| `POST /api/vigenere/decrypt` | `{text, key}` | Decrypt text with keyword |
| `POST /api/vigenere/crack` | `{text}` | Full Kasiski + IoC + χ² attack |

### Response Format

```json
{
  "success": true,
  "message": "OK",
  "data": { /* endpoint-specific payload */ }
}
```

---

## Running Tests

```bash
cd backend
mvn test
```

**34 tests** across 4 test classes — all passing.

---

## Cipher Formulas

### Caesar
- **Encrypt:** `C = (P + k) mod 26`
- **Decrypt:** `P = (C − k + 26) mod 26`

### Vigenère
- **Encrypt:** `Cᵢ = (Pᵢ + Kᵢ mod m) mod 26`
- **Decrypt:** `Pᵢ = (Cᵢ − Kᵢ mod m + 26) mod 26`

---

## Cryptanalysis Methods

| Method | Target | Complexity |
|---|---|---|
| Brute Force | Caesar | O(25) — trivial |
| Frequency Analysis (χ²) | Caesar | O(25) |
| Kasiski Examination | Vigenère | Finds key length |
| Index of Coincidence | Vigenère | Confirms key length |
| Per-column χ² | Vigenère | Recovers each key letter |

---

## Tech Stack

| Layer | Technology |
|---|---|
| Backend | Java 21, Spring Boot 3.3.5 |
| Build | Apache Maven 3.9 |
| Frontend | HTML5, CSS3, Vanilla JS |
| Charts | Chart.js 4.4 (CDN) |
| Fonts | Google Fonts (Inter, JetBrains Mono, Playfair Display) |
| Testing | JUnit 5 |

---

## References

- Stinson, D.R. *Cryptography: Theory and Practice*, 4th ed. CRC Press, 2018.
- Singh, S. *The Code Book*. Anchor Books, 1999.
- Norvig, P. [English Letter Frequencies](https://norvig.com/mayzner.html). 2012.
- [Wikipedia: Caesar Cipher](https://en.wikipedia.org/wiki/Caesar_cipher)
- [Wikipedia: Vigenère Cipher](https://en.wikipedia.org/wiki/Vigen%C3%A8re_cipher)
- [Wikipedia: Kasiski Examination](https://en.wikipedia.org/wiki/Kasiski_examination)
- [Wikipedia: Index of Coincidence](https://en.wikipedia.org/wiki/Index_of_coincidence)
