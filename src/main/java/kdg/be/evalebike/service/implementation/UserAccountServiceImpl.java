package kdg.be.evalebike.service.implementation;

import jakarta.transaction.Transactional;
import kdg.be.evalebike.domain.*;
import kdg.be.evalebike.repository.PasswordResetTokenRepository;
import kdg.be.evalebike.repository.UserAccountRepository;
import kdg.be.evalebike.security.util.TokenUtil;
import kdg.be.evalebike.service.UserAccountService;
import org.springframework.mail.MailSender;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class UserAccountServiceImpl implements UserAccountService {

    private final UserAccountRepository userAccountRepository;
    private final PasswordResetTokenRepository tokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final MailService mailService;

    public UserAccountServiceImpl(UserAccountRepository userAccountRepository, PasswordResetTokenRepository tokenRepository, PasswordEncoder passwordEncoder, MailService mailService) {
        this.userAccountRepository = userAccountRepository;
        this.tokenRepository = tokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.mailService = mailService;
    }

    @Override
    public List<UserAccount> getPendingUsers() {
        return userAccountRepository.findByStatus(UserStatus.PENDING);
    }

    @Override
    public boolean approveUser(Integer id) {
        UserAccount userAccount = userAccountRepository.findById(id).orElseThrow(() -> new RuntimeException("User not found"));
        if(userAccount instanceof Admin || userAccount instanceof Technician) {
            if(userAccount.getStatus() != UserStatus.PENDING && userAccount.getStatus() != UserStatus.REJECTED) {
                return false;
            }
            userAccount.setStatus(UserStatus.APPROVED);
            userAccountRepository.save(userAccount);
            return true;
        }
        return false;
    }

    @Override
    public boolean rejectUser(Integer id) {
        UserAccount userAccount = userAccountRepository.findById(id).orElseThrow(() -> new RuntimeException("User not found"));
        if(userAccount instanceof Admin || userAccount instanceof Technician) {
            if(userAccount.getStatus() != UserStatus.PENDING && userAccount.getStatus() != UserStatus.APPROVED) {
                return false;
            }
            userAccount.setStatus(UserStatus.REJECTED);
            userAccountRepository.save(userAccount);
            return true;
        }
        return false;
    }

    @Override
    public void sendPasswordSetupEmail(UserAccount user) {
        String token = TokenUtil.generateToken();
        LocalDateTime expiry = LocalDateTime.now().plusHours(2);
        PasswordResetToken resetToken = new PasswordResetToken();
        resetToken.setToken(token);
        resetToken.setExpiryDate(expiry);
        resetToken.setUser(user);
        tokenRepository.save(resetToken);

        String link = "http://localhost:8080/users/set-password?token=" + token + "&userId=" + user.getId();
        mailService.sendPasswordSetupEmail(user.getEmail(), link);
    }

    @Override
    public void setInitialPassword(Long userId, String token, String newPassword) {
        PasswordResetToken resetToken = tokenRepository.findByToken(token)
                .orElseThrow(() -> new IllegalArgumentException("Invalid token"));

        if (resetToken.isUsed() || resetToken.getExpiryDate().isBefore(LocalDateTime.now())) {
            throw new IllegalStateException("Token expired or used");
        }

        UserAccount user = resetToken.getUser();
        user.setPassword(passwordEncoder.encode(newPassword));
        userAccountRepository.save(user);

        resetToken.setUsed(true);
        tokenRepository.save(resetToken);
    }

    @Override
    public void changePassword(UserAccount currentUser, String oldPassword, String newPassword) {
        if (!passwordEncoder.matches(oldPassword, currentUser.getPassword())) {
            throw new SecurityException("Incorrect current password");
        }

        currentUser.setPassword(passwordEncoder.encode(newPassword));
        userAccountRepository.save(currentUser);
    }

    @Override
    public Optional<String> validatePasswordSetupToken(String token, Integer userId) {
        Optional<PasswordResetToken> optionalToken = tokenRepository.findByToken(token);

        if (optionalToken.isEmpty()) {
            return Optional.of("This password setup link is invalid.");
        }

        PasswordResetToken resetToken = optionalToken.get();

        if (!resetToken.getUser().getId().equals(userId)) {
            return Optional.of("This link does not belong to the intended user.");
        }

        if (resetToken.isUsed()) {
            return Optional.of("This link has already been used.");
        }

        if (resetToken.getExpiryDate().isBefore(LocalDateTime.now())) {
            return Optional.of("This password setup link has expired.");
        }

        return Optional.empty();
    }

}
