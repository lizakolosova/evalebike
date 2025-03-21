function checkStatus() {
    fetch('/api/test-status')
        .then(response => response.json())
        .then(data => {
            // Log the entire response to see its structure
            console.log("Raw data:", data);

            // Check if the raw response contains the "completed" key
            const isCompleted = data.completed === true; // Assuming the key is "completed"

            console.log("Is completed:", isCompleted); // Log the result of the comparison

            if (isCompleted) {
                window.location.href = "/technicians/testPage"; // Redirect when completed
                console.log("Redirecting to testPage...");
            } else {
                setTimeout(checkStatus, 3000); // Check again in 3 sec
            }
        })
        .catch(error => {
            console.error("Error checking status:", error);
            setTimeout(checkStatus, 3000); // Retry after error
        });
}



window.onload = checkStatus; // Start checking when the page loads