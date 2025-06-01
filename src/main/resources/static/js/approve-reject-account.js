import {csrfToken, csrfHeaderName} from "./util/csrf.js";
import { Toast } from './toast.js';

const approveButton = document.querySelectorAll(".approve-btn")
const rejectButton = document.querySelectorAll(".reject-btn")


// Function to handle approve action
approveButton.forEach(button => {
    button.addEventListener('click', async (evt) => {
        evt.preventDefault();  // Prevent default action (if any)

        // Get the user ID from the data-id attribute
        const userId = button.getAttribute('data-id');

        try {
            const response = await fetch(`/api/superadmins/approve/${userId}`, {
                method: "POST",
                headers: {
                    "Content-Type": "application/json",
                    [csrfHeaderName]: csrfToken
                }

            });

            if (response.ok) {
                Toast.showSuccess('User approved successfully');
                // Update status in the UI without reload
                const row = button.closest('tr');
                row.querySelector('td:nth-child(5)').innerText = 'APPROVED';

                // Hide approve and reject buttons after approval
                row.querySelectorAll(".approve-btn, .reject-btn").forEach(btn => {
                    btn.style.display = 'none';  // Hide the buttons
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

// Function to handle reject action
rejectButton.forEach(button => {
    button.addEventListener('click', async (evt) => {
        evt.preventDefault();  // Prevent default action (if any)

        // Get the user ID from the data-id attribute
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
                // Update status in the UI without reload
                const row = button.closest('tr');
                row.querySelector('td:nth-child(5)').innerText = 'APPROVED';

                // Hide approve and reject buttons after approval
                row.querySelectorAll(".approve-btn, .reject-btn").forEach(btn => {
                    btn.style.display = 'none';  // Hide the buttons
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