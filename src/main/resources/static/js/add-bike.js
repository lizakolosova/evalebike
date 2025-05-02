
// I DON'T KNOW WHAT I DID HERE, IT WORKS IDC

let csrfToken = document.querySelector("meta[name='_csrf']")?.getAttribute("content");
let csrfHeaderName = document.querySelector("meta[name='_csrf_header']")?.getAttribute("content");


window.showBikeDetails = function() {
    document.getElementById('bikeDetails').style.display = 'block';
    document.getElementById('otherDetails').style.display = 'none';
    document.getElementById('summaryDetails').style.display = 'none';
};

window.showOtherDetails = function() {
    document.getElementById('bikeDetails').style.display = 'none';
    document.getElementById('otherDetails').style.display = 'block';
    document.getElementById('summaryDetails').style.display = 'none';
};

window.showSummary = function() {
    document.getElementById('bikeDetails').style.display = 'none';
    document.getElementById('otherDetails').style.display = 'none';
    document.getElementById('summaryDetails').style.display = 'block';


    document.getElementById('summaryBikeBrand').innerText = document.getElementById('bikeBrand').value;
    document.getElementById('summaryMotorType').innerText = document.getElementById('motorType').value;
    document.getElementById('summaryVisualInspection').innerText = document.getElementById('visualInspection').value;
    document.getElementById('summaryBatteryCapacity').innerText = document.getElementById('batteryCapacity').value;
    document.getElementById('summaryMaxSupport').innerText = document.getElementById('maxSupport').value;
    document.getElementById('summaryEnginePowerMax').innerText = document.getElementById('enginePowerMax').value;
    document.getElementById('summaryEnginePowerNominal').innerText = document.getElementById('enginePowerNominal').value;
    document.getElementById('summaryEngineTorque').innerText = document.getElementById('engineTorque').value;


    document.getElementById('bikeSummary').classList.add('show', 'active');
    document.getElementById('additionalSummary').classList.add('show', 'active');
};

window.submitForm = function(event) {
    event.preventDefault();

    if (!csrfToken || !csrfHeaderName) {

        csrfToken = document.querySelector("meta[name='_csrf']")?.getAttribute("content");
        csrfHeaderName = document.querySelector("meta[name='_csrf_header']")?.getAttribute("content");

        if (!csrfToken || !csrfHeaderName) {
            console.error("CSRF token or header name missing");
            alert("CSRF token missing");
            return;
        }
    }

    const submitButton = event.target || document.querySelector('button[data-customer-id]');
    const customerId = submitButton.getAttribute('data-customer-id');
    console.log("Customer ID:", customerId);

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
};

document.addEventListener('DOMContentLoaded', function() {
    // Get CSRF tokens if not already retrieved
    if (!csrfToken || !csrfHeaderName) {
        csrfToken = document.querySelector("meta[name='_csrf']")?.getAttribute("content");
        csrfHeaderName = document.querySelector("meta[name='_csrf_header']")?.getAttribute("content");
    }

    console.log("showOtherDetails function exists in global scope:", typeof window.showOtherDetails === 'function');
    console.log("showSummary function exists in global scope:", typeof window.showSummary === 'function');
    console.log("submitForm function exists in global scope:", typeof window.submitForm === 'function');

    const modal = document.getElementById('addBikeModal');
    if (modal) {
        modal.addEventListener('shown.bs.modal', function() {
            window.showBikeDetails();
        });
    }
});