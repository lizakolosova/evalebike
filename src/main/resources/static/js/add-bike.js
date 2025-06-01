let csrfToken = document.querySelector("meta[name='_csrf']")?.getAttribute("content");
let csrfHeaderName = document.querySelector("meta[name='_csrf_header']")?.getAttribute("content");
import { saveCheck } from './add-check-functional-performance.js';

function showSection(sectionId) {
    const sections = ['bikeDetails', 'otherDetails', 'inspectionDetails', 'summaryDetails'];
    const modal = document.getElementById('addBikeModal');
    if (!modal) return;

    sections.forEach(id => {
        const section = modal.querySelector(`#${id}`);
        if (section) section.style.display = id === sectionId ? 'block' : 'none';
    });
}

window.showBikeDetails = () => showSection('bikeDetails');
window.showOtherDetails = () => showSection('otherDetails');
window.showInspectionDetails = () => showSection('inspectionDetails');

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

function setSummaryText(fieldId, summaryId, formatter = v => v || '') {
    const modal = document.getElementById('addBikeModal');
    if (!modal) return;
    const summary = modal.querySelector(`#${summaryId}`);
    const value = getValue(fieldId);
    if (summary) summary.innerText = formatter(value);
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

window.showSummary = function () {
    const modal = document.getElementById('addBikeModal');
    if (!modal) return;

    showSection('summaryDetails');

    const bikeSummary = modal.querySelector('#bikeSummary');
    const additionalSummary = modal.querySelector('#additionalSummary');
    if (bikeSummary) bikeSummary.classList.add('show', 'active');
    if (additionalSummary) additionalSummary.classList.add('show', 'active');

    // Populate summary
    setSummaryText('bikeBrand', 'summaryBikeBrand');
    setSummaryText('motorType', 'summaryMotorType');
    setSummaryText('visualInspection', 'summaryVisualInspection');
    setSummaryText('batteryCapacity', 'summaryBatteryCapacity');
    setSummaryText('maxSupport', 'summaryMaxSupport');
    setSummaryText('enginePowerMax', 'summaryEnginePowerMax');
    setSummaryText('enginePowerNominal', 'summaryEnginePowerNominal');
    setSummaryText('engineTorque', 'summaryEngineTorque');
    setSummaryText('lightningRating', 'summaryLightningRating', getRatingLabel);
    setSummaryText('brakeRating', 'summaryBrakeRating', getRatingLabel);
    setSummaryText('tireRating', 'summaryTireRating', getRatingLabel);
    setSummaryText('vibrMin', 'summaryVibrMin');
    setSummaryText('vibrMax', 'summaryVibrMax');
};

window.submitForm = function (event) {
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
                    alert("Bike and functional check saved!");
                    window.location.href = `/technicians/checklist/${bike.id}`;
                });
        })
        .catch(error => {
            console.error("Error:", error);
            alert("An error occurred while saving the details. Please try again.");
        });
};

document.addEventListener('DOMContentLoaded', function () {
    if (!csrfToken || !csrfHeaderName) {
        csrfToken = document.querySelector("meta[name='_csrf']")?.getAttribute("content");
        csrfHeaderName = document.querySelector("meta[name='_csrf_header']")?.getAttribute("content");
    }

    const modal = document.getElementById('addBikeModal');
    if (modal) {
        modal.addEventListener('shown.bs.modal', function () {
            window.showBikeDetails();
        });
    }
});