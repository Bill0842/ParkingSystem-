package parking;

import java.io.Console;
import java.nio.charset.Charset;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

/**
 * 控制台输入工具类：封装 Scanner，提供带校验的整数、字符串、日期时间读取方法。
 * 输入不合法时抛出 InvalidInputException，由调用方捕获并提示。
 */
public class ConsoleInput {

    /** 日期格式 */
    public static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    /** 底层 Scanner */
    private final Scanner scanner;

    /** 创建输入工具，自动适配控制台字符集，避免中文车牌乱码 */
    public ConsoleInput() {
        Console console = System.console();
        Charset cs = (console != null) ? console.charset() : Charset.defaultCharset();
        this.scanner = new Scanner(System.in, cs);
    }

    /**
     * 读取一行文本（去除首尾空格）。
     *
     * @param prompt 提示语
     * @return 输入内容
     */
    public String readLine(String prompt) {
        System.out.print(prompt);
        String line = scanner.nextLine().trim();
        if (ECHO) {
            System.out.println(line);
        }
        return line;
    }

    /** 是否回显输入（测试时使用 -Decho=true 重定向输入，便于记录完整的交互过程） */
    private static final boolean ECHO = Boolean.getBoolean("echo");

    /**
     * 读取指定范围内的整数。
     *
     * @param prompt 提示语
     * @param min    最小值
     * @param max    最大值
     * @return 输入的整数
     * @throws InvalidInputException 非整数或超出范围时抛出
     */
    public int readInt(String prompt, int min, int max) throws InvalidInputException {
        String s = readLine(prompt);
        int v;
        try {
            v = Integer.parseInt(s);
        } catch (NumberFormatException e) {
            throw new InvalidInputException("请输入整数，而不是“" + s + "”");
        }
        if (v < min || v > max) {
            throw new InvalidInputException("输入超出范围，应在" + min + "~" + max + "之间");
        }
        return v;
    }

    /**
     * 读取日期时间，直接回车表示当前时间。格式：yyyy-MM-dd HH:mm。
     *
     * @param prompt 提示语
     * @return 日期时间
     * @throws InvalidInputException 格式错误时抛出
     */
    public LocalDateTime readDateTime(String prompt) throws InvalidInputException {
        String s = readLine(prompt + "（格式 yyyy-MM-dd HH:mm，直接回车为当前时间）：");
        if (s.isEmpty()) {
            return LocalDateTime.now().withSecond(0).withNano(0);
        }
        try {
            return LocalDateTime.parse(s, ParkingRecord.FMT);
        } catch (DateTimeParseException e) {
            throw new InvalidInputException("时间格式错误：" + s + "（示例：2026-12-03 08:30）");
        }
    }

    /**
     * 读取日期，直接回车表示今天。格式：yyyy-MM-dd。
     *
     * @param prompt 提示语
     * @return 日期
     * @throws InvalidInputException 格式错误时抛出
     */
    public LocalDate readDate(String prompt) throws InvalidInputException {
        String s = readLine(prompt + "（格式 yyyy-MM-dd，直接回车为今天）：");
        if (s.isEmpty()) {
            return LocalDate.now();
        }
        try {
            return LocalDate.parse(s, DATE_FMT);
        } catch (DateTimeParseException e) {
            throw new InvalidInputException("日期格式错误：" + s + "（示例：2026-12-03）");
        }
    }
}
