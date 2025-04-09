import { csrfToken, csrfHeaderName } from "./util/csrf.js";

function showCustomerDetails() {
    document.getElementById('summaryDetails').style.display = 'none';
    document.getElementById('customerDetails').style.display = 'block';
}

function showSummary() {
    document.getElementById('customerDetails').style.display = 'none';
    document.getElementById('summaryDetails').style.display = 'block';

    document.getElementById('summaryName').innerText = document.getElementById('customerName').value;
    document.getElementById('summarySurname').innerText = document.getElementById('customerSurname').value;
    document.getElementById('summaryEmail').innerText = document.getElementById('customerEmail').value;
    document.getElementById('summaryPhone').innerText = document.getElementById('customerPhone').value;
}

function submitForm(event) {
    event.preventDefault();

    const customerData = {
        name: document.getElementById("customerName").value,
        surname: document.getElementById("customerSurname").value,
        email: document.getElementById("customerEmail").value,
        phoneNumber: document.getElementById("customerPhone").value,
        password: document.getElementById("customerPassword").value
    };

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
            if (!response.ok) {
                throw new Error("Error creating customer: " + response.statusText);
            }
            return response.json();
        })
        .then(customer => {
            console.log("Customer created successfully:", customer);
            sessionStorage.setItem("customerId", customer.id);
            alert("Customer saved successfully!");
            window.location.href = `/technicians/${customer.id}/bike`;
        })
        .catch(error => {
            console.error("Error:", error);
            alert("An error occurred while saving the details. Please try again.");
        });
}

window.showCustomerDetails = showCustomerDetails;
window.showSummary = showSummary;
window.submitForm = submitForm;
