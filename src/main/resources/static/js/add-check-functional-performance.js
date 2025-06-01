import { csrfToken, csrfHeaderName } from "./util/csrf.js";
import { Toast } from './toast.js';

const updateBtn = document.getElementById('showUpdateModalBtn');


document.addEventListener("DOMContentLoaded", function () {
    const updateBtn = document.getElementById("showUpdateModalBtn");
    let selectedBikeId = updateBtn?.getAttribute("data-bike-id");
    console.log("Bike ID:", selectedBikeId);

    const updateFunctionalBtn = document.getElementById("updateFunctionalCheckBtn");
    if (updateFunctionalBtn) {
        updateFunctionalBtn.addEventListener("click", function () {
            const funcModalEl = document.getElementById("functionalCheckModal");
            const updatedStatuses = getUpdatedComponentStatuses();

            saveCheck(selectedBikeId, updatedStatuses)
                .then(() => {
                    if (funcModalEl) {
                        const funcModal = bootstrap.Modal.getInstance(funcModalEl);
                        if (funcModal) funcModal.hide();
                    }
                    Toast.showSuccess("Functional check updated!");
                    window.location.href = `/technicians/checklist/${selectedBikeId}`;
                })
                .catch(error => {
                    console.error("Update error:", error);
                    Toast.showError("Failed to update the check. Try again.");
                });
        });
    }

    setupChecklistRedirect("skipToChecklist", selectedBikeId);
    setupChecklistRedirect("functionalCheckSubmitBtn", selectedBikeId);
});

function setupChecklistRedirect(buttonId, bikeId) {
    const btn = document.getElementById(buttonId);
    if (btn) {
        btn.addEventListener("click", () => {
            if (!bikeId) return;
            window.location.href = `/technicians/checklist/${bikeId}`;
        });
    }
}


export function saveCheck(bikeId, componentStatusesArray) {
    const componentStatuses = {};
    componentStatusesArray.forEach(item => {
        componentStatuses[item.componentName] = item.status;
    });

    const checkData = {
        bikeId: Number(bikeId),
        componentStatuses: componentStatuses
    };

    return fetch("/api/checks", {
        method: "POST",
        headers: {
            "Content-Type": "application/json",
            "Accept": "application/json",
            [csrfHeaderName]: csrfToken
        },
        body: JSON.stringify(checkData)
    })
        .then(async response => {
            if (!response.ok) {
                let errorMsg = await response.text();
                throw new Error("Error saving check: " + errorMsg);
            }
            return response.text();
        });
}

function getUpdatedComponentStatuses() {
    const statuses = [];
    const rows = document.querySelectorAll("#functionalCheckModal tbody tr");
    rows.forEach(row => {
        const radio = row.querySelector("input[type='radio']");
        if (!radio) return;
        const componentName = radio.name;
        const selected = row.querySelector(`input[name="${componentName}"]:checked`);
        if (selected) {
            statuses.push({
                componentName: componentName,
                status: selected.value
            });
        }
    });
    return statuses;
}