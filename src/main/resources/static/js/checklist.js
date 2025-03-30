function validateChecklist() {
    const checkboxes = document.querySelectorAll('.checklist-item input');
    const nextButton = document.getElementById('nextButton');

    const allChecked = Array.from(checkboxes).every(checkbox => checkbox.checked);

    nextButton.classList.toggle('disabled', !allChecked);
}

function toggleCheckboxes(checkState) {
    document.querySelectorAll('.checklist-item input').forEach(checkbox => {
        checkbox.checked = checkState;
    });

    validateChecklist();
}
