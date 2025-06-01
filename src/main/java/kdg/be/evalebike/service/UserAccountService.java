package kdg.be.evalebike.service;

import kdg.be.evalebike.domain.PasswordResetToken;
import kdg.be.evalebike.domain.UserAccount;

import java.util.Optional;

public interface UserAccountService {
    boolean approveUser(Integer id);
    boolean rejectUser(Integer id);
    void setInitialPassword(int userId, String token, String newPassword);
    void changePassword(int userId, String oldPassword, String newPassword, String token);
    void sendPasswordEmail(UserAccount user);
    PasswordResetToken validatePasswordSetupToken(String token, Integer userId);
    UserAccount findById(int id);
}
