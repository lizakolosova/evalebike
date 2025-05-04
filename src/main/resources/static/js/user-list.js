import {csrfToken, csrfHeaderName} from "./util/csrf.js";

window.addEventListener('pageshow', function() {
    if (sessionStorage.getItem('shouldReload')) {
        sessionStorage.removeItem('shouldReload');
        window.location.reload();
    }
});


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

// Add these functions to your user-list.js

function openEditModal(id, name, surname, email, phoneNumber, role) {
    document.getElementById("editUserId").value = id;
    document.getElementById("editName").value = name;
    document.getElementById("editSurname").value = surname;
    document.getElementById("editEmail").value = email;
    document.getElementById("editPhone").value = phoneNumber;
    document.getElementById("editUserRole").value = role;

    const editModal = new bootstrap.Modal(document.getElementById("editUserModal"));
    editModal.show();
}

async function submitEditForm() {
    const id = document.getElementById("editUserId").value;
    const name = document.getElementById("editName").value;
    const surname = document.getElementById("editSurname").value;
    const email = document.getElementById("editEmail").value;
    const phoneNumber = document.getElementById("editPhone").value;
    const role = document.getElementById("editUserRole").value;

    // Get CSRF token
    const csrfToken = document.querySelector('meta[name="_csrf"]').content;
    const csrfHeaderName = document.querySelector('meta[name="_csrf_header"]').content;

    const data = {
        name,
        surname,
        email,
        phoneNumber,
        // Add other fields if needed
    };

    let url;
    if (role === "ADMIN") {
        url = `/api/admins/${id}`;
    } else if (role === "CUSTOMER") {
        url = `/api/customers/${id}`;
    } else if (role === "TECHNICIAN") {
        url = `/api/technicians/${id}`;
    }

    try {
        const response = await fetch(url, {
            method: "PATCH",
            headers: {
                "Content-Type": "application/json",
                [csrfHeaderName]: csrfToken
            },
            body: JSON.stringify(data)
        });

        if (response.ok) {
            alert("User updated successfully");
            location.reload();
        } else {
            const error = await response.text();
            console.error(error);
            alert("Failed to update user");
        }
    } catch (error) {
        console.error(error);
        alert("Error occurred while updating user");
    }
}

// Add event listener for the edit form submission
document.getElementById("editUserForm").addEventListener("submit", function(e) {
    e.preventDefault();
    submitEditForm();
});

// Update your existing modal button click handler to include edit functionality
document.addEventListener('DOMContentLoaded', () => {
    const actionButtons = document.querySelectorAll('.user-action-btn');

    actionButtons.forEach(button => {
        button.addEventListener('click', () => {
            // Extract data attributes
            const id = button.getAttribute('data-id');
            const name = button.getAttribute('data-name');
            const surname = button.getAttribute('data-surname');
            const phone = button.getAttribute('data-phone');
            const role = button.getAttribute('data-role');
            const status = button.getAttribute('data-status');
            const type = button.getAttribute('data-type') || 'customer';

            // For email - admins use email as name, others might have separate email attribute
            const email = type === 'admin' ? name : button.getAttribute('data-email') || '';

            // Set modal content
            document.getElementById('modalUsername').textContent = name;
            document.getElementById('modalSurname').textContent = surname;
            document.getElementById('modalPhone').textContent = phone;
            document.getElementById('modalRole').textContent = role;
            document.getElementById('modalStatus').textContent = status;

            // Store ID and type in the modal
            const modal = document.getElementById('userModal');
            modal.dataset.userId = id;
            modal.dataset.userType = type;
            modal.dataset.userRole = role;
            modal.dataset.userEmail = email;
        });
    });
});

// Update the editUser function to use the data from the modal
window.editUser = function() {
    const modal = document.getElementById('userModal');
    const id = modal.dataset.userId;
    const name = modal.dataset.username || document.getElementById('modalUsername').textContent;
    const surname = modal.dataset.surname || document.getElementById('modalSurname').textContent;
    const phone = modal.dataset.phone || document.getElementById('modalPhone').textContent;
    const role = modal.dataset.userRole;
    const email = modal.dataset.userEmail;

    openEditModal(id, name, surname, email, phone, role);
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
