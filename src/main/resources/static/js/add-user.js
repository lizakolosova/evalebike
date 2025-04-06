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
    event.preventDefault();

    var customerData = {
        name: document.getElementById("customerName").value,
        surname: document.getElementById("customerSurname").value,
        email: document.getElementById("customerEmail").value,
        phoneNumber: document.getElementById("customerPhone").value,
        password: document.getElementById("customerPassword").value
    };

    var bikeData = null;

    fetch("/api/customers", {
        method: "POST",
        headers: {
            "Content-Type": "application/json"
        },
        body: JSON.stringify(customerData)
    })
        .then(response => {
            if (!response.ok) {
                throw new Error("Error creating customer: " + response.statusText);
            }
            return response.json();
        })
        .then(customer => {
            bikeData = {
                brand: document.getElementById("bikeBrand").value,
                motorType: document.getElementById("motorType").value,
                description: document.getElementById("visualInspection").value,
                customerId: customer.id
            };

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
            return response.json();
        })
        .then(bike => {
            console.log("Bike created:", bike);
            window.location.href = "/technicians/checklist/" + bike.id;
        })
        .catch(error => {
            console.error("Error:", error);
            alert("An error occurred while saving the details. Please try again.");
        });
}
