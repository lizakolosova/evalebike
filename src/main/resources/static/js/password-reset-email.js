import { csrfToken, csrfHeaderName } from "./util/csrf.js";
import { Toast } from './toast.js';

let selectedUserId = null;
document.querySelectorAll('.triggerPasswordChange').forEach(function(btn) {
    btn.addEventListener('click', function() {
        selectedUserId = this.getAttribute('data-user-id');
        const modal = new bootstrap.Modal(document.getElementById('confirmPasswordChangeModal'));
        modal.show();
    });
});

document.getElementById('confirmSendEmail').addEventListener('click', async function() {
    this.disabled = true;

    try {
        const response = await fetch(`/api/users/${selectedUserId}/send-email`, {
            method: 'POST',
            headers: {
                "Content-Type": "application/json",
                "Accept": "application/json",
                [csrfHeaderName]: csrfToken
            }
        });

        if (response.ok) {
            Toast.showSuccess('Password change email sent!');
        } else {
            const error = await response.text();
            Toast.showError('Error: ' + error);
        }
    } catch (err) {
        Toast.showError('Unexpected error: ' + err.message);
    } finally {
        bootstrap.Modal.getInstance(document.getElementById('confirmPasswordChangeModal')).hide();
        this.disabled = false;
    }
});

