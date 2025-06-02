import {csrfToken, csrfHeaderName} from "./util/csrf.js";
import { Toast } from './toast.js';

async function deleteCustomer(id){

    const response = await fetch(`/api/customers/${id}`, {
        method: "DELETE",
        headers: {
            [csrfHeaderName]: csrfToken
        }
    })

    if (response.ok) {
        Toast.showSuccess("Successfully deleted customer");
        window.location.href = '/admins'
    } else {
        throw new Error("Error: " + response.statusText);
    }
}

window.deleteCustomer = deleteCustomer;