package kdg.be.evalebike.service;

import kdg.be.evalebike.domain.Admin;
import kdg.be.evalebike.domain.PasswordHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AdminService implements AdminServiceInt{

    private static final Logger logger = LoggerFactory.getLogger(AdminService.class);

    private final AdminInt repo;

    public AdminService(AdminInt re){
        this.repo=re;
    }

    @Override
    public void addAdmin(String username, String surname, String pass, String phone) {
        Admin admin = new Admin(username,surname,pass,phone);
        repo.save(admin);
        logger.info("Admin added: {}", admin.getUsername());
    }

    @Override
    public void removeAdmin(long id) {
        repo.deleteById(id);
    }

    @Override
    public List<Admin> findAllAdmins() {
        return this.repo.findAll();
    }

    @Override
    public boolean authenticate(String username, String password) {
        if(repo.findByUsername(username).isEmpty())return false;

        Admin admin = repo.findByUsername(username).get(0);
        if(admin!=null){
        System.out.println("aaadminn: " + admin + " / " + admin.getPassword());
        System.out.println("to check: " + username + " / " + password + " => " + PasswordHandler.instance.checkPassword(password,admin.getPassword()));
        return PasswordHandler.instance.checkPassword(password, admin.getPassword());
        }

        return false;
    }
}
