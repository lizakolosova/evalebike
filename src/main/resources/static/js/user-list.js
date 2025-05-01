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

window.deleteUser = async function() {
    const modal = document.getElementById('userModal');
    const userId = modal.dataset.userId;
    const userType = modal.dataset.userType;

    // Get CSRF token dynamically (in case it changes)
    const csrfToken = document.querySelector('meta[name="_csrf"]').content;
    const csrfHeaderName = document.querySelector('meta[name="_csrf_header"]').content;

    if (!confirm(`Are you sure you want to delete this ${userType}?`)) return;

    try {
        let endpoint, method;
        if (userType === 'technician') {
            endpoint = `/api/technicians/${userId}`;
            method = "DELETE";
        } else if (userType === 'customer') {
            endpoint = `/api/customers/${userId}`;
            method = "DELETE";
        } else if (userType === 'admin') {
            endpoint = `/api/admins/${userId}`;
            method = "DELETE";
        } else {
            throw new Error('Unknown user type');
        }

        const response = await fetch(endpoint, {
            method: method,
            headers: {
                [csrfHeaderName]: csrfToken,
                'Content-Type': 'application/json'
            }
        });

        if (response.ok) {
            alert(`${userType.charAt(0).toUpperCase() + userType.slice(1)} deleted successfully`);
            window.location.reload();
        } else {
            const error = await response.text();
            throw new Error(error || `Failed to delete ${userType}`);
        }
    } catch (error) {
        console.error('Delete error:', error);
        alert(`Error: ${error.message}`);
    }
};
