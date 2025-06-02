import { Toast } from './toast.js';

function fetchTestReport() {
    const spinner = document.getElementById('loadingSpinner');
    const reportSection = document.getElementById('reportSection');

    spinner.style.display = 'flex';
    reportSection.style.display = 'none';

    const pathSegments = window.location.pathname.split('/');
    const testExecutionId = pathSegments[pathSegments.length - 1]; // Get the ID from the URL

    if (!testExecutionId || isNaN(testExecutionId)) {
        Toast.showError("Invalid Test Execution ID in URL for report.");
        spinner.style.display = 'none';
        return;
    }

    fetch(`/api/test-report/${testExecutionId}`) // Use the ID in the API call
        .then(response => response.json())
        .then(data => {
            if (data.error) {
                Toast.showError(data.error);
                spinner.style.display = 'none';
                return;
            }

            // Ensure to check if these properties exist before accessing
            const csvData = data.csvData || '';
            const bikeInfo = data.bikeInfo || 'N/A';
            const customerInfo = data.customerInfo || 'N/A';

            document.getElementById('bikeInfo').textContent = bikeInfo;
            document.getElementById('customerInfo').textContent = customerInfo;

            processCSVData(csvData);

            spinner.style.display = 'none';
            reportSection.style.display = 'block';
        })
        .catch(error => {
            console.error('Error fetching test report:', error);
            Toast.showError("Error loading test report data");
            spinner.style.display = 'none';
        });
}

function processCSVData(csvData) {
    const rows = csvData.trim().split('\n');
    if (rows.length === 0) {
        console.warn("No CSV data to process.");
        return;
    }
    const headers = rows[0].split(',');
    const data = rows.slice(1).map(row => row.split(','));

    if (headers.length > 0) {
        const columnSelect = document.getElementById('columnSelect');
        columnSelect.innerHTML = ""; // Clear existing options

        headers.forEach((column, index) => {
            const option = document.createElement('option');
            option.value = index;
            option.textContent = column;

            if (index === 0) {
                option.selected = true; // Select first column by default
            }

            columnSelect.appendChild(option);
        });

        // Store globally
        window.csvData = { headers, data };

        // Show default column values
        showColumnValues();
    }
}

// Function to show the values and average of the selected column
function showColumnValues() {
    const columnSelect = document.getElementById('columnSelect');
    const selectedColumnIndex = columnSelect.value;

    if (selectedColumnIndex === "") {
        document.getElementById('columnValuesSection').style.display = 'none';
        return;
    }

    // Show the column values section
    document.getElementById('columnValuesSection').style.display = 'block';

    // Get the selected column's values
    const columnValues = window.csvData.data.map(row => row[selectedColumnIndex]);

    // Clear previous values
    const columnValuesBody = document.getElementById('columnValuesBody');
    columnValuesBody.innerHTML = '';

    // Populate the table with values
    columnValues.forEach((value, index) => {
        const row = document.createElement('tr');
        const indexCell = document.createElement('td');
        const valueCell = document.createElement('td');

        indexCell.textContent = index + 1; // Display index starting from 1
        valueCell.textContent = value;

        row.appendChild(indexCell);
        row.appendChild(valueCell);
        columnValuesBody.appendChild(row);
    });

    // Calculate and display the average
    const average = calculateAverage(columnValues);
    document.getElementById('averageDisplay').textContent = `Average: ${average}`;
}

// Function to calculate the average of a column
function calculateAverage(values) {
    // Filter out non-numeric values
    const numericValues = values.map(value => parseFloat(value)).filter(value => !isNaN(value));

    if (numericValues.length === 0) return 'N/A';

    const sum = numericValues.reduce((acc, value) => acc + value, 0);
    const average = sum / numericValues.length;

    return average.toFixed(2); // Return average with 2 decimal places
}

// Execute fetch test report when the page loads
document.addEventListener('DOMContentLoaded', function() {
    fetchTestReport();
});

window.showColumnValues = showColumnValues;