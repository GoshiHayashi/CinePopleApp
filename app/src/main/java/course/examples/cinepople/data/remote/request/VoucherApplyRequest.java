package course.examples.cinepople.data.remote.request;

public class VoucherApplyRequest {
    private String code;
    private double orderTotal;

    public VoucherApplyRequest(String code, double orderTotal) {
        this.code = code;
        this.orderTotal = orderTotal;
    }

    public String getCode() {
        return code;
    }

    public double getOrderTotal() {
        return orderTotal;
    }
}