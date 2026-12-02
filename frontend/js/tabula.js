/**
 * tabula.js – Builds the Vigenère Tabula Recta table and wires up
 * hover / click highlighting.
 */

(function () {
    const thead = document.getElementById('tabulaHead');
    const tbody = document.getElementById('tabulaBody');
    if (!thead || !tbody) return;

    // ── Build the 27×27 table ──────────────────────────────────────────────

    // Header row: blank corner + A..Z
    const hRow = document.createElement('tr');
    const corner = document.createElement('th');
    corner.setAttribute('scope', 'col');
    corner.textContent = '';
    hRow.appendChild(corner);

    for (let c = 0; c < 26; c++) {
        const th = document.createElement('th');
        th.setAttribute('scope', 'col');
        th.textContent = String.fromCharCode(65 + c);
        th.dataset.col = c;
        hRow.appendChild(th);
    }
    thead.appendChild(hRow);

    // Body rows
    for (let r = 0; r < 26; r++) {
        const tr = document.createElement('tr');
        tr.dataset.row = r;

        // Row header
        const rh = document.createElement('th');
        rh.setAttribute('scope', 'row');
        rh.textContent = String.fromCharCode(65 + r);
        rh.dataset.row = r;
        tr.appendChild(rh);

        for (let c = 0; c < 26; c++) {
            const td = document.createElement('td');
            td.textContent = String.fromCharCode(65 + (r + c) % 26);
            td.dataset.row = r;
            td.dataset.col = c;
            tr.appendChild(td);
        }
        tbody.appendChild(tr);
    }

    // ── Highlighting API ─────────────────────────────────────────────────────

    /**
     * Highlight a specific (row, col) cell in the table.
     * row = key letter index (0-25), col = plaintext letter index (0-25).
     */
    function highlight(row, col) {
        clearHighlight();
        if (row < 0 || row > 25 || col < 0 || col > 25) return;

        // Row cells
        const allCells = tbody.querySelectorAll(`[data-row="${row}"]`);
        allCells.forEach(td => td.classList.add('row-highlight'));

        // Col cells
        const colCells = tbody.querySelectorAll(`[data-col="${col}"]`);
        colCells.forEach(td => td.classList.add('col-highlight'));

        // Intersection
        const cell = tbody.querySelector(`[data-row="${row}"][data-col="${col}"]`);
        if (cell) {
            cell.classList.add('cell-highlight');
            cell.classList.remove('row-highlight', 'col-highlight');
            cell.scrollIntoView({ block: 'nearest', behavior: 'smooth' });
        }
    }

    function clearHighlight() {
        tbody.querySelectorAll('.row-highlight, .col-highlight, .cell-highlight')
             .forEach(el => el.classList.remove('row-highlight', 'col-highlight', 'cell-highlight'));
    }

    // Hover: highlight cell under mouse
    tbody.addEventListener('mouseover', e => {
        const td = e.target.closest('td');
        if (!td) return;
        const r = parseInt(td.dataset.row, 10);
        const c = parseInt(td.dataset.col, 10);
        highlight(r, c);
    });
    tbody.addEventListener('mouseleave', clearHighlight);

    // Expose API globally for Vigenère tool
    window.tabulaHighlight = highlight;
    window.tabulaClear     = clearHighlight;
})();
