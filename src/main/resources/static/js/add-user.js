function showBikeDetails() {
    document.getElementById('customerDetails').style.display = 'none';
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

    // Collect form data into an object
    var customerData = {
        customerName: document.getElementById("customerName").value,
        customerSurname: document.getElementById("customerSurname").value,
        customerEmail: document.getElementById("customerEmail").value,
        customerPhone: document.getElementById("customerPhone").value,
        customerPassword: document.getElementById("customerPassword").value,
        bikeBrand: document.getElementById("bikeBrand").value,
        motorType: document.getElementById("motorType").value,
        visualInspection: document.getElementById("visualInspection").value
    };

    console.log("Sending data:", customerData);

    // Send data to REST API using Fetch API
    fetch("/api/customers/addCustomerBike", {
        method: "POST",
        headers: {
            "Content-Type": "application/json"
        },
        body: JSON.stringify(customerData)
    })
        .then(response => {
            if (response.ok) {
                return response.text();
            } else {
                throw new Error("Error: " + response.statusText);
            }
        })
        .then(message => {
            console.log("Response:", message);
            window.location.href = "/technicians/checklist";
        })
        .catch(error => {
            console.error("Error:", error);
            alert("An error occurred while saving customer details. Please try again.");
        });
}