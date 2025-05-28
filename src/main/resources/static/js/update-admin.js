import {csrfToken, csrfHeaderName} from "./util/csrf.js";

const form = document.querySelector('#patch-user-form');
form.addEventListener('submit', async e => {
    e.preventDefault();
    const adminId = form.getAttribute(`data-admin-id`);

    const requestData = {
        email: document.querySelector('#edit-email').value,
        name: document.querySelector('#edit-name').value,
        surname: document.querySelector('#edit-surname').value,
        phoneNumber: document.querySelector('#edit-phoneNumber').value
    };

    console.log('Sending request to:', `/api/admins/${adminId}`);
    console.log('Request data:', requestData);
    console.log('CSRF Token:', csrfToken);
    console.log('CSRF Header:', csrfHeaderName);

    try {
        const response = await fetch(`/api/admins/${adminId}`, {
            method: "PATCH",
            headers: {
                "Content-Type": 'application/json',
                [csrfHeaderName]: csrfToken
            },
            body: JSON.stringify(requestData),
        });

        console.log('Response status:', response.status);
        console.log('Response headers:', [...response.headers.entries()]);

        if (response.status === 204) {
            console.log(`The admin with ID ${adminId} was successfully updated!`);
            window.location.reload();
        } else {
            console.log('Failed to update admin');

            // Try to get the error response body
            const contentType = response.headers.get('content-type');
            let errorBody;

            if (contentType && contentType.includes('application/json')) {
                errorBody = await response.json();
            } else {
                errorBody = await response.text();
            }

            console.log('Error response body:', errorBody);
        }
    } catch (error) {
        console.error('Network or parsing error:', error);
    }
});