package parking;

/**
 * 自定义异常：非法输入（如车牌格式错误、菜单选项越界、时间格式错误等）。
 */
public class InvalidInputException extends Exception {

    private static final long serialVersionUID = 1L;

    /**
     * @param message 错误提示信息
     */
    public InvalidInputException(String message) {
        super(message);
    }
}
