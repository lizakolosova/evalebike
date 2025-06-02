import {csrfToken, csrfHeaderName} from "./util/csrf.js";
import { Toast } from './toast.js';

const modal = new bootstrap.Modal(document.getElementById('benchModal'));

document.getElementById('saveLocationBtn').addEventListener('click', async (e) => {
    e.preventDefault();
    let data = {
        locationId: document.getElementById('locationDropdown').value
    };
    fetch("/api/benches", {
        method: "POST",
        headers: {
            "Content-Type": "application/json",
            [csrfHeaderName]: csrfToken
        },
        body: JSON.stringify(data)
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
            Toast.showSuccess("Bench location saved successfully.");
        })
        .catch(error => {
            console.error("Error:", error);
            Toast.showError("An error occurred while saving customer details. Please try again.");
        });
});