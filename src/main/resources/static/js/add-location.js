import {csrfToken, csrfHeaderName} from "./util/csrf.js";
import { Toast } from './toast.js';

const form = document.querySelector('#add-location-form');
form.addEventListener('submit', async e => {
    e.preventDefault();

    const button = document.querySelector('.btn-login');
    const adminId = button.getAttribute('data-admin-id');

    const response = await fetch(`/api/admins/${adminId}/locations`, {
        headers: {
            'Content-Type': 'application/json',
            'Accept': 'application/json',
            [csrfHeaderName]: csrfToken
        },
        method: 'POST',
        body: JSON.stringify({
            shopName: document.querySelector('#shopName').value,
            address: document.querySelector('#address').value,
            zipcode: document.querySelector('#zipcode').value,
            city:  document.querySelector('#city').value,
            adminId: adminId
        }),
    });

    if (response.status === 201) {
        const data = await response.json();
        console.log('Location created successfully:', data);
        Toast.showSuccess('Location created successfully!');
        form.reset();
    } else {
        const errorData = await response.json();
        console.error('Failed to create location:', errorData);
        Toast.showError(`Failed to create location: ${errorData.message || 'Unknown error'}`);
    }
});