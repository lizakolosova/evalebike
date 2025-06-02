import { Toast } from './toast.js';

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

    const data = { id, name, surname, email, phoneNumber, password: "" };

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
                "Accept": "application/json"
            },
            body: JSON.stringify(data)
        });

        if (response.ok) {
            Toast.showSuccess("User updated successfully");
            location.reload();
        } else {
            const error = await response.text();
            console.error(error);
            Toast.showError("Failed to update user");
        }
    } catch (error) {
        console.error(error);
        Toast.showError("Error occurred while updating user");
    }
}