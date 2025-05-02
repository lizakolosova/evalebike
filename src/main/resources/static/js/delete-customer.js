import {csrfToken, csrfHeaderName} from "./util/csrf.js";

async function deleteCustomer(id){

    const response = await fetch(`/api/customers/${id}`, {
        method: "DELETE",
        headers: {
            [csrfHeaderName]: csrfToken
        }
    })

    if (response.ok) {
        console.log("Successfully deleted customer");
        window.location.href = '/admins'
    } else {
        throw new Error("Error: " + response.statusText);
    }
}

window.deleteCustomer = deleteCustomer;