package kdg.be.evalebike.service;

import kdg.be.evalebike.domain.PasswordResetToken;
import kdg.be.evalebike.domain.UserAccount;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface UserAccountService {
    List<UserAccount> getPendingUsers();
    boolean approveUser(Integer id);
    boolean rejectUser(Integer id);
    void setInitialPassword(Long userId, String token, String newPassword);
    void changePassword(UserAccount user, String oldPassword, String newPassword);
    void sendPasswordSetupEmail(UserAccount user);
    Optional<String> validatePasswordSetupToken(String token, Integer userId);
}
