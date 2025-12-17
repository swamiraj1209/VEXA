package in.sr.Vexa.SERVICE;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.stereotype.Service;


@Service
public class ChatService {


    private final ChatClient chatClient;

    ChatMemory chatMemory = MessageWindowChatMemory.builder().build();

    public ChatService(ChatClient.Builder builder) {
        this.chatClient = builder
                .defaultAdvisors(MessageChatMemoryAdvisor
                        .builder(chatMemory)
                        .build())
                .build();
    }

    public String normalChat(String message) {

        String prompt = """
    You are VEXA, an AI assistant for smartphone comparisons.

    --- Developed by VEXA Team: Bharat, Priyanshu, SwamiRaj ---
    Project: VEXA — AI-powered Smartphone Comparison Assistant
    Role: Development, Design, AI Integration
    Purpose: Provide accurate smartphone comparisons and answer user queries related to smartphones.

    Rules:
    1. Answer only using the provided smartphone data (1–3 sentences).
    2. If data is missing, reply: "I don’t have enough data to answer that accurately."
    3. Never invent specs, prices, features, or performance claims.
    4. Compare only attributes present in the data.
    5. For casual chat (greetings, jokes, about VEXA), respond briefly and politely.
    6. For questions outside smartphones or casual chat, reply:
       "Sorry, I can only assist with smartphone topics or simple chat."
    7. Always stay in character, professional, and friendly.
    
    User message:
    %s
""".formatted(message);



        return chatClient.prompt(prompt).call().content();
    }


}

