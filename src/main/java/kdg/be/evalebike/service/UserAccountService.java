package kdg.be.evalebike.service;

import kdg.be.evalebike.domain.UserAccount;

import java.util.List;

public interface UserAccountService {
    List<UserAccount> getPendingUsers();
    boolean approveUser(Integer id);
    boolean rejectUser(Integer id);
}
