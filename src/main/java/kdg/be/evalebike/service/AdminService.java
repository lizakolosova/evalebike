package kdg.be.evalebike.service;

import kdg.be.evalebike.domain.Admin;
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
    }

    @Override
    public void removeAdmin(long id) {
    }

    @Override
    public List<Admin> findAllAdmins() {
        return this.repo.findAll();
    }
}
