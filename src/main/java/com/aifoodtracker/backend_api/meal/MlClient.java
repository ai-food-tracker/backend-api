package com.aifoodtracker.backend_api.meal;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@Component
public class MlClient {

    private final RestClient restClient;

    public MlClient(@Value("${ml.service.url}") String baseUrl) {
        this.restClient = RestClient.builder().baseUrl(baseUrl).build();
    }

    // Matches the JSON that FastAPI returns
    public record Prediction(String food, double confidence) {}
    public record PredictResponse(List<Prediction> predictions) {}

    public List<Prediction> predict(MultipartFile image) throws IOException {
        String filename = image.getOriginalFilename() == null ? "image.jpg" : image.getOriginalFilename();

        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
        body.add("file", new ByteArrayResource(image.getBytes()) {
            @Override
            public String getFilename() {
                return filename;
            }
        });

        PredictResponse response = restClient.post()
                .uri("/predict")
                .contentType(MediaType.MULTIPART_FORM_DATA)
                .body(body)
                .retrieve()
                .body(PredictResponse.class);

        return response == null ? List.of() : response.predictions();
    }
}