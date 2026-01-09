package course.examples.cinepople.data.remote.response;

import com.google.gson.annotations.SerializedName;

public class VoucherResponseData {
    @SerializedName("isValid")
    private boolean isValid;

    @SerializedName("code")
    private String code;

    @SerializedName("discountAmount")
    private Double discountAmount;

    @SerializedName("finalPrice")
    private Double finalPrice;

    // Getters
    public boolean isValid() {
        return isValid;
    }

    public Double getDiscountAmount() {
        return discountAmount;
    }

    public Double getFinalPrice() {
        return finalPrice;
    }
}