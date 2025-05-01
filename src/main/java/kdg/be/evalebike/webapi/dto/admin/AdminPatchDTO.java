package kdg.be.evalebike.webapi.dto.admin;

public record AdminPatchDTO(
        int id,
        String name,
        String surname,
        String email,
        String phoneNumber,
        String password
) {
}
