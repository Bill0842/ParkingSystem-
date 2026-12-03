package parking;

import java.io.Serializable;

/**
 * 车位类：记录车位编号、车位类型以及当前停放的车牌号。
 */
public class ParkingSpace implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 车位编号，如 A01 */
    private final String id;
    /** 车位类型 */
    private final SpaceType type;
    /** 当前停放车辆的车牌号，为 null 表示空闲 */
    private String occupiedPlate;

    /**
     * @param id   车位编号
     * @param type 车位类型
     */
    public ParkingSpace(String id, SpaceType type) {
        this.id = id;
        this.type = type;
    }

    /** @return 车位编号 */
    public String getId() {
        return id;
    }

    /** @return 车位类型 */
    public SpaceType getType() {
        return type;
    }

    /** @return 当前停放的车牌号，空闲时为 null */
    public String getOccupiedPlate() {
        return occupiedPlate;
    }

    /** @return 车位是否被占用 */
    public boolean isOccupied() {
        return occupiedPlate != null;
    }

    /**
     * 占用车位。
     *
     * @param plate 车牌号
     * @throws ParkingException 车位已被占用时抛出
     */
    public void occupy(String plate) throws ParkingException {
        if (isOccupied()) {
            throw new ParkingException("车位" + id + "已被" + occupiedPlate + "占用");
        }
        this.occupiedPlate = plate;
    }

    /** 释放车位 */
    public void release() {
        this.occupiedPlate = null;
    }

    @Override
    public String toString() {
        return TextUtil.pad(id, 6) + TextUtil.pad(type.getName(), 10)
                + (isOccupied() ? "占用（" + occupiedPlate + "）" : "空闲");
    }
}
