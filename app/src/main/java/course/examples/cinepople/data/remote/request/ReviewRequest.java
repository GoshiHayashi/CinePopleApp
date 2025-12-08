package course.examples.cinepople.data.remote.request;

import com.google.gson.annotations.SerializedName;

public class ReviewRequest {

    @SerializedName("movieId")
    private String movieId;

    @SerializedName("rating")
    private int rating; // 🟢 SỬA: Đổi từ float sang int

    @SerializedName("comment")
    private String comment;

    public ReviewRequest(String movieId, int rating, String comment) {
        this.movieId = movieId;
        this.rating = Math.round(rating);
        this.comment = comment;
    }

    public int getRating() {
        return rating;
    }
}