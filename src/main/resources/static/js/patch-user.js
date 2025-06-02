import { csrfToken, csrfHeaderName } from "./util/csrf.js";
export function handlePatchForm({
                                    formSelector = '#patch-user-form',
                                    endpointPrefix,
                                    idAttr,
                                    beforeSend = () => {},
                                    onSuccess = () => {},
                                    onError = () => {},
                                    afterSend = () => {}
                                }) {
    const form = document.querySelector(formSelector);
    form.addEventListener('submit', async e => {
        e.preventDefault();
        const entityId = form.getAttribute(idAttr);

        beforeSend();

        try {
            const response = await fetch(`/api/${endpointPrefix}/${entityId}`, {
                method: "PATCH",
                headers: {
                    "Content-Type": "application/json",
                    "Accept": "application/json",
                    [csrfHeaderName]: csrfToken
                },
                body: JSON.stringify({
                    email: document.querySelector('#edit-email').value.trim(),
                    name: document.querySelector('#edit-name').value.trim(),
                    surname: document.querySelector('#edit-surname').value.trim(),
                    phoneNumber: document.querySelector('#edit-phoneNumber').value.trim()
                }),
            });

            if (response.status === 204 || response.ok) {
                let responseData = null;
                try {
                    responseData = await response.json();
                } catch {}

                onSuccess(responseData);
            } else {
                const error = await response.json();
                onError(error);
            }
        } catch (err) {
            console.error('Network or parsing error:', err);
            onError(err);
        } finally {
            afterSend();
        }
    });
}
