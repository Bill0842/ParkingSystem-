package parking;

/**
 * 自定义异常：停车业务错误（如车辆重复入场、车辆不在场、车位被占用等）。
 */
public class ParkingException extends Exception {

    private static final long serialVersionUID = 1L;

    /**
     * @param message 错误提示信息
     */
    public ParkingException(String message) {
        super(message);
    }
}
