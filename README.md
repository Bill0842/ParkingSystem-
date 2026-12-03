# 停车场管理系统

一个基于 Java 面向对象设计的轻量级控制台停车场收费管理系统。支持多车型差异化计费、车位分区自动分配、缴费小票打印、按日营收统计及本地数据自动持久化，**无需配置数据库，开箱即用**。

---

## 📥 一键下载与使用（推荐普通用户，免编译）

如果你只想直接运行体验本系统，请直接下载打包好的绿色版压缩包：

- 👉 **[点击直接下载免编译运行版 (`ParkingSystem-v1.0.zip`)](https://github.com/Bill0842/ParkingSystem-/releases/latest/download/ParkingSystem-v1.0.zip)** *(推荐：内含 `ParkingSystem.jar` + `双击启动.bat` + 源码)*
- 📦 **[点击下载纯源码压缩包 (`main.zip`)](https://github.com/Bill0842/ParkingSystem-/archive/refs/heads/main.zip)** *(适合导入 IDEA / Eclipse 二次开发)*
- 🏷️ 历史版本列表：[前往 Releases 页面查看](https://github.com/Bill0842/ParkingSystem-/releases)

### 三步直接运行
1. 确保电脑已安装 **Java 17 或更高版本**（可在命令行输入 `java -version` 检查；若未安装可前往 [Adoptium 官网](https://adoptium.net/zh-CN/) 免费下载 LTS 版）。
2. 下载上方 `ParkingSystem-v1.0.zip` 并解压到任意文件夹。
3. **Windows 用户**直接双击文件夹内的 **`双击启动.bat`** 即可进入系统！（**macOS / Linux 用户**在终端执行 `./start.sh` 或 `java -jar ParkingSystem.jar`）。

> 💡 **数据说明**：首次启动会自动初始化 18 个默认车位（小型 10 个、大型 3 个、摩托 5 个），所有停车与营收记录自动保存在同目录的 `data/parking.dat` 中，关闭程序不会丢失；删除 `data` 文件夹即可恢复初始状态。

---

## ✨ 系统功能与收费规则

### 主要功能
1. **车辆入场登记**：自动校验车牌格式（支持普通蓝牌与 6 位新能源绿牌）、拦截重复入场，按车型自动分配对应区域的空闲车位。
2. **车辆出场结算**：自动计算停车时长与应收金额，打印格式化缴费小票，释放车位并归档历史记录。
3. **在场查询与总览**：按车牌查询车辆停放位置、已停时长与实时预估费用；按入场时间顺序列出全部在场车辆。
4. **车位动态管理**：实时查看各区域空闲车位与总使用率；支持按类型批量扩容新增车位或删除空闲车位。
5. **营收与历史统计**：按指定日期统计结算明细、分车型车次与收入汇总、历史累计总营收；支持按车牌关键字模糊搜索记录。

### 差异化计费规则（多态实现）
统一规则：**停车满 15 分钟内免费**；超过 15 分钟后不足 1 小时按 1 小时计；每满 24 小时按单日封顶价计费。

| 车型 | 对应车位区域 | 小时费率 | 24 小时封顶 | 优惠说明 |
| :--- | :---: | :---: | :---: | :--- |
| **小型汽车** (`Car`) | 小型车位（A 区） | 5.0 元/小时 | 40.0 元 | 标准费率 |
| **新能源汽车** (`NewEnergyCar`) | 小型车位（A 区） | 5.0 元/小时 | 40.0 元 | 继承小型汽车，**享 5 折优惠** |
| **货车** (`Truck`) | 大型车位（B 区） | 10.0 元/小时 | 80.0 元 | 大型车位专属 |
| **摩托车** (`Motorcycle`) | 摩托车位（M 区） | 2.0 元/小时 | 15.0 元 | 轻便车位专属 |

---

## 🛠️ 从源码编译与开发说明

如果你克隆了本仓库或下载了纯源码包：

- **Windows 一键编译运行**：直接双击根目录下的 `run.bat`。
- **IDEA / Eclipse 导入**：将 `src` 目录标记为 `Sources Root`，编码设为 `UTF-8`，直接运行 `parking.ParkingApp` 的 `main` 方法。
- **命令行手动编译运行**：
  ```bash
  javac -encoding UTF-8 -d out src/parking/*.java
  java -cp out parking.ParkingApp
  ```
- **运行内置自动化测试集**（需先清空 `data/` 目录，按 `t1` ~ `t7` 顺序执行）：
  ```bash
  java -Decho=true -cp out parking.ParkingApp < test/t1_enter.txt
  ```

---

## 📂 目录与类结构

```text
ParkingSystem/
├── src/parking/                  # 核心源代码（共 17 个类/接口/枚举）
│   ├── Chargeable.java           # 可计费接口
│   ├── Vehicle.java              # 车辆抽象基类（封装车牌校验与计费模板方法）
│   ├── Car.java                  # 小型汽车子类
│   ├── NewEnergyCar.java         # 新能源汽车子类（多层继承 + 5折重写）
│   ├── Truck.java                # 货车子类
│   ├── Motorcycle.java           # 摩托车子类
│   ├── SpaceType.java            # 车位类型枚举（小型 / 大型 / 摩托）
│   ├── ParkingSpace.java         # 车位实体类
│   ├── ParkingRecord.java        # 停车记录与结算实体类
│   ├── ParkingLot.java           # 停车场核心业务类（集合管理、进出场、统计）
│   ├── DataStorage.java          # 对象序列化持久化工具类
│   ├── ConsoleInput.java         # Scanner 控制台输入与校验封装类
│   ├── TextUtil.java             # 中英文混排表格宽度对齐工具类
│   ├── InvalidInputException.java# 自定义异常：非法输入
│   ├── ParkingException.java     # 自定义异常：停车业务规则错误
│   ├── ParkingFullException.java # 自定义异常：对应类型车位已满
│   └── ParkingApp.java           # 控制台主菜单入口类
├── test/                         # 7 组完整测试输入与标准运行输出记录
├── run.bat                       # 源码一键编译并启动脚本（Windows）
└── README.md                     # 项目说明文档
```
