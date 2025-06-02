import {csrfToken, csrfHeaderName} from "./util/csrf.js";
import { Toast } from './toast.js';

const approveButton = document.querySelectorAll(".approve-btn")
const rejectButton = document.querySelectorAll(".reject-btn")

approveButton.forEach(button => {
    button.addEventListener('click', async (evt) => {
        evt.preventDefault();

        const userId = button.getAttribute('data-id');

        try {
            const response = await fetch(`/api/superadmins/approve/${userId}`, {
                method: "POST",
                headers: {
                    "Content-Type": "application/json",
                    "Accept": "application/json",
                    [csrfHeaderName]: csrfToken
                }

            });

            if (response.ok) {
                Toast.showSuccess('User approved successfully');
                const row = button.closest('tr');
                row.querySelector('td:nth-child(5)').innerText = 'APPROVED';

                row.querySelectorAll(".approve-btn, .reject-btn").forEach(btn => {
                    btn.style.display = 'none';
                });
            } else {
                Toast.showError('Error: User could not be approved.');
            }
        } catch (error) {
            console.error('Error:', error);
            Toast.showError('Error: Could not approve the user.');
        }
    });
});

rejectButton.forEach(button => {
    button.addEventListener('click', async (evt) => {
        evt.preventDefault();

        const userId = button.getAttribute('data-id');

        try {
            const response = await fetch(`/api/superadmins/reject/${userId}`, {
                method: "POST",
                headers: {
                    "Content-Type": "application/json",
                    [csrfHeaderName]: csrfToken
                }

            });

            if (response.ok) {

                Toast.showSuccess('User approved successfully');
                const row = button.closest('tr');
                row.querySelector('td:nth-child(5)').innerText = 'APPROVED';

                row.querySelectorAll(".approve-btn, .reject-btn").forEach(btn => {
                    btn.style.display = 'none';
                });

            } else {
                Toast.showError('Error: User could not be rejected.');
            }
        } catch (error) {
            console.error('Error:', error);
            Toast.showError('Error: Could not reject the user.');
        }
    });
});