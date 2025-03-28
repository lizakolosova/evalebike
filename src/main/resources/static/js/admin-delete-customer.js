


const deleteBeverageButton = document.querySelector('.delete-customer-button')
deleteBeverageButton.forEach( deleteBeverageButton => {
    deleteBeverageButton.addEventListener('click', async evt => {
        const customerId = deleteBeverageButton.getAttribute('data-customer-id');
        const response = await fetch(`api/admins/${customerId}`, {
            method: 'DELETE'
        });
        if(response.status === 204) {
            document.querySelector(`#customer-${customerId}`).remove()
        }else {
            alert('something went wrong')
        }
    })
})