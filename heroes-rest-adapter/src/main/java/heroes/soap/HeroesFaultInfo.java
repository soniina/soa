package heroes.soap;

import heroes.dto.FieldViolationDto;
import jakarta.xml.bind.annotation.XmlType;

import java.util.ArrayList;
import java.util.List;

@XmlType(name = "HeroesFaultInfo", namespace = HeroesSoapService.NAMESPACE)
public class HeroesFaultInfo {
    private int status;
    private String message;
    private List<FieldViolationDto> violations = new ArrayList<>();

    public HeroesFaultInfo() {}

    public HeroesFaultInfo(int status, String message) {
        this.status = status;
        this.message = message;
    }

    public int getStatus() { return status; }
    public void setStatus(int status) { this.status = status; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public List<FieldViolationDto> getViolations() { return violations; }
    public void setViolations(List<FieldViolationDto> violations) { this.violations = violations; }
}
