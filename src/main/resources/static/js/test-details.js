document.addEventListener('DOMContentLoaded', () => {

    // Toggle details section
    const toggleBtn = document.getElementById('toggle-details-btn');
    const detailsSection = document.getElementById('rating-details');

    toggleBtn.addEventListener('click', () => {
        detailsSection.classList.toggle('expanded');

        const isExpanded = detailsSection.classList.contains('expanded');
        toggleBtn.setAttribute('title', isExpanded ? 'Hide Info' : 'More Info');
    });


    // Get rating text element (must come before using it!)
    const ratingTextEl = document.getElementById('rating-text');
    const batteryScore = ratingTextEl.dataset.batteryScore;
    const deviationScore = ratingTextEl.dataset.deviationScore;

    // Inject actual scores into details section
    document.getElementById('battery-score').textContent = batteryScore ?? '--';
    document.getElementById('deviation-score').textContent = deviationScore ?? '--';

    // QR Code generation
    const qrImage = document.getElementById('qrCodeImage');
    const currentURL = window.location.href;
    const qrAPI = `https://api.qrserver.com/v1/create-qr-code/?data=${encodeURIComponent(currentURL)}&size=250x250`;
    qrImage.src = qrAPI;

    // Rating animation
    const rating = ratingTextEl.dataset.rating;
    const ratingDescEl = document.getElementById('rating-description');
    const arrow = document.getElementById('rating-arrow');

    const positions = {
        'F': 5,
        'D': 28,
        'C': 42,
        'B': 57,
        'A': 71,
        'A+': 85
    };

    const texts = {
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
                if (texts[rating]) {
                    ratingTextEl.textContent = texts[rating][0];
                    ratingDescEl.textContent = texts[rating][1];
                }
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