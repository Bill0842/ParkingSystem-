package parking;

/**
 * 自定义异常：车位已满。继承 ParkingException，属于更具体的业务异常。
 */
public class ParkingFullException extends ParkingException {

    private static final long serialVersionUID = 1L;

    /** 已满的车位类型 */
    private final SpaceType spaceType;

    /**
     * @param spaceType 已满的车位类型
     */
    public ParkingFullException(SpaceType spaceType) {
        super(spaceType.getName() + "已满，暂时无法入场");
        this.spaceType = spaceType;
    }

    /** @return 已满的车位类型 */
    public SpaceType getSpaceType() {
        return spaceType;
    }
}
