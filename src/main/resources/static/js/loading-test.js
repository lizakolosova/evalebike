import {csrfToken, csrfHeaderName} from "./util/csrf.js";

function checkStatus() {
    const pathSegments = window.location.pathname.split('/');
    const testExecutionId = pathSegments[pathSegments.length - 1]; // Get the last segment

    if (!testExecutionId || isNaN(testExecutionId)) {
        console.error("Invalid Test Execution ID in URL. Cannot check status.");
        return; // Stop execution if ID is invalid
    }

    // Make an API call to check the status of the test execution.
    fetch(`/api/test-status/${testExecutionId}`)
        .then(response => {
            if (!response.ok) {
                return response.json().then(errorData => {
                    throw new Error(errorData.error || `HTTP error! status: ${response.status}`);
                });
            }
            return response.json(); // Parse the JSON response
        })
        .then(data => {
            console.log("Raw data from test status check:", data);

            const isCompleted = data.completed === true;

            console.log("Is test completed:", isCompleted);

            if (isCompleted) {
                const benchId = data.benchId;

                fetch(`/api/benches/${benchId}`, { // Corrected URL to match @PathVariable
                    method: 'POST',
                    headers: {
                        'Accept': 'application/json',
                        [csrfHeaderName]: csrfToken // Include CSRF token for security
                    }
                })
                    .then(response => {
                        if (response.ok) {
                            console.log("Bench released successfully.");
                        } else {
                            response.text().then(text => console.error("Failed to release the bench:", text));
                        }
                    })
                    .catch(error => {
                        console.error("Error releasing bench:", error);
                    })
                    .finally(() => {
                        window.location.href = `/technicians/testPage/${testExecutionId}`;
                        console.log("Redirecting to testPage...");
                    });
            } else {
                console.log("Test not completed, retrying in 3 seconds...");
                setTimeout(checkStatus, 3000);
            }
        })
        .catch(error => {
            console.error("Error checking test status:", error);
            setTimeout(checkStatus, 3000);
        });
}

window.onload = checkStatus;