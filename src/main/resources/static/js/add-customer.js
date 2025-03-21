const form = document.querySelector('#add-ticket-form');
form.addEventListener('submit', async e => {
    e.preventDefault(); // Prevent default form submission

    // Collect form data into an object
    var customerData = {
        name: document.getElementById("name").value,
        surname: document.getElementById("surname").value,
        email: document.getElementById("email").value,
        phoneNumber: document.getElementById("phone").value,
        password: document.getElementById("password").value
    };

    console.log("Sending data:", customerData);

    // Send data to REST API using Fetch API
    fetch("/api/customers", {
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
            window.location.href = "/admins";
        })
        .catch(error => {
            console.error("Error:", error);
            alert("An error occurred while saving customer details. Please try again.");
        });
});