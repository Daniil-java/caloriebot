package com.kuklin.caloriebot.services;

import com.kuklin.caloriebot.integrations.OpenAiFeignClient;
import com.kuklin.caloriebot.models.ByteArrayMultipartFile;
import com.kuklin.caloriebot.models.TranscriptionResponse;
import com.kuklin.caloriebot.openaimodels.OpenAiChatCompletionRequest;
import com.kuklin.caloriebot.openaimodels.OpenAiChatCompletionResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
@Slf4j
public class OpenAiIntegrationService {

    private final OpenAiFeignClient openAiFeignClient;
    private final String aiKey;

    public OpenAiIntegrationService(@Value("${GENERATION_TOKEN}") String aiKey, OpenAiFeignClient openAiFeignClient) {
        this.aiKey = aiKey;
        this.openAiFeignClient = openAiFeignClient;
    }

    public String fetchResponse(String content) {
        OpenAiChatCompletionRequest request =
                OpenAiChatCompletionRequest.makeDefaultRequest(content);

        return fetchResponse(request);
    }

    public String fetchPhotoResponse(String content, String imageUrl) {
        OpenAiChatCompletionRequest request =
                OpenAiChatCompletionRequest.makeDefaultImgRequest(content, imageUrl);

        return fetchResponse(request);
    }

    private String fetchResponse(OpenAiChatCompletionRequest request) {
        OpenAiChatCompletionResponse response =
                openAiFeignClient.generate("Bearer " + aiKey, request);

        return response.getChoices().get(0).getMessage().getContent();
    }

    public String fetchAudioResponse(byte[] content) {
        MultipartFile multipartFile = new ByteArrayMultipartFile(
                "file",
                "audio.ogg",
                "audio/ogg",
                content
        );

        TranscriptionResponse response = openAiFeignClient.transcribeAudio(
                "Bearer " + aiKey,
                multipartFile,
                "whisper-1"
//                "gpt-4o-transcribe"
        );

        return response.getText();
    }





}
