package kdg.be.evalebike.exception;

public class NotFoundException  extends RuntimeException{
    public NotFoundException(final String message){
        super(message);
    }
    public static NotFoundException forAdmin(final int adminId){
        return new NotFoundException(
                "Admin with ID %d was not found"
                        .formatted(adminId)
        );
    }

    public static NotFoundException forCustomer(final int customerId){
        return new NotFoundException("Customer with ID %d does not exist".formatted(customerId));
    }

    public static NotFoundException forTechnician(final int technicianId){
        return new NotFoundException("Technician with ID %d does not exist".formatted(technicianId));
    }
}
