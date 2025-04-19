package kdg.be.evalebike.service.implementation;

import kdg.be.evalebike.domain.Admin;
import kdg.be.evalebike.domain.Technician;
import kdg.be.evalebike.domain.UserAccount;
import kdg.be.evalebike.domain.UserStatus;
import kdg.be.evalebike.repository.UserAccountRepository;
import kdg.be.evalebike.service.UserAccountService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserAccountServiceImpl implements UserAccountService {

    private final UserAccountRepository userAccountRepository;

    public UserAccountServiceImpl(UserAccountRepository userAccountRepository) {
        this.userAccountRepository = userAccountRepository;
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
}
