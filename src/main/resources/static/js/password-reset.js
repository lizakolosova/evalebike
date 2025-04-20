import { csrfToken, csrfHeaderName } from "./util/csrf.js";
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
                'Content-Type': 'application/json',
                [csrfHeaderName]: csrfToken
            },
            body: JSON.stringify({ newPassword })
        });

        if (response.ok) {
            alert('Password set successfully!');
            window.location.href = '/login';
        } else {
            const error = await response.text();
            alert('Error: ' + error);
        }
    } catch (err) {
        alert('Unexpected error: ' + err.message);
    }
});