package kdg.be.evalebike.repository;

import kdg.be.evalebike.domain.QRCode;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface QRCodeRepository extends JpaRepository<QRCode, Long> {

    @Query("""
    SELECT q 
    FROM QRCode q 
    JOIN FETCH q.bike b 
    JOIN FETCH b.customer 
    WHERE q.token = :token
""")
    Optional<QRCode> findByToken(@Param("token") String token);


    List<QRCode> findByBikeId(Integer bikeId);
    boolean existsByToken(String token);

    @Query("SELECT q FROM QRCode q WHERE q.bikeId = :bikeId AND (q.expiresAt IS NULL OR q.expiresAt > :now)")
    List<QRCode> findByBikeIdAndNotExpired(@Param("bikeId") Long bikeId, @Param("now") LocalDateTime now);

    @Query("SELECT q FROM QRCode q WHERE q.expiresAt IS NOT NULL AND q.expiresAt <= :now")
    List<QRCode> findExpiredQRCodes(@Param("now") LocalDateTime now);

}
