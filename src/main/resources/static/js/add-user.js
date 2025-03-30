function showBikeDetails() {
    document.getElementById('customerDetails').style.display = 'none';
    document.getElementById('summaryDetails').style.display = 'none';
    document.getElementById('bikeDetails').style.display = 'block';
}


function showCustomerDetails() {
    document.getElementById('bikeDetails').style.display = 'none';
    document.getElementById('customerDetails').style.display = 'block';
}

function showSummary() {
    document.getElementById('bikeDetails').style.display = 'none';
    document.getElementById('summaryDetails').style.display = 'block';

    document.getElementById('summaryName').innerText = document.getElementById('customerName').value;
    document.getElementById('summarySurname').innerText = document.getElementById('customerSurname').value;
    document.getElementById('summaryEmail').innerText = document.getElementById('customerEmail').value;
    document.getElementById('summaryPhone').innerText = document.getElementById('customerPhone').value;

    document.getElementById('summaryBikeBrand').innerText = document.getElementById('bikeBrand').value;
    document.getElementById('summaryMotorType').innerText = document.getElementById('motorType').value;
    document.getElementById('summaryVisualInspection').innerText = document.getElementById('visualInspection').value;
}
function submitForm(event) {
    event.preventDefault(); // Prevent default form submission

    // Collect customer data
    var customerData = {
        name: document.getElementById("customerName").value,  // 'name' instead of 'customerName'
        surname: document.getElementById("customerSurname").value,  // 'surname' instead of 'customerSurname'
        email: document.getElementById("customerEmail").value,  // 'email' instead of 'customerEmail'
        phoneNumber: document.getElementById("customerPhone").value,  // 'phoneNumber' instead of 'customerPhone'
        password: document.getElementById("customerPassword").value  // 'password' instead of 'customerPassword'
    };

    // Send customer data to REST API
    fetch("/api/customers", {
        method: "POST",
        headers: {
            "Content-Type": "application/json"
        },
        body: JSON.stringify(customerData)  // Sending properly formatted JSON
    })
        .then(response => {
            if (!response.ok) {
                throw new Error("Error creating customer: " + response.statusText);
            }
            return response.json();  // Expecting the response to be the customer object
        })
        .then(customer => {
            // After creating the customer, send bike data
            var bikeData = {
                brand: document.getElementById("bikeBrand").value,
                motorType: document.getElementById("motorType").value,
                description: document.getElementById("visualInspection").value,
                customerId: customer.id  // Assuming the customer ID is returned after creation
            };

            // Send bike data to REST API
            return fetch("/api/bikes", {
                method: "POST",
                headers: {
                    "Content-Type": "application/json"
                },
                body: JSON.stringify(bikeData)
            });
        })
        .then(response => {
            if (!response.ok) {
                throw new Error("Error creating bike: " + response.statusText);
            }
            return response.text();
        })
        .then(message => {
            console.log("Response:", message);
            window.location.href = "/technicians/checklist"; // Redirect on success
        })
        .catch(error => {
            console.error("Error:", error);
            alert("An error occurred while saving the details. Please try again.");
        });
}