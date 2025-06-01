import {csrfToken, csrfHeaderName} from "./util/csrf.js";
import { Toast } from './toast.js';

const deleteCustomerButtons = document.querySelectorAll('.delete-customer-button')
deleteCustomerButtons.forEach( deleteCustomerButton => {
    deleteCustomerButton.addEventListener('click', async evt => {
        evt.preventDefault();
        const customerId = deleteCustomerButton.getAttribute('data-customer-id');
        console.log("Deleting customer with ID:", customerId);
        const response = await fetch(`/api/customers/${customerId}`, {
            method: 'DELETE',
            headers: {
                [csrfHeaderName]: csrfToken
            }
        });
        if(response.status === 204) {
            document.querySelector(`#customer-${customerId}`).remove()
        }else {
            Toast.showError('something went wrong')
        }
    })
})