import {csrfToken, csrfHeaderName} from "./util/csrf.js";

function checkStatus() {
    fetch('/api/test-status')
        .then(response => response.json())
        .then(data => {
            console.log("Raw data:", data);

            const isCompleted = data.completed === true;

            console.log("Is completed:", isCompleted);

            if (isCompleted) {
                const benchId = data.benchId;

                fetch(`/api/benches/release-bench/${benchId}`, {
                    method: 'POST',
                    headers: {
                        'Content-Type': 'application/json',
                        'Accept': 'application/json',
                        [csrfHeaderName]: csrfToken
                    },
                })
                    .then(response => {
                        if (response.ok) {
                            console.log("Bench released successfully.");
                        } else {
                            console.error("Failed to release the bench.");
                        }
                    })
                    .catch(error => {
                        console.error("Error releasing bench:", error);
                    });

                window.location.href = "/technicians/testPage";
                console.log("Redirecting to testPage...");
            } else {
                setTimeout(checkStatus, 3000);
            }
        })
        .catch(error => {
            console.error("Error checking status:", error);
            setTimeout(checkStatus, 3000);
        });
}

window.onload = checkStatus;
