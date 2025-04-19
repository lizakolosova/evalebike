// Function to fetch the test report data
function fetchTestReport() {
    document.getElementById('loadingSpinner').style.display = 'block';
    document.getElementById('reportSection').style.display = 'none';

    fetch('/api/test-report')
        .then(response => response.json())  // Get the response as JSON
        .then(data => {
            if (data.error) {
                document.getElementById('loadingSpinner').style.display = 'none';
                document.getElementById('reportSection').style.display = 'block';
                document.getElementById('testReport').textContent = data.error;
                return;
            }

            const testReport = data.testReport;
            const csvData = data.csvData;
            const bikeInfo = data.bikeInfo;
            const customerInfo = data.customerInfo;

            // Display Bike Info
            document.getElementById('bikeInfo').textContent = bikeInfo;

            // Display Customer Info
            document.getElementById('customerInfo').textContent = customerInfo;

            // Display the Test Report
            document.getElementById('testReport').textContent = testReport;

            processCSVData(csvData);

            // Show the content after processing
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

// Function to manually parse CSV data and populate dropdown
function processCSVData(csvData) {
    const rows = csvData.trim().split('\n'); // Split the CSV into rows
    const headers = rows[0].split(','); // The first row contains the column headers
    const data = rows.slice(1).map(row => row.split(',')); // The rest are the data rows

    if (headers.length > 0) {
        const columnSelect = document.getElementById('columnSelect');

        // Populate the dropdown with column names
        headers.forEach((column, index) => {
            const option = document.createElement('option');
            option.value = index;  // Store the column index
            option.textContent = column; // Use the header as the option text
            columnSelect.appendChild(option);
        });
    }

    // Store parsed data globally so it can be used later in `showColumnValues`
    window.csvData = { headers, data };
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

// Execute fetch test report when the page loads
document.addEventListener('DOMContentLoaded', function() {
    fetchTestReport();
});
