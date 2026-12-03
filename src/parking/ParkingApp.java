package parking;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

/**
 * 主程序类：负责控制台菜单交互，调用 ParkingLot 完成业务，调用 DataStorage 完成数据保存与加载。
 */
public class ParkingApp {

    /** 数据文件路径 */
    private static final String DATA_FILE = "data/parking.dat";

    /** 停车场业务对象 */
    private ParkingLot lot;
    /** 数据存储对象 */
    private final DataStorage storage = new DataStorage(DATA_FILE);
    /** 控制台输入工具 */
    private final ConsoleInput input = new ConsoleInput();

    /**
     * 程序入口。
     *
     * @param args 命令行参数（未使用）
     */
    public static void main(String[] args) {
        new ParkingApp().run();
    }

    /** 启动程序：加载数据，进入主菜单循环 */
    public void run() {
        loadData();
        boolean running = true;
        while (running) {
            printMenu();
            try {
                int choice = input.readInt("请选择功能（0-9）：", 0, 9);
                switch (choice) {
                    case 1 -> vehicleEnter();
                    case 2 -> vehicleExit();
                    case 3 -> queryVehicle();
                    case 4 -> listActive();
                    case 5 -> queryFreeSpaces();
                    case 6 -> incomeStatistics();
                    case 7 -> searchHistory();
                    case 8 -> manageSpaces();
                    case 9 -> showRates();
                    case 0 -> running = false;
                    default -> { }
                }
            } catch (InvalidInputException e) {
                System.out.println("【输入错误】" + e.getMessage());
            } catch (ParkingException e) {
                System.out.println("【操作失败】" + e.getMessage());
            } catch (NoSuchElementException e) {
                // 输入流结束（如重定向输入读完），保存后退出
                running = false;
            }
        }
        saveData();
        System.out.println("数据已保存，感谢使用，再见！");
    }

    /** 打印主菜单 */
    private void printMenu() {
        System.out.println();
        System.out.println("============ " + lot.getName() + " ============");
        System.out.printf("  在场车辆：%d 辆   空余车位：小型%d / 大型%d / 摩托%d%n",
                lot.getActiveCount(),
                lot.getFreeSpaces(SpaceType.SMALL).size(),
                lot.getFreeSpaces(SpaceType.LARGE).size(),
                lot.getFreeSpaces(SpaceType.MOTO).size());
        System.out.println("-----------------------------------------");
        System.out.println("  1. 车辆入场登记");
        System.out.println("  2. 车辆出场结算");
        System.out.println("  3. 按车牌查询在场车辆");
        System.out.println("  4. 查看全部在场车辆");
        System.out.println("  5. 查询空余车位");
        System.out.println("  6. 收入统计（按日期）");
        System.out.println("  7. 查询历史停车记录");
        System.out.println("  8. 车位管理");
        System.out.println("  9. 查看收费标准");
        System.out.println("  0. 保存并退出");
        System.out.println("=========================================");
    }

    // ======================== 各功能实现 ========================

    /** 功能1：车辆入场登记 */
    private void vehicleEnter() throws InvalidInputException, ParkingException {
        String plate = Vehicle.normalizePlate(input.readLine("请输入车牌号："));
        System.out.println("车型：1-小型汽车  2-新能源汽车  3-货车  4-摩托车");
        int type = input.readInt("请选择车型：", 1, 4);
        Vehicle v = createVehicle(type, plate);
        LocalDateTime time = input.readDateTime("请输入入场时间");
        ParkingRecord r = lot.enter(v, time);
        saveData();
        System.out.println("【入场成功】" + v + " 停入车位 " + r.getSpaceId()
                + "，入场时间 " + r.getEntryTime().format(ParkingRecord.FMT));
    }

    /**
     * 根据车型编号创建对应的车辆子类对象（向上转型为 Vehicle）。
     *
     * @param type  车型编号 1~4
     * @param plate 车牌号
     * @return 车辆对象
     * @throws InvalidInputException 车牌号非法或车型编号非法时抛出
     */
    private Vehicle createVehicle(int type, String plate) throws InvalidInputException {
        return switch (type) {
            case 1 -> new Car(plate);
            case 2 -> new NewEnergyCar(plate);
            case 3 -> new Truck(plate);
            case 4 -> new Motorcycle(plate);
            default -> throw new InvalidInputException("未知车型：" + type);
        };
    }

    /** 功能2：车辆出场结算，打印小票 */
    private void vehicleExit() throws InvalidInputException, ParkingException {
        String plate = Vehicle.normalizePlate(input.readLine("请输入出场车牌号："));
        if (lot.findActive(plate) == null) {
            throw new ParkingException("车辆" + plate + "不在场内，无法出场");
        }
        LocalDateTime time = input.readDateTime("请输入出场时间");
        ParkingRecord r = lot.exit(plate, time);
        saveData();
        System.out.println("┌──────────── 停车缴费小票 ────────────┐");
        System.out.println("  车牌号码：" + r.getVehicle().getPlate());
        System.out.println("  车    型：" + r.getVehicle().getTypeName());
        System.out.println("  车    位：" + r.getSpaceId());
        System.out.println("  入场时间：" + r.getEntryTime().format(ParkingRecord.FMT));
        System.out.println("  出场时间：" + r.getExitTime().format(ParkingRecord.FMT));
        System.out.println("  停车时长：" + ParkingRecord.formatDuration(r.getDurationMinutes()));
        System.out.println("  收费标准：" + r.getVehicle().getRateDescription());
        System.out.printf("  应收金额：%.2f 元%n", r.getFee());
        System.out.println("└──────────────────────────────────────┘");
    }

    /** 功能3：按车牌查询在场车辆 */
    private void queryVehicle() throws InvalidInputException, ParkingException {
        String plate = Vehicle.normalizePlate(input.readLine("请输入要查询的车牌号："));
        ParkingRecord r = lot.findActive(plate);
        if (r == null) {
            throw new ParkingException("车辆" + plate + "当前不在场内");
        }
        long minutes = r.getDurationMinutes();
        System.out.println("车辆：" + r.getVehicle() + "  车位：" + r.getSpaceId());
        System.out.println("入场时间：" + r.getEntryTime().format(ParkingRecord.FMT)
                + "  已停：" + ParkingRecord.formatDuration(minutes));
        System.out.printf("若此刻出场预计收费：%.2f 元%n", r.getVehicle().calcFee(minutes));
    }

    /** 功能4：查看全部在场车辆（按入场时间排序） */
    private void listActive() {
        List<ParkingRecord> list = lot.getActiveRecords();
        if (list.isEmpty()) {
            System.out.println("当前场内没有车辆。");
            return;
        }
        System.out.println(ParkingRecord.header());
        for (ParkingRecord r : list) {
            System.out.println(r);
        }
        System.out.print("共 " + list.size() + " 辆，其中 ");
        Map<String, Integer> byType = lot.countActiveByType();
        byType.forEach((k, v) -> System.out.print(k + " " + v + " 辆  "));
        System.out.println();
    }

    /** 功能5：查询空余车位 */
    private void queryFreeSpaces() {
        for (SpaceType t : SpaceType.values()) {
            List<ParkingSpace> free = lot.getFreeSpaces(t);
            int total = lot.countSpaces(t);
            StringBuilder ids = new StringBuilder();
            for (ParkingSpace s : free) {
                ids.append(s.getId()).append(' ');
            }
            System.out.printf("%s：共 %d 个，空闲 %d 个  %s%n", t.getName(), total, free.size(),
                    free.isEmpty() ? "（已满）" : ids.toString().trim());
        }
        int all = lot.getSpaces().size();
        if (all > 0) {
            System.out.printf("车位总使用率：%.1f%%%n", lot.getActiveCount() * 100.0 / all);
        }
    }

    /** 功能6：收入统计（指定日期） */
    private void incomeStatistics() throws InvalidInputException {
        LocalDate date = input.readDate("请输入统计日期");
        List<ParkingRecord> list = lot.getRecordsOfDay(date);
        System.out.println("===== " + date.format(ConsoleInput.DATE_FMT) + " 收入统计 =====");
        if (list.isEmpty()) {
            System.out.println("当日无出场结算记录，收入 0.00 元。");
        } else {
            System.out.println(ParkingRecord.header());
            for (ParkingRecord r : list) {
                System.out.println(r);
            }
            System.out.println("---------- 按车型汇总 ----------");
            for (Map.Entry<String, double[]> e : lot.getIncomeByType(date).entrySet()) {
                System.out.printf("%s%3d 车次  %8.2f 元%n", TextUtil.pad(e.getKey(), 12), (int) e.getValue()[0], e.getValue()[1]);
            }
            System.out.printf("当日结算 %d 车次，总收入 %.2f 元%n", list.size(), lot.getIncomeOfDay(date));
        }
        System.out.printf("历史累计收入：%.2f 元（共 %d 车次）%n", lot.getTotalIncome(), lot.getHistoryCount());
    }

    /** 功能7：按车牌关键字查询历史停车记录 */
    private void searchHistory() throws InvalidInputException {
        String k = input.readLine("请输入车牌号或车牌关键字（如 A123）：");
        if (k.isEmpty()) {
            throw new InvalidInputException("关键字不能为空");
        }
        List<ParkingRecord> list = lot.searchRecords(k);
        if (list.isEmpty()) {
            System.out.println("没有找到包含“" + k + "”的停车记录。");
            return;
        }
        System.out.println(ParkingRecord.header());
        for (ParkingRecord r : list) {
            System.out.println(r);
        }
        System.out.println("共找到 " + list.size() + " 条记录。");
    }

    /** 功能8：车位管理（查看 / 新增 / 删除） */
    private void manageSpaces() throws InvalidInputException, ParkingException {
        System.out.println("1-查看全部车位  2-新增车位  3-删除车位  0-返回");
        int op = input.readInt("请选择：", 0, 3);
        switch (op) {
            case 1 -> {
                for (ParkingSpace s : lot.getSpaces()) {
                    System.out.println("  " + s);
                }
            }
            case 2 -> {
                System.out.println("车位类型：1-小型车位  2-大型车位  3-摩托车位");
                SpaceType t = SpaceType.values()[input.readInt("请选择类型：", 1, 3) - 1];
                int n = input.readInt("请输入新增数量（1-99）：", 1, 99);
                List<String> ids = lot.addSpaces(t, n);
                saveData();
                System.out.println("【新增成功】" + t.getName() + "：" + String.join(" ", ids));
            }
            case 3 -> {
                String id = input.readLine("请输入要删除的车位编号：");
                lot.removeSpace(id);
                saveData();
                System.out.println("【删除成功】车位 " + id.toUpperCase() + " 已删除");
            }
            default -> { }
        }
    }

    /** 功能9：查看收费标准（通过多态调用各子类的收费说明） */
    private void showRates() throws InvalidInputException {
        Vehicle[] samples = {
                new Car("粤A00000"), new NewEnergyCar("粤AD00000"),
                new Truck("粤B00000"), new Motorcycle("粤C00000")
        };
        System.out.println("============ 收费标准 ============");
        System.out.println("停车 " + Vehicle.FREE_MINUTES + " 分钟内免费；不足1小时按1小时计；每24小时封顶。");
        for (Vehicle v : samples) {
            System.out.printf("%s（停%s）：%s%n", TextUtil.pad(v.getTypeName(), 10),
                    v.getRequiredSpaceType().getName(), v.getRateDescription());
        }
    }

    // ======================== 数据持久化 ========================

    /** 启动时自动加载数据，文件不存在则初始化默认停车场 */
    private void loadData() {
        try {
            lot = storage.load();
            if (lot != null) {
                System.out.println("已加载历史数据：" + storage.getPath());
                return;
            }
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("数据文件读取失败（" + e.getMessage() + "），将使用默认数据。");
        }
        lot = createDefaultLot();
        saveData();
        System.out.println("首次运行，已创建默认停车场：小型车位10个、大型车位3个、摩托车位5个。");
    }

    /**
     * 创建默认停车场。
     *
     * @return 默认停车场对象
     */
    private ParkingLot createDefaultLot() {
        ParkingLot p = new ParkingLot("阳光停车场管理系统");
        try {
            p.addSpaces(SpaceType.SMALL, 10);
            p.addSpaces(SpaceType.LARGE, 3);
            p.addSpaces(SpaceType.MOTO, 5);
        } catch (InvalidInputException e) {
            // 默认数量合法，不会发生
        }
        return p;
    }

    /** 保存数据到文件 */
    private void saveData() {
        try {
            storage.save(lot);
        } catch (IOException e) {
            System.out.println("【警告】数据保存失败：" + e.getMessage());
        }
    }
}
