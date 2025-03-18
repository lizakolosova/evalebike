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