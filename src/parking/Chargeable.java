package parking;

/**
 * 可计费接口：凡是需要按停车时长计费的对象都实现该接口。
 */
public interface Chargeable {

    /**
     * 根据停车时长计算停车费用。
     *
     * @param minutes 停车时长（分钟）
     * @return 应收费用（元）
     */
    double calcFee(long minutes);

    /**
     * 返回收费标准的文字说明。
     *
     * @return 收费标准描述
     */
    String getRateDescription();
}
