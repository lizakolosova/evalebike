package kdg.be.evalebike.webapi.dto.customer;

public record CustomerFilterDTO(
        String name,
        String surname,
        String email,
        Integer technicianId
) {
}
