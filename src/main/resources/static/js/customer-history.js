let selectedBikeId = "";
let selectedBrand = "";

// Handle the bike selection
function handleBikeSelection(button) {
    const bikeId = button.getAttribute("data-bike-id");
    const bikeBrand = button.getAttribute("data-bike-brand");
    selectBike(bikeId, bikeBrand);
}

function selectBike(bikeId, bikeBrand) {
    selectedBikeId = bikeId;
    selectedBrand = bikeBrand;

    document.querySelector("#bikeFilterButton").innerHTML = `Bike: ${bikeBrand} <i class="fas fa-check ms-2"></i>`;

    bootstrap.Modal.getInstance(document.getElementById("bikeModal"))?.hide();
    bootstrap.Modal.getInstance(document.getElementById("filterModal"))?.show();
}

// Handle the brand selection
function handleBrandSelection(button) {
    const brand = button.getAttribute("data-brand");
    selectBrand(brand);
}

function selectBrand(brand) {
    selectedBrand = brand;

    document.querySelector("#brandFilterButton").innerHTML = `Brand: ${brand} <i class="fas fa-check ms-2"></i>`;

    bootstrap.Modal.getInstance(document.getElementById("brandModal"))?.hide();
    bootstrap.Modal.getInstance(document.getElementById("filterModal"))?.show();
}

// Reset the filters
function resetFilters() {
    selectedBikeId = "";
    selectedBrand = "";

    document.querySelector("#bikeFilterButton").innerHTML = 'Select Bike';
    document.querySelector("#brandFilterButton").innerHTML = 'Select Brand';

    document.querySelectorAll(".test-card").forEach(card => {
        card.style.display = "block";
    });

    bootstrap.Modal.getInstance(document.getElementById("filterModal"))?.hide();
}

// Apply the filters
function applyFilters() {
    document.querySelectorAll(".test-card").forEach(card => {
        const bikeId = card.getAttribute("data-bike-id");
        const bikeBrand = card.getAttribute("data-bike-brand");

        const matchesBike = !selectedBikeId || bikeId === selectedBikeId;
        const matchesBrand = !selectedBrand || bikeBrand === selectedBrand;

        card.style.display = (matchesBike && matchesBrand) ? "block" : "none";
    });

    bootstrap.Modal.getInstance(document.getElementById("filterModal"))?.hide();
}