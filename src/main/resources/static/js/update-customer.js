import {csrfToken, csrfHeaderName} from "./util/csrf.js";

const form = document.querySelector('#patch-user-form');
form.addEventListener('submit', async e => {
    e.preventDefault();
    const customerId = form.getAttribute(`data-customer-id`);

    const response = await fetch(`/api/customers/${customerId}`, {
        method: "PATCH",
        headers: {
            "Content-Type": 'application/json',
            [csrfHeaderName]: csrfToken
        },
        body: JSON.stringify({
            email: document.querySelector('#edit-email').value,
            name: document.querySelector('#edit-name').value,
            surname: document.querySelector('#edit-surname').value,
            phoneNumber: document.querySelector('#edit-phoneNumber').value
        }),
    });

    if (response.status === 204) {
        alert(`The customer with ID ${customerId} was successfully updated!`);
        window.location.reload();
    } else {
        alert('Failed to update ticket');
    }
});