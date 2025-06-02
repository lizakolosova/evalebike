import { Toast } from './toast.js';

function fetchTestReport() {
    const spinner = document.getElementById('loadingSpinner');
    const reportSection = document.getElementById('reportSection');

    spinner.style.display = 'flex';
    reportSection.style.display = 'none';

    fetch('/api/test-report')
        .then(response => response.json())
        .then(data => {
            if (data.error) {
                Toast.showError(data.error);
                spinner.style.display = 'none';
                return;
            }

            const { csvData, bikeInfo, customerInfo } = data;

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
    const headers = rows[0].split(',');
    const data = rows.slice(1).map(row => row.split(','));

    if (headers.length > 0) {
        const columnSelect = document.getElementById('columnSelect');
        columnSelect.innerHTML = "";

        headers.forEach((column, index) => {
            const option = document.createElement('option');
            option.value = index;
            option.textContent = column;

            if (index === 0) {
                option.selected = true;
            }

            columnSelect.appendChild(option);
        });

        window.csvData = { headers, data };
        showColumnValues();
    }
}

function showColumnValues() {
    const columnSelect = document.getElementById('columnSelect');
    const selectedColumnIndex = columnSelect.value;

    if (selectedColumnIndex === "") {
        document.getElementById('columnValuesSection').style.display = 'none';
        return;
    }

    document.getElementById('columnValuesSection').style.display = 'block';

    const columnValues = window.csvData.data.map(row => row[selectedColumnIndex]);

    const columnValuesBody = document.getElementById('columnValuesBody');
    columnValuesBody.innerHTML = '';

    columnValues.forEach((value, index) => {
        const row = document.createElement('tr');
        const indexCell = document.createElement('td');
        const valueCell = document.createElement('td');

        indexCell.textContent = index + 1;
        valueCell.textContent = value;

        row.appendChild(indexCell);
        row.appendChild(valueCell);
        columnValuesBody.appendChild(row);
    });

    const average = calculateAverage(columnValues);
    document.getElementById('averageDisplay').textContent = `Average: ${average}`;
}

function calculateAverage(values) {
    const numericValues = values.map(value => parseFloat(value)).filter(value => !isNaN(value));

    if (numericValues.length === 0) return 'N/A';

    const sum = numericValues.reduce((acc, value) => acc + value, 0);
    const average = sum / numericValues.length;

    return average.toFixed(2);
}

document.addEventListener('DOMContentLoaded', function() {
    fetchTestReport();
});