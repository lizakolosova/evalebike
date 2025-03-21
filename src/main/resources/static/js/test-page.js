// Function to fetch the test report data
function fetchTestReport() {
    document.getElementById('loadingSpinner').style.display = 'block';
    document.getElementById('reportSection').style.display = 'none';

    fetch('/api/test-report')
        .then(response => response.text())
        .then(data => {
            document.getElementById('testReport').textContent = data;
            document.getElementById('loadingSpinner').style.display = 'none';
            document.getElementById('reportSection').style.display = 'block';
        })
        .catch(error => {
            console.error('Error fetching test report:', error);
            document.getElementById('loadingSpinner').style.display = 'none';
            document.getElementById('reportSection').style.display = 'block';
            document.getElementById('testReport').textContent = 'Error loading test report data.';
        });
}

// Function to toggle the visibility of the report section
function toggleReportView() {
    const reportSection = document.getElementById('reportSection');
    const toggleButton = document.getElementById('toggleButton');

    if (reportSection.style.display === 'none') {
        reportSection.style.display = 'block';
        toggleButton.innerHTML = '<i class="fas fa-eye-slash me-2"></i>Hide Test Report';
    } else {
        reportSection.style.display = 'none';
        toggleButton.innerHTML = '<i class="fas fa-eye me-2"></i>Show Test Report';
    }
}

// Execute fetch test report when the page loads and show results immediately
document.addEventListener('DOMContentLoaded', function() {
    fetchTestReport();
});