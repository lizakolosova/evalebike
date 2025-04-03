function showBikeDetails() {
    document.getElementById('summaryDetails').style.display = 'none';
    document.getElementById('bikeDetails').style.display = 'block';
}

function showSummary() {
    document.getElementById('bikeDetails').style.display = 'none';
    document.getElementById('summaryDetails').style.display = 'block';

    document.getElementById('summaryBikeBrand').innerText = document.getElementById('bikeBrand').value;
    document.getElementById('summaryMotorType').innerText = document.getElementById('motorType').value;
    document.getElementById('summaryVisualInspection').innerText = document.getElementById('visualInspection').value;
}
function submitForm(event) {
    event.preventDefault();

    var customerId = localStorage.getItem("customerId");
    if (!customerId) {
        alert("Customer ID not found. Please save the customer details first.");
        return;
    }

    var bikeData = {
        brand: document.getElementById("bikeBrand").value,
        motorType: document.getElementById("motorType").value,
        description: document.getElementById("visualInspection").value,
        customerId: customerId
    };

    return fetch("/api/bikes", {
                method: "POST",
                headers: {
                    "Content-Type": "application/json"
                },
                body: JSON.stringify(bikeData)
            })
        .then(response => {
            if (!response.ok) {
                throw new Error("Error creating bike: " + response.statusText);
            }
            return response.text();
        })
        .then(message => {
            console.log("Response:", message);
            window.location.href = "/technicians/checklist";
        })
        .catch(error => {
            console.error("Error:", error);
            alert("An error occurred while saving the details. Please try again.");
        });
}
