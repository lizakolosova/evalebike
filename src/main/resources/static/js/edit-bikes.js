let selectedBikeId = null;
let originalBikeData = {};

document.getElementById('bikeSearch').addEventListener('input', function(e) {
    const searchTerm = e.target.value.toLowerCase();
    const bikeCards = document.querySelectorAll('.bike-card');

    bikeCards.forEach(card => {
        const brand = card.getAttribute('data-brand').toLowerCase();
        const description = card.getAttribute('data-description').toLowerCase();
        const motorType = card.getAttribute('data-motor-type').toLowerCase();

        if (brand.includes(searchTerm) || description.includes(searchTerm) || motorType.includes(searchTerm)) {
            card.style.display = 'block';
        } else {
            card.style.display = 'none';
        }
    });
});

function selectBike(bikeId) {
    // Remove previous selection
    document.querySelectorAll('.bike-card').forEach(card => {
        card.classList.remove('selected');
    });

    // Add selection to clicked card
    const selectedCard = document.querySelector(`[data-bike-id="${bikeId}"]`);
    selectedCard.classList.add('selected');

    // Store selected bike ID
    selectedBikeId = bikeId;

    // Get bike data from card attributes
    const bikeData = {
        id: bikeId,
        brand: selectedCard.getAttribute('data-brand'),
        description: selectedCard.getAttribute('data-description'),
        motorType: selectedCard.getAttribute('data-motor-type'),
        batteryCapacity: selectedCard.getAttribute('data-battery-capacity'),
        maxSupport: selectedCard.getAttribute('data-max-support'),
        enginePowerMax: selectedCard.getAttribute('data-engine-power-max'),
        enginePowerNominal: selectedCard.getAttribute('data-engine-power-nominal'),
        engineTorque: selectedCard.getAttribute('data-engine-torque'),
        vibrMin: selectedCard.getAttribute('data-vibr-min'),
        vibrMax: selectedCard.getAttribute('data-vibr-max')
    };

    // Store original data for reset functionality
    originalBikeData = { ...bikeData };

    // Populate form
    populateForm(bikeData);

    // Show form, hide no selection message
    document.getElementById('noBikeSelected').style.display = 'none';
    document.getElementById('bikeEditForm').style.display = 'block';
}

function populateForm(bikeData) {
    document.getElementById('bikeId').value = bikeData.id;
    document.getElementById('editBikeBrand').value = bikeData.brand || '';
    document.getElementById('editMotorType').value = bikeData.motorType || '';
    document.getElementById('editDescription').value = bikeData.description || '';
    document.getElementById('editBatteryCapacity').value = bikeData.batteryCapacity || '';
    document.getElementById('editMaxSupport').value = bikeData.maxSupport || '';
    document.getElementById('editEnginePowerMax').value = bikeData.enginePowerMax || '';
    document.getElementById('editEnginePowerNominal').value = bikeData.enginePowerNominal || '';
    document.getElementById('editEngineTorque').value = bikeData.engineTorque || '';
    document.getElementById('editVibrMin').value = bikeData.vibrMin || '';
    document.getElementById('editVibrMax').value = bikeData.vibrMax || '';
}

function clearSelection() {
    // Remove all selections
    document.querySelectorAll('.bike-card').forEach(card => {
        card.classList.remove('selected');
    });

    // Hide form, show no selection message
    document.getElementById('bikeEditForm').style.display = 'none';
    document.getElementById('noBikeSelected').style.display = 'block';

    selectedBikeId = null;
    originalBikeData = {};
}

function resetForm() {
    if (originalBikeData.id) {
        populateForm(originalBikeData);
    }
}

function updateBike(event) {
    event.preventDefault();

    if (!selectedBikeId) {
        alert('No bike selected');
        return;
    }

    const formData = new FormData(event.target);
    const bikeData = Object.fromEntries(formData.entries());

    // Get CSRF token
    const csrfToken = document.querySelector('meta[name="_csrf"]').getAttribute('content');
    const csrfHeader = document.querySelector('meta[name="_csrf_header"]').getAttribute('content');

    // Send update request
    fetch(`/api/bikes/${selectedBikeId}`, {
        method: 'PATCH',
        headers: {
            'Content-Type': 'application/json',
            [csrfHeader]: csrfToken
        },
        body: JSON.stringify(bikeData)
    })
        .then(response => {
            if (response.ok) {
                return response.json();
            }
            throw new Error('Failed to update bike');
        })
        .then(data => {
            // Update the card display
            const selectedCard = document.querySelector(`[data-bike-id="${selectedBikeId}"]`);
            if (selectedCard) {
                selectedCard.querySelector('h5').textContent = bikeData.brand;
                selectedCard.querySelector('p').textContent = bikeData.description;
                selectedCard.querySelector('.badge').textContent = bikeData.motorType;

                Object.keys(bikeData).forEach(key => {
                    if (key !== '_csrf') {
                        selectedCard.setAttribute(`data-${key.replace(/([A-Z])/g, '-$1').toLowerCase()}`, bikeData[key]);
                    }
                });
            }

            originalBikeData = { ...bikeData, id: selectedBikeId };

            showAlert('Bike updated successfully!', 'success');
        })
        .catch(error => {
            console.error('Error:', error);
            showAlert('Failed to update bike. Please try again.', 'danger');
        });
}

function showAlert(message, type) {
    // Create alert element
    const alertDiv = document.createElement('div');
    alertDiv.className = `alert alert-${type} alert-dismissible fade show position-fixed`;
    alertDiv.style.cssText = 'top: 20px; right: 20px; z-index: 9999; min-width: 300px;';
    alertDiv.innerHTML = `
        ${message}
        <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
    `;

    document.body.appendChild(alertDiv);

    // Auto remove after 5 seconds
    setTimeout(() => {
        if (alertDiv.parentNode) {
            alertDiv.remove();
        }
    }, 5000);
}

