package kdg.be.evalebike.webapi.dto.customer;

public record CustomerFilterDTO(
        Integer id,
        String name,
        String surname,
        String email,
        Integer technicianId
) {
}
