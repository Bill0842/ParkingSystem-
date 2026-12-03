package parking;

/**
 * 摩托车：2元/小时，24小时封顶15元。
 */
public class Motorcycle extends Vehicle {

    private static final long serialVersionUID = 1L;

    /**
     * @param plate 车牌号
     * @throws InvalidInputException 车牌号格式不正确时抛出
     */
    public Motorcycle(String plate) throws InvalidInputException {
        super(plate);
    }

    @Override
    public String getTypeName() {
        return "摩托车";
    }

    @Override
    public double getHourlyRate() {
        return 2.0;
    }

    @Override
    public double getDailyCap() {
        return 15.0;
    }

    @Override
    public SpaceType getRequiredSpaceType() {
        return SpaceType.MOTO;
    }
}
