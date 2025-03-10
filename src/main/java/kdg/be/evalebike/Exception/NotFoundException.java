package kdg.be.evalebike.Exception;

public class NotFoundException  extends RuntimeException{
    private NotFoundException(final String message){
        super(message);
    }
    public static NotFoundException forAdmins(final int adminId){
        return new NotFoundException("Admin does not exist".formatted(adminId));
    }

    public static NotFoundException forCustomer(final int customerId){
        return new NotFoundException("Admin does not exist".formatted(customerId));
    }
}
