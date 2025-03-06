package kdg.be.evalebike.service.implementation;

import kdg.be.evalebike.domain.Admin;
import kdg.be.evalebike.domain.PasswordHandler;
import kdg.be.evalebike.repository.AdminRepository;
import kdg.be.evalebike.service.AdminService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AdminServiceImpl implements AdminService {

    private static final Logger logger = LoggerFactory.getLogger(AdminServiceImpl.class);

    private final AdminRepository adminRepository;

    public AdminServiceImpl(AdminRepository adminRepository){
        this.adminRepository=adminRepository;
    }

//    @Override
//    public void addAdmin(String username, String surname, String pass, String phone) {
//        Admin admin = new Admin(username,surname,pass,phone);
//        repo.save(admin);
//        logger.info("Admin added: {}", admin.getUsername());
//    }

    @Override
    public void removeAdmin(int id) {
        adminRepository.deleteById(id);
    }

    @Override
    public List<Admin> findAllAdmins() {
        return this.adminRepository.findAll();
    }

    @Override
    public boolean authenticate(String username, String password) {
        if(adminRepository.findByUsername(username).isEmpty())return false;

        Admin admin = adminRepository.findByUsername(username).get(0);
        if(admin!=null){
        System.out.println("aaadminn: " + admin + " / " + admin.getPassword());
        System.out.println("to check: " + username + " / " + password + " => " + PasswordHandler.instance.checkPassword(password,admin.getPassword()));
        return PasswordHandler.instance.checkPassword(password, admin.getPassword());
        }

        return false;
    }
}
