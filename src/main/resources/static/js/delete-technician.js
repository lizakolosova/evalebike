async function deleteTechnician(id){

    const response = await fetch(`/api/technician/${id}`, {
        method: "DELETE"
    })

    if (response.ok) {
        console.log("Successfully deleted customer");
        window.location.href = '/admins'
    } else {
        throw new Error("Error: " + response.statusText);
    }
}