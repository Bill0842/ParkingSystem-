package parking;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 停车场类（业务核心）：管理车位、在场车辆和历史停车记录。
 * 整个对象实现 Serializable，可由 DataStorage 一次性序列化保存。
 */
public class ParkingLot implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 停车场名称 */
    private final String name;
    /** 全部车位 */
    private final List<ParkingSpace> spaces = new ArrayList<>();
    /** 在场车辆：车牌号 -> 停车记录 */
    private final Map<String, ParkingRecord> activeRecords = new LinkedHashMap<>();
    /** 已出场的历史记录 */
    private final List<ParkingRecord> history = new ArrayList<>();

    /**
     * @param name 停车场名称
     */
    public ParkingLot(String name) {
        this.name = name;
    }

    /** @return 停车场名称 */
    public String getName() {
        return name;
    }

    // ======================== 车位管理 ========================

    /**
     * 按类型批量新增车位，编号自动顺延（如 A01、A02 …）。
     *
     * @param type  车位类型
     * @param count 新增数量
     * @return 新增的车位编号列表
     * @throws InvalidInputException 数量不在 1~99 范围内时抛出
     */
    public List<String> addSpaces(SpaceType type, int count) throws InvalidInputException {
        if (count < 1 || count > 99) {
            throw new InvalidInputException("新增数量必须在1~99之间");
        }
        int maxNo = 0;
        for (ParkingSpace s : spaces) {
            if (s.getType() == type) {
                maxNo = Math.max(maxNo, Integer.parseInt(s.getId().substring(1)));
            }
        }
        List<String> ids = new ArrayList<>();
        for (int i = 1; i <= count; i++) {
            String id = String.format("%s%02d", type.getPrefix(), maxNo + i);
            spaces.add(new ParkingSpace(id, type));
            ids.add(id);
        }
        return ids;
    }

    /**
     * 删除车位（仅允许删除空闲车位）。
     *
     * @param spaceId 车位编号
     * @throws ParkingException 车位不存在或正被占用时抛出
     */
    public void removeSpace(String spaceId) throws ParkingException {
        ParkingSpace s = findSpace(spaceId);
        if (s == null) {
            throw new ParkingException("车位" + spaceId + "不存在");
        }
        if (s.isOccupied()) {
            throw new ParkingException("车位" + spaceId + "正被" + s.getOccupiedPlate() + "占用，不能删除");
        }
        spaces.remove(s);
    }

    /**
     * 按编号查找车位（不区分大小写）。
     *
     * @param spaceId 车位编号
     * @return 车位对象，找不到返回 null
     */
    public ParkingSpace findSpace(String spaceId) {
        for (ParkingSpace s : spaces) {
            if (s.getId().equalsIgnoreCase(spaceId.trim())) {
                return s;
            }
        }
        return null;
    }

    /** @return 全部车位列表副本，按车位类型、编号排序 */
    public List<ParkingSpace> getSpaces() {
        List<ParkingSpace> list = new ArrayList<>(spaces);
        list.sort(Comparator.comparing(ParkingSpace::getType).thenComparing(ParkingSpace::getId));
        return list;
    }

    /**
     * 查询某类型的空闲车位。
     *
     * @param type 车位类型
     * @return 空闲车位列表
     */
    public List<ParkingSpace> getFreeSpaces(SpaceType type) {
        List<ParkingSpace> list = new ArrayList<>();
        for (ParkingSpace s : spaces) {
            if (s.getType() == type && !s.isOccupied()) {
                list.add(s);
            }
        }
        return list;
    }

    /**
     * 统计某类型车位总数。
     *
     * @param type 车位类型
     * @return 车位总数
     */
    public int countSpaces(SpaceType type) {
        int n = 0;
        for (ParkingSpace s : spaces) {
            if (s.getType() == type) {
                n++;
            }
        }
        return n;
    }

    // ======================== 入场 / 出场 ========================

    /**
     * 车辆入场：校验是否重复入场，自动分配对应类型的第一个空闲车位。
     *
     * @param vehicle   入场车辆
     * @param entryTime 入场时间
     * @return 生成的停车记录
     * @throws ParkingException     车辆已在场时抛出
     * @throws ParkingFullException 对应类型车位已满时抛出
     */
    public ParkingRecord enter(Vehicle vehicle, LocalDateTime entryTime) throws ParkingException {
        if (activeRecords.containsKey(vehicle.getPlate())) {
            ParkingRecord r = activeRecords.get(vehicle.getPlate());
            throw new ParkingException("车辆" + vehicle.getPlate() + "已在场内（车位"
                    + r.getSpaceId() + "），不能重复入场");
        }
        List<ParkingSpace> free = getFreeSpaces(vehicle.getRequiredSpaceType());
        if (free.isEmpty()) {
            throw new ParkingFullException(vehicle.getRequiredSpaceType());
        }
        ParkingSpace space = free.get(0);
        space.occupy(vehicle.getPlate());
        ParkingRecord record = new ParkingRecord(vehicle, space.getId(), entryTime);
        activeRecords.put(vehicle.getPlate(), record);
        return record;
    }

    /**
     * 车辆出场：结算费用、释放车位并将记录转入历史。
     *
     * @param plate    车牌号
     * @param exitTime 出场时间
     * @return 结算完成的停车记录
     * @throws ParkingException      车辆不在场时抛出
     * @throws InvalidInputException 出场时间早于入场时间时抛出
     */
    public ParkingRecord exit(String plate, LocalDateTime exitTime)
            throws ParkingException, InvalidInputException {
        ParkingRecord record = activeRecords.get(plate);
        if (record == null) {
            throw new ParkingException("车辆" + plate + "不在场内，无法出场");
        }
        record.settle(exitTime);
        ParkingSpace space = findSpace(record.getSpaceId());
        if (space != null) {
            space.release();
        }
        activeRecords.remove(plate);
        history.add(record);
        return record;
    }

    // ======================== 查询 ========================

    /**
     * 按车牌号查询在场记录。
     *
     * @param plate 车牌号
     * @return 在场记录，不在场返回 null
     */
    public ParkingRecord findActive(String plate) {
        return activeRecords.get(plate);
    }

    /**
     * 获取全部在场车辆记录，按入场时间升序排列。
     *
     * @return 在场记录列表
     */
    public List<ParkingRecord> getActiveRecords() {
        List<ParkingRecord> list = new ArrayList<>(activeRecords.values());
        list.sort(Comparator.comparing(ParkingRecord::getEntryTime));
        return list;
    }

    /**
     * 按车牌号关键字模糊查询历史记录（含在场记录）。
     *
     * @param keyword 车牌关键字
     * @return 匹配的记录列表，按入场时间升序
     */
    public List<ParkingRecord> searchRecords(String keyword) {
        String k = keyword.trim().toUpperCase();
        List<ParkingRecord> list = new ArrayList<>();
        for (ParkingRecord r : history) {
            if (r.getVehicle().getPlate().contains(k)) {
                list.add(r);
            }
        }
        for (ParkingRecord r : activeRecords.values()) {
            if (r.getVehicle().getPlate().contains(k)) {
                list.add(r);
            }
        }
        list.sort(Comparator.comparing(ParkingRecord::getEntryTime));
        return list;
    }

    // ======================== 统计 ========================

    /**
     * 获取某日出场结算的记录（以出场时间所在日期为准）。
     *
     * @param date 日期
     * @return 当日结算记录
     */
    public List<ParkingRecord> getRecordsOfDay(LocalDate date) {
        List<ParkingRecord> list = new ArrayList<>();
        for (ParkingRecord r : history) {
            if (r.getExitTime().toLocalDate().equals(date)) {
                list.add(r);
            }
        }
        return list;
    }

    /**
     * 统计某日总收入。
     *
     * @param date 日期
     * @return 总收入（元）
     */
    public double getIncomeOfDay(LocalDate date) {
        double sum = 0;
        for (ParkingRecord r : getRecordsOfDay(date)) {
            sum += r.getFee();
        }
        return sum;
    }

    /**
     * 按车型统计某日收入。
     *
     * @param date 日期
     * @return 车型名称 -> {车次, 收入}
     */
    public Map<String, double[]> getIncomeByType(LocalDate date) {
        Map<String, double[]> map = new LinkedHashMap<>();
        for (ParkingRecord r : getRecordsOfDay(date)) {
            double[] v = map.computeIfAbsent(r.getVehicle().getTypeName(), k -> new double[2]);
            v[0] += 1;
            v[1] += r.getFee();
        }
        return map;
    }

    /**
     * 统计历史累计收入。
     *
     * @return 累计收入（元）
     */
    public double getTotalIncome() {
        double sum = 0;
        for (ParkingRecord r : history) {
            sum += r.getFee();
        }
        return sum;
    }

    /**
     * 统计各车型在场车辆数。
     *
     * @return 车型名称 -> 在场数量
     */
    public Map<String, Integer> countActiveByType() {
        Map<String, Integer> map = new HashMap<>();
        for (ParkingRecord r : activeRecords.values()) {
            map.merge(r.getVehicle().getTypeName(), 1, Integer::sum);
        }
        return map;
    }

    /** @return 在场车辆数 */
    public int getActiveCount() {
        return activeRecords.size();
    }

    /** @return 历史记录条数 */
    public int getHistoryCount() {
        return history.size();
    }
}
