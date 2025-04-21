import { csrfToken, csrfHeaderName } from "./util/csrf.js";

function showBikeDetails() {
    document.getElementById('summaryDetails').style.display = 'none';
    document.getElementById('bikeDetails').style.display = 'block';
}

function showSummary() {
    document.getElementById('bikeDetails').style.display = 'none';
    document.getElementById('summaryDetails').style.display = 'block';

    document.getElementById('summaryBikeBrand').innerText = document.getElementById('bikeBrand').value;
    document.getElementById('summaryMotorType').innerText = document.getElementById('motorType').value;
    document.getElementById('summaryVisualInspection').innerText = document.getElementById('visualInspection').value;
}

function submitForm(event) {
    event.preventDefault();

    const customerId = sessionStorage.getItem("customerId");
    if (!customerId) {
        alert("Customer ID not found. Please save the customer details first.");
        return;
    }

    const bikeData = {
        brand: document.getElementById("bikeBrand").value,
        motorType: document.getElementById("motorType").value,
        description: document.getElementById("visualInspection").value,
        customerId: customerId
    };

    fetch("/api/bikes", {
        method: "POST",
        headers: {
            "Content-Type": "application/json",
            "Accept": "application/json",
            [csrfHeaderName]: csrfToken
        },
        body: JSON.stringify(bikeData)
    })
        .then(response => {
            if (!response.ok) {
                throw new Error("Error creating bike: " + response.statusText);
            }
            return response.json(); // Parse JSON response to get bike ID
        })
        .then(bike => {
            console.log("Bike created:", bike);
            // Redirect using the returned bike ID
            window.location.href = `/technicians/checklist/${bike.id}`;
        })
        .catch(error => {
            console.error("Error:", error);
            alert("An error occurred while saving the details. Please try again.");
        });
}

// Make functions accessible from HTML
window.showBikeDetails = showBikeDetails;
window.showSummary = showSummary;
window.submitForm = submitForm;
