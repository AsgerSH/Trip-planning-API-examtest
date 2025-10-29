package app.dtos;

import app.entities.Trip;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.time.OffsetDateTime;
import java.util.List;

@NoArgsConstructor
@Getter
@Setter
@ToString
@JsonIgnoreProperties(ignoreUnknown = true)
public class TripDTO {

    private Integer tripId;
    private String tripName;
    private String category;
    private Double latitude;
    private Double longitude;
    private OffsetDateTime startTime;
    private OffsetDateTime endTime;
    private Double price;


    public TripDTO(Trip trip) {
        this.tripId = trip.getId();
        this.tripName = trip.getName();
        this.category = trip.getCategory();
        this.latitude = trip.getLatitude();
        this.longitude = trip.getLongitude();
        this.startTime = trip.getStartTime();
        this.endTime = trip.getEndTime();
        this.price = trip.getPrice();
    }

    public Trip toEntity() {
        Trip trip = new Trip();
        trip.setId(this.tripId);
        trip.setName(this.tripName);
        trip.setCategory(this.category);
        trip.setLatitude(this.latitude);
        trip.setLongitude(this.longitude);
        trip.setStartTime(this.startTime);
        trip.setEndTime(this.endTime);
        trip.setPrice(this.price);

        return trip;
    }

    public static List<TripDTO> toDTOList(List<Trip> trips) {
        return trips.stream().map(TripDTO::new).toList();
    }
}
