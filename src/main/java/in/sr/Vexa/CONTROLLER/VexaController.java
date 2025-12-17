package in.sr.Vexa.CONTROLLER;

import in.sr.Vexa.SERVICE.ChatService;
import in.sr.Vexa.SERVICE.ClassificationService;
import in.sr.Vexa.SERVICE.RagService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.ollama.OllamaEmbeddingModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class VexaController {

    private final ChatService chatService;
    private final ClassificationService classificationService;
    private final RagService ragService;



    @PostMapping("/chat")
    public ResponseEntity<?> chat(@RequestBody String message) {


        log.info("Classification service is called for message: {}", message);

        String classifyResponse = classificationService.classify(message);

        log.info("Classification service response: {}", classifyResponse);

        if (classifyResponse.contains("chat")) {
            log.info("Chat Service is called");
            return ResponseEntity.status(HttpStatus.OK).body(chatService.normalChat(message));
        }

        log.info("Rag Service is called");
        return ResponseEntity.status(HttpStatus.OK).body(ragService.ragChat(message));

    }

}