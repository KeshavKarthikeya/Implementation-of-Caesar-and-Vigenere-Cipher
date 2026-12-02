/**
 * api.js – All fetch calls to the Spring Boot REST API.
 *
 * BASE_URL is set to the local server; change if deploying elsewhere.
 */

const BASE_URL = (typeof window !== 'undefined' && window.location.protocol.startsWith('http'))
    ? `${window.location.origin}/api`
    : 'http://localhost:8080/api';

/**
 * Generic POST helper.
 * @param {string} path   – e.g. '/caesar/encrypt'
 * @param {object} body   – request payload
 * @returns {Promise<object>} – parsed ApiResponse JSON
 */
async function apiPost(path, body) {
    const res = await fetch(BASE_URL + path, {
        method:  'POST',
        headers: { 'Content-Type': 'application/json' },
        body:    JSON.stringify(body),
    });
    const json = await res.json();
    if (!res.ok || !json.success) {
        throw new Error(json.message || `HTTP ${res.status}`);
    }
    return json.data;
}

/* ── Caesar API ──────────────────────────────────────────── */

async function caesarEncrypt(text, shift) {
    return apiPost('/caesar/encrypt', { text, shift });
}

async function caesarDecrypt(text, shift) {
    return apiPost('/caesar/decrypt', { text, shift });
}

async function caesarBruteForce(text) {
    return apiPost('/caesar/bruteforce', { text });
}

async function caesarCrack(text) {
    return apiPost('/caesar/crack', { text });
}

/* ── Vigenère API ────────────────────────────────────────── */

async function vigenereEncrypt(text, key) {
    return apiPost('/vigenere/encrypt', { text, key });
}

async function vigenereDecrypt(text, key) {
    return apiPost('/vigenere/decrypt', { text, key });
}

async function vigenereCrack(text) {
    return apiPost('/vigenere/crack', { text });
}
