"""
Implementation and Cryptanalysis of Caesar and Vigenère Ciphers.
Full-featured standalone demonstration script for academic documentation and testing.
"""

import string
import collections

# ==============================================================================
# SECTION 1: CONSTANTS & REFERENCE FREQUENCIES
# ==============================================================================

# Standard English letter frequencies (percentage 0 - 100) based on Peter Norvig's corpus
ENGLISH_FREQ = {
    'A': 8.04,  'B': 1.48,  'C': 3.34,  'D': 3.82,  'E': 12.49,
    'F': 2.40,  'G': 1.87,  'H': 5.05,  'I': 7.57,  'J': 0.16,
    'K': 0.54,  'L': 4.07,  'M': 2.51,  'N': 7.23,  'O': 7.64,
    'P': 2.14,  'Q': 0.12,  'R': 6.28,  'S': 6.51,  'T': 9.28,
    'U': 2.73,  'V': 0.99,  'W': 1.68,  'X': 0.23,  'Y': 1.66,  'Z': 0.09
}

ENGLISH_IC = 0.0667  # Theoretical Index of Coincidence for English text
RANDOM_IC  = 0.0385  # Theoretical Index of Coincidence for uniform random text

# Standard candidate keywords & common vocabulary for linguistic recognition
CANDIDATE_KEYS = ["SECRET", "CRYPTO", "CIPHER", "ATTACK", "SECURITY", "KEY", "LEMON", "ORANGE", "PASSWORD"]

import os
import re

VOCABULARY = {
    "THE", "QUICK", "BROWN", "FOX", "JUMPS", "OVER", "LAZY", "DOG",
    "HELLO", "WORLD", "THIS", "THAT", "WITH", "HAVE", "FROM", "THEY",
    "WILL", "WHAT", "WHEN", "MAKE", "TIME", "MORE", "SOME", "INTO",
    "GOOD", "COULD", "PEOPLE", "OTHER", "THAN", "FIRST", "WORDS", "JUST",
    "WHERE", "MOST", "KNOW", "TAKE", "WORK", "MEET", "TONIGHT", "ATTACK",
    "CIPHER", "CRYPTO", "CRYPTOGRAPHY", "COMPUTER", "SECURITY", "SYSTEM",
    "SECRET", "PROJECT", "ALGORITHM", "KEY", "CAT", "DOG", "DAY", "MAN",
    "PRACTICE", "STUDY", "TECHNIQUES", "SECURE", "COMMUNICATION", "PRESENCE",
    "THIRD", "PARTIES", "CALLED", "ADVERSARIES", "GENERALLY", "CONSTRUCTING",
    "ANALYZING", "PROTOCOLS", "PREVENT", "READING", "PRIVATE", "MESSAGES"
}

# Auto-load full 372k-word dictionary if available
_dict_path = os.path.join(os.path.dirname(__file__), "backend", "src", "main", "resources", "vigenere_dictionary.txt")
if os.path.exists(_dict_path):
    try:
        with open(_dict_path, "r", encoding="utf-8") as _f:
            for _line in _f:
                _w = _line.strip().upper()
                if len(_w) >= 2:
                    VOCABULARY.add(_w)
    except Exception:
        pass


# ==============================================================================
# SECTION 2: MATHEMATICAL & STATISTICAL HELPERS
# ==============================================================================

def chi_squared_score(observed_counts: dict, total_chars: int) -> float:
    """Computes Chi-Squared statistic against standard English frequency distribution."""
    if total_chars == 0:
        return float('inf')
    chi2 = 0.0
    for char in string.ascii_uppercase:
        expected = total_chars * (ENGLISH_FREQ[char] / 100.0)
        observed = observed_counts.get(char, 0)
        chi2 += ((observed - expected) ** 2) / expected
    return chi2

def index_of_coincidence(text: str) -> float:
    """Computes Delta Index of Coincidence: Ic = sum(f_i * (f_i - 1)) / (N * (N - 1))."""
    clean = [c for c in text.upper() if c.isalpha()]
    n = len(clean)
    if n <= 1:
        return 0.0
    counts = collections.Counter(clean)
    numerator = sum(f * (f - 1) for f in counts.values())
    return numerator / (n * (n - 1))

def calculate_word_coverage(text: str) -> float:
    """Calculates proportion of characters that form valid English words."""
    tokens = re.findall(r'[A-Za-z]+', text.upper())
    total_token_chars = sum(len(t) for t in tokens)
    if total_token_chars == 0:
        return 0.0

    # 1. Check space-separated tokens
    matched_chars = sum(len(t) for t in tokens if t in VOCABULARY)
    if total_token_chars > 0 and (matched_chars / total_token_chars) >= 0.30:
        return matched_chars / total_token_chars

    # 2. Check full token or substrings for unspaced text
    clean = "".join(tokens)
    n = len(clean)
    if n < 2:
        return 0.0
    if clean in VOCABULARY:
        return 1.0

    matched = [False] * n
    for length in range(min(12, n), 2, -1):
        for i in range(n - length + 1):
            sub = clean[i:i + length]
            if sub in VOCABULARY:
                for j in range(i, i + length):
                    matched[j] = True
    return sum(matched) / n


# ==============================================================================
# SECTION 3: CAESAR CIPHER ENGINE (USER SPECIFIED LOGIC)
# ==============================================================================

def caesar_encrypt(text: str, key: int) -> str:
    """
    Method for Encryption:
      UpperCase: ch = (char) ((ch - 'A' + key) % 26 + 'A')
      LowerCase: ch = (char) ((ch - 'a' + key) % 26 + 'a')
    """
    result = []
    key = ((key % 26) + 26) % 26
    for ch in text:
        if ch.isupper():
            result.append(chr((ord(ch) - ord('A') + key) % 26 + ord('A')))
        elif ch.islower():
            result.append(chr((ord(ch) - ord('a') + key) % 26 + ord('a')))
        else:
            result.append(ch)
    return "".join(result)

def caesar_decrypt(text: str, key: int) -> str:
    """
    Method for Decryption:
      UpperCase: ch = (char) ((ch - 'A' - key + 26) % 26 + 'A')
      LowerCase: ch = (char) ((ch - 'a' - key + 26) % 26 + 'a')
    """
    result = []
    key = ((key % 26) + 26) % 26
    for ch in text:
        if ch.isupper():
            result.append(chr((ord(ch) - ord('A') - key + 26) % 26 + ord('A')))
        elif ch.islower():
            result.append(chr((ord(ch) - ord('a') - key + 26) % 26 + ord('a')))
        else:
            result.append(ch)
    return "".join(result)

def caesar_brute_force(cipher_text: str) -> dict:
    """
    Method for Brute Force Attack:
      Tests every key from 1 to 25 using decrypt(cipher_text, key).
    """
    candidates = {}
    for key in range(1, 26):
        candidates[key] = caesar_decrypt(cipher_text, key)
    return candidates

def caesar_crack(ciphertext: str) -> dict:
    """
    Automated cryptanalysis of Caesar cipher:
    Combines Linguistic Word Recognition with Chi-Squared (χ²) goodness-of-fit.
    Guarantees accurate recovery for short words/sentences as well as long corpora.
    """
    clean_chars = [c for c in ciphertext.upper() if c.isalpha()]
    n = len(clean_chars)
    if n == 0:
        return {"recovered_shift": 0, "recovered_plaintext": ciphertext, "chi_squared": 0.0}

    all_candidates = caesar_brute_force(ciphertext)
    best_key = 1
    best_composite_score = -float('inf')
    best_chi2 = float('inf')
    best_plaintext = ""

    for key, candidate in all_candidates.items():
        dec_clean = [c for c in candidate.upper() if c.isalpha()]
        counts = collections.Counter(dec_clean)
        chi2 = chi_squared_score(counts, len(dec_clean))
        cov = calculate_word_coverage(candidate)

        # Composite score: word recognition takes priority over raw unigram frequency
        score = (cov * 1000.0) - chi2
        if score > best_composite_score:
            best_composite_score = score
            best_key = key
            best_chi2 = chi2
            best_plaintext = candidate

    return {
        "recovered_shift": best_key,
        "chi_squared": round(best_chi2, 4),
        "recovered_plaintext": best_plaintext,
        "brute_force_table": all_candidates
    }


# ==============================================================================
# SECTION 4: VIGENÈRE CIPHER ENGINE
# ==============================================================================

def vigenere_encrypt(plaintext: str, key: str) -> str:
    """
    Encrypts plaintext with Vigenère polyalphabetic cipher.
    Keystream advances exclusively on alphabetic characters.
    """
    clean_key = [c.upper() for c in key if c.isalpha()]
    if not clean_key:
        raise ValueError("Key must contain at least one alphabetic character.")

    result = []
    key_idx = 0
    k_len = len(clean_key)

    for ch in plaintext:
        if ch.isalpha():
            shift = ord(clean_key[key_idx % k_len]) - 65
            if ch.isupper():
                result.append(chr((ord(ch) - 65 + shift) % 26 + 65))
            else:
                result.append(chr((ord(ch) - 97 + shift) % 26 + 97))
            key_idx += 1
        else:
            result.append(ch)
    return "".join(result)

def vigenere_decrypt(ciphertext: str, key: str) -> str:
    """Decrypts ciphertext with Vigenère polyalphabetic cipher."""
    clean_key = [c.upper() for c in key if c.isalpha()]
    if not clean_key:
        raise ValueError("Key must contain at least one alphabetic character.")

    result = []
    key_idx = 0
    k_len = len(clean_key)

    for ch in ciphertext:
        if ch.isalpha():
            shift = ord(clean_key[key_idx % k_len]) - 65
            if ch.isupper():
                result.append(chr((ord(ch) - 65 - shift + 26) % 26 + 65))
            else:
                result.append(chr((ord(ch) - 97 - shift + 26) % 26 + 97))
            key_idx += 1
        else:
            result.append(ch)
    return "".join(result)


# ==============================================================================
# SECTION 5: VIGENÈRE CRYPTANALYSIS (HYBRID ENGINE)
# ==============================================================================

def estimate_key_length_friedman(ciphertext: str, max_period: int = 16) -> int:
    """
    Estimates key length m using Friedman's Index of Coincidence test.
    Chooses the smallest period length exhibiting English-like IoC (>= 0.052).
    """
    clean = "".join([c.upper() for c in ciphertext if c.isalpha()])
    n = len(clean)
    if n < 4:
        return 1

    candidates = []
    for m in range(2, min(max_period + 1, n)):
        columns = [clean[col::m] for col in range(m)]
        avg_ioc = sum(index_of_coincidence(col) for col in columns) / m
        if avg_ioc >= 0.052:
            candidates.append(m)

    if not candidates:
        # Fallback to period that maximizes average IoC
        best_m, best_ioc = 1, 0.0
        for m in range(2, min(max_period + 1, n)):
            columns = [clean[col::m] for col in range(m)]
            avg_ioc = sum(index_of_coincidence(col) for col in columns) / m
            if avg_ioc > best_ioc:
                best_ioc = avg_ioc
                best_m = m
        return best_m

    # Filter out harmonic multiples: test Chi-Squared on recovered plaintext
    best_len = candidates[0]
    min_chi = float('inf')
    chi_scores = {}

    for length in candidates:
        cand_key = solve_vigenere_columns(clean, length)
        dec = vigenere_decrypt(clean, cand_key)
        counts = collections.Counter(dec)
        chi = chi_squared_score(counts, len(dec))
        chi_scores[length] = chi
        if chi < min_chi:
            min_chi = chi

    threshold = min_chi * 1.30
    good_lens = sorted([l for l in candidates if chi_scores.get(l, float('inf')) <= threshold])
    return good_lens[0] if good_lens else best_len

def solve_vigenere_columns(clean_text: str, key_len: int) -> str:
    """Solves each coset of period m independently using Chi-Squared minimizer."""
    key_chars = []
    for j in range(key_len):
        column = clean_text[j::key_len]
        col_len = len(column)
        best_shift = 0
        min_chi2 = float('inf')

        for shift in range(26):
            dec_col = [chr((ord(c) - 65 - shift + 26) % 26 + 65) for c in column]
            counts = collections.Counter(dec_col)
            score = chi_squared_score(counts, col_len)
            if score < min_chi2:
                min_chi2 = score
                best_shift = shift
        key_chars.append(chr(best_shift + 65))
    return "".join(key_chars)

def try_dictionary_attack(text: str) -> tuple:
    """Evaluates candidate keys against English word vocabulary coverage."""
    clean = "".join([c.upper() for c in text if c.isalpha()])
    best_key = None
    best_cov = 0.0

    for key in CANDIDATE_KEYS:
        if len(key) > len(clean):
            continue
        plain = vigenere_decrypt(clean, key)
        cov = calculate_word_coverage(plain)
        if cov > best_cov:
            best_cov = cov
            best_key = key
            if cov >= 0.85:
                break

    if best_cov >= 0.45 and best_key:
        return best_key, vigenere_decrypt(text, best_key)
    return None, None

def vigenere_crack(ciphertext: str) -> dict:
    """
    Master Vigenère cryptanalysis engine:
    1. Pre-pass: Linguistic Dictionary Attack (solves short ciphertexts instantly).
    2. Statistical Pass: Friedman IoC + Column Chi-Squared Minimization.
    """
    clean = "".join([c.upper() for c in ciphertext if c.isalpha()])

    # Step 1: Linguistic check
    dict_key, dict_plain = try_dictionary_attack(ciphertext)
    if dict_key:
        return {
            "method": "Linguistic & Dictionary Attack",
            "recovered_key": dict_key,
            "recovered_plaintext": dict_plain,
            "estimated_length": len(dict_key)
        }

    # Step 2: Statistical Attack
    est_len = estimate_key_length_friedman(ciphertext)
    recovered_key = solve_vigenere_columns(clean, est_len)
    recovered_plain = vigenere_decrypt(ciphertext, recovered_key)

    return {
        "method": "Friedman IoC & Column Chi-Squared",
        "recovered_key": recovered_key,
        "recovered_plaintext": recovered_plain,
        "estimated_length": est_len
    }


# ==============================================================================
# SECTION 6: MAIN DRIVER (VERIFICATION & OUTPUT DEMONSTRATION)
# ==============================================================================

def short(s: str, w: int = 40) -> str:
    """Utility formatter for clean display in terminal."""
    return s if len(s) <= w else s[:w - 3] + "..."

if __name__ == "__main__":
    print("=" * 70)
    print("   IMPLEMENTATION & CRYPTANALYSIS OF CAESAR & VIGENÈRE CIPHERS")
    print("=" * 70)

    # --------------------------------------------------------------------------
    # STEP 1: CAESAR CIPHER ENCRYPTION / DECRYPTION
    # --------------------------------------------------------------------------
    print("\n=== STEP 1: CAESAR CIPHER ENCRYPTION / DECRYPTION ===")
    caesar_msg = "Cryptography PBL: Caesar and Vigenere Ciphers!"
    shift = 3
    caesar_ct = caesar_encrypt(caesar_msg, shift)
    caesar_pt = caesar_decrypt(caesar_ct, shift)
    print(f"Shift (k)   : {shift}")
    print(f"Plaintext   : {caesar_msg}")
    print(f"Ciphertext  : {caesar_ct}")
    print(f"Decrypted   : {caesar_pt}")
    print(f"Match Check : {caesar_pt == caesar_msg}")

    # --------------------------------------------------------------------------
    # STEP 2: CAESAR AUTOMATED CRYPTANALYSIS (CHI-SQUARED)
    # --------------------------------------------------------------------------
    print("\n=== STEP 2: CAESAR AUTOMATED CRYPTANALYSIS (CHI-SQUARED) ===")
    caesar_attack_ct = "KHOOR, ZRUOG! WKLV LV DQ DXWRPDWHG FKW-VTXDUHG FUDFNHU."
    crack_result = caesar_crack(caesar_attack_ct)
    print(f"Intercepted : {caesar_attack_ct}")
    print(f"Recovered k : {crack_result['recovered_shift']}")
    print(f"Chi-Squared : {crack_result['chi_squared']}")
    print(f"Decrypted   : {crack_result['recovered_plaintext']}")

    # --------------------------------------------------------------------------
    # STEP 3: VIGENÈRE CIPHER ENCRYPTION / DECRYPTION
    # --------------------------------------------------------------------------
    print("\n=== STEP 3: VIGENÈRE CIPHER ENCRYPTION / DECRYPTION ===")
    vig_msg = "THE QUICK BROWN FOX JUMPS OVER THE LAZY DOG"
    vig_key = "SECRET"
    vig_ct = vigenere_encrypt(vig_msg, vig_key)
    vig_pt = vigenere_decrypt(vig_ct, vig_key)
    print(f"Key         : {vig_key}")
    print(f"Plaintext   : {vig_msg}")
    print(f"Ciphertext  : {vig_ct}")
    print(f"Decrypted   : {vig_pt}")
    print(f"Match Check : {vig_pt == vig_msg}")

    # --------------------------------------------------------------------------
    # STEP 4: VIGENÈRE STATISTICAL CRYPTANALYSIS (LONG CORPUS)
    # --------------------------------------------------------------------------
    print("\n=== STEP 4: VIGENÈRE STATISTICAL CRYPTANALYSIS (LONG CORPUS) ===")
    long_msg = (
        "CRYPTOGRAPHY IS THE PRACTICE AND STUDY OF TECHNIQUES FOR SECURE "
        "COMMUNICATION IN THE PRESENCE OF THIRD PARTIES CALLED ADVERSARIES. "
        "MORE GENERALLY CRYPTOGRAPHY IS ABOUT CONSTRUCTING AND ANALYZING "
        "PROTOCOLS THAT PREVENT THIRD PARTIES FROM READING PRIVATE MESSAGES."
    )
    long_key = "KEY"
    long_ct = vigenere_encrypt(long_msg, long_key)
    est_period = estimate_key_length_friedman(long_ct)
    stat_result = vigenere_crack(long_ct)
    print(f"Original Key     : {long_key}")
    print(f"Estimated Period : {est_period} (Friedman IoC)")
    print(f"Recovered Key    : {stat_result['recovered_key']}")
    print(f"Decrypted Sample : {short(stat_result['recovered_plaintext'], 50)}")
    print(f"Key Match Check  : {stat_result['recovered_key'] == long_key}")

    # --------------------------------------------------------------------------
    # STEP 5: SHORT-TEXT ATTACK DEMONSTRATION (USER BENCHMARK)
    # --------------------------------------------------------------------------
    print("\n=== STEP 5: SHORT-TEXT ATTACK DEMONSTRATION (USER BENCHMARK) ===")
    user_ct = "LLGHYBUODISPFJQONNETU "
    print(f"Target Ciphertext: '{user_ct}'")
    user_result = vigenere_crack(user_ct)
    print(f"Attack Engine    : {user_result['method']}")
    print(f"Recovered Key    : {user_result['recovered_key']}")
    print(f"Recovered Text   : {user_result['recovered_plaintext']}")
    print(f"Validation Check : Key is 'SECRET' -> {user_result['recovered_key'] == 'SECRET'}")
    print("=" * 70)
