package kdg.be.evalebike.webapi.dto.customer;

public class CustomerBikeDTO {

    private String customerName;
    private String customerSurname;
    private String customerEmail;
    private String customerPhone;
    private String customerPassword;
    private String bikeBrand;
    private String motorType;
    private String visualInspection;

    public CustomerBikeDTO(String customerName, String customerSurname, String customerEmail,
                           String customerPhone, String customerPassword, String bikeBrand,
                           String motorType, String visualInspection) {
        this.customerName = customerName;
        this.customerSurname = customerSurname;
        this.customerEmail = customerEmail;
        this.customerPhone = customerPhone;
        this.customerPassword = customerPassword;
        this.bikeBrand = bikeBrand;
        this.motorType = motorType;
        this.visualInspection = visualInspection;
    }
    public CustomerBikeDTO(){}

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public String getCustomerSurname() {
        return customerSurname;
    }

    public void setCustomerSurname(String customerSurname) {
        this.customerSurname = customerSurname;
    }

    public String getCustomerEmail() {
        return customerEmail;
    }

    public void setCustomerEmail(String customerEmail) {
        this.customerEmail = customerEmail;
    }

    public String getCustomerPhone() {
        return customerPhone;
    }

    public void setCustomerPhone(String customerPhone) {
        this.customerPhone = customerPhone;
    }

    public String getCustomerPassword() {
        return customerPassword;
    }

    public void setCustomerPassword(String customerPassword) {
        this.customerPassword = customerPassword;
    }

    public String getBikeBrand() {
        return bikeBrand;
    }

    public void setBikeBrand(String bikeBrand) {
        this.bikeBrand = bikeBrand;
    }

    public String getMotorType() {
        return motorType;
    }

    public void setMotorType(String motorType) {
        this.motorType = motorType;
    }

    public String getVisualInspection() {
        return visualInspection;
    }

    public void setVisualInspection(String visualInspection) {
        this.visualInspection = visualInspection;
    }

    public static CustomerBikeDTO getNullDTO() {
        CustomerBikeDTO nullDTO = new CustomerBikeDTO();
        nullDTO.setCustomerName("Not Found");
        nullDTO.setCustomerSurname("Not Found");
        nullDTO.setCustomerEmail("Not Found");
        nullDTO.setCustomerPhone("Not Found");
        nullDTO.setCustomerPassword("Not Found");
        nullDTO.setBikeBrand("Not Found");
        nullDTO.setMotorType("Not Found");
        nullDTO.setVisualInspection("Not Found");
        return nullDTO;
    }
}

