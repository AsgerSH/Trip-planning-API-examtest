package unit;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import app.entities.Guide;
import app.dtos.GuideDTO;

public class GuideDtoMappingTest {

    @Test
    void guideDto_toEntity_roundTrip_ok() {
        Guide e = new Guide();
        e.setId(1);
        e.setName("Alice");
        e.setEmail("alice@example.com");
        e.setPhone(12345678);
        e.setYearsOfExperience(5);

        GuideDTO dto = new GuideDTO(e);
        Guide back = dto.toEntity();

        assertEquals("Alice", back.getName());
        assertEquals("alice@example.com", back.getEmail());
        assertEquals(12345678, back.getPhone());
        assertEquals(5, back.getYearsOfExperience());
    }
}
