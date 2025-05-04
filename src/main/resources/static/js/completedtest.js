let currentChart = null;
let showNormalized = false;
let rawData = [];
let normalizedData = [];
let allCriteria = [];

const colorPalette = [
    'red', 'orange', 'yellow', 'green', 'blue', 'purple', 'brown', 'pink', 'gray', 'teal'
];

document.addEventListener('DOMContentLoaded', function () {
    const testId = window.location.pathname.split('/').pop();
    fetchTestResult(testId);

    document.getElementById('toggleViewButton').addEventListener('click', toggleView);

    document.getElementById('toggleNormalizationButton').addEventListener('click', function() {
        showNormalized = !showNormalized;
        this.innerHTML = showNormalized
            ? '<i class="fas fa-sliders-h me-2"></i> Show Raw Values'
            : '<i class="fas fa-sliders-h me-2"></i> Show Normalized Values';

        const dropdown = document.getElementById('criteriaDropdown');
        const selectedCriteria = Array.from(dropdown.selectedOptions).map(option => option.value);
        const ctx = document.getElementById('resultChart').getContext('2d');
        updateChartAndTable(
            showNormalized ? normalizedData : rawData,
            selectedCriteria,
            ctx
        );
    });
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
    const seconds = timeOptions[value] || 'All';
    return seconds;
}

function fetchTestResult(testId) {
    document.getElementById('loadingSpinner').style.display = 'block';
    document.getElementById('resultSection').style.display = 'none';
    document.getElementById('errorMessage').style.display = 'none';

    fetch(`/api/techniciantestresult/${testId}`)
        .then(response => response.json())
        .then(data => {
            if (data.error) {
                document.getElementById('loadingSpinner').style.display = 'none';
                document.getElementById('errorMessage').style.display = 'block';
                document.getElementById('errorText').textContent = data.error;
            } else {
                document.getElementById('loadingSpinner').style.display = 'none';
                document.getElementById('resultSection').style.display = 'block';

                // Store data for toggling
                rawData = data.resultData;
                allCriteria = [...new Set(rawData.map(result => result.column))];
                normalizedData = normalizeData(rawData, allCriteria);

                populateResultGraphAndTable(rawData);

                document.getElementById('customerName').textContent = data.customer.name;
                document.getElementById('customerPhone').textContent = data.customer.phoneNumber;
                document.getElementById('bikeBrand').textContent = data.bike.brand;
                document.getElementById('bikeMotorType').textContent = data.bike.motorType;
                document.getElementById('bikeDescription').textContent = data.bike.description;
            }
        })
        .catch(error => {
            console.error('Error fetching test result:', error);
            document.getElementById('loadingSpinner').style.display = 'none';
            document.getElementById('errorMessage').style.display = 'block';
            document.getElementById('errorText').textContent = 'Error loading test result data.';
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
        const selectedCriteria = Array.from(dropdown.selectedOptions).map(option => option.value);
        updateChartAndTable(
            showNormalized ? normalizedData : rawData,
            selectedCriteria,
            ctx
        );
    });

    document.getElementById('timeFilterRange').addEventListener('input', () => {
        const seconds = getSelectedInterval();
        const label = document.getElementById('rangeValueLabel');
        label.textContent = seconds === 'All' ? 'All' : `${seconds} seconds`;

        const selectedCriteria = Array.from(document.getElementById('criteriaDropdown').selectedOptions).map(opt => opt.value);
        updateChartAndTable(
            showNormalized ? normalizedData : rawData,
            selectedCriteria,
            ctx
        );
    });
}

function updateChartAndTable(data, criteria, ctx) {
    const intervalSec = getSelectedInterval();
    const labels = new Set();
    const datasets = [];
    const allBuckets = {};

    criteria.forEach((criterion, index) => {
        const filteredData = data.filter(result => result.column === criterion);
        let chartData = [];
        let buckets = {};

        if (filteredData.length === 0) return;

        if (intervalSec === 'All') {
            chartData = filteredData.map(item => convertToAppropriateType(item.value));
            filteredData.forEach((_, i) => labels.add(`Point ${i + 1}`));
        } else {
            const start = new Date(filteredData[0].timestamp).getTime();
            filteredData.forEach(item => {
                const time = new Date(item.timestamp).getTime();
                const bucketIndex = Math.floor((time - start) / (intervalSec * 1000));
                if (!buckets[bucketIndex]) buckets[bucketIndex] = [];
                buckets[bucketIndex].push(convertToAppropriateType(item.value));
            });

            chartData = Object.keys(buckets).map(bucket => {
                const values = buckets[bucket];
                const avg = values.reduce((a, b) => a + b, 0) / values.length;
                return avg;
            });

            for (let i = 0; i < chartData.length; i++) {
                labels.add(`Interval ${i + 1}`);
            }

            allBuckets[criterion] = buckets;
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
            data: {
                labels: finalLabels,
                datasets: datasets
            },
            options: {
                responsive: true,
                scales: {
                    y: { beginAtZero: true }
                }
            }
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
        allData
            .filter(result => selectedCriteria.includes(result.column))
            .forEach(result => {
                const row = document.createElement('tr');
                const columnCell = document.createElement('td');
                columnCell.textContent = result.column;
                const valueCell = document.createElement('td');
                let value = result.value;
                if (value === 'true' || value === 'false') {
                    value = value === 'true' ? 'True' : 'False';
                }
                valueCell.textContent = showNormalized && typeof value === 'number'
                    ? Number(value).toFixed(3)
                    : value;
                row.appendChild(columnCell);
                row.appendChild(valueCell);
                tableBody.appendChild(row);
            });
    } else {
        selectedCriteria.forEach(criterion => {
            const buckets = allBuckets[criterion] || {};
            Object.keys(buckets).forEach(bucketIndex => {
                const values = buckets[bucketIndex];
                const avg = values.reduce((a, b) => a + b, 0) / values.length;

                const row = document.createElement('tr');
                const columnCell = document.createElement('td');
                columnCell.textContent = `${criterion} - Interval ${parseInt(bucketIndex) + 1} (${intervalSec}s)`;
                const valueCell = document.createElement('td');
                valueCell.textContent = showNormalized
                    ? avg.toFixed(3)
                    : avg.toFixed(2);
                row.appendChild(columnCell);
                row.appendChild(valueCell);
                tableBody.appendChild(row);
            });
        });
    }
}

function normalizeData(data, criteria) {
    const normalized = [];
    criteria.forEach(criterion => {
        const values = data
            .filter(r => r.column === criterion)
            .map(r => parseFloat(r.value));
        const min = Math.min(...values);
        const max = Math.max(...values);
        data.filter(r => r.column === criterion).forEach(r => {
            let normValue = (parseFloat(r.value) - min) / (max - min || 1);
            normalized.push({ ...r, value: normValue });
        });
    });
    return normalized;
}

function convertToAppropriateType(value) {
    if (value === 'true') return 1;
    if (value === 'false') return 0;
    const numValue = parseFloat(value);
    if (!isNaN(numValue)) return numValue;
    return value;
}

function getColorByIndex(index) {
    return colorPalette[index % colorPalette.length];
}

function toggleView() {
    const graphSection = document.getElementById('graphSection');
    const tableSection = document.getElementById('tableSection');
    const isTableVisible = tableSection.style.display !== 'none';

    if (isTableVisible) {
        graphSection.style.display = 'block';
        tableSection.style.display = 'none';
        document.getElementById('toggleViewButton').textContent = 'Show Table';
    } else {
        graphSection.style.display = 'none';
        tableSection.style.display = 'block';
        document.getElementById('toggleViewButton').textContent = 'Show Graph';
    }
}
