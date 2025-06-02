let csrfToken = document.querySelector("meta[name='_csrf']")?.getAttribute("content");
let csrfHeaderName = document.querySelector("meta[name='_csrf_header']")?.getAttribute("content");
import { saveCheck } from '../add-check-functional-performance.js';
import { Toast } from '../toast.js';
import {getRatingLabel, buildBikeData, getComponentStatuses} from './form-utils.js';
import {SECTIONS} from './constants.js';

function showSection(sectionId) {
    const modal = document.getElementById('addBikeModal');
    if (!modal) return;

    SECTIONS.forEach(id => {
        const section = modal.querySelector(`#${id}`);
        if (section) section.style.display = id === sectionId ? 'block' : 'none';
    });
}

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

    const submitButton = event.target || document.querySelector('button[data-customer-id]');
    const customerId = submitButton?.getAttribute('data-customer-id') || '';

    const bikeData = buildBikeData(customerId);

    const componentStatuses = getComponentStatuses();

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

window.showBikeDetails = () => showSection('bikeDetails');
window.showFunctionalCheckDetails = () => showSection('functionalCheckDetails');
window.showInspectionDetails = () => showSection('inspectionDetails');
window.showOtherDetails = () => showSection('otherDetails');
window.showSummary = showSummary;
window.submitForm = submitForm;