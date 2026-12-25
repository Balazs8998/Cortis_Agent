package dev.rehm.lingua.llm.openai;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

import java.time.Duration;

@Configuration
public class OpenAiConfig {

     @Value("${OPENAI_API_KEY}")
     private String OPENAI_API_KEY;

    @Bean
    public RestClient openAiRestClient(){

        SimpleClientHttpRequestFactory simpleClientHttpRequestFactory = new SimpleClientHttpRequestFactory();

        simpleClientHttpRequestFactory.setConnectTimeout(Duration.ofSeconds(10));
        simpleClientHttpRequestFactory.setReadTimeout(Duration.ofMinutes(2));

        return RestClient.builder()
                .baseUrl("https://api.openai.com/v1")
                .requestFactory(simpleClientHttpRequestFactory)
                .defaultHeaders(h -> h.setBearerAuth(OPENAI_API_KEY))
                .build();
    }

}
