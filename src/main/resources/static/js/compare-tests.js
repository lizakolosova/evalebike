 document.addEventListener('DOMContentLoaded', function() {
    const selector = document.getElementById('statSelector');
    const statLabels = {
    average: 'Averages',
    stddev: 'Std Dev',
    min: 'Min',
    max: 'Max'
};
    function updateStatsDisplay() {
    const selected = selector.value;
    document.querySelectorAll('.stat-value').forEach(el => el.style.display = 'none');
    document.querySelectorAll('.stat-' + selected).forEach(el => el.style.display = 'inline');

    document.getElementById('statLabel1').textContent = statLabels[selected];
    document.getElementById('statLabel2').textContent = statLabels[selected];
}
    selector.addEventListener('change', updateStatsDisplay);
    updateStatsDisplay();
});

