function toggleCheckboxes(checkState) {
    document.querySelectorAll('.checklist-item input').forEach(checkbox => {
        checkbox.checked = checkState;
    });
}