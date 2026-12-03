package parking;

import java.io.Serializable;
import java.util.regex.Pattern;

/**
 * 车辆抽象基类。
 * 封装车牌号，并给出统一的计费规则模板（前15分钟免费、不足1小时按1小时计、每24小时封顶），
 * 具体的小时费率、封顶金额和车型名称由各子类重写提供，从而体现多态。
 */
public abstract class Vehicle implements Chargeable, Serializable {

    private static final long serialVersionUID = 1L;

    /** 免费停车时长（分钟） */
    public static final int FREE_MINUTES = 15;

    /** 一天的分钟数 */
    private static final int MINUTES_PER_DAY = 24 * 60;

    /** 车牌号格式：省份简称 + 字母 + 5~6位字母或数字（6位为新能源车牌） */
    private static final Pattern PLATE_PATTERN = Pattern.compile(
            "^[京津沪渝冀豫云辽黑湘皖鲁新苏浙赣鄂桂甘晋蒙陕吉闽贵粤青藏川宁琼][A-Z][A-Z0-9]{5,6}$");

    /** 车牌号（唯一标识一辆车） */
    private final String plate;

    /**
     * 构造方法：校验车牌号格式。
     *
     * @param plate 车牌号
     * @throws InvalidInputException 车牌号格式不正确时抛出
     */
    protected Vehicle(String plate) throws InvalidInputException {
        this.plate = normalizePlate(plate);
    }

    /**
     * 规范化并校验车牌号（去空格、字母转大写）。
     *
     * @param plate 原始车牌号
     * @return 规范化后的车牌号
     * @throws InvalidInputException 格式不正确时抛出
     */
    public static String normalizePlate(String plate) throws InvalidInputException {
        if (plate == null || plate.trim().isEmpty()) {
            throw new InvalidInputException("车牌号不能为空");
        }
        String p = plate.trim().toUpperCase();
        if (!PLATE_PATTERN.matcher(p).matches()) {
            throw new InvalidInputException("车牌号格式不正确：" + plate.trim()
                    + "（示例：粤A12345，新能源：粤AD12345）");
        }
        return p;
    }

    /** @return 车牌号 */
    public String getPlate() {
        return plate;
    }

    /** @return 车型名称 */
    public abstract String getTypeName();

    /** @return 每小时收费（元） */
    public abstract double getHourlyRate();

    /** @return 每24小时封顶金额（元） */
    public abstract double getDailyCap();

    /** @return 该车型需要停放的车位类型 */
    public abstract SpaceType getRequiredSpaceType();

    /**
     * 计费模板方法：
     * 1. 停车不超过15分钟免费；
     * 2. 每满24小时按封顶金额收取；
     * 3. 剩余部分不足1小时按1小时计，且不超过封顶金额。
     */
    @Override
    public double calcFee(long minutes) {
        if (minutes <= FREE_MINUTES) {
            return 0;
        }
        long days = minutes / MINUTES_PER_DAY;
        long rest = minutes % MINUTES_PER_DAY;
        double restFee = Math.min(Math.ceil(rest / 60.0) * getHourlyRate(), getDailyCap());
        return days * getDailyCap() + restFee;
    }

    @Override
    public String getRateDescription() {
        return String.format("%.1f元/小时，24小时封顶%.1f元", getHourlyRate(), getDailyCap());
    }

    @Override
    public String toString() {
        return getTypeName() + "[" + plate + "]";
    }
}
