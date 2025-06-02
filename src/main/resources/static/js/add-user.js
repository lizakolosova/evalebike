import { Toast } from './toast.js';
import {csrfHeaderName, csrfToken} from "./util/csrf.js";

document.addEventListener('DOMContentLoaded', function() {

    const addCustomerModal = document.getElementById('addCustomerModal');
    if (addCustomerModal) {
        addCustomerModal.addEventListener('hidden.bs.modal', function() {
            document.getElementById('customerBikeForm').reset();
            document.getElementById('customerDetails').style.display = 'block';
            document.getElementById('summaryDetails').style.display = 'none';
        });
    }

    const searchInput = document.getElementById('customerSearch');
    if (searchInput) {
        searchInput.addEventListener('input', function() {
            const searchTerm = this.value.toLowerCase();
            const customerRows = document.querySelectorAll('.search-info-card .d-flex.border-bottom:not(.fw-bold)');

            customerRows.forEach(row => {
                const text = row.textContent.toLowerCase();
                row.style.display = text.includes(searchTerm) ? '' : 'none';
            });
        });
    }
});

function showCustomerDetails() {
    document.getElementById('summaryDetails').style.display = 'none';
    document.getElementById('customerDetails').style.display = 'block';
}

function showSummary() {
    const name = document.getElementById('customerName').value;
    const surname = document.getElementById('customerSurname').value;
    const email = document.getElementById('customerEmail').value;
    const phone = document.getElementById('customerPhone').value;

    if (!name || !surname || !email || !phone) {
        Toast.showError('Please fill in all required fields');
        return;
    }

    document.getElementById('customerDetails').style.display = 'none';
    document.getElementById('summaryDetails').style.display = 'block';

    document.getElementById('summaryName').innerText = name;
    document.getElementById('summarySurname').innerText = surname;
    document.getElementById('summaryEmail').innerText = email;
    document.getElementById('summaryPhone').innerText = phone;
}

async function submitForm(event) {
    event.preventDefault();

    const submitBtn = event.target.closest('form').querySelector('button[type="button"].btn-success');
    submitBtn.disabled = true;
    submitBtn.innerHTML = `<span class="spinner-border spinner-border-sm" role="status" aria-hidden="true"></span> Loading...`;

    const customerData = {
        name: document.getElementById('customerName').value,
        surname: document.getElementById('customerSurname').value,
        email: document.getElementById('customerEmail').value,
        phoneNumber: document.getElementById('customerPhone').value
    };

    try {
        const response = await fetch('/api/customers', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
                'Accept': 'application/json',
                [csrfHeaderName]: csrfToken
            },
            body: JSON.stringify(customerData),
            credentials: 'same-origin'
        });

        if (!response.ok) {
            const errorText = await response.text();
            throw new Error('Error creating customer: ' + (errorText || response.statusText));
        }

        const customer = await response.json();
        const modal = bootstrap.Modal.getInstance(document.getElementById('addCustomerModal'));
        if (modal) modal.hide();

        window.location.href = `/technicians/${customer.id}/bike`;

    } catch (error) {
        console.error('Error:', error);
        Toast.showError('Error creating customer: ' + error.message);
    }
}

window.showSummary = showSummary;
window.showCustomerDetails = showCustomerDetails;
window.submitForm = submitForm;