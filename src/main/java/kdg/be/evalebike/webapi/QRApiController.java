package kdg.be.evalebike.webapi;

import jakarta.servlet.http.HttpServletRequest;
import kdg.be.evalebike.domain.QRCode;
import kdg.be.evalebike.repository.QRCodeRepository;
import kdg.be.evalebike.webapi.dto.qr.QRRequest;
import kdg.be.evalebike.webapi.dto.qr.QRResponse;
import kdg.be.evalebike.webapi.dto.qr.QRUpdateDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/qr")
public class QRApiController {

    private static final Logger logger = LoggerFactory.getLogger(QRApiController.class);
    private final QRCodeRepository qrCodeRepository;

    public QRApiController(QRCodeRepository qrCodeRepository) {
        this.qrCodeRepository = qrCodeRepository;
    }

    private String getBaseUrl(HttpServletRequest request) {
        String scheme = request.getScheme();
        String serverName = request.getServerName();
        int serverPort = request.getServerPort();
        String contextPath = request.getContextPath();

        StringBuilder url = new StringBuilder();
        url.append(scheme).append("://").append(serverName);

        if ((scheme.equals("http") && serverPort != 80) || (scheme.equals("https") && serverPort != 443)) {
            url.append(":").append(serverPort);
        }

        if (contextPath != null && !contextPath.isEmpty()) {
            url.append(contextPath);
        }

        return url.toString();
    }

    @GetMapping("/bike/{bikeId}")
    public ResponseEntity<?> getQRCodesByBike(@PathVariable Long bikeId, HttpServletRequest request) {
        try {
            LocalDateTime now = LocalDateTime.now();
            List<QRCode> qrCodes = qrCodeRepository.findByBikeIdAndNotExpired(bikeId, now);

            List<QRResponse> responses = qrCodes.stream()
                    .map(qr -> new QRResponse(
                            getBaseUrl(request) + "/customerhistory/" + qr.getToken(),
                            qr.getToken(),
                            qr.getType().name().toLowerCase(),
                            qr.getCreatedAt(),
                            qr.getExpiresAt()
                    ))
                    .collect(Collectors.toList());

            return ResponseEntity.ok(responses);
        } catch (Exception e) {
            logger.error("Failed to get QR codes for bikeId: " + bikeId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to retrieve QR codes"));
        }
    }

    @PostMapping
    public ResponseEntity<?> generateQRCode(@RequestBody QRRequest request, HttpServletRequest httpRequest) {
        logger.info("Received QR generation request: bikeId={}, type={}, expirationHours={}",
                request.bikeId(), request.type(), request.expirationHours());

        try {
            if (request.bikeId() == null || request.type() == null) {
                logger.warn("Missing required fields: bikeId={}, type={}", request.bikeId(), request.type());
                return ResponseEntity.badRequest()
                        .body(Map.of("error", "bikeId and type are required"));
            }

            QRCode.QRType qrType;
            try {
                qrType = QRCode.QRType.valueOf(request.type().toUpperCase());
            } catch (IllegalArgumentException e) {
                logger.warn("Invalid QR type: {}", request.type());
                return ResponseEntity.badRequest().body(Map.of("error", "Invalid type. Must be 'private' or 'public'"));
            }

            String token;
            do {
                token = UUID.randomUUID().toString();
            } while (qrCodeRepository.existsByToken(token));

            QRCode qr = new QRCode();
            qr.setToken(token);
            qr.setBikeId(request.bikeId());
            qr.setType(qrType);

            if (request.expirationHours() != null && request.expirationHours() > 0) {
                qr.setExpiresAt(LocalDateTime.now().plusHours(request.expirationHours()));
            }

            QRCode saved = qrCodeRepository.save(qr);
            logger.info("QR code saved successfully with token: {}", token);

            String link = getBaseUrl(httpRequest) + "/customerhistory/" + token;

            QRResponse response = new QRResponse(
                    link,
                    saved.getToken(),
                    saved.getType().name().toLowerCase(),
                    saved.getCreatedAt(),
                    saved.getExpiresAt()
            );

            logger.info("QR code generated successfully for bikeId: {}", request.bikeId());
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            logger.error("Failed to generate QR code for bikeId: " + request.bikeId(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to generate QR code: " + e.getMessage()));
        }
    }

    @DeleteMapping("/{token}")
    public ResponseEntity<?> deleteQRCode(@PathVariable String token) {
        logger.info("Received QR deletion request for token: {}", token);

        try {
            Optional<QRCode> qrCode = qrCodeRepository.findByToken(token);
            if (qrCode.isEmpty()) {
                logger.warn("QR code not found for token: {}", token);
                return ResponseEntity.notFound().build();
            }

            qrCodeRepository.delete(qrCode.get());
            logger.info("QR code deleted successfully for token: {}", token);

            return ResponseEntity.ok(Map.of("message", "QR code deleted successfully"));

        } catch (Exception e) {
            logger.error("Failed to delete QR code for token: " + token, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to delete QR code: " + e.getMessage()));
        }
    }

    @PatchMapping("/{token}")
    public ResponseEntity<?> updateQRCode(@PathVariable String token, @RequestBody QRUpdateDTO request, HttpServletRequest httpRequest) {
        logger.info("Received QR update request for token: {}, type: {}", token, request.type());

        try {
            Optional<QRCode> qrCode = qrCodeRepository.findByToken(token);
            if (qrCode.isEmpty()) {
                logger.warn("QR code not found for token: {}", token);
                return ResponseEntity.notFound().build();
            }

            QRCode.QRType qrType;
            try {
                qrType = QRCode.QRType.valueOf(request.type().toUpperCase());
            } catch (IllegalArgumentException e) {
                logger.warn("Invalid QR type for update: {}", request.type());
                return ResponseEntity.badRequest()
                        .body(Map.of("error", "Invalid type. Must be 'private' or 'public'"));
            }

            QRCode qr = qrCode.get();
            qr.setType(qrType);
            QRCode updated = qrCodeRepository.save(qr);

            String link = getBaseUrl(httpRequest) + "/customerhistory/" + token;

            QRResponse response = new QRResponse(
                    link,
                    updated.getToken(),
                    updated.getType().name().toLowerCase(),
                    updated.getCreatedAt(),
                    updated.getExpiresAt()
            );

            logger.info("QR code updated successfully for token: {}", token);
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            logger.error("Failed to update QR code for token: " + token, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to update QR code: " + e.getMessage()));
        }
    }
}