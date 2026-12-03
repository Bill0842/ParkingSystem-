package parking;

/**
 * 新能源汽车：继承小型汽车，在小型汽车计费基础上享受5折优惠。
 * 通过重写 calcFee 并调用 super.calcFee 体现多层继承与方法重写。
 */
public class NewEnergyCar extends Car {

    private static final long serialVersionUID = 1L;

    /** 新能源车折扣率 */
    public static final double DISCOUNT = 0.5;

    /**
     * @param plate 车牌号
     * @throws InvalidInputException 车牌号格式不正确时抛出
     */
    public NewEnergyCar(String plate) throws InvalidInputException {
        super(plate);
    }

    @Override
    public String getTypeName() {
        return "新能源汽车";
    }

    /** 在父类计费结果的基础上打5折 */
    @Override
    public double calcFee(long minutes) {
        return super.calcFee(minutes) * DISCOUNT;
    }

    @Override
    public String getRateDescription() {
        return super.getRateDescription() + "，享受5折优惠";
    }
}
