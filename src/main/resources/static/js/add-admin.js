const form = document.querySelector('#add-admin-form');
form.addEventListener('submit', async e => {
    e.preventDefault();

    const button = document.querySelector('.btn-login');
    const superAdminId = button?.getAttribute('data-admin-id');

    if (!superAdminId) {
        console.error('Super Admin ID is missing');
        alert('Super Admin ID is missing. Please try again.');
        return;
    }

    console.log('Super Admin ID:', superAdminId);
    const response = await fetch(`/api/superadmins/${superAdminId}/admins`, {
        headers: {
            'Content-Type': 'application/json',
            'Accept': 'application/json',
        },
        method: 'POST',
        body: JSON.stringify({
            name: document.querySelector('#name').value,
            surname: document.querySelector('#surname').value,
            email: document.querySelector('#email').value,
            password: document.querySelector('#password').value,
            phoneNumber: document.querySelector('#phoneNumber').value,
            super_admin_id: superAdminId,
        }),
    });

    if (response.status === 201) {
        const data = await response.json();
        console.log('Admin created successfully:', data);
        alert('Admin created successfully!');
        form.reset();
    } else {
        const errorData = await response.json();
        console.error('Failed to create admin:', errorData);
        alert(`Failed to create admin: ${errorData.message || 'Unknown error'}`);
    }
});

