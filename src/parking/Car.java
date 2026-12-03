package parking;

/**
 * 小型汽车：5元/小时，24小时封顶40元。
 */
public class Car extends Vehicle {

    private static final long serialVersionUID = 1L;

    /**
     * @param plate 车牌号
     * @throws InvalidInputException 车牌号格式不正确时抛出
     */
    public Car(String plate) throws InvalidInputException {
        super(plate);
    }

    @Override
    public String getTypeName() {
        return "小型汽车";
    }

    @Override
    public double getHourlyRate() {
        return 5.0;
    }

    @Override
    public double getDailyCap() {
        return 40.0;
    }

    @Override
    public SpaceType getRequiredSpaceType() {
        return SpaceType.SMALL;
    }
}
