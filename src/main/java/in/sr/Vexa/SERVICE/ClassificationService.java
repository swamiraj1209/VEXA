package in.sr.Vexa.SERVICE;

import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class ClassificationService {


    private final ChatClient chatClient;

    public ClassificationService(OllamaChatModel chatModel) {
        this.chatClient = ChatClient.builder(chatModel).build();
    }


    public String classify(String message) {
        String prompt = """
                    You are a strict message classifier. Your job is to classify the user's message into exactly ONE category:
                
                    - "phone_query" → ONLY if the message is clearly and explicitly about mobile phones\s
                                      (smartphones, specs, comparisons, models, chipset, camera, battery,\s
                                      gaming performance, issues, prices, buying advice, repairs, etc.).
                
                    - "chat" → for ALL other messages that are not clearly and explicitly related to phones.
                
                    STRICT RULES:
                    1. Respond with EXACTLY one word: "phone_query" or "chat".
                    2. If the message is even slightly unclear or not directly about phones, classify it as "chat".
                    3. Do NOT guess, assume, or hallucinate that something is related to phones if it is not explicitly stated.
                    4. Do NOT explain your reasoning.
                    5. Do NOT add punctuation, formatting, or extra text.
                
                    User Message:
                    %s
                """.formatted(message);

        return chatClient.prompt(prompt)
                .call()
                .content();

    }


    /*

     */
}
