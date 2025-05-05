function applyFilters() {
    document.getElementById('filterBrand').value = document.getElementById('brandSelect').value;
    document.getElementById('filterType').value = document.getElementById('typeSelect').value;
    document.getElementById('filterForm').submit();
}
function resetFilters() {
    document.getElementById('brandSelect').value = '';
    document.getElementById('typeSelect').value = '';
    applyFilters();
}