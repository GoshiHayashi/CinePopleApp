package course.examples.cinepople.data.remote.request;

public class PaymentRequest {
    private String bookingId;
    private String paymentMethod;

    public PaymentRequest(String bookingId, String paymentMethod) {
        this.bookingId = bookingId;
        this.paymentMethod = paymentMethod;
    }

    // Getters
    public String getBookingId() { return bookingId; }
    public String getPaymentMethod() { return paymentMethod; }
}