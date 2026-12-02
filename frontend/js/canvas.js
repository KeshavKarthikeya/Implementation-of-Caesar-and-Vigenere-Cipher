/**
 * canvas.js – Animated cipher-wheel background on the hero canvas.
 * Floating random letters drift upward, fading in and out.
 */

(function () {
    const canvas  = document.getElementById('cipherCanvas');
    if (!canvas) return;
    const ctx     = canvas.getContext('2d');
    const ALPHA   = 'ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789';
    const COLORS  = ['#60a5fa', '#a78bfa', '#34d399', '#fb923c', '#f472b6'];
    let   particles = [];

    function resize() {
        canvas.width  = canvas.offsetWidth;
        canvas.height = canvas.offsetHeight;
    }

    function randomBetween(a, b) { return a + Math.random() * (b - a); }

    function spawnParticle() {
        return {
            x:     randomBetween(0, canvas.width),
            y:     randomBetween(canvas.height * 0.1, canvas.height),
            vx:    randomBetween(-0.3, 0.3),
            vy:    randomBetween(-0.6, -1.4),
            char:  ALPHA[Math.floor(Math.random() * ALPHA.length)],
            size:  randomBetween(10, 26),
            color: COLORS[Math.floor(Math.random() * COLORS.length)],
            alpha: 0,
            life:  0,
            maxLife: randomBetween(180, 360),
        };
    }

    function init() {
        particles = [];
        for (let i = 0; i < 70; i++) {
            const p = spawnParticle();
            p.life = randomBetween(0, p.maxLife);  // stagger
            particles.push(p);
        }
    }

    function draw() {
        ctx.clearRect(0, 0, canvas.width, canvas.height);
        particles.forEach(p => {
            const progress = p.life / p.maxLife;
            p.alpha = progress < 0.2 ? progress / 0.2
                    : progress > 0.8 ? (1 - progress) / 0.2
                    : 1;

            ctx.globalAlpha = p.alpha * 0.55;
            ctx.font = `${p.size}px 'JetBrains Mono', monospace`;
            ctx.fillStyle = p.color;
            ctx.fillText(p.char, p.x, p.y);

            p.x    += p.vx;
            p.y    += p.vy;
            p.life += 1;

            // Occasionally mutate the character
            if (Math.random() < 0.015) {
                p.char = ALPHA[Math.floor(Math.random() * ALPHA.length)];
            }

            if (p.life >= p.maxLife) {
                Object.assign(p, spawnParticle());
                p.y = canvas.height + 20;
                p.life = 0;
            }
        });
        ctx.globalAlpha = 1;
        requestAnimationFrame(draw);
    }

    // Init + resize handler
    resize();
    init();
    draw();
    window.addEventListener('resize', () => { resize(); });
})();
