import {csrfToken, csrfHeaderName} from "./util/csrf.js";
import { Toast } from './toast.js';

// Attach event listener to the 'doneBtn' when the DOM is fully loaded.
document.getElementById('doneBtn').addEventListener('click', sendDoneRequest);

function fetchAvailableBenches() {
    fetch('/api/benches')
        .then(response => {
            if (!response.ok) {
                throw new Error('No available benches.');
            }
            // Parse the JSON response body.
            return response.json();
        })
        .then(benches => {
            const benchSelect = document.getElementById('benchSelect');
            benchSelect.innerHTML = ''; // Clear any existing options in the dropdown.

            const defaultOption = document.createElement('option');
            defaultOption.value = ''; // Empty value for the default option.
            defaultOption.textContent = 'Please select an inactive bench';
            benchSelect.appendChild(defaultOption);

            benches.forEach(bench => {
                const option = document.createElement('option');
                option.value = bench.id; // Use bench.id as the option's value.
                option.textContent = bench.name || `Bench ${bench.id}`; // Display name or ID.
                benchSelect.appendChild(option);
            });
        })
        .catch(error => {
            // Catch any errors during the fetch operation (e.g., network issues, server errors).
            console.error('Error fetching benches:', error);
            Toast.showError('Failed to load available benches.'); // Show a user-friendly error.
        });
}

window.onload = fetchAvailableBenches;

function sendDoneRequest() {
    const testType = document.getElementById('testType').value;
    const benchSelect = document.getElementById('benchSelect');
    const benchId = benchSelect.value; // Get the selected bench ID (as a string).

    if (!benchId) {
        Toast.showError('Please select an available bench.');
        return; // Stop execution if no bench is selected.
    }

    const bikeId = window.location.pathname.split('/').pop();

    const data = {
        testType: testType,
        benchId: parseInt(benchId), // Convert benchId to integer.
        bikeId: parseInt(bikeId)    // Convert bikeId to integer.
    };

    fetch('/api/benches/occupy-bench', {
        method: 'POST',
        headers: {
            'Content-Type': 'application/json', // Specify content type as JSON.
            'Accept': 'application/json',       // Expect JSON response.
            [csrfHeaderName]: csrfToken         // Include CSRF token for security.
        },
        body: JSON.stringify({ id: parseInt(benchId) })
    })
        .then(response => {
            if (!response.ok) {
                return response.text().then(text => {
                    throw new Error(`Failed to occupy the bench: ${text || response.statusText}`);
                });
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
            })
                .then(response => {
                    if (response.ok) {
                        return response.json();
                    } else {
                        return response.text().then(text => {
                            throw new Error(`Failed to send test request (Status: ${response.status}): ${text || response.statusText}`);
                        });
                    }
                })
                .then(testExecutionId => {
                    console.log("Test request sent successfully. Redirecting to loading page with ID:", testExecutionId);
                    window.location.href = `/technicians/loading/${testExecutionId}`; // Redirect with the testExecutionId.
                });
        })
        .catch(error => {
            Toast.showError(`Error: ${error.message}`);
            console.error('Detailed Error:', error);
        });
}

window.sendDoneRequest = sendDoneRequest;
