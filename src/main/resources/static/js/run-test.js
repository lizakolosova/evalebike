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
            benchSelect.innerHTML = '';

            const defaultOption = document.createElement('option');
            defaultOption.value = '';
            defaultOption.textContent = 'Please select an inactive bench';
            benchSelect.appendChild(defaultOption);

            benches.forEach(bench => {
                const option = document.createElement('option');
                option.value = bench.id;
                option.textContent = bench.name || `Bench ${bench.id}`;
                benchSelect.appendChild(option);
            });
        })
        .catch(error => {
            console.error('Error fetching benches:', error);
            Toast.showError('Failed to load available benches.');
        });
}

window.onload = fetchAvailableBenches;

function sendDoneRequest() {
    const testType = document.getElementById('testType').value;
    const benchSelect = document.getElementById('benchSelect');
    const benchId = benchSelect.value;

    if (!benchId) {
        Toast.showError('Please select an available bench.');
        return;
    }

    const bikeId = window.location.pathname.split('/').pop();

    const data = {
        testType: testType,
        benchId: parseInt(benchId),
        bikeId: parseInt(bikeId)
    };

    fetch('/api/benches/occupy-bench', {
        method: 'PATCH',
        headers: {
            'Content-Type': 'application/json',
            'Accept': 'application/json',
            [csrfHeaderName]: csrfToken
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
                    window.location.href = `/technicians/loading/${testExecutionId}`;
                });
        })
        .catch(error => {
            Toast.showError(`Error: ${error.message}`);
            console.error('Detailed Error:', error);
        });
}

window.sendDoneRequest = sendDoneRequest;
