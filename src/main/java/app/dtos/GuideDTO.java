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

    private Integer templateId;
    private String templateName;
    private String templateType;


    public GuideDTO(Guide guide) {
        this.templateId = guide.getId();
        this.templateName = guide.getName();
        this.templateType = guide.getEmail();
    }

    public Guide toEntity() {
        Guide guide = new Guide();
        guide.setId(this.templateId);
        guide.setName(this.templateName);
        guide.setEmail(this.templateType);

        return guide;
    }

    public static List<GuideDTO> toDTOList(List<Guide> guides) {
        return guides.stream().map(GuideDTO::new).toList();
    }
}
