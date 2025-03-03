package kdg.be.evalebike.service;

import kdg.be.evalebike.domain.Admin;

import java.util.List;

public interface AdminServiceInt {

    void addAdmin(String username, String surname, String pass, String phone);
    void removeAdmin(long id);
    List<Admin> findAllAdmins();

    boolean authenticate(String username, String password);

}
