import {csrfToken, csrfHeaderName} from "./util/csrf.js";
document.getElementById('sendPdfByMailBtn').addEventListener('click', function() {
    const pathParts = window.location.pathname.split('/');
    const testId = pathParts[pathParts.length - 1];
    fetch(`/api/tests/${testId}/email`, {
        method: 'POST',
        headers: {
            [csrfHeaderName]: csrfToken
        }
    })
        .then(response => response.text())
        .then(msg => alert(msg))
        .catch(error => alert('Failed to send email: ' + error));
});
