let currentChart = null;
let showNormalized = false;
let rawData = [];
let normalizedData = [];
let allCriteria = [];
let currentTestData = null;

const colorPalette = ['red', 'orange', 'yellow', 'green', 'blue', 'purple', 'brown', 'pink', 'gray', 'teal'];

document.addEventListener('DOMContentLoaded', function () {
    const testId = window.location.pathname.split('/').pop();
    fetchTestResult(testId);

    document.getElementById('toggleViewButton').addEventListener('click', toggleView);

    document.getElementById('toggleNormalizationButton').addEventListener('click', function () {
        showNormalized = !showNormalized;
        this.innerHTML = showNormalized
            ? '<i class="fas fa-sliders-h me-2"></i> Show Raw Values'
            : '<i class="fas fa-sliders-h me-2"></i> Show Normalized Values';

        const selectedCriteria = Array.from(document.getElementById('criteriaDropdown').selectedOptions).map(option => option.value);
        const ctx = document.getElementById('resultChart').getContext('2d');
        updateChartAndTable(showNormalized ? normalizedData : rawData, selectedCriteria, ctx);
    });

    document.getElementById('showDeviationBtn').addEventListener('click', function () {
        const vibrationValue = document.getElementById('deviationVibration').textContent || 'N/A';
        document.getElementById('modalDeviationVibration').textContent = vibrationValue;

        const modal = new bootstrap.Modal(document.getElementById('deviationModal'));
        modal.show();
    });

    const showChecksButton = document.getElementById('showChecksButton');
    if (showChecksButton) {
        showChecksButton.addEventListener('click', function() {
            if (currentTestData) {
                populateChecksModal(currentTestData.inspectionResults, currentTestData.functionalChecks);
                const modal = new bootstrap.Modal(document.getElementById('functionalChecksModal'));
                modal.show();
            } else {
                console.warn("Test data not available yet for modal.");
            }
        });
    }

});

const timeOptions = {
    0: 'All',
    1: 1,
    2: 5,
    3: 10,
    4: 60,
    5: 300,
    6: 600
};

function getSelectedInterval() {
    const slider = document.getElementById('timeFilterRange');
    const value = parseInt(slider.value);
    return timeOptions[value] || 'All';
}

function fetchTestResult(testId) {
    document.getElementById('loadingSpinner').style.display = 'block';
    document.getElementById('resultSection').style.display = 'none';
    document.getElementById('errorMessage').style.display = 'none';

    fetch(`/api/techniciantestresult/${testId}`)
        .then(response => {
            if (!response.ok) {
                // If response is not OK, try to read error message from body
                return response.json().then(errorData => {
                    console.log("GMODD: " + response);
                    throw new Error(errorData.error || `HTTP error! status: ${response.status}`);
                });
            }
            return response.json();
        })
        .then(data => {
            if (data.error) {
                document.getElementById('loadingSpinner').style.display = 'none';
                document.getElementById('errorMessage').style.display = 'block';
                document.getElementById('errorText').textContent = data.error;
                console.log("GMODD2: " + data.error);
                console.log("GMODD3: " + data);
            } else {
                document.getElementById('loadingSpinner').style.display = 'none';
                document.getElementById('resultSection').style.display = 'block';

                rawData = data.resultData;
                allCriteria = [...new Set(rawData.map(result => result.column))];
                normalizedData = normalizeData(rawData, allCriteria);

                populateResultGraphAndTable(rawData);

                // Store the fetched data globally for modal use
                currentTestData = data; // Store data in the global variable

                // Fill Customer & Bike Details
                document.getElementById('customerName').textContent = data.customer.name;
                document.getElementById('customerPhone').textContent = data.customer.phoneNumber;
                document.getElementById('bikeBrand').textContent = data.bike.brand;
                document.getElementById('bikeMotorType').textContent = data.bike.motorType;
                document.getElementById('bikeDescription').textContent = data.bike.description;

                // Fill Deviation Details
                document.getElementById('deviationVibration').textContent = data.deviationVibration ?? 'N/A';
            }
        })
        .catch(error => {
            console.error('Error fetching test result:', error);
            document.getElementById('loadingSpinner').style.display = 'none';
            document.getElementById('errorMessage').style.display = 'block';
            document.getElementById('errorText').textContent = 'Error loading test result data: ' + error.message;
        });
}

function populateResultGraphAndTable(resultData) {
    const dropdown = document.getElementById('criteriaDropdown');
    dropdown.innerHTML = '';

    allCriteria.forEach(criterion => {
        const option = document.createElement('option');
        option.value = criterion;
        option.textContent = criterion;
        dropdown.appendChild(option);
    });

    const ctx = document.getElementById('resultChart').getContext('2d');
    if (allCriteria.length > 0) {
        dropdown.options[0].selected = true;
        updateChartAndTable(resultData, [allCriteria[0]], ctx);
    }

    dropdown.addEventListener('change', function () {
        const selectedCriteria = Array.from(this.selectedOptions).map(option => option.value);
        updateChartAndTable(showNormalized ? normalizedData : rawData, selectedCriteria, ctx);
    });

    document.getElementById('timeFilterRange').addEventListener('input', () => {
        document.getElementById('rangeValueLabel').textContent = getSelectedInterval() === 'All'
            ? 'All'
            : `${getSelectedInterval()} seconds`;

        const selectedCriteria = Array.from(dropdown.selectedOptions).map(opt => opt.value);
        updateChartAndTable(showNormalized ? normalizedData : rawData, selectedCriteria, ctx);
    });
}

function updateChartAndTable(data, criteria, ctx) {
    const intervalSec = getSelectedInterval();
    const labels = new Set();
    const datasets = [];
    const allBuckets = {}; // To store bucketed data for table

    criteria.forEach((criterion, index) => {
        const filteredData = data.filter(result => result.column === criterion);
        if (filteredData.length === 0) return;

        let chartData = [];
        let buckets = {};
        if (intervalSec === 'All') {
            chartData = filteredData.map(item => convertToAppropriateType(item.value));
            // Generate labels for each data point
            filteredData.forEach((_, i) => labels.add(`Point ${i + 1}`));
        } else {
            // Bucket data by time interval
            const start = new Date(filteredData[0].timestamp).getTime();
            filteredData.forEach(item => {
                const time = new Date(item.timestamp).getTime();
                const bucketIndex = Math.floor((time - start) / (intervalSec * 1000));
                if (!buckets[bucketIndex]) buckets[bucketIndex] = [];
                buckets[bucketIndex].push(convertToAppropriateType(item.value));
            });

            // Calculate average for each bucket for chart data
            chartData = Object.keys(buckets).map(bucket => {
                const values = buckets[bucket];
                return values.reduce((a, b) => a + b, 0) / values.length;
            });

            // Generate labels for each interval
            for (let i = 0; i < chartData.length; i++) {
                labels.add(`Interval ${i + 1}`);
            }

            allBuckets[criterion] = buckets; // Store buckets for table
        }

        datasets.push({
            label: criterion,
            data: chartData,
            borderColor: getColorByIndex(index),
            backgroundColor: 'rgba(0,0,0,0.1)',
            borderWidth: 2,
            tension: 0.4
        });
    });

    const finalLabels = Array.from(labels);
    if (!currentChart) {
        currentChart = new Chart(ctx, {
            type: 'line',
            data: { labels: finalLabels, datasets: datasets },
            options: { responsive: true, scales: { y: { beginAtZero: true } } }
        });
    } else {
        currentChart.data.labels = finalLabels;
        currentChart.data.datasets = datasets;
        currentChart.update();
    }

    updateTable(data, allBuckets, intervalSec, criteria);
}

function updateTable(allData, allBuckets, intervalSec, selectedCriteria) {
    const tableBody = document.getElementById('tableBody');
    tableBody.innerHTML = '';

    if (intervalSec === 'All') {
        allData.filter(r => selectedCriteria.includes(r.column)).forEach(result => {
            const row = document.createElement('tr');
            row.innerHTML = `<td>${result.column}</td><td>${formatValue(result.value)}</td>`;
            tableBody.appendChild(row);
        });
    } else {
        selectedCriteria.forEach(criterion => {
            const buckets = allBuckets[criterion] || {};
            Object.entries(buckets).forEach(([bucketIndex, values]) => {
                const avg = values.reduce((a, b) => a + b, 0) / values.length;
                const row = document.createElement('tr');
                row.innerHTML = `<td>${criterion} - Interval ${+bucketIndex + 1} (${intervalSec}s)</td><td>${avg.toFixed(2)}</td>`;
                tableBody.appendChild(row);
            });
        });
    }
}

function normalizeData(data, criteria) {
    const normalized = [];
    criteria.forEach(criterion => {
        const values = data.filter(r => r.column === criterion).map(r => parseFloat(r.value)).filter(v => !isNaN(v));
        const min = Math.min(...values);
        const max = Math.max(...values);
        data.filter(r => r.column === criterion).forEach(r => {
            let normValue = (parseFloat(r.value) - min) / (max - min || 1); // Avoid division by zero
            normalized.push({ ...r, value: normValue });
        });
    });
    return normalized;
}

function convertToAppropriateType(value) {
    if (value === 'true') return 1;
    if (value === 'false') return 0;
    const numValue = parseFloat(value);
    return isNaN(numValue) ? value : numValue;
}

function getColorByIndex(index) {
    return colorPalette[index % colorPalette.length];
}

function toggleView() {
    const graphSection = document.getElementById('graphSection');
    const tableSection = document.getElementById('tableSection');
    const toggleButton = document.getElementById('toggleViewButton');
    const isTableVisible = tableSection.style.display !== 'none';

    if (isTableVisible) {
        graphSection.style.display = 'block';
        tableSection.style.display = 'none';
        toggleButton.innerHTML = '<i class="fas fa-eye me-2"></i> Show Table';
    } else {
        graphSection.style.display = 'none';
        tableSection.style.display = 'block';
        toggleButton.innerHTML = '<i class="fas fa-chart-line me-2"></i> Show Graph';
    }
}

function formatValue(value) {
    if (value === 'true') return 'True';
    if (value === 'false') return 'False';
    return showNormalized && typeof value === 'number' ? Number(value).toFixed(3) : value;
}

function populateChecksModal(inspectionResults, componentStatusesList) {
    const inspectionContentDiv = document.getElementById('inspectionResultsContent');
    const functionalChecksContentDiv = document.getElementById('functionalChecksContent');

    inspectionContentDiv.innerHTML = '';
    functionalChecksContentDiv.innerHTML = '';

    if (inspectionResults && Object.keys(inspectionResults).length > 0) {
        let inspectionHtml = '<ul class="list-group list-group-flush">';
        for (const key in inspectionResults) {
            if (inspectionResults.hasOwnProperty(key)) {
                inspectionHtml += `<li class="list-group-item d-flex justify-content-between align-items-center">
                                    <strong>${key}:</strong>
                                    <span>${inspectionResults[key]}</span>
                                  </li>`;
            }
        }
        inspectionHtml += '</ul>';
        inspectionContentDiv.innerHTML = inspectionHtml;
    } else {
        inspectionContentDiv.innerHTML = '<p class="text-muted">No inspection results available.</p>';
    }

    if (componentStatusesList && componentStatusesList.length > 0) {
        let functionalChecksHtml = `<div class="card mb-3">
                                        <div class="card-header bg-light">
                                            <strong>Latest Functional Check Components:</strong>
                                        </div>
                                        <ul class="list-group list-group-flush">`;
        componentStatusesList.forEach(status => { // Iterate directly over the list of statuses
            functionalChecksHtml += `<li class="list-group-item d-flex justify-content-between align-items-center">
                                        <span>${status.component}:</span>
                                        <span class="badge ${getStatusBadgeClass(status.status)}">${status.status}</span>
                                    </li>`;
        });
        functionalChecksHtml += `</ul></div>`;
        functionalChecksContentDiv.innerHTML = functionalChecksHtml;
    } else {
        functionalChecksContentDiv.innerHTML = '<p class="text-muted">No functional check component statuses available.</p>';
    }
}

function getStatusBadgeClass(status) {
    switch (status) {
        case 'WORKING': return 'bg-success';
        case 'BROKEN': return 'bg-danger';
        case 'NOT APPLICABLE': return 'bg-secondary';
        default: return 'bg-info'; // Fallback for unknown status
    }
}