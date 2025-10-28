package app.dtos;

import app.entities.Trip;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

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


    public TripDTO(Trip trip) {
        this.tripId = trip.getId();
        this.tripName = trip.getName();
        this.category = trip.getCategory();
    }

    public Trip toEntity() {
        Trip trip = new Trip();
        trip.setId(this.tripId);
        trip.setName(this.tripName);
        trip.setCategory(this.category);

        return trip;
    }

    public static List<TripDTO> toDTOList(List<Trip> trips) {
        return trips.stream().map(TripDTO::new).toList();
    }
}
