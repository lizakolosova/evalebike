import { csrfToken, csrfHeaderName } from "./util/csrf.js";

// Show Bike Details section
function showBikeDetails() {
    document.getElementById('bikeDetails').style.display = 'block';
    document.getElementById('otherDetails').style.display = 'none';
    document.getElementById('summaryDetails').style.display = 'none';
}

// Show Other Details section
function showOtherDetails() {
    document.getElementById('bikeDetails').style.display = 'none';
    document.getElementById('otherDetails').style.display = 'block';
    document.getElementById('summaryDetails').style.display = 'none';
}

// Show Summary (Step 1)
function showSummary() {
    document.getElementById('bikeDetails').style.display = 'none';
    document.getElementById('otherDetails').style.display = 'none';
    document.getElementById('summaryDetails').style.display = 'block';

    // Set values
    document.getElementById('summaryBikeBrand').innerText = document.getElementById('bikeBrand').value;
    document.getElementById('summaryMotorType').innerText = document.getElementById('motorType').value;
    document.getElementById('summaryVisualInspection').innerText = document.getElementById('visualInspection').value;
    document.getElementById('summaryBatteryCapacity').innerText = document.getElementById('batteryCapacity').value;
    document.getElementById('summaryMaxSupport').innerText = document.getElementById('maxSupport').value;
    document.getElementById('summaryEnginePowerMax').innerText = document.getElementById('enginePowerMax').value;
    document.getElementById('summaryEnginePowerNominal').innerText = document.getElementById('enginePowerNominal').value;
    document.getElementById('summaryEngineTorque').innerText = document.getElementById('engineTorque').value;

    // Show summary step 1 initially
    goToSummaryStep1();
}

// Summary navigation
function goToSummaryStep1() {
    document.getElementById('summaryStep1').style.display = 'block';
    document.getElementById('summaryStep2').style.display = 'none';
}

function goToSummaryStep2() {
    document.getElementById('summaryStep1').style.display = 'none';
    document.getElementById('summaryStep2').style.display = 'block';
}

// Submit form
function submitForm(event) {
    event.preventDefault();  // prevent page reload

    if (!csrfToken || !csrfHeaderName) {
        console.error("CSRF token or header name missing");
        alert("CSRF token missing");
        return;
    }

    // Get customer ID from button
    const customerElement = document.querySelector('[data-customer-id]');
    const customerId = customerElement ? customerElement.dataset.customerId : null;
    console.log(customerId);

    // Build the bike object
    const bikeData = {
        brand: document.getElementById("bikeBrand").value.trim(),
        motorType: document.getElementById("motorType").value.trim(),
        description: document.getElementById("visualInspection").value.trim(),
        customerId: customerId,
        batteryCapacity: parseFloat(document.getElementById("batteryCapacity").value),
        maxSupport: parseFloat(document.getElementById("maxSupport").value),
        enginePowerMax: parseFloat(document.getElementById("enginePowerMax").value),
        enginePowerNominal: parseFloat(document.getElementById("enginePowerNominal").value),
        engineTorque: parseFloat(document.getElementById("engineTorque").value)
    };

    // Submit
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
            return response.json();
        })
        .then(bike => {
            console.log("Bike created:", bike);
            window.location.href = `/technicians/checklist/${bike.id}`;
        })
        .catch(error => {
            console.error("Error:", error);
            alert("An error occurred while saving the details. Please try again.");
        });
}

// Expose to window (so buttons can call them)
window.showBikeDetails = showBikeDetails;
window.showOtherDetails = showOtherDetails;
window.showSummary = showSummary;
window.goToSummaryStep1 = goToSummaryStep1;
window.goToSummaryStep2 = goToSummaryStep2;
window.submitForm = submitForm;