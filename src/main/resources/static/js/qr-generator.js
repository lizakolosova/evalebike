let currentGeneratedLink = '';
let currentQRCanvas = null;
let existingQRCodes = [];

function showQRModal() {
    if (!selectedBikeId) {
        alert('No bike selected');
        return;
    }

    resetQRModal();
    loadExistingQRCodes();
    new bootstrap.Modal(document.getElementById('qrGenerationModal')).show();
}

function resetQRModal() {
    document.getElementById('qrManagementView').style.display = 'block';
    document.getElementById('qrCreationView').style.display = 'none';
    document.getElementById('qrLoadingState').style.display = 'none';
    document.getElementById('qrResultState').style.display = 'none';
    document.getElementById('qrCodeContainer').innerHTML = '';
    currentGeneratedLink = '';
    currentQRCanvas = null;
}

function loadExistingQRCodes() {
    if (!selectedBikeId) return;

    const existingQRContainer = document.getElementById('existingQRCodes');
    existingQRContainer.innerHTML = '<div class="text-center"><div class="spinner-border spinner-border-sm" role="status"></div> Loading existing QR codes...</div>';

    const csrfToken = document.querySelector('meta[name="_csrf"]').getAttribute('content');
    const csrfHeader = document.querySelector('meta[name="_csrf_header"]').getAttribute('content');

    fetch(`/api/qr/bike/${selectedBikeId}`, {
        method: 'GET',
        headers: {
            [csrfHeader]: csrfToken
        }
    })
        .then(response => response.json())
        .then(data => {
            existingQRCodes = data;
            displayExistingQRCodes(data);
        })
        .catch(error => {
            console.error('Error loading existing QR codes:', error);
            existingQRContainer.innerHTML = '<div class="alert alert-warning">Failed to load existing QR codes</div>';
        });
}

function displayExistingQRCodes(qrCodes) {
    const container = document.getElementById('existingQRCodes');

    if (qrCodes.length === 0) {
        container.innerHTML = '<div class="text-center text-muted py-3">No active QR codes found for this bike</div>';
        return;
    }

    let html = '';
    qrCodes.forEach(qr => {
        const createdDate = new Date(qr.createdAt).toLocaleString();
        const expiresText = qr.expiresAt ?
            `Expires: ${new Date(qr.expiresAt).toLocaleString()}` :
            'Never expires';

        const isExpiringSoon = qr.expiresAt && new Date(qr.expiresAt) - new Date() < 24 * 60 * 60 * 1000; // 24 hours
        const expiryClass = isExpiringSoon ? 'text-warning' : 'text-muted';

        html += `
            <div class="qr-item border rounded p-3 mb-2" data-token="${qr.token}">
                <div class="d-flex justify-content-between align-items-start">
                    <div class="flex-grow-1">
                        <div class="d-flex align-items-center mb-1">
                            <span class="badge bg-${qr.type === 'public' ? 'success' : 'primary'} me-2">
                                <i class="fas fa-${qr.type === 'public' ? 'globe' : 'lock'} me-1"></i>
                                ${qr.type.toUpperCase()}
                            </span>
                            <small class="text-muted">Created: ${createdDate}</small>
                        </div>
                        <small class="${expiryClass} d-block">${expiresText}</small>
                        <div class="mt-2">
                            <button class="btn btn-sm btn-outline-primary me-1" onclick="viewQRCode('${qr.token}', '${qr.link}')">
                                <i class="fas fa-eye me-1"></i>View
                            </button>
                            <button class="btn btn-sm btn-outline-danger" onclick="deleteQRCode('${qr.token}')">
                                <i class="fas fa-trash me-1"></i>Delete
                            </button>
                        </div>
                    </div>
                </div>
            </div>
        `;
    });

    container.innerHTML = html;
}

function showCreateNewQR() {
    document.getElementById('qrManagementView').style.display = 'none';
    document.getElementById('qrCreationView').style.display = 'block';
}

function backToManagement() {
    document.getElementById('qrCreationView').style.display = 'none';
    document.getElementById('qrLoadingState').style.display = 'none';
    document.getElementById('qrResultState').style.display = 'none';
    document.getElementById('qrManagementView').style.display = 'block';
    loadExistingQRCodes(); // Refresh the list
}

function generateQR(type) {
    if (!selectedBikeId) {
        alert('No bike selected');
        return;
    }

    // Get expiration value
    const expirationSelect = document.getElementById('qrExpiration');
    const expirationHours = expirationSelect.value === '0' ? null : parseInt(expirationSelect.value);

    // Show loading state
    document.getElementById('qrCreationView').style.display = 'none';
    document.getElementById('qrLoadingState').style.display = 'block';

    const csrfToken = document.querySelector('meta[name="_csrf"]').getAttribute('content');
    const csrfHeader = document.querySelector('meta[name="_csrf_header"]').getAttribute('content');

    fetch('/api/qr', {
        method: 'POST',
        headers: {
            'Content-Type': 'application/json',
            [csrfHeader]: csrfToken
        },
        body: JSON.stringify({
            bikeId: selectedBikeId,
            type: type,
            expirationHours: expirationHours
        })
    })
        .then(response => {
            if (!response.ok) {
                return response.json().then(err => {
                    throw new Error(err.error || 'Failed to generate QR code');
                });
            }
            return response.json();
        })
        .then(data => {
            currentGeneratedLink = data.link;
            displayQRCode(data.link);
        })
        .catch(error => {
            console.error('Error:', error);
            showAlert('Failed to generate QR code: ' + error.message, 'danger');
            backToManagement();
        });
}

function viewQRCode(token, link) {
    currentGeneratedLink = link;
    document.getElementById('qrManagementView').style.display = 'none';
    displayQRCode(link, true); // true indicates this is a view-only mode
}

function deleteQRCode(token) {
    if (!confirm('Are you sure you want to delete this QR code? This action cannot be undone.')) {
        return;
    }

    const csrfToken = document.querySelector('meta[name="_csrf"]').getAttribute('content');
    const csrfHeader = document.querySelector('meta[name="_csrf_header"]').getAttribute('content');

    fetch(`/api/qr/${token}`, {
        method: 'DELETE',
        headers: {
            [csrfHeader]: csrfToken
        }
    })
        .then(response => {
            if (!response.ok) {
                throw new Error('Failed to delete QR code');
            }
            return response.json();
        })
        .then(() => {
            showAlert('QR code deleted successfully!', 'success');
            loadExistingQRCodes(); // Refresh the list
        })
        .catch(error => {
            console.error('Error:', error);
            showAlert('Failed to delete QR code. Please try again.', 'danger');
        });
}

function displayQRCode(link, isViewMode = false) {
    // Check if QRCode library is loaded
    if (typeof QRCode === 'undefined') {
        console.error('QRCode library is not loaded');
        showAlert('QR Code library failed to load. Please refresh the page and try again.', 'danger');
        backToManagement();
        return;
    }

    // Hide loading state
    document.getElementById('qrLoadingState').style.display = 'none';

    // Clear previous QR code
    const qrContainer = document.getElementById('qrCodeContainer');
    qrContainer.innerHTML = '';

    // Generate QR code
    const canvas = document.createElement('canvas');
    QRCode.toCanvas(canvas, link, {
        width: 256,
        height: 256,
        margin: 2,
        color: {
            dark: '#000000',
            light: '#FFFFFF'
        }
    }, function (error) {
        if (error) {
            console.error('QR Code generation error:', error);
            showAlert('Failed to generate QR code display. Please try again.', 'danger');
            backToManagement();
            return;
        }

        // Store canvas reference for download
        currentQRCanvas = canvas;

        // Display the QR code
        qrContainer.appendChild(canvas);

        // Update the link display
        document.getElementById('generatedLink').textContent = link;

        // Show result state
        document.getElementById('qrResultState').style.display = 'block';

        // Update back button text based on mode
        const backButton = document.getElementById('backToManagementBtn');
        if (isViewMode) {
            backButton.innerHTML = '<i class="fas fa-arrow-left me-2"></i>Back to QR Management';
        } else {
            backButton.innerHTML = '<i class="fas fa-arrow-left me-2"></i>Back to Management';
        }
    });
}

function downloadQR() {
    if (!currentQRCanvas) {
        showAlert('No QR code to download', 'warning');
        return;
    }

    const link = document.createElement('a');
    link.download = `bike-${selectedBikeId}-qr-code.png`;
    link.href = currentQRCanvas.toDataURL();

    document.body.appendChild(link);
    link.click();
    document.body.removeChild(link);

    showAlert('QR code downloaded successfully!', 'success');
}

function copyLink() {
    if (!currentGeneratedLink) {
        showAlert('No link to copy', 'warning');
        return;
    }

    navigator.clipboard.writeText(currentGeneratedLink).then(function() {
        showAlert('Link copied to clipboard!', 'success');
    }).catch(function(err) {
        console.error('Failed to copy link: ', err);
        showAlert('Failed to copy link. Please copy manually.', 'warning');
    });
}

function showAlert(message, type) {
    const alertDiv = document.createElement('div');
    alertDiv.className = `alert alert-${type} alert-dismissible fade show position-fixed`;
    alertDiv.style.cssText = 'top: 20px; right: 20px; z-index: 9999; min-width: 300px;';
    alertDiv.innerHTML = `
        ${message}
        <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Close"></button>
    `;

    document.body.appendChild(alertDiv);

    setTimeout(() => {
        if (alertDiv.parentNode) {
            alertDiv.remove();
        }
    }, 5000);
}

// Check if QR library is loaded when page loads
document.addEventListener('DOMContentLoaded', function() {
    if (typeof QRCode === 'undefined') {
        console.warn('QRCode library is not available. QR generation will not work.');
    } else {
        console.log('QRCode library loaded successfully');
    }
});