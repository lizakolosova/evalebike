package kdg.be.evalebike.webapi.dto.test;

public class TestRequestDTO {

    private String testType;
    private double batteryCapacity;
    private double maxSupport;
    private double enginePowerMax;
    private double enginePowerNominal;
    private double engineTorque;

    private Long benchId;

    private Integer bikeId;

    public Long getBenchId() {
        return benchId;
    }

    public void setBenchId(Long benchId) {
        this.benchId = benchId;
    }

    public Integer getBikeId(){
        return this.bikeId;
    }
    public void setBikeId(Integer id){
        this.bikeId=id;
    }

    // Getters and setters
    public String getTestType() {
        return testType;
    }

    public void setTestType(String testType) {
        this.testType = testType;
    }

    public double getBatteryCapacity() {
        return batteryCapacity;
    }

    public void setBatteryCapacity(double batteryCapacity) {
        this.batteryCapacity = batteryCapacity;
    }

    public double getMaxSupport() {
        return maxSupport;
    }

    public void setMaxSupport(double maxSupport) {
        this.maxSupport = maxSupport;
    }

    public double getEnginePowerMax() {
        return enginePowerMax;
    }

    public void setEnginePowerMax(double enginePowerMax) {
        this.enginePowerMax = enginePowerMax;
    }

    public double getEnginePowerNominal() {
        return enginePowerNominal;
    }

    public void setEnginePowerNominal(double enginePowerNominal) {
        this.enginePowerNominal = enginePowerNominal;
    }

    public double getEngineTorque() {
        return engineTorque;
    }

    public void setEngineTorque(double engineTorque) {
        this.engineTorque = engineTorque;
    }

    @Override
    public String toString() {
        return "TestRequest{" +
                "testType='" + testType + '\'' +
                ", batteryCapacity=" + batteryCapacity +
                ", maxSupport=" + maxSupport +
                ", enginePowerMax=" + enginePowerMax +
                ", enginePowerNominal=" + enginePowerNominal +
                ", engineTorque=" + engineTorque +
                '}';
    }
}


