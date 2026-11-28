package heroes.soap;

import jakarta.xml.ws.WebFault;

/**
 * SOAP Fault сервиса команд. В detail передаётся {@link HeroesFaultInfo}
 * с HTTP-кодом, который REST-прослойка вернёт клиенту.
 */
@WebFault(name = "HeroesFault", targetNamespace = HeroesSoapService.NAMESPACE)
public class HeroesFault extends Exception {
    private final HeroesFaultInfo faultInfo;

    public HeroesFault(String message, HeroesFaultInfo faultInfo) {
        super(message);
        this.faultInfo = faultInfo;
    }

    public HeroesFault(String message, HeroesFaultInfo faultInfo, Throwable cause) {
        super(message, cause);
        this.faultInfo = faultInfo;
    }

    public HeroesFaultInfo getFaultInfo() {
        return faultInfo;
    }

    public static HeroesFault of(int status, String message) {
        return new HeroesFault(message, new HeroesFaultInfo(status, message));
    }
}
