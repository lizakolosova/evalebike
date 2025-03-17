package kdg.be.evalebike.service;

import kdg.be.evalebike.domain.Admin;

import java.util.List;

public interface AdminService {

//    void addAdmin(String username, String surname, String pass, String phone);
    void removeAdmin(int id);
    List<Admin> findAllAdmins();
    Admin add(String name, String surname, String email, String phoneNumber, String password, int id);

    boolean authenticate(String username, String password);
    Admin add(String name, String surname, String email, String phoneNumber, String password, int id);


}
