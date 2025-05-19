/**
 * Error List Management Script
 * Handles the "Mark as Resolved" functionality for error logs
 */

document.addEventListener('DOMContentLoaded', function() {
    // Use event delegation for dynamically created modals
    document.addEventListener('click', handleMarkAsResolvedClick);

    // Initialize tooltips
    initTooltips();
});

/**
 * Handles click events for the "Mark as Resolved" buttons
 */
function handleMarkAsResolvedClick(event) {
    if (!event.target.classList.contains('mark-resolved-btn')) return;

    const button = event.target;
    const errorId = button.getAttribute('data-error-id');
    const modalElement = button.closest('.modal');

    // Get the Bootstrap modal instance
    const modal = bootstrap.Modal.getInstance(modalElement);

    // Show loading state
    setButtonLoadingState(button, true);

    // Process the resolution
    resolveError(errorId)
        .then(() => {
            // On success
            removeErrorCard(modalElement);
            if (modal) modal.hide();
            showSuccessToast('Error successfully marked as resolved!');
        })
        .catch(error => {
            // On error
            console.error('Error resolution failed:', error);
            showErrorToast(`Failed to resolve error: ${error.message}`);
        })
        .finally(() => {
            // Reset button state
            setButtonLoadingState(button, false);
        });
}

/**
 * Makes the API call to resolve an error
 */
async function resolveError(errorId) {
    // Get CSRF token and header
    const { token, header } = getCsrfMeta();

    const response = await fetch(`/api/admins/errors/${errorId}/resolve`, {
        method: 'POST',
        headers: {
            'Content-Type': 'application/json',
            'X-Requested-With': 'XMLHttpRequest',
            [header]: token
        },
        body: JSON.stringify({
            resolutionNotes: "Resolved via admin dashboard"
        })
    });

    if (!response.ok) {
        const errorText = await response.text();
        throw new Error(`HTTP error! status: ${response.status}, body: ${errorText}`);
    }

    return response.json();
}

/**
 * Retrieves CSRF token from meta tags
 */
function getCsrfMeta() {
    const tokenMeta = document.querySelector('meta[name="_csrf"]');
    const headerMeta = document.querySelector('meta[name="_csrf_header"]');

    if (!tokenMeta || !headerMeta) {
        throw new Error('CSRF protection meta tags not found!');
    }

    return {
        token: tokenMeta.content,
        header: headerMeta.content
    };
}

/**
 * Updates button loading state
 */
function setButtonLoadingState(button, isLoading) {
    if (isLoading) {
        button.innerHTML = '<span class="spinner-border spinner-border-sm" role="status"></span> Processing...';
        button.disabled = true;
    } else {
        button.innerHTML = '<i class="fas fa-check-circle me-1"></i> Mark as Resolved';
        button.disabled = false;
    }
}

/**
 * Animates and removes the error card from the UI
 */
function removeErrorCard(modalElement) {
    const card = modalElement.closest('[data-error-card]');
    if (card) {
        card.style.transition = 'opacity 0.3s ease, transform 0.3s ease';
        card.style.opacity = '0';
        card.style.transform = 'scale(0.95)';
        setTimeout(() => card.remove(), 300);
    }
}

/**
 * Shows a success toast notification
 */
function showSuccessToast(message) {
    // You can replace this with a proper toast library or your own implementation
    const toast = document.createElement('div');
    toast.className = 'position-fixed bottom-0 end-0 p-3';
    toast.innerHTML = `
        <div class="toast show" role="alert" aria-live="assertive" aria-atomic="true">
            <div class="toast-header bg-success text-white">
                <strong class="me-auto">Success</strong>
                <button type="button" class="btn-close btn-close-white" data-bs-dismiss="toast" aria-label="Close"></button>
            </div>
            <div class="toast-body">
                ${message}
            </div>
        </div>
    `;

    document.body.appendChild(toast);
    setTimeout(() => toast.remove(), 5000);
}

/**
 * Shows an error toast notification
 */
function showErrorToast(message) {
    // You can replace this with a proper toast library or your own implementation
    const toast = document.createElement('div');
    toast.className = 'position-fixed bottom-0 end-0 p-3';
    toast.innerHTML = `
        <div class="toast show" role="alert" aria-live="assertive" aria-atomic="true">
            <div class="toast-header bg-danger text-white">
                <strong class="me-auto">Error</strong>
                <button type="button" class="btn-close btn-close-white" data-bs-dismiss="toast" aria-label="Close"></button>
            </div>
            <div class="toast-body">
                ${message}
            </div>
        </div>
    `;

    document.body.appendChild(toast);
    setTimeout(() => toast.remove(), 5000);
}

/**
 * Initializes Bootstrap tooltips
 */
function initTooltips() {
    const tooltipTriggerList = [].slice.call(document.querySelectorAll('[data-bs-toggle="tooltip"]'));
    tooltipTriggerList.map(function (tooltipTriggerEl) {
        return new bootstrap.Tooltip(tooltipTriggerEl);
    });
}