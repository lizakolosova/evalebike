import { csrfToken, csrfHeaderName } from "./util/csrf.js";

// Show Bike Details section
function showBikeDetails() {
    document.getElementById('bikeDetails').style.display = 'block';
    document.getElementById('otherDetails').style.display = 'none';
    document.getElementById('inspectionDetails').style.display = 'none';
    document.getElementById('summaryDetails').style.display = 'none';
}

// Show Other Details section
function showOtherDetails() {
    document.getElementById('bikeDetails').style.display = 'none';
    document.getElementById('otherDetails').style.display = 'block';
    document.getElementById('inspectionDetails').style.display = 'none';
    document.getElementById('summaryDetails').style.display = 'none';
}

// Show Inspection Ratings section
function showInspectionDetails() {
    document.getElementById('bikeDetails').style.display = 'none';
    document.getElementById('otherDetails').style.display = 'none';
    document.getElementById('inspectionDetails').style.display = 'block';
    document.getElementById('summaryDetails').style.display = 'none';
}

// Show Summary (Step 1)
function showSummary() {
    document.getElementById('bikeDetails').style.display = 'none';
    document.getElementById('otherDetails').style.display = 'none';
    document.getElementById('inspectionDetails').style.display = 'none';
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

    // Add inspection ratings to the summary
    document.getElementById('summaryLightningRating').innerText = getRatingLabel(document.getElementById('lightningRating').value);
    document.getElementById('summaryBrakeRating').innerText = getRatingLabel(document.getElementById('brakeRating').value);
    document.getElementById('summaryTireRating').innerText = getRatingLabel(document.getElementById('tireRating').value);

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

// Get the label for the rating based on the value
function getRatingLabel(value) {
    switch (value) {
        case '0': return "- (Very Bad)";
        case '1': return "0 (Bad)";
        case '2': return "1 (Neutral)";
        case '3': return "2 (Good)";
        case '4': return "3 (Very Good)";
        case '5': return "4 (Not Applicable)";
        default: return "Unknown";
    }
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
        engineTorque: parseFloat(document.getElementById("engineTorque").value),
        inspectionResults: {
            lightning: parseInt(document.getElementById("lightningRating").value),
            brake: parseInt(document.getElementById("brakeRating").value),
            tireQuality: parseInt(document.getElementById("tireRating").value)
        }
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
window.showInspectionDetails = showInspectionDetails;
window.showSummary = showSummary;
window.goToSummaryStep1 = goToSummaryStep1;
window.goToSummaryStep2 = goToSummaryStep2;
window.submitForm = submitForm;