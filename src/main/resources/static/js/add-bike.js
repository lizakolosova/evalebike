let csrfToken = document.querySelector("meta[name='_csrf']")?.getAttribute("content");
let csrfHeaderName = document.querySelector("meta[name='_csrf_header']")?.getAttribute("content");

const componentLabels = {
    REAR_LIGHT: "Rear Light",
    REAR_BRAKE: "Rear Brake",
    DERAILLEUR_GEAR: "Derailleur Gear",
    DISPLAY: "Display",
    PHONE_HOLDER: "Phone Holder",
    HUB_GEAR: "Hub Gear",
    FRONT_LIGHT: "Front Light",
    FRONT_BRAKE: "Front Brake",
    SADDLE_SUSPENSION: "Saddle Suspension"
};

const statusLabels = {
    WORKING: "Working",
    BROKEN: "Broken",
    NOT_APPLICABLE: "Not Applicable"
};
window.showBikeDetails = function() {
    const modal = document.getElementById('addBikeModal');
    if (modal) {
        modal.querySelector('#bikeDetails').style.display = 'block';
        modal.querySelector('#otherDetails').style.display = 'none';
        modal.querySelector('#inspectionDetails').style.display = 'none';
        modal.querySelector('#functionalCheckDetails').style.display = 'none';
        modal.querySelector('#summaryDetails').style.display = 'none';
    }
};

window.showOtherDetails = function() {
    const modal = document.getElementById('addBikeModal');
    if (modal) {
        modal.querySelector('#bikeDetails').style.display = 'none';
        modal.querySelector('#otherDetails').style.display = 'block';
        modal.querySelector('#inspectionDetails').style.display = 'none';
        modal.querySelector('#functionalCheckDetails').style.display = 'none';
        modal.querySelector('#summaryDetails').style.display = 'none';
    }
};

window.showInspectionDetails = function() {
    const modal = document.getElementById('addBikeModal');
    if (modal) {
        modal.querySelector('#bikeDetails').style.display = 'none';
        modal.querySelector('#otherDetails').style.display = 'none';
        modal.querySelector('#inspectionDetails').style.display = 'block';
        modal.querySelector('#functionalCheckDetails').style.display = 'none';
        modal.querySelector('#summaryDetails').style.display = 'none';
    }
};

window.showFunctionalCheckDetails = function() {
    const modal = document.getElementById('addBikeModal');
    if (modal) {
        modal.querySelector('#bikeDetails').style.display = 'none';
        modal.querySelector('#otherDetails').style.display = 'none';
        modal.querySelector('#inspectionDetails').style.display = 'none';
        modal.querySelector('#functionalCheckDetails').style.display = 'block';
        modal.querySelector('#summaryDetails').style.display = 'none';
    }
};

window.showSummary = function() {
    const modal = document.getElementById('addBikeModal');
    if (modal) {
        modal.querySelector('#bikeDetails').style.display = 'none';
        modal.querySelector('#otherDetails').style.display = 'none';
        modal.querySelector('#inspectionDetails').style.display = 'none';
        modal.querySelector('#functionalCheckDetails').style.display = 'none';

        modal.querySelector('#summaryDetails').style.display = 'block';

        const bikeSummary = modal.querySelector('#bikeSummary');
        const additionalSummary = modal.querySelector('#additionalSummary');
        if (bikeSummary) bikeSummary.classList.add('show', 'active');
        if (additionalSummary) additionalSummary.classList.add('show', 'active');

        if (modal.querySelector('#summaryBikeBrand')) {
            modal.querySelector('#summaryBikeBrand').innerText = modal.querySelector('#bikeBrand').value;
        }
        if (modal.querySelector('#summaryMotorType')) {
            modal.querySelector('#summaryMotorType').innerText = modal.querySelector('#motorType').value;
        }
        if (modal.querySelector('#summaryVisualInspection')) {
            modal.querySelector('#summaryVisualInspection').innerText = modal.querySelector('#visualInspection').value;
        }
        if (modal.querySelector('#summaryBatteryCapacity')) {
            modal.querySelector('#summaryBatteryCapacity').innerText = modal.querySelector('#batteryCapacity').value;
        }
        if (modal.querySelector('#summaryMaxSupport')) {
            modal.querySelector('#summaryMaxSupport').innerText = modal.querySelector('#maxSupport').value;
        }
        if (modal.querySelector('#summaryEnginePowerMax')) {
            modal.querySelector('#summaryEnginePowerMax').innerText = modal.querySelector('#enginePowerMax').value;
        }
        if (modal.querySelector('#summaryEnginePowerNominal')) {
            modal.querySelector('#summaryEnginePowerNominal').innerText = modal.querySelector('#enginePowerNominal').value;
        }
        if (modal.querySelector('#summaryEngineTorque')) {
            modal.querySelector('#summaryEngineTorque').innerText = modal.querySelector('#engineTorque').value;
        }
        if (modal.querySelector('#summaryLightningRating')) {
            modal.querySelector('#summaryLightningRating').innerText = getRatingLabel(modal.querySelector('#lightningRating').value);
        }
        if (modal.querySelector('#summaryBrakeRating')) {
            modal.querySelector('#summaryBrakeRating').innerText = getRatingLabel(modal.querySelector('#brakeRating').value);
        }
        if (modal.querySelector('#summaryTireRating')) {
            modal.querySelector('#summaryTireRating').innerText = getRatingLabel(modal.querySelector('#tireRating').value);
        }
    }
};

function getRatingLabel(value) {
    switch (value) {
        case '0': return "- (Very Bad)";
        case '1': return "- (Bad)";
        case '2': return "**** (Neutral)";
        case '3': return "+ (Good)";
        case '4': return "++ (Very Good)";
        case '5': return "n.v.t (Not Applicable)";
        default: return "Unknown";
    }
}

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
        engineTorque: parseFloat(document.getElementById("engineTorque").value),
        inspectionResults: {
            lightning: parseInt(document.getElementById("lightningRating").value),
            brake: parseInt(document.getElementById("brakeRating").value),
            tireQuality: parseInt(document.getElementById("tireRating").value)
        }
    };

    const components = Object.keys(componentLabels);
    let componentStatuses = {};
    components.forEach(comp => {
        const radios = document.getElementsByName(comp);
        radios.forEach(radio => {
            if (radio.checked) {
                componentStatuses[comp] = radio.value;
            }
        });
    });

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
            const checkData = {
                bikeId: bike.id,
                componentStatuses: componentStatuses
            };
            return fetch("/api/checks", {
                method: "POST",
                headers: {
                    "Content-Type": "application/json",
                    [csrfHeaderName]: csrfToken
                },
                body: JSON.stringify(checkData)
            })
                .then(response => {
                    if (!response.ok) throw new Error("Error creating check: " + response.statusText);
                    return response.text();
                })
                .then(msg => {
                    alert("Bike and functional check saved!");
                    window.location.href = `/technicians/checklist/${bike.id}`;
                });
        })
        .catch(error => {
            console.error("Error:", error);
            alert("An error occurred while saving the details. Please try again.");
        });
};

document.addEventListener('DOMContentLoaded', function() {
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