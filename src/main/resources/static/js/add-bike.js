let csrfToken = document.querySelector("meta[name='_csrf']")?.getAttribute("content");
let csrfHeaderName = document.querySelector("meta[name='_csrf_header']")?.getAttribute("content");
import { saveCheck } from './add-check-functional-performance.js';
import { Toast } from './toast.js';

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

function getValue(id) {
    const el = document.getElementById(id);
    return el ? el.value.trim() : '';
}

function getFloat(id) {
    const val = parseFloat(getValue(id));
    return isNaN(val) ? 0 : val;
}

function getInt(id) {
    const val = parseInt(getValue(id));
    return isNaN(val) ? 0 : val;
}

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

function showSection(sectionId) {
    const sections = ['bikeDetails', 'otherDetails', 'inspectionDetails', 'functionalCheckDetails', 'summaryDetails'];
    const modal = document.getElementById('addBikeModal');
    if (!modal) return;

    sections.forEach(id => {
        const section = modal.querySelector(`#${id}`);
        if (section) section.style.display = id === sectionId ? 'block' : 'none';
    });
}

// Global navigation functions
window.showBikeDetails = () => showSection('bikeDetails');
window.showOtherDetails = () => showSection('otherDetails');
window.showInspectionDetails = () => showSection('inspectionDetails');
window.showFunctionalCheckDetails = () => showSection('functionalCheckDetails');

window.showSummary = function () {
    const modal = document.getElementById('addBikeModal');
    if (!modal) return;

    showSection('summaryDetails');

    const bikeSummary = modal.querySelector('#bikeSummary');
    const additionalSummary = modal.querySelector('#additionalSummary');
    if (bikeSummary) bikeSummary.classList.add('show', 'active');
    if (additionalSummary) additionalSummary.classList.add('show', 'active');

    const mappings = [
        ['bikeBrand', 'summaryBikeBrand'],
        ['motorType', 'summaryMotorType'],
        ['visualInspection', 'summaryVisualInspection'],
        ['batteryCapacity', 'summaryBatteryCapacity'],
        ['maxSupport', 'summaryMaxSupport'],
        ['enginePowerMax', 'summaryEnginePowerMax'],
        ['enginePowerNominal', 'summaryEnginePowerNominal'],
        ['engineTorque', 'summaryEngineTorque'],
        ['lightningRating', 'summaryLightningRating', getRatingLabel],
        ['brakeRating', 'summaryBrakeRating', getRatingLabel],
        ['tireRating', 'summaryTireRating', getRatingLabel]
    ];

    mappings.forEach(([fieldId, summaryId, formatter = v => v || '']) => {
        const input = modal.querySelector(`#${fieldId}`);
        const summary = modal.querySelector(`#${summaryId}`);
        if (input && summary) {
            summary.innerText = formatter(input.value);
        }
    });
};

window.submitForm = function (event) {
    event.preventDefault();

    if (!csrfToken || !csrfHeaderName) {
        csrfToken = document.querySelector("meta[name='_csrf']")?.getAttribute("content");
        csrfHeaderName = document.querySelector("meta[name='_csrf_header']")?.getAttribute("content");
        if (!csrfToken || !csrfHeaderName) {
            console.error("CSRF token or header name missing");
            Toast.showError("CSRF token missing");
            return;
        }
    }

    const submitButton = event.target || document.querySelector('button[data-customer-id]');
    const customerId = submitButton?.getAttribute('data-customer-id') || '';

    const bikeData = {
        brand: getValue("bikeBrand"),
        motorType: getValue("motorType"),
        description: getValue("visualInspection"),
        customerId: customerId,
        batteryCapacity: getFloat("batteryCapacity"),
        maxSupport: getFloat("maxSupport"),
        enginePowerMax: getFloat("enginePowerMax"),
        enginePowerNominal: getFloat("enginePowerNominal"),
        engineTorque: getFloat("engineTorque"),
        vibrMin: getFloat("vibrMin"),
        vibrMax: getFloat("vibrMax"),
        inspectionResults: {
            lightning: getInt("lightningRating"),
            brake: getInt("brakeRating"),
            tireQuality: getInt("tireRating")
        }
    };

    const components = [
        "REAR_LIGHT", "REAR_BRAKE", "DERAILLEUR_GEAR", "DISPLAY",
        "PHONE_HOLDER", "HUB_GEAR", "FRONT_LIGHT", "FRONT_BRAKE", "SADDLE_SUSPENSION"
    ];

    let componentStatuses = [];
    components.forEach(comp => {
        const radios = document.getElementsByName(comp);
        radios.forEach(radio => {
            if (radio.checked) {
                componentStatuses.push({
                    componentName: comp,
                    status: radio.value
                });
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
        .then(async response => {
            if (!response.ok) {
                const errorText = await response.text();
                throw new Error(`Server error: ${response.status} - ${errorText}`);
            }
            return response.json();
        })
        .then(bike => {
            console.log("Bike created:", bike);
            return saveCheck(bike.id, componentStatuses, csrfHeaderName, csrfToken)
                .then(() => {
                    Toast.showSuccess("Bike and functional check saved!");
                    window.location.href = `/technicians/checklist/${bike.id}`;
                });
        })
        .catch(error => {
            console.error("Error:", error);
            Toast.showError("An error occurred while saving the details. Please try again.");
        });
};

document.addEventListener('DOMContentLoaded', function () {
    if (!csrfToken || !csrfHeaderName) {
        csrfToken = document.querySelector("meta[name='_csrf']")?.getAttribute("content");
        csrfHeaderName = document.querySelector("meta[name='_csrf_header']")?.getAttribute("content");
    }

    console.log("Global functions loaded:", {
        showOtherDetails: typeof window.showOtherDetails === 'function',
        showSummary: typeof window.showSummary === 'function',
        submitForm: typeof window.submitForm === 'function'
    });

    const modal = document.getElementById('addBikeModal');
    if (modal) {
        modal.addEventListener('shown.bs.modal', function () {
            window.showBikeDetails();
        });
    }
});