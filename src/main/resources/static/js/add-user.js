// Non-module version that works with inline onclick events

// Define CSRF handling without imports
let csrfToken = '';
let csrfHeaderName = '';

// Get CSRF token from the meta tag
document.addEventListener('DOMContentLoaded', function() {
    // Method 1: Get from meta tags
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

    // Method 2: Get from input field (backup method)
    const csrfInput = document.querySelector('input[name="_csrf"]');
    if (csrfInput && !csrfToken) {
        csrfToken = csrfInput.value;
        csrfHeaderName = 'X-CSRF-TOKEN'; // Spring Security default
        console.log("CSRF Token from input:", csrfToken);
    }

    // Initialize modal functionality
    const addCustomerModal = document.getElementById('addCustomerModal');
    if (addCustomerModal) {
        addCustomerModal.addEventListener('hidden.bs.modal', function() {
            document.getElementById('customerBikeForm').reset();
            document.getElementById('customerDetails').style.display = 'block';
            document.getElementById('summaryDetails').style.display = 'none';
        });
    }

    // Setup customer search functionality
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

// Explicitly define functions in global scope
function showCustomerDetails() {
    document.getElementById('summaryDetails').style.display = 'none';
    document.getElementById('customerDetails').style.display = 'block';
}

function showSummary() {
    // Validate form fields before showing summary
    const name = document.getElementById('customerName').value;
    const surname = document.getElementById('customerSurname').value;
    const email = document.getElementById('customerEmail').value;
    const phone = document.getElementById('customerPhone').value;

    if (!name || !surname || !email || !phone) {
        alert('Please fill in all required fields');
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
        phoneNumber: document.getElementById("customerPhone").value
    };

    // Create headers object
    const headers = {
        "Content-Type": "application/json",
        "Accept": "application/json"
    };

    // Try to get CSRF token again in case it wasn't available during page load
    if (!csrfToken || !csrfHeaderName) {
        const csrfMeta = document.querySelector('meta[name="_csrf"]');
        if (csrfMeta) {
            csrfToken = csrfMeta.getAttribute('content');
        }

        const csrfHeaderMeta = document.querySelector('meta[name="_csrf_header"]');
        if (csrfHeaderMeta) {
            csrfHeaderName = csrfHeaderMeta.getAttribute('content');
        }

        // Backup method - try to find hidden field
        if (!csrfToken) {
            const csrfInput = document.querySelector('input[name="_csrf"]');
            if (csrfInput) {
                csrfToken = csrfInput.value;
                csrfHeaderName = 'X-CSRF-TOKEN';
            }
        }
    }

    // Log for debugging
    console.log("Using CSRF Header:", csrfHeaderName);
    console.log("Using CSRF Token:", csrfToken);

    // Add CSRF header if available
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
        credentials: 'same-origin' // Important for CSRF protection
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
            // Close modal before redirecting
            const modal = bootstrap.Modal.getInstance(document.getElementById('addCustomerModal'));
            if (modal) {
                modal.hide();
            }
            window.location.href = `/technicians/${customer.id}/bike`;
        })
        .catch(error => {
            console.error("Error:", error);
            alert("Error creating customer: " + error.message);
        });
}