import {csrfToken, csrfHeaderName} from "./util/csrf.js";
import { Toast } from './toast.js';
const form = document.querySelector('#add-admin-form');
form.addEventListener('submit', async e => {
    e.preventDefault();

    const response = await fetch(`/api/admins`, {
        headers: {
            'Content-Type': 'application/json',
            'Accept': 'application/json',
            [csrfHeaderName]: csrfToken
        },
        method: 'POST',
        body: JSON.stringify({
            name: document.querySelector('#name').value,
            surname: document.querySelector('#surname').value,
            email: document.querySelector('#email').value,
            password: document.querySelector('#password').value,
            phoneNumber: document.querySelector('#phoneNumber').value
        }),
    });

    if (response.status === 201) {
        const data = await response.json();
        console.log('Admin created successfully:', data);
        Toast.showSuccess('Admin created successfully!');
        sessionStorage.setItem('shouldReload', 'true');
        window.history.back();
    } else {
        const errorData = await response.json();
        console.error('Failed to create admin:', errorData);
        Toast.showError(`Failed to create admin: ${errorData.message || 'Unknown error'}`);
    }
});

