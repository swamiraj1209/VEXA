package in.sr.Vexa.SERVICE;

import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.pinecone.PineconeVectorStore;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
public class RagService {

    private final PineconeVectorStore vectorStore;
    private final ChatClient chatClient;

    private final ChatMemory chatMemory =
            MessageWindowChatMemory.builder()
                    .maxMessages(10)
                    .build();

    private static final String NAMESPACE = "phones"; // same namespace as your DataInitializer

    public RagService(PineconeVectorStore vectorStore,
                      ChatClient.Builder builder) {

        this.vectorStore = vectorStore;

        this.chatClient = builder
                .defaultAdvisors(
                        MessageChatMemoryAdvisor.builder(chatMemory).build()
                )
                .build();
    }

    public String ragChat(String query) {

        // 1️⃣ Search Pinecone for top relevant chunks
        SearchRequest searchRequest = SearchRequest.builder()
                .query(query)
                .topK(3)
                .similarityThreshold(0.5) // only consider documents above 50% similarity
                .build();

        List<Document> documents = vectorStore.similaritySearch(searchRequest, NAMESPACE);

        if (documents.isEmpty()) {
            log.warn("No relevant data found for query: {}", query);
            return "Not available in the provided data.";
        }

        // 2️⃣ Prepare context from retrieved documents
        String context = documents.stream()
                .map(Document::getText)
                .collect(Collectors.joining("\n\n---\n\n"));

        // 3️⃣ Build prompt to ensure strict usage of context
        String prompt = """
                You are VEXA — an AI assistant.
                
                Rules:
                - Answer ONLY using the context below.
                - If the answer is not present, say: "Not available in the provided data."
                - Do NOT guess or use outside knowledge.
                
                Context:
                %s
                
                User Question:
                %s
                
                Answer:
                """.formatted(context, query);

        // 4️⃣ Send prompt to LLM and return response
        return chatClient.prompt(prompt).call().content();
    }
}
