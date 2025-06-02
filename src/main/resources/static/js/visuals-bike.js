import { csrfToken, csrfHeaderName } from "./util/csrf.js";

// Fixed JavaScript form handling
document.addEventListener('DOMContentLoaded', function() {
    const visualInspectionModal = document.getElementById('visualInspectionModal');
    const showUpdateVisualsModalBtn = document.getElementById('showUpdateVisualsModalBtn');
    const bikeBrandPlaceholder = document.getElementById('bikeBrandPlaceholder');
    const visualInspectionForm = document.getElementById('visualInspectionForm');
    const lightningRatingSelect = document.getElementById('lightningRating');
    const brakeRatingSelect = document.getElementById('brakeRating');
    const tireRatingSelect = document.getElementById('tireRating');
    const submitBtn = document.getElementById('submitVisualsBtn');

    visualInspectionModal.addEventListener('show.bs.modal', function () {

        const bike = [[${bike}]];

        if (bike) {
            bikeBrandPlaceholder.textContent = bike.brand;

            if (bike.inspectionResults) {
                if (bike.inspectionResults.lightning !== undefined) {
                    lightningRatingSelect.value = bike.inspectionResults.lightning;
                }
                if (bike.inspectionResults.brake !== undefined) {
                    brakeRatingSelect.value = bike.inspectionResults.brake;
                }
                if (bike.inspectionResults.tireQuality !== undefined) {
                    tireRatingSelect.value = bike.inspectionResults.tireQuality;
                }
            }
        }
    });

    visualInspectionForm.addEventListener('submit', async function(event) {
        event.preventDefault();

        submitBtn.disabled = true;
        submitBtn.innerHTML = '<i class="fas fa-spinner fa-spin me-2"></i>Saving...';

        const bikeId = showUpdateVisualsModalBtn.dataset.bikeId;
        const lightning = parseInt(lightningRatingSelect.value);
        const brake = parseInt(brakeRatingSelect.value);
        const tireQuality = parseInt(tireRatingSelect.value);

        const inspectionData = {
            lightning: lightning,
            brake: brake,
            tireQuality: tireQuality
        };

        console.log('Sending data:', inspectionData); // Debug log

        try {
            const response = await fetch(`/api/bikes/visuals/update/${bikeId}`, {
                method: 'PATCH',
                headers: {
                    'Content-Type': 'application/json',
                    [csrfHeader]: csrfToken
                },
                body: JSON.stringify(inspectionData)
            });

            console.log('Response status:', response.status); // Debug log

            if (response.ok) {
                // Close the modal
                const modalInstance = bootstrap.Modal.getInstance(visualInspectionModal);
                if (modalInstance) {
                    modalInstance.hide();
                }
                // Redirect to the checklist page after successful update
                window.location.href = `/technicians/checklist/${bikeId}`;
            } else {
                const errorText = await response.text();
                console.error('Failed to update visual inspection:', response.status, errorText);
                alert('Failed to update visual inspection. Please try again.');

                // Re-enable submit button
                submitBtn.disabled = false;
                submitBtn.innerHTML = '<i class="fas fa-check-circle me-2"></i>Save and Continue';
            }
        } catch (error) {
            console.error('Error submitting visual inspection:', error);
            alert('An error occurred. Please check your network connection.');

            submitBtn.disabled = false;
            submitBtn.innerHTML = '<i class="fas fa-check-circle me-2"></i>Save and Continue';
        }
    });
});