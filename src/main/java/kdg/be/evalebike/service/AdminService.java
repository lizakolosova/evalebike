package kdg.be.evalebike.service;

import kdg.be.evalebike.domain.Admin;

import java.util.List;

public interface AdminService {

    Admin add(String name, String surname, String email, String phoneNumber, String password, int id);
    void removeAdmin(int id);
    List<Admin> findAllAdmins();
}