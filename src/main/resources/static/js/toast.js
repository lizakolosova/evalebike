function createToast(type, message) {
    const toastWrapper = document.createElement('div');
    toastWrapper.className = 'position-fixed bottom-0 end-0 p-3 z-1050';
    toastWrapper.style.zIndex = '1050';

    const toastColorClass = type === 'success' ? 'bg-success' : 'bg-danger';
    const toastTitle = type === 'success' ? 'Success' : 'Error';

    toastWrapper.innerHTML = `
        <div class="toast align-items-center text-white ${toastColorClass} border-0 show" role="alert" aria-live="assertive" aria-atomic="true">
            <div class="d-flex">
                <div class="toast-body">${message}</div>
                <button type="button" class="btn-close btn-close-white me-2 m-auto" data-bs-dismiss="toast" aria-label="Close"></button>
            </div>
        </div>
    `;

    document.body.appendChild(toastWrapper);
    setTimeout(() => toastWrapper.remove(), 5000);
}

export const Toast = {
    showSuccess(message) {
        createToast('success', message);
    },
    showError(message) {
        createToast('error', message);
    }
};