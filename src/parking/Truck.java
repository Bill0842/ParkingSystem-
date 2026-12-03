package parking;

/**
 * 货车：10元/小时，24小时封顶80元。
 */
public class Truck extends Vehicle {

    private static final long serialVersionUID = 1L;

    /**
     * @param plate 车牌号
     * @throws InvalidInputException 车牌号格式不正确时抛出
     */
    public Truck(String plate) throws InvalidInputException {
        super(plate);
    }

    @Override
    public String getTypeName() {
        return "货车";
    }

    @Override
    public double getHourlyRate() {
        return 10.0;
    }

    @Override
    public double getDailyCap() {
        return 80.0;
    }

    @Override
    public SpaceType getRequiredSpaceType() {
        return SpaceType.LARGE;
    }
}
