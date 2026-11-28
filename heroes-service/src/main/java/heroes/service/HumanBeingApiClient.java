package heroes.service;

import heroes.dto.HumanBeingDto;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.time.Duration;

@Service
public class HumanBeingApiClient {
    private final String baseUrl;
    private final RestTemplate restTemplate;

    public HumanBeingApiClient(RestTemplateBuilder builder,
                               @Value("${human-being-service.url}") String baseUrl) {
        this.baseUrl = baseUrl;
        this.restTemplate = builder
                .setConnectTimeout(Duration.ofSeconds(5))
                .setReadTimeout(Duration.ofSeconds(15))
                .build();
    }

    public HumanBeingDto getHeroById(Long id) {
        try {
            return restTemplate.getForObject(baseUrl + "/" + id, HumanBeingDto.class);
        } catch (HttpClientErrorException.NotFound e) {
            return null;
        } catch (RestClientException e) {
            throw new HumanBeingServiceException(e.getMessage(), e);
        }
    }

    public HumanBeingDto updateHero(Long id, HumanBeingDto hero) {
        try {
            return restTemplate.exchange(baseUrl + "/" + id, HttpMethod.PUT,
                    new HttpEntity<>(hero), HumanBeingDto.class).getBody();
        } catch (RestClientException e) {
            throw new HumanBeingServiceException(e.getMessage(), e);
        }
    }
}
