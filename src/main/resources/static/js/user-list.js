import { csrfToken, csrfHeaderName } from "./util/csrf.js";
import { Toast } from './toast.js';

const csrf = {
    token: csrfToken || document.querySelector('meta[name="_csrf"]').content,
    headerName: csrfHeaderName || document.querySelector('meta[name="_csrf_header"]').content,
};

function getUserApiUrl(role, id) {
    switch (role.toUpperCase()) {
        case 'ADMIN': return `/api/admins/${id}`;
        case 'CUSTOMER': return `/api/customers/${id}`;
        case 'TECHNICIAN': return `/api/technicians/${id}`;
        default: throw new Error(`Unknown role/type: ${role}`);
    }
}

async function csrfFetch(url, options = {}) {
    options.headers = {
        ...(options.headers || {}),
        [csrf.headerName]: csrf.token,
        'Content-Type': options.headers?.['Content-Type'] || 'application/json',
    };
    return fetch(url, options);
}

function fillUserModal(user) {
    const modal = document.getElementById('userModal');
    modal.dataset.userId = user.id;
    modal.dataset.userType = user.type;
    modal.dataset.userRole = user.role;

    document.getElementById('modalUsername').textContent = user.name;
    document.getElementById('modalSurname').textContent = user.surname;
    document.getElementById('modalPhone').textContent = user.phone;
    document.getElementById('modalRole').textContent = user.role;
    document.getElementById('modalStatus').textContent = user.status;
}

function openEditModal(user) {
    const modalEl = document.getElementById("editUserModal");
    const modal = new bootstrap.Modal(modalEl);

    modalEl.querySelector("#editUserId").value = user.id;
    modalEl.querySelector("#editName").value = user.name;
    modalEl.querySelector("#editSurname").value = user.surname;
    modalEl.querySelector("#editEmail").value = user.email || '';
    modalEl.querySelector("#editPhone").value = user.phone || '';
    modalEl.querySelector("#editUserRole").value = user.role;

    modal.show();
}

async function submitEditForm() {
    const modalEl = document.getElementById("editUserModal");
    const id = modalEl.querySelector("#editUserId").value;
    const role = modalEl.querySelector("#editUserRole").value;

    const data = {
        name: modalEl.querySelector("#editName").value.trim(),
        surname: modalEl.querySelector("#editSurname").value.trim(),
        email: modalEl.querySelector("#editEmail").value.trim(),
        phoneNumber: modalEl.querySelector("#editPhone").value.trim(),
    };

    const url = getUserApiUrl(role, id);

    try {
        const response = await csrfFetch(url, {
            method: 'PATCH',
            body: JSON.stringify(data),
        });

        if (response.ok) {
            Toast.showSuccess('User updated successfully');
            location.reload();
        } else {
            const error = await response.text();
            Toast.showError('Failed to update user');
            console.error(error);
        }
    } catch (err) {
        Toast.showError('Error occurred while updating user');
        console.error(err);
    }
}

async function performUserAction(action) {
    const modal = document.getElementById('userModal');
    const userId = modal.dataset.userId;

    try {
        const response = await csrfFetch(`/api/superadmins/${action}/${userId}`, {
            method: 'POST',
        });

        if (response.ok) {
            Toast.showSuccess(`User ${action}d successfully`);
            window.location.reload();
        } else {
            Toast.showError(`Failed to ${action} user.`);
        }
    } catch (err) {
        Toast.showError(`An error occurred while ${action}ing the user.`);
        console.error(err);
    }
}

window.approveButton = () => performUserAction('approve');
window.rejectButton = () => performUserAction('reject');

window.deleteUser = async function() {
    const modal = document.getElementById('userModal');
    const userId = modal.dataset.userId;
    const userType = modal.dataset.userType;

    if (!confirm(`Are you sure you want to delete this ${userType}?`)) return;

    try {
        const endpoint = getUserApiUrl(userType, userId);
        const response = await csrfFetch(endpoint, { method: 'DELETE' });

        if (response.ok) {
            alert(`${userType.charAt(0).toUpperCase() + userType.slice(1)} deleted successfully`);
            window.location.reload();
        } else {
            const error = await response.text();
            throw new Error(error || `Failed to delete ${userType}`);
        }
    } catch (err) {
        alert(`Error: ${err.message}`);
        console.error(err);
    }
};

document.addEventListener('DOMContentLoaded', () => {
    const actionButtons = document.querySelectorAll('.user-action-btn');
    actionButtons.forEach(button => {
        button.addEventListener('click', () => {
            fillUserModal({
                id: button.getAttribute('data-id'),
                name: button.getAttribute('data-name'),
                surname: button.getAttribute('data-surname'),
                phone: button.getAttribute('data-phone'),
                role: button.getAttribute('data-role'),
                status: button.getAttribute('data-status'),
                type: button.getAttribute('data-type') || 'customer',
                email: button.getAttribute('data-email') || '',
            });
        });
    });

    document.getElementById("editUserForm").addEventListener("submit", function(e) {
        e.preventDefault();
        submitEditForm();
    });
});

window.editUser = function() {
    const modal = document.getElementById('userModal');
    openEditModal({
        id: modal.dataset.userId,
        name: document.getElementById('modalUsername').textContent,
        surname: document.getElementById('modalSurname').textContent,
        email: modal.dataset.userEmail || '',
        phone: document.getElementById('modalPhone').textContent,
        role: modal.dataset.userRole,
    });
};

