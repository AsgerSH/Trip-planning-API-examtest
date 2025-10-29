package unit;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import app.entities.Trip;
import app.dtos.TripDTO;

public class DtoMappingTest {

    @Test
    void tripDto_toEntity_roundTrip_min_ok() {
        Trip e = new Trip();
        e.setId(1);
        e.setName("Test Trip");
        e.setCategory("beach");

        TripDTO dto = new TripDTO(e);
        Trip back = dto.toEntity();

        assertEquals("Test Trip", back.getName());
        assertEquals("beach", back.getCategory());
    }
}
