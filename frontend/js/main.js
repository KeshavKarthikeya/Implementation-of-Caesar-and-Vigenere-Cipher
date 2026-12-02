/**
 * main.js – All UI wiring: navbar, theme, accordions, cipher tools,
 *           cryptanalysis lab, frequency chart, scroll animations.
 */

/* ═══════════════════════════════════════════════════════════
   UTILITIES
═══════════════════════════════════════════════════════════ */

/** Show a toast notification for `ms` milliseconds. */
function showToast(msg, ms = 2200) {
    const toast = document.getElementById('toast');
    toast.textContent = msg;
    toast.classList.add('show');
    setTimeout(() => toast.classList.remove('show'), ms);
}

/** Show/hide an error element. */
function setError(el, msg) {
    if (!el) return;
    if (msg) {
        el.textContent = '⚠ ' + msg;
        el.hidden = false;
    } else {
        el.textContent = '';
        el.hidden = true;
    }
}

/** Set loading state on a button: show/hide spinner, enable/disable. */
function setLoading(btn, loading) {
    const spinner = btn.querySelector('.btn-spinner');
    const label   = btn.querySelector('span');
    if (loading) {
        if (spinner) spinner.hidden = false;
        if (label)  label.style.opacity = '0.5';
        btn.disabled = true;
    } else {
        if (spinner) spinner.hidden = true;
        if (label)  label.style.opacity = '1';
        btn.disabled = false;
    }
}

/** Copy text to clipboard and flash the copy button. */
async function copyToClipboard(text, btn) {
    if (!text || text === '—') return;
    try {
        await navigator.clipboard.writeText(text);
        btn.classList.add('copied');
        showToast('✓ Copied to clipboard');
        setTimeout(() => btn.classList.remove('copied'), 1500);
    } catch {
        showToast('Failed to copy — please copy manually');
    }
}

/** Build the English frequency bar preview in the accordion. */
function buildFreqPreview() {
    const container = document.getElementById('freqPreview');
    if (!container) return;
    const freqs = [8.2,1.5,2.8,4.3,12.7,2.2,2.0,6.1,7.0,0.15,0.77,4.0,2.4,6.7,7.5,1.9,0.1,6.0,6.3,9.1,2.8,0.98,2.4,0.15,2.0,0.074];
    const max = Math.max(...freqs);
    freqs.forEach(f => {
        const bar = document.createElement('div');
        bar.className = 'freq-bar';
        bar.style.height = (f / max * 100) + '%';
        bar.title = f + '%';
        container.appendChild(bar);
    });
}

/** Build the Caesar alphabet rows in the Learn section. */
function buildCaesarAlpha() {
    const plain  = document.getElementById('caesarPlainAlpha');
    const cipher = document.getElementById('caesarCipherAlpha');
    if (!plain || !cipher) return;
    const shift = 3;
    for (let i = 0; i < 26; i++) {
        const pc = document.createElement('div');
        pc.className = 'alpha-cell';
        pc.textContent = String.fromCharCode(65 + i);
        plain.appendChild(pc);

        const cc = document.createElement('div');
        cc.className = 'alpha-cell';
        cc.textContent = String.fromCharCode(65 + (i + shift) % 26);
        cipher.appendChild(cc);
    }
}

/* ═══════════════════════════════════════════════════════════
   NAVBAR
═══════════════════════════════════════════════════════════ */

(function initNavbar() {
    const navbar    = document.getElementById('navbar');
    const hamburger = document.getElementById('navHamburger');
    const navLinks  = document.getElementById('navLinks');

    // Scroll → add scrolled class + active link
    const sections = document.querySelectorAll('section[id]');
    window.addEventListener('scroll', () => {
        navbar.classList.toggle('scrolled', window.scrollY > 20);

        let current = '';
        sections.forEach(s => {
            if (window.scrollY >= s.offsetTop - 120) current = s.id;
        });
        document.querySelectorAll('.nav-link').forEach(a => {
            a.classList.toggle('active', a.getAttribute('href') === '#' + current);
        });
    }, { passive: true });

    // Hamburger toggle
    hamburger.addEventListener('click', () => {
        navLinks.classList.toggle('open');
        const open = navLinks.classList.contains('open');
        hamburger.setAttribute('aria-expanded', open);
        hamburger.querySelectorAll('span').forEach((s, i) => {
            if (open) {
                if (i === 0) s.style.transform = 'rotate(45deg) translate(5px, 5px)';
                if (i === 1) s.style.opacity = '0';
                if (i === 2) s.style.transform = 'rotate(-45deg) translate(5px, -5px)';
            } else {
                s.style.transform = '';
                s.style.opacity = '';
            }
        });
    });

    // Close nav when a link is clicked
    navLinks.querySelectorAll('a').forEach(a => {
        a.addEventListener('click', () => {
            navLinks.classList.remove('open');
            hamburger.querySelectorAll('span').forEach(s => { s.style.transform = ''; s.style.opacity = ''; });
        });
    });
})();

/* ═══════════════════════════════════════════════════════════
   THEME TOGGLE
═══════════════════════════════════════════════════════════ */

(function initTheme() {
    const btn  = document.getElementById('themeToggle');
    const body = document.getElementById('page-body');
    const icon = btn.querySelector('.theme-icon');

    const saved = localStorage.getItem('cipher-theme') || 'light';
    if (saved === 'dark') { body.classList.replace('light-mode', 'dark-mode'); icon.textContent = '☀️'; }

    btn.addEventListener('click', () => {
        const isDark = body.classList.contains('dark-mode');
        body.classList.toggle('dark-mode', !isDark);
        body.classList.toggle('light-mode', isDark);
        icon.textContent = isDark ? '🌙' : '☀️';
        localStorage.setItem('cipher-theme', isDark ? 'light' : 'dark');

        // Re-render frequency chart with new colours
        if (window.freqChartInstance) {
            updateChartTheme();
        }
    });
})();

/* ═══════════════════════════════════════════════════════════
   SCROLL REVEAL
═══════════════════════════════════════════════════════════ */

(function initReveal() {
    const targets = document.querySelectorAll('.section-header, .tool-card, .accordion-card, .about-card, .compare-table-wrap');
    targets.forEach(el => el.classList.add('reveal'));

    const io = new IntersectionObserver(entries => {
        entries.forEach(e => { if (e.isIntersecting) { e.target.classList.add('visible'); io.unobserve(e.target); } });
    }, { threshold: 0.12 });

    targets.forEach(t => io.observe(t));
})();

/* ═══════════════════════════════════════════════════════════
   ACCORDIONS
═══════════════════════════════════════════════════════════ */

(function initAccordion() {
    document.querySelectorAll('.accordion-header').forEach(header => {
        header.addEventListener('click', () => {
            const card    = header.closest('.accordion-card');
            const body    = card.querySelector('.accordion-body');
            const isOpen  = header.getAttribute('aria-expanded') === 'true';

            // Close all others
            document.querySelectorAll('.accordion-header').forEach(h => {
                if (h !== header) {
                    h.setAttribute('aria-expanded', 'false');
                    h.closest('.accordion-card').querySelector('.accordion-body').classList.remove('open');
                }
            });

            header.setAttribute('aria-expanded', !isOpen);
            body.classList.toggle('open', !isOpen);
        });
    });
})();

/* ═══════════════════════════════════════════════════════════
   TABS (Cryptanalysis Lab)
═══════════════════════════════════════════════════════════ */

(function initTabs() {
    document.querySelectorAll('.tab-btn').forEach(btn => {
        btn.addEventListener('click', () => {
            const targetId = btn.dataset.tab;
            document.querySelectorAll('.tab-btn').forEach(b => {
                b.classList.toggle('active', b === btn);
                b.setAttribute('aria-selected', b === btn);
            });
            document.querySelectorAll('.tab-panel').forEach(p => {
                p.classList.toggle('active', p.id === targetId);
            });
        });
    });
})();

/* ═══════════════════════════════════════════════════════════
   CHAR COUNTER
═══════════════════════════════════════════════════════════ */

function wireCharCounter(textareaId, counterId) {
    const ta = document.getElementById(textareaId);
    const ct = document.getElementById(counterId);
    if (!ta || !ct) return;
    ta.addEventListener('input', () => { ct.textContent = ta.value.length + ' / 5000'; });
}
wireCharCounter('caesarInput',   'caesarCharCount');
wireCharCounter('vigenereInput', 'vigenereCharCount');

/* ═══════════════════════════════════════════════════════════
   CAESAR CIPHER TOOL
═══════════════════════════════════════════════════════════ */

(function initCaesarTool() {
    const input      = document.getElementById('caesarInput');
    const shiftRange = document.getElementById('caesarShift');
    const shiftVal   = document.getElementById('caesarShiftVal');
    const encBtn     = document.getElementById('caesarEncryptBtn');
    const decBtn     = document.getElementById('caesarDecryptBtn');
    const clearBtn   = document.getElementById('caesarClearBtn');
    const output     = document.getElementById('caesarOutput');
    const copyBtn    = document.getElementById('caesarCopyBtn');
    const errorEl    = document.getElementById('caesarError');

    // Slider feedback
    shiftRange.addEventListener('input', () => {
        const v = shiftRange.value;
        shiftVal.textContent = v;
        // Update gradient fill
        const pct = ((v - 1) / 24 * 100).toFixed(1);
        shiftRange.style.background =
            `linear-gradient(to right, var(--clr-primary) ${pct}%, var(--clr-border) ${pct}%)`;
    });
    shiftRange.dispatchEvent(new Event('input'));

    async function run(mode) {
        const text  = input.value.trim();
        const shift = parseInt(shiftRange.value, 10);
        setError(errorEl, '');

        if (!text) { setError(errorEl, 'Please enter some text.'); return; }

        const btn = mode === 'encrypt' ? encBtn : decBtn;
        setLoading(btn, true);
        try {
            const data = mode === 'encrypt'
                ? await caesarEncrypt(text, shift)
                : await caesarDecrypt(text, shift);
            output.textContent = data.result;
        } catch (err) {
            setError(errorEl, err.message);
        } finally {
            setLoading(btn, false);
        }
    }

    encBtn.addEventListener('click', () => run('encrypt'));
    decBtn.addEventListener('click', () => run('decrypt'));
    clearBtn.addEventListener('click', () => {
        input.value = ''; output.textContent = '—'; setError(errorEl, '');
        document.getElementById('caesarCharCount').textContent = '0 / 5000';
    });
    copyBtn.addEventListener('click', () => copyToClipboard(output.textContent, copyBtn));

    // Allow Enter in textarea to stay (shift+enter for new line is default)
})();

/* ═══════════════════════════════════════════════════════════
   VIGENÈRE CIPHER TOOL
═══════════════════════════════════════════════════════════ */

(function initVigenereTool() {
    const input    = document.getElementById('vigenereInput');
    const keyInput = document.getElementById('vigenereKey');
    const encBtn   = document.getElementById('vigenereEncryptBtn');
    const decBtn   = document.getElementById('vigenereDecryptBtn');
    const clearBtn = document.getElementById('vigenereClearBtn');
    const output   = document.getElementById('vigenereOutput');
    const copyBtn  = document.getElementById('vigenereCopyBtn');
    const errorEl  = document.getElementById('vigenereError');

    // Key input validation – strip non-letters live
    keyInput.addEventListener('input', () => {
        const clean = keyInput.value.replace(/[^a-zA-Z]/g, '').toUpperCase();
        if (keyInput.value !== clean) keyInput.value = clean;
    });

    async function run(mode) {
        const text = input.value.trim();
        const key  = keyInput.value.trim();
        setError(errorEl, '');

        if (!text) { setError(errorEl, 'Please enter some text.'); return; }
        if (!key)  { setError(errorEl, 'Please enter a keyword.'); return; }
        if (!/^[a-zA-Z]+$/.test(key)) { setError(errorEl, 'Keyword must contain only letters.'); return; }

        const btn = mode === 'encrypt' ? encBtn : decBtn;
        setLoading(btn, true);
        try {
            const data = mode === 'encrypt'
                ? await vigenereEncrypt(text, key)
                : await vigenereDecrypt(text, key);
            output.textContent = data.result;

            // Highlight tabula recta for the first cipher letter pair
            highlightFirstPair(text, key, mode);
        } catch (err) {
            setError(errorEl, err.message);
        } finally {
            setLoading(btn, false);
        }
    }

    /**
     * Highlight the tabula recta cell for the first letter of the result.
     * row = key letter index, col = plaintext letter index (for encrypt)
     */
    function highlightFirstPair(text, key, mode) {
        if (!window.tabulaHighlight) return;
        const letters = text.replace(/[^a-zA-Z]/g, '').toUpperCase();
        const kUpper  = key.toUpperCase();
        if (!letters.length) return;

        const pIdx = letters.charCodeAt(0) - 65;  // plaintext col
        const kIdx = kUpper.charCodeAt(0) - 65;   // key row

        if (mode === 'encrypt') {
            window.tabulaHighlight(kIdx, pIdx);  // row = key, col = plain
        } else {
            // For decrypt: row = key, intersection gives plain
            window.tabulaHighlight(kIdx, pIdx);
        }

        // Auto-scroll to tabula
        document.querySelector('.tabula-section')?.scrollIntoView({ behavior: 'smooth', block: 'nearest' });
    }

    encBtn.addEventListener('click', () => run('encrypt'));
    decBtn.addEventListener('click', () => run('decrypt'));
    clearBtn.addEventListener('click', () => {
        input.value = ''; output.textContent = '—'; setError(errorEl, '');
        window.tabulaClear?.();
        document.getElementById('vigenereCharCount').textContent = '0 / 5000';
    });
    copyBtn.addEventListener('click', () => copyToClipboard(output.textContent, copyBtn));
})();

/* ═══════════════════════════════════════════════════════════
   CRYPTANALYSIS – CAESAR
═══════════════════════════════════════════════════════════ */

(function initCaesarLab() {
    const input     = document.getElementById('caesarCrackInput');
    const bruteBtn  = document.getElementById('caesarBruteBtn');
    const crackBtn  = document.getElementById('caesarCrackBtn');
    const resultDiv = document.getElementById('caesarCrackResult');
    const errorEl   = document.getElementById('caesarCrackError');
    const tbody     = document.getElementById('bruteForceBody');

    function renderBruteTable(rows) {
        tbody.innerHTML = '';
        rows.forEach(row => {
            const tr = document.createElement('tr');
            if (row.bestMatch) tr.classList.add('best-row');
            const preview = row.text.length > 80 ? row.text.slice(0, 80) + '…' : row.text;
            tr.innerHTML = `
                <td>${row.bestMatch ? '⭐ ' : ''}${row.shift}</td>
                <td>${row.chiSquared.toFixed(2)}</td>
                <td style="font-family:var(--font-mono);max-width:400px;overflow:hidden;text-overflow:ellipsis;white-space:nowrap;">${escHtml(preview)}</td>
            `;
            tbody.appendChild(tr);
        });
    }

    bruteBtn.addEventListener('click', async () => {
        const text = input.value.trim();
        setError(errorEl, '');
        if (!text) { setError(errorEl, 'Please enter ciphertext.'); return; }

        setLoading(bruteBtn, true);
        try {
            const data = await caesarBruteForce(text);
            document.getElementById('bestShiftVal').textContent  = data.bestShift;
            document.getElementById('bestChiVal').textContent    = '—';
            document.getElementById('bestDecryptVal').textContent = data.bestText;
            renderBruteTable(data.rows);
            resultDiv.hidden = false;
        } catch (err) {
            setError(errorEl, err.message);
        } finally {
            setLoading(bruteBtn, false);
        }
    });

    crackBtn.addEventListener('click', async () => {
        const text = input.value.trim();
        setError(errorEl, '');
        if (!text) { setError(errorEl, 'Please enter ciphertext.'); return; }

        setLoading(crackBtn, true);
        try {
            const data = await caesarCrack(text);
            document.getElementById('bestShiftVal').textContent  = data.mostLikelyShift;
            document.getElementById('bestChiVal').textContent    = data.chiSquared?.toFixed(2) ?? '—';
            document.getElementById('bestDecryptVal').textContent = data.decryptedText;
            renderBruteTable(data.allShifts);
            resultDiv.hidden = false;
        } catch (err) {
            setError(errorEl, err.message);
        } finally {
            setLoading(crackBtn, false);
        }
    });
})();

/* ═══════════════════════════════════════════════════════════
   CRYPTANALYSIS – VIGENÈRE
═══════════════════════════════════════════════════════════ */

(function initVigenereLab() {
    const input     = document.getElementById('vigenereCrackInput');
    const crackBtn  = document.getElementById('vigenereCrackBtn');
    const resultDiv = document.getElementById('vigenereCrackResult');
    const errorEl   = document.getElementById('vigenereCrackError');

    crackBtn.addEventListener('click', async () => {
        const text = input.value.trim();
        setError(errorEl, '');
        if (!text) { setError(errorEl, 'Please enter ciphertext.'); return; }

        setLoading(crackBtn, true);
        try {
            const data = await vigenereCrack(text);

            document.getElementById('vigenereKeyVal').textContent     = data.recoveredKey;
            document.getElementById('vigenereKeyLenVal').textContent  = data.estimatedKeyLength;
            document.getElementById('vigenereDecryptedVal').textContent = data.decryptedText;

            // Kasiski list
            const kasiskiList = document.getElementById('kasiskiList');
            kasiskiList.innerHTML = '';
            if (data.kasiskiMatches?.length) {
                data.kasiskiMatches.forEach(m => {
                    const div = document.createElement('div');
                    div.className = 'kasiski-item';
                    div.textContent = m;
                    kasiskiList.appendChild(div);
                });
            } else {
                kasiskiList.innerHTML = '<div class="kasiski-item">No repeated trigrams found (text may be too short).</div>';
            }

            // IoC table
            const iocBody = document.getElementById('iocTableBody');
            iocBody.innerHTML = '';
            const ENGLISH_IOC = 0.0667;
            if (data.iocTable) {
                data.iocTable.forEach(entry => {
                    const isBest = entry.keyLength === data.estimatedKeyLength;
                    const tr = document.createElement('tr');
                    if (isBest) tr.classList.add('best-row');
                    const quality = Math.min(1, entry.indexOfCoincidence / ENGLISH_IOC);
                    const pct = (quality * 100).toFixed(0);
                    tr.innerHTML = `
                        <td>${isBest ? '⭐ ' : ''}${entry.keyLength}</td>
                        <td>${entry.indexOfCoincidence.toFixed(4)}</td>
                        <td>
                            <div class="ioc-quality">
                                <div class="ioc-quality-fill" style="width:${pct}%"></div>
                            </div>
                            <span style="font-size:0.78rem;margin-left:6px;">${pct}%</span>
                        </td>
                    `;
                    iocBody.appendChild(tr);
                });
            }

            // Explanation
            document.getElementById('explanationBox').textContent = data.explanation ?? '';

            resultDiv.hidden = false;
        } catch (err) {
            setError(errorEl, err.message);
        } finally {
            setLoading(crackBtn, false);
        }
    });
})();

/* ═══════════════════════════════════════════════════════════
   FREQUENCY CHART (Chart.js)
═══════════════════════════════════════════════════════════ */

// Standard English letter frequencies (A-Z)
const ENGLISH_FREQS = [8.2,1.5,2.8,4.3,12.7,2.2,2.0,6.1,7.0,0.15,0.77,4.0,2.4,6.7,7.5,1.9,0.1,6.0,6.3,9.1,2.8,0.98,2.4,0.15,2.0,0.074];
const LABELS = 'ABCDEFGHIJKLMNOPQRSTUVWXYZ'.split('');

function computeFreq(text) {
    const counts = new Array(26).fill(0);
    let total = 0;
    for (const ch of text.toUpperCase()) {
        const idx = ch.charCodeAt(0) - 65;
        if (idx >= 0 && idx < 26) { counts[idx]++; total++; }
    }
    return total === 0 ? counts : counts.map(c => (c / total * 100));
}

function getChartColors() {
    const dark = document.body.classList.contains('dark-mode');
    return {
        grid:   dark ? 'rgba(255,255,255,.07)' : 'rgba(0,0,0,.06)',
        text:   dark ? '#a8b4d0' : '#4a5270',
    };
}

function updateChartTheme() {
    if (!window.freqChartInstance) return;
    const { grid, text } = getChartColors();
    const chart = window.freqChartInstance;
    chart.options.scales.x.grid.color   = grid;
    chart.options.scales.y.grid.color   = grid;
    chart.options.scales.x.ticks.color  = text;
    chart.options.scales.y.ticks.color  = text;
    chart.update();
}

(function initFreqChart() {
    const btn    = document.getElementById('analyseFreqBtn');
    const input  = document.getElementById('freqInput');
    const canvas = document.getElementById('freqChart');
    if (!btn || !canvas) return;

    let chart = null;

    btn.addEventListener('click', () => {
        const text = input.value.trim();
        if (!text) { showToast('Please enter some text first.'); return; }

        const cipherFreqs = computeFreq(text);
        const { grid, text: textColor } = getChartColors();

        if (chart) chart.destroy();

        chart = new Chart(canvas, {
            type: 'bar',
            data: {
                labels: LABELS,
                datasets: [
                    {
                        label: 'Input Text (%)',
                        data: cipherFreqs.map(v => +v.toFixed(2)),
                        backgroundColor: 'rgba(37,99,235,.7)',
                        borderColor:     '#2563eb',
                        borderWidth: 1,
                        borderRadius: 4,
                    },
                    {
                        label: 'Standard English (%)',
                        data: ENGLISH_FREQS,
                        backgroundColor: 'rgba(124,58,237,.45)',
                        borderColor:     '#7c3aed',
                        borderWidth: 1,
                        borderRadius: 4,
                    },
                ],
            },
            options: {
                responsive: true,
                maintainAspectRatio: false,
                animation: { duration: 600, easing: 'easeInOutQuart' },
                plugins: {
                    legend: { labels: { color: textColor, font: { family: 'Inter', size: 12 } } },
                    tooltip: {
                        callbacks: {
                            label: ctx => `${ctx.dataset.label}: ${ctx.formattedValue}%`,
                        },
                    },
                },
                scales: {
                    x: {
                        grid: { color: grid },
                        ticks: { color: textColor, font: { family: 'Inter' } },
                    },
                    y: {
                        grid: { color: grid },
                        ticks: { color: textColor, font: { family: 'Inter' }, callback: v => v + '%' },
                        title: { display: true, text: 'Frequency (%)', color: textColor },
                    },
                },
            },
        });
        window.freqChartInstance = chart;
    });
})();

/* ═══════════════════════════════════════════════════════════
   ESCAPE HTML helper
═══════════════════════════════════════════════════════════ */

function escHtml(str) {
    return str.replace(/&/g,'&amp;').replace(/</g,'&lt;').replace(/>/g,'&gt;');
}

/* ═══════════════════════════════════════════════════════════
   INIT
═══════════════════════════════════════════════════════════ */

document.addEventListener('DOMContentLoaded', () => {
    buildFreqPreview();
    buildCaesarAlpha();
});
