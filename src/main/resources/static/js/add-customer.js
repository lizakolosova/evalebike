import {csrfToken, csrfHeaderName} from "./util/csrf.js";
import { Toast } from './toast.js';

document.getElementById('register-customer-form').addEventListener('submit', async (e) => {
    e.preventDefault();

    var customerData = {
        name: document.getElementById("name").value,
        surname: document.getElementById("surname").value,
        email: document.getElementById("email").value,
        phoneNumber: document.getElementById("phone").value
    };

    console.log("Sending data:", customerData);

    fetch("/api/customers", {
        method: "POST",
        headers: {
            "Content-Type": "application/json",
            "Accept": "application/json",
            [csrfHeaderName]: csrfToken
        },
        body: JSON.stringify(customerData)
    })
        .then(response => {
            if (response.ok) {
                return response.text();
            } else {
                throw new Error("Error: " + response.statusText);
            }
        })
        .then(message => {
            console.log("Response:", message);
            sessionStorage.setItem('shouldReload', 'true');
            window.history.back();
        })
        .catch(error => {
            console.error("Error:", error);
            Toast.showError("An error occurred while saving customer details. Please try again.");
        });
});