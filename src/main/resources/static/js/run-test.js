function sendDoneRequest() {
    const testType = document.getElementById('testType').value;
    const batteryCapacity = document.getElementById('batteryCapacity').value;
    const maxSupport = document.getElementById('maxSupport').value;
    const enginePowerMax = document.getElementById('enginePowerMax').value;
    const enginePowerNominal = document.getElementById('enginePowerNominal').value;
    const engineTorque = document.getElementById('engineTorque').value;

    const data = {
    testType,
    batteryCapacity,
    maxSupport,
    enginePowerMax,
    enginePowerNominal,
    engineTorque
};

    fetch('/api/send-done', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(data)
})
    .then(response => {
    if (response.ok) {
    window.location.href = '/technicians/loading';
} else {
    alert('Failed to send request');
}
})
    .catch(error => console.error('Error:', error));
}