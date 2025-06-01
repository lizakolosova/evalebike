import {csrfToken, csrfHeaderName} from "./util/csrf.js";

const form = document.querySelector('#patch-user-form');
form.addEventListener('submit', async e => {
    e.preventDefault();

    const customerId = form.getAttribute('data-customer-id');
    const updateButton = document.querySelector('#updateButton');

    updateButton.disabled = true;
    updateButton.innerHTML = '<i class="fas fa-spinner fa-spin"></i> Saving...';

    try {
        const response = await fetch(`/api/customers/${customerId}`, {
            method: "PATCH",
            headers: {
                "Content-Type": 'application/json',
                [csrfHeaderName]: csrfToken
            },
            body: JSON.stringify({
                email: document.querySelector('#edit-email').value.trim(),
                name: document.querySelector('#edit-name').value.trim(),
                surname: document.querySelector('#edit-surname').value.trim(),
                phoneNumber: document.querySelector('#edit-phoneNumber').value.trim()
            }),
        });

        if (response.ok) {
            const updatedCustomer = await response.json();
            updateDisplayMode(updatedCustomer);
            switchToDisplayMode();

        } else {
            const errorData = await response.json();
            throw new Error(errorData.message || 'Failed to update customer');
        }
    } catch (error) {
        console.error('Error updating customer:', error);
    } finally {
        // Re-enable button
        updateButton.disabled = false;
        updateButton.innerHTML = '<i class="fas fa-save"></i> Save Changes';
    }
});

function updateDisplayMode(customer) {
    const displayMode = document.querySelector('#display-mode');
    const infoItems = displayMode.querySelectorAll('.info-item span');

    infoItems.forEach(span => {
        const parentText = span.parentElement.textContent;
        if (parentText.includes('Name:')) {
            span.textContent = customer.name;
        } else if (parentText.includes('Surname:')) {
            span.textContent = customer.surname;
        } else if (parentText.includes('Email:')) {
            span.textContent = customer.email;
        } else if (parentText.includes('Phone Number:')) {
            span.textContent = customer.phoneNumber;
        }
    });
}

function switchToDisplayMode() {
    const displayMode = document.getElementById('display-mode');
    const editMode = document.getElementById('edit-mode');
    const editBtn = document.getElementById('edit-details-btn');

    displayMode.style.display = 'block';
    editMode.style.display = 'none';
    editBtn.style.display = 'inline-block';
}
