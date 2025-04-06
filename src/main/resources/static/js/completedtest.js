document.addEventListener('DOMContentLoaded', function() {
    const testId = window.location.pathname.split('/').pop();  // Extract testId from URL
    fetchTestResult(testId);

    // Add event listener to toggle button
    document.getElementById('toggleViewButton').addEventListener('click', toggleView);
});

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

                // Display customer and bike details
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
    dropdown.innerHTML = '<option value="">-- Select Criterion --</option>';

    const uniqueCriteriaForDropdown = {};
    const allResults = [];
    resultData.forEach(result => {
        allResults.push(result);

        if (!uniqueCriteriaForDropdown[result.column]) {
            const option = document.createElement('option');
            option.value = result.column;
            option.textContent = result.column;
            dropdown.appendChild(option);
            uniqueCriteriaForDropdown[result.column] = true;
        }
    });

    // Initialize chart
    const ctx = document.getElementById('resultChart').getContext('2d');
    let chart = createChart(ctx, 'line', allResults);

    // Handle dropdown selection to filter the graph and table
    dropdown.addEventListener('change', function() {
        const selectedCriterion = dropdown.value;
        if (selectedCriterion) {
            const filteredResults = allResults.filter(result => result.column === selectedCriterion);

            // Update chart with filtered data
            chart.data.labels = filteredResults.map(result => result.column);
            chart.data.datasets[0].data = filteredResults.map(result => result.value);
            chart.update();

            // Update table with filtered data
            updateTable(filteredResults);
        } else {
            // If no criterion is selected, show all results in both chart and table
            chart.data.labels = allResults.map(result => result.column);
            chart.data.datasets[0].data = allResults.map(result => result.value);
            chart.update();

            // Show all results in the table
            updateTable(allResults);
        }
    });

    // Handle chart type selection
    const chartTypeDropdown = document.getElementById('chartTypeDropdown');
    chartTypeDropdown.addEventListener('change', function() {
        const selectedChartType = chartTypeDropdown.value;
        chart.destroy();
        chart = createChart(ctx, selectedChartType, allResults);
    });

    // Populate the table with the same data
    updateTable(allResults);
}

// Function to update the table content
function updateTable(data) {
    const tableBody = document.getElementById('tableBody');
    tableBody.innerHTML = '';
    data.forEach(result => {
        const row = document.createElement('tr');
        const columnCell = document.createElement('td');
        columnCell.textContent = result.column;
        const valueCell = document.createElement('td');
        valueCell.textContent = result.value;
        row.appendChild(columnCell);
        row.appendChild(valueCell);
        tableBody.appendChild(row);
    });
}

// Function to create the chart
function createChart(ctx, chartType, resultData) {
    return new Chart(ctx, {
        type: chartType,
        data: {
            labels: resultData.map(result => result.column),
            datasets: [{
                label: 'Test Values',
                data: resultData.map(result => result.value),
                backgroundColor: 'rgba(54, 162, 235, 0.2)',
                borderColor: 'rgba(54, 162, 235, 1)',
                borderWidth: 1
            }]
        },
        options: {
            responsive: true,
            scales: {
                y: {
                    beginAtZero: true
                },
                x: {
                    display: false
                }
            }
        }
    });
}

// Toggle the visibility of the details
function toggleDetail(section) {
    const detailSection = document.getElementById(section + 'Details');
    const toggleButton = document.getElementById('toggle' + section.charAt(0).toUpperCase() + section.slice(1));

    // Check if details are visible, toggle visibility accordingly
    if (detailSection.classList.contains('show-content')) {
        detailSection.classList.remove('show-content');
        toggleButton.textContent = 'Show ' + (section === 'customer' ? 'Customer' : 'Bike') + ' Details';
    } else {
        detailSection.classList.add('show-content');
        toggleButton.textContent = 'Hide ' + (section === 'customer' ? 'Customer' : 'Bike') + ' Details';
    }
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
