import { Toast } from './toast.js';

let csrfToken = '';
let csrfHeaderName = '';

document.addEventListener('DOMContentLoaded', function() {
    const csrfMeta = document.querySelector('meta[name="_csrf"]');
    if (csrfMeta) {
        csrfToken = csrfMeta.getAttribute('content');
        console.log("CSRF Token from meta:", csrfToken);
    }

    const csrfHeaderMeta = document.querySelector('meta[name="_csrf_header"]');
    if (csrfHeaderMeta) {
        csrfHeaderName = csrfHeaderMeta.getAttribute('content');
        console.log("CSRF Header from meta:", csrfHeaderName);
    }

    const csrfInput = document.querySelector('input[name="_csrf"]');
    if (csrfInput && !csrfToken) {
        csrfToken = csrfInput.value;
        csrfHeaderName = 'X-CSRF-TOKEN';
        console.log("CSRF Token from input:", csrfToken);
    }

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

function submitForm(event) {
    event.preventDefault();

    const customerData = {
        name: document.getElementById("customerName").value,
        surname: document.getElementById("customerSurname").value,
        email: document.getElementById("customerEmail").value,
        phoneNumber: document.getElementById("customerPhone").value,

    };

    const headers = {
        "Content-Type": "application/json",
        "Accept": "application/json"
    };

    if (!csrfToken || !csrfHeaderName) {
        const csrfMeta = document.querySelector('meta[name="_csrf"]');
        if (csrfMeta) {
            csrfToken = csrfMeta.getAttribute('content');
        }

        const csrfHeaderMeta = document.querySelector('meta[name="_csrf_header"]');
        if (csrfHeaderMeta) {
            csrfHeaderName = csrfHeaderMeta.getAttribute('content');
        }

        if (!csrfToken) {
            const csrfInput = document.querySelector('input[name="_csrf"]');
            if (csrfInput) {
                csrfToken = csrfInput.value;
                csrfHeaderName = 'X-CSRF-TOKEN';
            }
        }
    }

    console.log("Using CSRF Header:", csrfHeaderName);
    console.log("Using CSRF Token:", csrfToken);

    if (csrfHeaderName && csrfToken) {
        headers[csrfHeaderName] = csrfToken;
    } else {
        console.warn("CSRF token not found - this request might fail");
    }

    console.log("Sending headers:", headers);
    console.log("Sending data:", customerData);

    fetch("/api/customers", {
        method: "POST",
        headers: headers,
        body: JSON.stringify(customerData),
        credentials: 'same-origin'
    })
        .then(response => {
            console.log("Response status:", response.status);
            if (!response.ok) {
                return response.text().then(text => {
                    console.error("Error response:", text);
                    throw new Error("Error creating customer: " + (text || response.statusText));
                });
            }
            return response.json();
        })
        .then(customer => {
            console.log("Success! Customer created:", customer);
            const modal = bootstrap.Modal.getInstance(document.getElementById('addCustomerModal'));
            if (modal) {
                modal.hide();
            }
            window.location.href = `/technicians/${customer.id}/bike`;
        })
        .catch(error => {
            console.error("Error:", error);
            Toast.showError("Error creating customer: " + error.message);
        });
}