const colorPalette = [
    'red', 'blue', 'green', 'orange', 'purple', 'brown', 'pink', 'gray', 'teal', 'gold'
];
let currentChart = null;

document.addEventListener('DOMContentLoaded', function () {
    const firstId = /*[[${FirstTestId}]]*/ 0;
    const secondId = /*[[${SecondTestId}]]*/ 0;

    // Fallback for Thymeleaf-less environments
    const firstTestId = document.getElementById('firstTestId').textContent || firstId;
    const secondTestId = document.getElementById('secondTestId').textContent || secondId;

    Promise.all([
        fetch(`/api/techniciantestresult/${firstTestId}`).then(res => res.json()),
        fetch(`/api/techniciantestresult/${secondTestId}`).then(res => res.json())
    ]).then(([data1, data2]) => {
        document.getElementById('loadingSpinner').style.display = 'none';
        document.getElementById('resultSection').style.display = 'block';

        // Fill details
        fillDetails(data1, 1);
        fillDetails(data2, 2);

        // Merge criteria
        const allCriteria = Array.from(new Set([
            ...data1.resultData.map(r => r.column),
            ...data2.resultData.map(r => r.column)
        ]));

        const dropdown = document.getElementById('criteriaDropdown');
        dropdown.innerHTML = '';
        allCriteria.forEach(criterion => {
            const option = document.createElement('option');
            option.value = criterion;
            option.textContent = criterion;
            dropdown.appendChild(option);
        });
        if (allCriteria.length > 0) dropdown.options[0].selected = true;

        // Initial chart/table
        updateChartAndTable(data1.resultData, data2.resultData, [allCriteria[0]]);

        dropdown.addEventListener('change', function () {
            const selectedCriteria = Array.from(dropdown.selectedOptions).map(option => option.value);
            updateChartAndTable(data1.resultData, data2.resultData, selectedCriteria);
        });

        document.getElementById('timeFilterRange').addEventListener('input', () => {
            const seconds = getSelectedInterval();
            const label = document.getElementById('rangeValueLabel');
            label.textContent = seconds === 'All' ? 'All' : `${seconds} seconds`;

            const selectedCriteria = Array.from(document.getElementById('criteriaDropdown').selectedOptions).map(opt => opt.value);
            updateChartAndTable(data1.resultData, data2.resultData, selectedCriteria);
        });

        document.getElementById('toggleViewButton').addEventListener('click', toggleView);
    }).catch(err => {
        document.getElementById('loadingSpinner').style.display = 'none';
        document.getElementById('errorMessage').style.display = 'block';
        document.getElementById('errorText').textContent = 'Error loading test result data.';
    });
});

function fillDetails(data, idx) {
    document.getElementById('customerName' + idx).textContent = data.customer.name;
    document.getElementById('customerPhone' + idx).textContent = data.customer.phoneNumber;
    document.getElementById('bikeBrand' + idx).textContent = data.bike.brand;
    document.getElementById('bikeMotorType' + idx).textContent = data.bike.motorType;
    document.getElementById('bikeDescription' + idx).textContent = data.bike.description;
}

const timeOptions = { 0: 'All', 1: 1, 2: 5, 3: 10, 4: 60, 5: 300, 6: 600 };
function getSelectedInterval() {
    const slider = document.getElementById('timeFilterRange');
    const value = parseInt(slider.value);
    const seconds = timeOptions[value] || 'All';
    return seconds;
}

function updateChartAndTable(data1, data2, criteria) {
    const intervalSec = getSelectedInterval();
    const labels = new Set();
    const datasets = [];
    const allBuckets1 = {}, allBuckets2 = {};

    criteria.forEach((criterion, idx) => {
        // Data for test 1
        const filtered1 = data1.filter(r => r.column === criterion);
        let chartData1 = [];
        let buckets1 = {};

        if (intervalSec === 'All') {
            chartData1 = filtered1.map(item => convertToAppropriateType(item.value));
            filtered1.forEach((_, i) => labels.add(`Point ${i + 1}`));
        } else if (filtered1.length) {
            const start = new Date(filtered1[0].timestamp).getTime();
            filtered1.forEach(item => {
                const time = new Date(item.timestamp).getTime();
                const bucketIndex = Math.floor((time - start) / (intervalSec * 1000));
                if (!buckets1[bucketIndex]) buckets1[bucketIndex] = [];
                buckets1[bucketIndex].push(convertToAppropriateType(item.value));
            });
            chartData1 = Object.keys(buckets1).map(bucket => {
                const values = buckets1[bucket];
                const avg = values.reduce((a, b) => a + b, 0) / values.length;
                return avg;
            });
            for (let i = 0; i < chartData1.length; i++) labels.add(`Interval ${i + 1}`);
            allBuckets1[criterion] = buckets1;
        }

        // Data for test 2
        const filtered2 = data2.filter(r => r.column === criterion);
        let chartData2 = [];
        let buckets2 = {};

        if (intervalSec === 'All') {
            chartData2 = filtered2.map(item => convertToAppropriateType(item.value));
        } else if (filtered2.length) {
            const start = new Date(filtered2[0].timestamp).getTime();
            filtered2.forEach(item => {
                const time = new Date(item.timestamp).getTime();
                const bucketIndex = Math.floor((time - start) / (intervalSec * 1000));
                if (!buckets2[bucketIndex]) buckets2[bucketIndex] = [];
                buckets2[bucketIndex].push(convertToAppropriateType(item.value));
            });
            chartData2 = Object.keys(buckets2).map(bucket => {
                const values = buckets2[bucket];
                const avg = values.reduce((a, b) => a + b, 0) / values.length;
                return avg;
            });
            allBuckets2[criterion] = buckets2;
        }

        // Add datasets for both tests
        datasets.push({
            label: criterion + ' (Test 1)',
            data: chartData1,
            borderColor: colorPalette[idx % colorPalette.length],
            backgroundColor: 'rgba(0,0,0,0.1)',
            borderWidth: 2,
            tension: 0.4
        });
        datasets.push({
            label: criterion + ' (Test 2)',
            data: chartData2,
            borderColor: colorPalette[(idx + 1) % colorPalette.length],
            borderDash: [5, 5],
            backgroundColor: 'rgba(0,0,0,0.1)',
            borderWidth: 2,
            tension: 0.4
        });
    });

    const finalLabels = Array.from(labels);

    const ctx = document.getElementById('resultChart').getContext('2d');
    if (!currentChart) {
        currentChart = new Chart(ctx, {
            type: 'line',
            data: {
                labels: finalLabels,
                datasets: datasets
            },
            options: {
                responsive: true,
                scales: { y: { beginAtZero: true } }
            }
        });
    } else {
        currentChart.data.labels = finalLabels;
        currentChart.data.datasets = datasets;
        currentChart.update();
    }

    updateTable(data1, data2, allBuckets1, allBuckets2, intervalSec, criteria);
}

function updateTable(data1, data2, buckets1, buckets2, intervalSec, criteria) {
    const tableBody = document.getElementById('tableBody');
    tableBody.innerHTML = '';

    if (intervalSec === 'All') {
        criteria.forEach(criterion => {
            const rows1 = data1.filter(r => r.column === criterion);
            const rows2 = data2.filter(r => r.column === criterion);
            const maxLen = Math.max(rows1.length, rows2.length);

            for (let i = 0; i < maxLen; i++) {
                const row = document.createElement('tr');
                const columnCell = document.createElement('td');
                columnCell.textContent = `${criterion} - Point ${i + 1}`;
                const valueCell1 = document.createElement('td');
                valueCell1.textContent = rows1[i] ? rows1[i].value : '-';
                const valueCell2 = document.createElement('td');
                valueCell2.textContent = rows2[i] ? rows2[i].value : '-';
                row.appendChild(columnCell);
                row.appendChild(valueCell1);
                row.appendChild(valueCell2);
                tableBody.appendChild(row);
            }
        });
    } else {
        criteria.forEach(criterion => {
            const b1 = buckets1[criterion] || {};
            const b2 = buckets2[criterion] || {};
            const maxBuckets = Math.max(
                Object.keys(b1).length,
                Object.keys(b2).length
            );
            for (let i = 0; i < maxBuckets; i++) {
                const values1 = b1[i] || [];
                const avg1 = values1.length ? (values1.reduce((a, b) => a + b, 0) / values1.length).toFixed(2) : '-';
                const values2 = b2[i] || [];
                const avg2 = values2.length ? (values2.reduce((a, b) => a + b, 0) / values2.length).toFixed(2) : '-';

                const row = document.createElement('tr');
                const columnCell = document.createElement('td');
                columnCell.textContent = `${criterion} - Interval ${i + 1} (${intervalSec}s)`;
                const valueCell1 = document.createElement('td');
                valueCell1.textContent = avg1;
                const valueCell2 = document.createElement('td');
                valueCell2.textContent = avg2;
                row.appendChild(columnCell);
                row.appendChild(valueCell1);
                row.appendChild(valueCell2);
                tableBody.appendChild(row);
            }
        });
    }
}

function convertToAppropriateType(value) {
    if (value === 'true') return 1;
    if (value === 'false') return 0;
    const numValue = parseFloat(value);
    if (!isNaN(numValue)) return numValue;
    return value;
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