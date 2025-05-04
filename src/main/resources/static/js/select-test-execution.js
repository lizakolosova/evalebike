const selectedIds = [];

function toggleSelection(row) {
    const id = row.getAttribute("data-id");

    if (row.classList.contains("selected")) {
        row.classList.remove("selected");
        selectedIds.splice(selectedIds.indexOf(id), 1);
    } else if (selectedIds.length < 2) {
        row.classList.add("selected");
        selectedIds.push(id);
    }

    document.getElementById("compareButton").disabled = selectedIds.length !== 2;
}

function compareExecutions() {
    if (selectedIds.length === 2) {
        window.location.href = `/technicians/executions/compare?first=${selectedIds[0]}&second=${selectedIds[1]}`;
    }
}



