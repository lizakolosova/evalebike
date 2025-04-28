import {csrfToken, csrfHeaderName} from "./util/csrf.js";

document.addEventListener('DOMContentLoaded', () => {
    const actionButtons = document.querySelectorAll('.user-action-btn');

    actionButtons.forEach(button => {
        button.addEventListener('click', () => {
            // Extract data attributes from the clicked button
            const id = button.getAttribute('data-id');
            const name = button.getAttribute('data-name');
            const surname = button.getAttribute('data-surname');
            const phone = button.getAttribute('data-phone');
            const role = button.getAttribute('data-role');
            const status = button.getAttribute('data-status');
            const type = button.getAttribute('data-type') || 'customer'; // default to customer if not specified

            // Set modal content
            document.getElementById('modalUsername').textContent = name;
            document.getElementById('modalSurname').textContent = surname;
            document.getElementById('modalPhone').textContent = phone;
            document.getElementById('modalRole').textContent = role;
            document.getElementById('modalStatus').textContent = status;

            // Store ID and type in the modal element itself
            const modal = document.getElementById('userModal');
            modal.dataset.userId = id;
            modal.dataset.userType = type;
        });
    });
});

// Make these functions available globally
window.editUser = function() {
    const modal = document.getElementById('userModal');
    const userId = modal.dataset.userId;
    window.location.href = `/edit-user/${userId}`;
};

window.approveButton = async function() {
    const modal = document.getElementById('userModal');
    const userId = modal.dataset.userId;

    try {
        const response = await fetch(`/api/superAdmin/approve/${userId}`, {
            method: "POST",
            headers: {
                "Content-Type": "application/json",
                [csrfHeaderName]: csrfToken
            }
        });

        if (response.ok) {
            alert('User approved successfully');
            window.location.reload();
        } else {
            alert('Failed to approve user.');
        }
    } catch (error) {
        console.error('Error:', error);
        alert('An error occurred while approving the user.');
    }
};

window.rejectButton = async function() {
    const modal = document.getElementById('userModal');
    const userId = modal.dataset.userId;

    try {
        const response = await fetch(`/api/superAdmin/reject/${userId}`, {
            method: "POST",
            headers: {
                "Content-Type": "application/json",
                [csrfHeaderName]: csrfToken
            }
        });

        if (response.ok) {
            alert('User rejected successfully');
            window.location.reload();
        } else {
            alert('Failed to reject user.');
        }
    } catch (error) {
        console.error('Error:', error);
        alert('An error occurred while rejecting the user.');
    }
};

window.deleteTechnician = async function() {
    const modal = document.getElementById('userModal');
    const userId = modal.dataset.userId;
    const userType = modal.dataset.userType;

    try {
        let endpoint;
        if (userType === 'technician') {
            endpoint = `/api/technicians/${userId}`;
        } else if (userType === 'customer') {
            endpoint = `/api/customers/${userId}`;
        } else {
            endpoint = `/api/admins/${userId}`;
        }

        const response = await fetch(endpoint, {
            method: "DELETE",
            headers: {
                [csrfHeaderName]: csrfToken
            }
        });

        if (response.ok) {
            alert('User deleted successfully');
            window.location.reload();
        } else {
            alert('Failed to delete user.');
        }
    } catch (error) {
        console.error('Error:', error);
        alert('An error occurred while deleting the user.');
    }
};