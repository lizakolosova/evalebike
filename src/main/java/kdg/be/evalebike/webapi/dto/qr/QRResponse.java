package kdg.be.evalebike.webapi.dto.qr;

import java.time.LocalDateTime;

public record QRResponse(
        String link,
        String token,
        String type,
        LocalDateTime createdAt,
        LocalDateTime expiresAt
) {}