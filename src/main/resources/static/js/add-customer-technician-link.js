import {csrfHeaderName, csrfToken} from "./util/csrf.js";
import { Toast } from './toast.js';

document.querySelectorAll('.btn-outline-primary').forEach(btn => {
    btn.addEventListener('click', function() {
        const customerId = this.getAttribute('data-customer-id');
        fetch('/api/customer-technicians', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
                'Accept': 'application/json',
                    [csrfHeaderName]: csrfToken
            },
            body: JSON.stringify({ customerId })
        })
            .then(response => {
                if (response.ok) {
                    window.location.href = `/technicians/${customerId}/bike`;
                } else {
                    Toast.showError('Failed to create link!');
                }
            });
    });
});
