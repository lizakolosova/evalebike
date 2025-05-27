import {csrfToken, csrfHeaderName} from "./util/csrf.js";

const form = document.querySelector('#patch-user-form');
form.addEventListener('submit', async e => {
    e.preventDefault();
    const technicianId = form.getAttribute(`data-technician-id`);

    const response = await fetch(`/api/technicians/${technicianId}`, {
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
        console.log(`The customer with ID ${technicianId} was successfully updated!`);
        window.location.reload();
    } else {
        console.log('Failed to update ticket');
    }
});