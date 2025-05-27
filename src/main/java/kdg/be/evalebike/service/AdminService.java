package kdg.be.evalebike.service;

import kdg.be.evalebike.domain.Admin;
import kdg.be.evalebike.domain.Technician;
import kdg.be.evalebike.domain.UserStatus;

import java.util.List;

public interface AdminService {
    void remove(int id);
    List<Admin> findAllAdmins();
    Admin getAdmin(int adminId);
    Admin add(String name, String surname, String email, String phoneNumber, String password, UserStatus status);
    Admin patch(final Integer adminId, final String email, final String name, final String surname, final String phoneNumber);
}
