import {csrfToken, csrfHeaderName} from "./util/csrf.js";
import { Toast } from './toast.js';


document.getElementById('doneBtn').addEventListener('click', sendDoneRequest);

function fetchAvailableBenches() {
    fetch('/api/benches')
        .then(response => {
            if (!response.ok) {
                throw new Error('No available benches.');
            }
            return response.json();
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
            Toast.showError('Failed to load available benches.');
        });
}

// Call this function when the page loads to populate the bench selection
window.onload = fetchAvailableBenches;

// Send request when "Done" is clicked
function sendDoneRequest() {
    const testType = document.getElementById('testType').value;
    const benchSelect = document.getElementById('benchSelect');
    const benchId = benchSelect.value; // Get the selected bench ID

    if (!benchId) {
        Toast.showError('Please select an available bench.');
        return;
    }

    const bikeId = window.location.pathname.split('/').pop();

    const data = {
        testType,
        benchId,
        bikeId
    };

    fetch('/api/benches/occupy-bench', {
        method: 'PATCH',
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
                    Toast.showError('Failed to send test request.');
                }
            });
        })
        .catch(error => {
            Toast.showError(error.message);
            console.error('Error:', error);
        });
}
window.sendDoneRequest = sendDoneRequest;