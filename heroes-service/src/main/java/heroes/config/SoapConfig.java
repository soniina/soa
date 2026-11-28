package heroes.config;

import heroes.soap.HeroesSoapServiceImpl;
import jakarta.xml.ws.Endpoint;
import org.apache.cxf.Bus;
import org.apache.cxf.jaxws.EndpointImpl;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SoapConfig {

    @Bean
    public Endpoint heroesEndpoint(Bus bus, HeroesSoapServiceImpl implementation) {
        EndpointImpl endpoint = new EndpointImpl(bus, implementation);
        endpoint.publish("/heroes");
        return endpoint;
    }
}
