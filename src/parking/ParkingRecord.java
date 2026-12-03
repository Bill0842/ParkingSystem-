package parking;

import java.io.Serializable;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * 停车记录类：记录一次停车的车辆、车位、入场时间、出场时间与费用。
 */
public class ParkingRecord implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 统一的日期时间显示格式 */
    public static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    /** 停放的车辆 */
    private final Vehicle vehicle;
    /** 车位编号 */
    private final String spaceId;
    /** 入场时间 */
    private final LocalDateTime entryTime;
    /** 出场时间，未出场时为 null */
    private LocalDateTime exitTime;
    /** 实收费用 */
    private double fee;

    /**
     * @param vehicle   车辆
     * @param spaceId   车位编号
     * @param entryTime 入场时间
     */
    public ParkingRecord(Vehicle vehicle, String spaceId, LocalDateTime entryTime) {
        this.vehicle = vehicle;
        this.spaceId = spaceId;
        this.entryTime = entryTime;
    }

    /**
     * 出场结算：记录出场时间，并调用车辆的 calcFee 计算费用（多态调用）。
     *
     * @param exitTime 出场时间
     * @return 本次停车费用
     * @throws InvalidInputException 出场时间早于入场时间时抛出
     */
    public double settle(LocalDateTime exitTime) throws InvalidInputException {
        if (exitTime.isBefore(entryTime)) {
            throw new InvalidInputException("出场时间不能早于入场时间（入场时间："
                    + entryTime.format(FMT) + "）");
        }
        this.exitTime = exitTime;
        this.fee = vehicle.calcFee(getDurationMinutes());
        return fee;
    }

    /**
     * 计算停车时长（分钟）。未出场时按当前时间计算。
     *
     * @return 停车时长（分钟）
     */
    public long getDurationMinutes() {
        LocalDateTime end = (exitTime != null) ? exitTime : LocalDateTime.now();
        return Math.max(0, Duration.between(entryTime, end).toMinutes());
    }

    /**
     * 将分钟数格式化为“x天x小时x分钟”。
     *
     * @param minutes 分钟数
     * @return 格式化字符串
     */
    public static String formatDuration(long minutes) {
        long d = minutes / 1440;
        long h = (minutes % 1440) / 60;
        long m = minutes % 60;
        StringBuilder sb = new StringBuilder();
        if (d > 0) {
            sb.append(d).append("天");
        }
        if (h > 0) {
            sb.append(h).append("小时");
        }
        sb.append(m).append("分钟");
        return sb.toString();
    }

    /** @return 是否已出场结算 */
    public boolean isFinished() {
        return exitTime != null;
    }

    /** @return 车辆 */
    public Vehicle getVehicle() {
        return vehicle;
    }

    /** @return 车位编号 */
    public String getSpaceId() {
        return spaceId;
    }

    /** @return 入场时间 */
    public LocalDateTime getEntryTime() {
        return entryTime;
    }

    /** @return 出场时间 */
    public LocalDateTime getExitTime() {
        return exitTime;
    }

    /** @return 实收费用 */
    public double getFee() {
        return fee;
    }

    @Override
    public String toString() {
        String exit = isFinished() ? exitTime.format(FMT) : "在场中";
        String feeStr = isFinished() ? String.format("%.2f元", fee) : "-";
        return TextUtil.pad(vehicle.getPlate(), 11) + TextUtil.pad(vehicle.getTypeName(), 12)
                + TextUtil.pad(spaceId, 6) + TextUtil.pad(entryTime.format(FMT), 18)
                + TextUtil.pad(exit, 18) + TextUtil.pad(formatDuration(getDurationMinutes()), 16) + feeStr;
    }

    /** @return 与 toString 对齐的表头 */
    public static String header() {
        return TextUtil.pad("车牌号", 11) + TextUtil.pad("车型", 12) + TextUtil.pad("车位", 6)
                + TextUtil.pad("入场时间", 18) + TextUtil.pad("出场时间", 18)
                + TextUtil.pad("停车时长", 16) + "费用";
    }
}
