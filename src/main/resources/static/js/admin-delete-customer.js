const deleteCustomerButton = document.querySelectorAll('.delete-customer-button')
deleteCustomerButton.forEach( deleteCustomerButton => {
    deleteCustomerButton.addEventListener('click', async evt => {
        const customerId = deleteCustomerButton.getAttribute('data-customer-id');
        const response = await fetch(`/api/customers/${customerId}`, {
            method: 'DELETE'
        });
        if(response.status === 204) {
            document.querySelector(`#customer-${customerId}`).remove()
        }else {
            alert('something went wrong')
        }
    })
})