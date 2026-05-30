package com.matheussys.budget.web;

import com.matheussys.budget.service.AssistantService;
import com.matheussys.budget.service.SpeechService;
import com.matheussys.budget.service.TranscriptionService;
import com.matheussys.budget.web.dto.ChatRequest;
import com.matheussys.budget.web.dto.ChatResponse;
import com.matheussys.budget.web.dto.TranscriptionResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/assistant")
public class AssistantController {

    private final AssistantService assistantService;
    private final TranscriptionService transcriptionService;
    private final SpeechService speechService;

    public AssistantController(AssistantService assistantService,
                               TranscriptionService transcriptionService,
                               SpeechService speechService) {
        this.assistantService = assistantService;
        this.transcriptionService = transcriptionService;
        this.speechService = speechService;
    }

    @PostMapping("/chat")
    public ChatResponse chat(@Valid @RequestBody ChatRequest request) {
        String reply = assistantService.chat(request.conversationId(), request.message());
        return new ChatResponse(request.conversationId(), reply);
    }

    @PostMapping(value = "/transcribe", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public TranscriptionResponse transcribe(@RequestParam("file") MultipartFile file) {
        String text = transcriptionService.transcribe(file.getResource());
        return new TranscriptionResponse(text);
    }

    @PostMapping(value = "/voice-chat", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ChatResponse voiceChat(@RequestParam("file") MultipartFile file,
                                  @RequestParam(value = "conversationId", required = false) String conversationId) {
        String text = transcriptionService.transcribe(file.getResource());
        String reply = assistantService.chat(conversationId, text);
        return new ChatResponse(conversationId, reply);
    }

    @PostMapping("/speech")
    public ResponseEntity<byte[]> speech(@RequestBody String text) {
        byte[] audio = speechService.synthesize(text);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"speech.mp3\"")
                .contentType(MediaType.parseMediaType("audio/mpeg"))
                .body(audio);
    }
}
