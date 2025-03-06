const form = document.querySelector('#add-admin-form');
form.addEventListener('submit', async e => {
    e.preventDefault();

    const adminId = document.querySelector('#admin').value;

    const url = `/api/admins/${adminId}/`;

    const response = await fetch(url, {
        headers: {
            'Content-Type': 'application/json',
            'Accept': 'application/json'
        },
        method: 'POST',
        body: JSON.stringify({
            price: parseFloat(document.querySelector('#price').value),
            showtime: document.querySelector('#showtime').value,
            format: document.querySelector('#format').value,
            image: document.querySelector('#image').value,
            availability: document.querySelector('#availability').value.toUpperCase(),
            movieId: document.querySelector('#movie').value,
            cinemaId: adminId
        })
    });

    if (response.status === 201) {
        const ticket = await response.json();
        alert(`The ticket got created with ID ${ticket.id}!`);
    } else {
        alert('Something went wrong while creating the ticket');
    }
});

