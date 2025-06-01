document.addEventListener('DOMContentLoaded', function() {
    const editBtn = document.getElementById('edit-details-btn');
    const cancelBtn = document.getElementById('cancel-edit-btn');
    const displayMode = document.getElementById('display-mode');
    const editMode = document.getElementById('edit-mode');

    if (editBtn) {
        editBtn.addEventListener('click', function() {
            displayMode.style.display = 'none';
            editMode.style.display = 'block';
            editBtn.style.display = 'none';
        });
    }

    if (cancelBtn) {
        cancelBtn.addEventListener('click', function() {
            displayMode.style.display = 'block';
            editMode.style.display = 'none';
            editBtn.style.display = 'inline-block';
        });
    }
});