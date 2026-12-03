package parking;

/**
 * 车位类型枚举：不同车型需要停放在对应类型的车位上。
 */
public enum SpaceType {

    /** 小型车位（小型汽车、新能源汽车） */
    SMALL("小型车位", "A"),
    /** 大型车位（货车） */
    LARGE("大型车位", "B"),
    /** 摩托车位 */
    MOTO("摩托车位", "M");

    /** 中文名称 */
    private final String name;
    /** 车位编号前缀 */
    private final String prefix;

    SpaceType(String name, String prefix) {
        this.name = name;
        this.prefix = prefix;
    }

    /** @return 中文名称 */
    public String getName() {
        return name;
    }

    /** @return 车位编号前缀 */
    public String getPrefix() {
        return prefix;
    }
}
