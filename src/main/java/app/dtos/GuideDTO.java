package app.dtos;

import app.entities.Guide;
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
public class GuideDTO {

    private Integer id;
    private String  name;
    private String  email;
    private Integer phone;
    private Integer yearsOfExperience;


    public GuideDTO(Guide e) {
        this.id = e.getId();
        this.name = e.getName();
        this.email = e.getEmail();
        this.phone = e.getPhone();
        this.yearsOfExperience = e.getYearsOfExperience();
    }

    public Guide toEntity() {
        Guide g = new Guide();
        g.setId(this.id);
        g.setName(this.name);
        g.setEmail(this.email);
        g.setPhone(this.phone);
        g.setYearsOfExperience(this.yearsOfExperience);
        return g;
    }

    public static List<GuideDTO> toDTOList(List<Guide> guides) {
        return guides.stream().map(GuideDTO::new).toList();
    }
}
