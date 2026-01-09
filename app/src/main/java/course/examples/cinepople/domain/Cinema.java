package course.examples.cinepople.domain;

import java.util.Objects;
import com.google.gson.annotations.SerializedName;

public class Cinema {
    @SerializedName("id")
    private String id;
    @SerializedName("name")
    private String name;
    @SerializedName("address")
    private String address;
    @SerializedName("regionId")
    private String regionId;

    public Cinema() {}

    public Cinema(String id, String name, String address, String regionId) {
        this.id = id;
        this.name = name;
        this.address = address;
        this.regionId = regionId;
    }


    public String getId() { return id; }

    public String getName() { return name; }
    public String getAddress() { return address; }

    public String getRegionId() { return regionId; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Cinema cinema = (Cinema) o;
        return Objects.equals(id, cinema.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}