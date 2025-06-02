import { csrfToken, csrfHeaderName } from "./util/csrf.js";
import { Toast } from './toast.js';

const urlParams = new URLSearchParams(window.location.search);
const token = urlParams.get('token');
const userId = urlParams.get('userId');

document.getElementById('changePasswordForm').addEventListener('submit', async function (e) {
    e.preventDefault();

    const oldPassword = document.getElementById('oldPassword').value;
    const newPassword = document.getElementById('newPassword').value;

    try {
        const response = await fetch(`/api/users/${userId}/new-password?token=${encodeURIComponent(token)}`, {
            method: 'PATCH',
            headers: {
                'Content-Type': 'application/json',
                "Accept": "application/json",
                [csrfHeaderName]: csrfToken
            },
            body: JSON.stringify({ oldPassword, newPassword })
        });

        if (response.ok) {
            Toast.showSuccess('Password changed successfully!');
            window.location.href = '/login';
        } else {
            const error = await response.text();
            Toast.showError('Error: ' + error);
        }
    } catch (err) {
        Toast.showError('Unexpected error: ' + err.message);
    }
});


