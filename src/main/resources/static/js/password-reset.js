import { csrfToken, csrfHeaderName } from "./util/csrf.js";
import { Toast } from './toast.js';

const urlParams = new URLSearchParams(window.location.search);
const token = urlParams.get('token');
const userId = urlParams.get('userId');

document.getElementById('token').value = token;
document.getElementById('userId').value = userId;

document.getElementById('passwordForm').addEventListener('submit', async function (e) {
    e.preventDefault();

    const newPassword = document.getElementById('newPassword').value;

    try {
        const response = await fetch(`/api/users/${userId}/password?token=${encodeURIComponent(token)}`, {
            method: 'PATCH',
            headers: {
                "Content-Type": "application/json",
                "Accept": "application/json",
                [csrfHeaderName]: csrfToken
            },
            body: JSON.stringify({ newPassword })
        });

        if (response.ok) {
            Toast.showSuccess('Password set successfully!');
            window.location.href = '/login';
        } else {
            const error = await response.text();
            Toast.showError('Error: ' + error);
        }
    } catch (err) {
        Toast.showError('Unexpected error: ' + err.message);
    }
});