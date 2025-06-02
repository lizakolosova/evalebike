document.addEventListener('DOMContentLoaded', () => {
    const toggleBtn = document.getElementById('toggle-details-btn');
    const detailsSection = document.getElementById('rating-details');
    const ratingTextEl = document.getElementById('rating-text');
    const batteryScoreEl = document.getElementById('battery-score');
    const deviationScoreEl = document.getElementById('deviation-score');
    const qrImage = document.getElementById('qrCodeImage');
    const ratingDescEl = document.getElementById('rating-description');
    const arrow = document.getElementById('rating-arrow');

    toggleBtn.addEventListener('click', () => {
        detailsSection.classList.toggle('expanded');
        const isExpanded = detailsSection.classList.contains('expanded');
        toggleBtn.setAttribute('title', isExpanded ? 'Hide Info' : 'More Info');
    });

    const { batteryScore, deviationScore, rating } = ratingTextEl.dataset;
    batteryScoreEl.textContent = batteryScore ?? '--';
    deviationScoreEl.textContent = deviationScore ?? '--';

    const currentURL = window.location.href;
    qrImage.src = `https://api.qrserver.com/v1/create-qr-code/?data=${encodeURIComponent(currentURL)}&size=250x250`;

    const positions = { F: 5, D: 28, C: 42, B: 57, A: 71, 'A+': 85 };
    const descriptions = {
        'A+': ['Excellent', 'Top-tier performance and quality. Ready for any ride!'],
        'A': ['Very Good', 'Great condition with solid performance and features.'],
        'B': ['Good', 'Reliable with some areas to improve.'],
        'C': ['Fair', 'Usable but some components may need attention.'],
        'D': ['Below Average', 'Consider service soon. Safety may be impacted.'],
        'F': ['Poor', 'Unsafe condition. Do not ride without servicing.']
    };

    const target = positions[rating] ?? 5;
    let current = 0;

    const interval = setInterval(() => {
        if (current >= target) {
            clearInterval(interval);
            setTimeout(() => {
                const [title, desc] = descriptions[rating] ?? ['Unknown', 'Rating not available.'];
                ratingTextEl.textContent = title;
                ratingDescEl.textContent = desc;

                ratingTextEl.style.opacity = 1;
                ratingTextEl.style.transform = 'translateY(0)';
                ratingDescEl.style.opacity = 1;
                ratingDescEl.style.transform = 'translateY(0)';
            }, 300);
        } else {
            current += 1;
            arrow.style.left = current + '%';
        }
    }, 15);
});
