export function createComparisonHandler(compareButtonId, compareUrlBase) {
    const selectedIds = [];

    function toggleSelection(row) {
        const id = row.getAttribute("data-id");

        if (row.classList.contains("selected")) {
            row.classList.remove("selected");
            const index = selectedIds.indexOf(id);
            if (index !== -1) selectedIds.splice(index, 1);
        } else if (selectedIds.length < 2) {
            row.classList.add("selected");
            selectedIds.push(id);
        }

        const compareButton = document.getElementById(compareButtonId);
        if (compareButton) {
            compareButton.disabled = selectedIds.length !== 2;
        }
    }

    function compareExecutions() {
        if (selectedIds.length === 2) {
            window.location.href = `${compareUrlBase}?first=${selectedIds[0]}&second=${selectedIds[1]}`;
        }
    }

    return {
        toggleSelection,
        compareExecutions
    };
}



