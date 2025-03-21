// Function to fetch the test report data
function fetchTestReport() {
    document.getElementById('loadingSpinner').style.display = 'block';
    document.getElementById('reportSection').style.display = 'none';

    fetch('/api/test-report')
        .then(response => response.text())
        .then(data => {
            document.getElementById('loadingSpinner').style.display = 'none';
            document.getElementById('reportSection').style.display = 'block';

            // Convert CSV text into a table
            console.log("Fetched Data:", data);
            generateTable(data);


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

function generateTable(csvData) {
    console.log("Raw CSV Data:", csvData); // Debugging: Log the raw data

    if (!csvData || csvData.trim() === "") {
        console.error("CSV data is empty");
        document.getElementById("tableContainer").innerHTML = "<p class='text-danger'>No data available.</p>";
        return;
    }

    const rows = csvData.trim().split("\n");
    const table = document.createElement("table");
    table.classList.add("table", "table-striped", "table-bordered", "mt-3");

    rows.forEach((row, index) => {
        const tr = document.createElement("tr");
        const cells = row.split(",");

        cells.forEach(cell => {
            const td = document.createElement(index === 0 ? "th" : "td");
            td.textContent = cell.trim();
            tr.appendChild(td);
        });

        table.appendChild(tr);
    });

    const tableContainer = document.getElementById("tableContainer");
    tableContainer.innerHTML = ""; // Clear old table if exists
    tableContainer.appendChild(table);
}


// Execute fetch test report when the page loads and show results immediately
document.addEventListener('DOMContentLoaded', function() {
    fetchTestReport();
});