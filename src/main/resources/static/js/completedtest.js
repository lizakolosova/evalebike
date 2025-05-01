let currentChart = null; // Track the existing chart globally

document.addEventListener('DOMContentLoaded', function () {
    const testId = window.location.pathname.split('/').pop(); // Extract testId from URL
    fetchTestResult(testId);

    // Add event listener to toggle button
    document.getElementById('toggleViewButton').addEventListener('click', toggleView);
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
    console.log("Chosen: " + seconds + " ( " + timeOptions[value]);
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
                populateResultGraphAndTable(data.resultData);

                // Fill in customer and bike details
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

    const uniqueCriteria = [...new Set(resultData.map(result => result.column))];
    uniqueCriteria.forEach(criterion => {
        const option = document.createElement('option');
        option.value = criterion;
        option.textContent = criterion;
        dropdown.appendChild(option);
    });

    const ctx = document.getElementById('resultChart').getContext('2d');

    // Auto-select the first criterion
    if (uniqueCriteria.length > 0) {
        dropdown.value = uniqueCriteria[0];
        updateChartAndTable(resultData, uniqueCriteria[0], ctx);
    }

    dropdown.addEventListener('change', function () {
        const selectedCriterion = dropdown.value;
        updateChartAndTable(resultData, selectedCriterion, ctx);
    });

    document.getElementById('timeFilterRange').addEventListener('input', () => {
        const seconds = getSelectedInterval();
        const label = document.getElementById('rangeValueLabel');
        label.textContent = seconds === 'all' ? 'All' : `${seconds} seconds`;

        const selectedCriterion = document.getElementById('criteriaDropdown').value;
        const ctx = document.getElementById('resultChart').getContext('2d');
        updateChartAndTable(resultData, selectedCriterion, ctx);
    });
}

function updateChartAndTable(data, criterion, ctx) {
    const intervalSec = getSelectedInterval();
    const filteredData = data.filter(result => result.column === criterion);

    let chartData = [];
    const labels = [];
    let buckets = {}; // Used for table (interval groupings)

    if (intervalSec === 'All') {
        chartData = filteredData.map(item => convertToAppropriateType(item.value));
        labels.push(...filteredData.map((_, index) => `Point ${index + 1}`));  // Label as "Point 1", "Point 2", etc.
    } else {
        // Group data by intervals for other selections
        const start = new Date(filteredData[0].timestamp).getTime();

        filteredData.forEach(item => {
            const time = new Date(item.timestamp).getTime();
            const bucketIndex = Math.floor((time - start) / (intervalSec * 1000)); // Group by interval
            if (!buckets[bucketIndex]) buckets[bucketIndex] = [];

            // Convert value to appropriate type
            let value = convertToAppropriateType(item.value);
            buckets[bucketIndex].push(value);
        });

        // Calculate the average for each bucket (interval)
        chartData = Object.keys(buckets).map(bucket => {
            const values = buckets[bucket];
            const avg = values.reduce((a, b) => a + b, 0) / values.length; // Average value for this interval
            return avg;
        });

        // Label each interval (Interval 1, Interval 2, etc.)
        for (let i = 0; i < chartData.length; i++) {
            labels.push(`Interval ${i + 1}`);
        }
    }

    // Create or update the chart
    if (!currentChart) {
        currentChart = new Chart(ctx, {
            type: 'line',
            data: {
                labels: labels,
                datasets: [{
                    label: criterion,
                    data: chartData,
                    borderColor: 'rgba(54, 162, 235, 1)',
                    backgroundColor: 'rgba(54, 162, 235, 0.2)',
                    borderWidth: 2,
                    tension: 0.4
                }]
            },
            options: {
                responsive: true,
                scales: {
                    y: { beginAtZero: true }
                }
            }
        });
    } else {
        currentChart.data.labels = labels;
        currentChart.data.datasets[0].data = chartData;
        currentChart.data.datasets[0].label = criterion;
        currentChart.update();
    }

    // Update the table with the filtered data
    updateTable(filteredData, buckets, intervalSec);
}

function updateTable(filteredData, buckets, intervalSec) {
    const tableBody = document.getElementById('tableBody');
    tableBody.innerHTML = '';

    if (intervalSec === 'All') {
        filteredData.forEach(result => {
            const row = document.createElement('tr');
            const columnCell = document.createElement('td');
            columnCell.textContent = result.column;
            const valueCell = document.createElement('td');
            let value = result.value;

            // If value is a boolean string, display it as "True" or "False"
            if (value === 'true' || value === 'false') {
                value = value === 'true' ? 'True' : 'False';
            }
            valueCell.textContent = value;
            row.appendChild(columnCell);
            row.appendChild(valueCell);
            tableBody.appendChild(row);
        });
    } else {
        Object.keys(buckets).forEach(bucketIndex => {
            const values = buckets[bucketIndex];
            const avg = values.reduce((a, b) => a + b, 0) / values.length; // Average for this interval

            const row = document.createElement('tr');
            const columnCell = document.createElement('td');
            columnCell.textContent = `Interval ${parseInt(bucketIndex) + 1} (${intervalSec}s)`;
            const valueCell = document.createElement('td');
            valueCell.textContent = avg.toFixed(2); // Display the average value for this interval
            row.appendChild(columnCell);
            row.appendChild(valueCell);
            tableBody.appendChild(row);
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