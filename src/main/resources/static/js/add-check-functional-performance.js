import { csrfToken, csrfHeaderName } from "./util/csrf.js";

let selectedBikeId = null;
let selectedBikeName = "";

document.addEventListener("DOMContentLoaded", function () {
    document.querySelectorAll('.select-bike-btn').forEach(btn => {
        btn.addEventListener("click", function (event) {
            event.preventDefault();
            selectedBikeId = btn.getAttribute("data-bike-id");
            selectedBikeName = btn.getAttribute("data-bike-name");

            const statusesDiv = document.getElementById("latest-statuses-bike-" + selectedBikeId);
            const placeholder = document.getElementById("componentStatusesPlaceholder");
            if (statusesDiv && placeholder) {
                const lis = statusesDiv.querySelectorAll("li");
                if (lis.length) {
                    placeholder.innerHTML = `<div class="row g-2">` +
                        Array.from(lis).map(li => {
                            const [component, status] = li.textContent.split(":").map(s => s.trim());
                            const badgeClass = status === 'WORKING' ? 'bg-success' : 'bg-danger';
                            return `
                                <div class="col-12"> 
                                    <div class="p-2 border rounded d-flex justify-content-between align-items-center mb-1">
                                        <span class="fw-semibold">${component}</span>
                                        <span class="badge ${badgeClass}">${status}</span>
                                    </div>
                                </div>
                            `;
                        }).join("") +
                        `</div>`;
                } else {
                    placeholder.innerHTML = "<p class='text-muted'>No previous functional check found.</p>";
                }
            } else if (placeholder) {
                placeholder.innerHTML = "<p class='text-muted'>No previous functional check found.</p>";
            }

            const confirmModalEl = document.getElementById("confirmUpdateModal");
            if (confirmModalEl) {
                const confirmModal = bootstrap.Modal.getOrCreateInstance(confirmModalEl);
                confirmModal.show();
            }
        });
    });

    const confirmUpdateBtn = document.getElementById("confirmUpdateBtn");
    if (confirmUpdateBtn) {
        confirmUpdateBtn.addEventListener("click", function () {
            const confirmModalEl = document.getElementById("confirmUpdateModal");
            if (confirmModalEl) {
                const confirmModal = bootstrap.Modal.getInstance(confirmModalEl);
                if (confirmModal) confirmModal.hide();
            }

            const bikeNamePlaceholder = document.getElementById("bikeNamePlaceholder");
            if (bikeNamePlaceholder) bikeNamePlaceholder.textContent = selectedBikeName;

            const funcModalEl = document.getElementById("functionalCheckModal");
            if (funcModalEl) funcModalEl.setAttribute("data-ticket-id", selectedBikeId);

            if (funcModalEl) {
                const funcModal = bootstrap.Modal.getOrCreateInstance(funcModalEl);
                funcModal.show();
            }
        });
    }

    const updateBtn = document.getElementById("updateFunctionalCheckBtn");
    if (updateBtn) {
        updateBtn.addEventListener("click", function () {
            const funcModalEl = document.getElementById("functionalCheckModal");
            const bikeId = funcModalEl ? funcModalEl.getAttribute("data-ticket-id") : selectedBikeId;
            const updatedStatuses = getUpdatedComponentStatuses();

            saveCheck(bikeId, updatedStatuses)
                .then(() => {
                    // Hide functional check modal
                    if (funcModalEl) {
                        const funcModal = bootstrap.Modal.getInstance(funcModalEl);
                        if (funcModal) funcModal.hide();
                    }
                    alert("Functional check updated!");
                    window.location.href = `/technicians/checklist/${bikeId}`;
                })
                .catch(error => {
                    console.error("Update error:", error);
                    alert("Failed to update the check. Try again.");
                });
        });
    }

    setupChecklistRedirect("skipToChecklist");
    setupChecklistRedirect("functionalCheckSubmitBtn");
});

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

function setupChecklistRedirect(buttonId) {
    const btn = document.getElementById(buttonId);
    if (btn) {
        btn.addEventListener("click", () => {
            if (!selectedBikeId) return;
            window.location.href = `/technicians/checklist/${selectedBikeId}`;
        });
    }
}