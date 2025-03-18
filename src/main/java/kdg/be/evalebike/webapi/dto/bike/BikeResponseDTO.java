package kdg.be.evalebike.webapi.dto.bike;

import org.antlr.v4.runtime.misc.NotNull;

public class BikeResponseDTO {

    @NotNull
    private int id;
    @NotNull
    private String brand;
    @NotNull
    private String motorType;
    //@SIZE
    private String description;

    public BikeResponseDTO(int id, String brand, String motorType, String description) {
        this.id = id;
        this.brand = brand;
        this.motorType = motorType;
        this.description = description;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getBrand() {
        return brand;
    }

    public void setBrand(String brand) {
        this.brand = brand;
    }

    public String getMotorType() {
        return motorType;
    }

    public void setMotorType(String motorType) {
        this.motorType = motorType;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}