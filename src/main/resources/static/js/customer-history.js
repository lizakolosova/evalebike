function resetFilters() {
    document.getElementById("bikeFilter").value = "";
    document.getElementById("brandFilter").value = "";
    const cards = document.querySelectorAll(".test-card");
    cards.forEach(card => {
        card.style.display = "block";
    });

    // Close modal
    const modalEl = document.getElementById("filterModal");
    const modal = bootstrap.Modal.getInstance(modalEl);
    modal.hide();
}


function applyFilters() {
    const selectedBikeId = document.getElementById("bikeFilter").value;
    const selectedBrand = document.getElementById("brandFilter").value;

    const cards = document.querySelectorAll(".test-card");

    cards.forEach(card => {
        const bikeId = card.getAttribute("data-bike-id");
        const bikeBrand = card.getAttribute("data-bike-brand");

        const matchesBike = !selectedBikeId || bikeId === selectedBikeId;
        const matchesBrand = !selectedBrand || bikeBrand === selectedBrand;

        if (matchesBike && matchesBrand) {
            card.style.display = "block";
        } else {
            card.style.display = "none";
        }
    });

    // Close modal
    const modalEl = document.getElementById("filterModal");
    const modal = bootstrap.Modal.getInstance(modalEl);
    modal.hide();
}