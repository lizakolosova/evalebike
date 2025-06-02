package kdg.be.evalebike.webapi.dto.qr;

public record QRRequest (
        Integer bikeId,
        String type,

        Integer expirationHours

) {}