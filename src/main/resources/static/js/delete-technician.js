import {csrfToken, csrfHeaderName} from "./util/csrf.js";
import { Toast } from './toast.js';

document.addEventListener("DOMContentLoaded", () => {
    document.querySelectorAll(".delete-customer-btn").forEach(btn => {
        btn.addEventListener("click", () => {
            const id = btn.getAttribute("data-id");
            deleteCustomer(id);
        });
    });
});

async function deleteTechnician(id){

    const response = await fetch(`/api/technician/${id}`, {
        method: "DELETE",
        headers: {
            [csrfHeaderName]: csrfToken
        }
    })

    if (response.ok) {
        Toast.showSuccess("Successfully deleted technician");
        window.location.href = '/admins'
    } else {
        throw new Error("Error: " + response.statusText);
    }
}

window.deleteTechnician = deleteTechnician;