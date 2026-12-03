package parking;

/**
 * 文本工具类：按显示宽度对齐中英文混排文本（一个汉字占2个英文字符宽度）。
 */
public final class TextUtil {

    private TextUtil() {
    }

    /**
     * 计算字符串在控制台中的显示宽度。
     *
     * @param s 字符串
     * @return 显示宽度
     */
    public static int width(String s) {
        int w = 0;
        for (char c : s.toCharArray()) {
            w += (c > 0x2E80) ? 2 : 1;
        }
        return w;
    }

    /**
     * 右侧补空格，使字符串达到指定显示宽度（左对齐）。
     *
     * @param s     字符串
     * @param width 目标宽度
     * @return 补齐后的字符串
     */
    public static String pad(String s, int width) {
        StringBuilder sb = new StringBuilder(s);
        for (int i = width(s); i < width; i++) {
            sb.append(' ');
        }
        return sb.toString();
    }
}
