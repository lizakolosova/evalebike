const deleteCustomerButtons = document.querySelectorAll('.delete-customer-button')
deleteCustomerButtons.forEach( deleteCustomerButton => {
    deleteCustomerButton.addEventListener('click', async evt => {
        evt.preventDefault();
        const customerId = deleteCustomerButton.getAttribute('data-customer-id');
        console.log("Deleting customer with ID:", customerId);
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