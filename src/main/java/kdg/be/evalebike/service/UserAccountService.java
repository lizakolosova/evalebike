package kdg.be.evalebike.service;

import kdg.be.evalebike.domain.UserAccount;

import java.util.Optional;

public interface UserAccountService {
    boolean approveUser(Integer id);
    boolean rejectUser(Integer id);
    void setInitialPassword(Long userId, String token, String newPassword);
    void changePassword(UserAccount user, String oldPassword, String newPassword);
    void sendPasswordSetupEmail(UserAccount user);
    Optional<String> validatePasswordSetupToken(String token, Integer userId);
}
