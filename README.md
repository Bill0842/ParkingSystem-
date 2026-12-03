# 停车场管理系统（Java 程序设计期末课程设计 · 第 10 题）

## 运行方式
- **Windows 双击 `run.bat`**：自动编译并运行（需要 JDK 17 及以上）。
- **IDEA / Eclipse**：把 `src` 设为源码目录，运行 `parking.ParkingApp` 的 `main` 方法；文件编码设为 UTF-8。
- **命令行**：
  ```
  javac -encoding UTF-8 -d out src\parking\*.java
  java -cp out parking.ParkingApp
  ```

数据保存在运行目录下的 `data/parking.dat`（对象序列化）。第一次运行时会自动创建默认停车场；删除该文件即可恢复初始状态。

## 目录结构
```
src/parking/      源代码（共 17 个类、接口或枚举）
test/             测试输入（tX.txt）及对应的运行输出（tX.out.txt）
tools/            报告配图生成脚本
report/           设计报告（Word）及配图
run.bat           一键编译运行
```

## 复现测试
```
java -Decho=true -cp out parking.ParkingApp < test\t1_enter.txt
```
测试需要从空数据开始，按 t1 到 t7 的顺序依次运行。
