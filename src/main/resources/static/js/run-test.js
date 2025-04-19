import {csrfToken, csrfHeaderName} from "./util/csrf.js";

document.getElementById('doneBtn').addEventListener('click', sendDoneRequest);

function fetchAvailableBenches() {
    fetch('/api/benches/get-available-benches')
        .then(response => {
            if (!response.ok) {
                throw new Error('No available benches.');
            }
            return response.json(); // Parse the response as JSON
        })
        .then(benches => {
            const benchSelect = document.getElementById('benchSelect');
            benchSelect.innerHTML = ''; // Clear existing options

            // Add a default "Please select" option
            const defaultOption = document.createElement('option');
            defaultOption.value = '';
            defaultOption.textContent = 'Please select an inactive bench';
            benchSelect.appendChild(defaultOption);

            // Add each available bench to the dropdown
            benches.forEach(bench => {
                const option = document.createElement('option');
                option.value = bench.id;
                option.textContent = bench.name || `Bench ${bench.id}`; // Display bench name or ID
                benchSelect.appendChild(option);
            });
        })
        .catch(error => {
            console.error('Error fetching benches:', error);
            alert('Failed to load available benches.');
        });
}

// Call this function when the page loads to populate the bench selection
window.onload = fetchAvailableBenches;

// Send request when "Done" is clicked
function sendDoneRequest() {
    // Get form values
    const testType = document.getElementById('testType').value;
    const batteryCapacity = document.getElementById('batteryCapacity').value;
    const maxSupport = document.getElementById('maxSupport').value;
    const enginePowerMax = document.getElementById('enginePowerMax').value;
    const enginePowerNominal = document.getElementById('enginePowerNominal').value;
    const engineTorque = document.getElementById('engineTorque').value;

    const benchSelect = document.getElementById('benchSelect');
    const benchId = benchSelect.value; // Get the selected bench ID

    if (!benchId) {
        alert('Please select an available bench.');
        return;
    }

    const bikeId = window.location.pathname.split('/').pop();

    const data = {
        testType,
        batteryCapacity,
        maxSupport,
        enginePowerMax,
        enginePowerNominal,
        engineTorque,
        benchId,
        bikeId
    };

    fetch('/api/benches/occupy-bench', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json',
            'Accept': 'application/json',
            [csrfHeaderName]: csrfToken
        },
        body: JSON.stringify({ id: benchId })
    })
        .then(response => {
            if (!response.ok) {
                throw new Error('Failed to occupy the bench.');
            }
            console.log("Bench occupied successfully.");

            return fetch('/api/send-done', {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json',
                    'Accept': 'application/json',
                    [csrfHeaderName]: csrfToken
                },
                body: JSON.stringify(data)
            }).then(response => {
                if (response.ok) {
                    console.log("Test request sent successfully.");
                    window.location.href = '/technicians/loading';
                } else {
                    alert('Failed to send test request.');
                }
            });
        })
        .catch(error => {
            alert(error.message);
            console.error('Error:', error);
        });
}
window.sendDoneRequest = sendDoneRequest;