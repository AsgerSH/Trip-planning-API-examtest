package app.dtos;

import app.entities.Template;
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
public class TemplateDTO {

    private Integer templateId;
    private String templateName;
    private String templateType;


    public TemplateDTO(Template template) {
        this.templateId = template.getTemplateId();
        this.templateName = template.getTemplateName();
        this.templateType = template.getTemplateType();
    }

    public Template toEntity() {
        Template template = new Template();
        template.setTemplateId(this.templateId);
        template.setTemplateName(this.templateName);
        template.setTemplateType(this.templateType);

        return template;
    }

    public static List<TemplateDTO> toDTOList(List<Template> templates) {
        return templates.stream().map(TemplateDTO::new).toList();
    }
}
