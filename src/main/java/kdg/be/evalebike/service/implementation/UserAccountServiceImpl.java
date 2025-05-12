package kdg.be.evalebike.service.implementation;

import jakarta.transaction.Transactional;
import kdg.be.evalebike.domain.*;
import kdg.be.evalebike.exception.NotFoundException;
import kdg.be.evalebike.exception.InvalidTokenException;
import kdg.be.evalebike.repository.PasswordResetTokenRepository;
import kdg.be.evalebike.repository.UserAccountRepository;
import kdg.be.evalebike.security.util.TokenUtil;
import kdg.be.evalebike.service.UserAccountService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
@Transactional
public class UserAccountServiceImpl implements UserAccountService {

    private static final Logger logger = LoggerFactory.getLogger(UserAccountServiceImpl.class);

    private final UserAccountRepository userAccountRepository;
    private final PasswordResetTokenRepository tokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final MailService mailService;

    public UserAccountServiceImpl(UserAccountRepository userAccountRepository,
                                  PasswordResetTokenRepository tokenRepository,
                                  PasswordEncoder passwordEncoder,
                                  MailService mailService) {
        this.userAccountRepository = userAccountRepository;
        this.tokenRepository = tokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.mailService = mailService;
    }

    @Override
    public boolean approveUser(Integer id) {
        return changeUserStatus(id, UserStatus.APPROVED, UserStatus.PENDING, UserStatus.REJECTED);
    }

    @Override
    public boolean rejectUser(Integer id) {
        return changeUserStatus(id, UserStatus.REJECTED, UserStatus.PENDING, UserStatus.APPROVED);
    }

    private boolean changeUserStatus(Integer id, UserStatus newStatus, UserStatus... allowedCurrentStatuses) {
        UserAccount userAccount = userAccountRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("User not found"));
        if (userAccount instanceof Admin || userAccount instanceof Technician) {
            for (UserStatus allowed : allowedCurrentStatuses) {
                if (userAccount.getStatus() == allowed) {
                    userAccount.setStatus(newStatus);
                    userAccountRepository.save(userAccount);
                    logger.info("User {} status changed to {}", id, newStatus);
                    return true;
                }
            }
        }
        logger.warn("User {} status change to {} not allowed", id, newStatus);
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
        logger.info("Password setup email sent to user {}", user.getId());
    }

    @Override
    public void setInitialPassword(Long userId, String token, String newPassword) {
        PasswordResetToken resetToken = tokenRepository.findByToken(token)
                .orElseThrow(() -> new InvalidTokenException("Invalid token"));

        if (resetToken.isUsed() || resetToken.getExpiryDate().isBefore(LocalDateTime.now())) {
            throw new InvalidTokenException("Token expired or used");
        }

        UserAccount user = resetToken.getUser();
        if (!user.getId().equals(userId.intValue())) {
            throw new InvalidTokenException("Token does not belong to the specified user");
        }
        user.setPassword(passwordEncoder.encode(newPassword));
        userAccountRepository.save(user);

        resetToken.setUsed(true);
        tokenRepository.save(resetToken);

        logger.info("Initial password set for user {}", userId);
    }

    @Override
    public void changePassword(UserAccount currentUser, String oldPassword, String newPassword) {
        currentUser.setPassword(passwordEncoder.encode(newPassword));
        userAccountRepository.save(currentUser);
        logger.info("Password changed for user {}", currentUser.getId());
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

