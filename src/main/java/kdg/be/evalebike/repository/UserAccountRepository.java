package kdg.be.evalebike.repository;

import kdg.be.evalebike.domain.UserAccount;
import kdg.be.evalebike.domain.UserStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface UserAccountRepository extends JpaRepository<UserAccount, Integer> {
    @Query("""
SELECT u FROM UserAccount u
WHERE u.status = :status
""")
    List<UserAccount> findByStatus(@Param("status") UserStatus status);
}
