package in.sr.Vexa.CONFIGE;

import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.TextReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.pinecone.PineconeVectorStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Slf4j
public class DataInitializer {

    @Autowired
    private PineconeVectorStore vectorStore;

    private static final String NAMESPACE = "phones";

    @PostConstruct
    public void dataInit() {
        log.info("Data initializer started");

        // 1️⃣ Delete all old vectors
        try {
            SearchRequest searchRequest = SearchRequest.builder()
                    .query("")                     // empty query to fetch all
                    .topK(10000)                   // adjust if more than 10k vectors
                    .similarityThreshold(0.0)      // include everything
                    .build();

            List<Document> allDocs = vectorStore.similaritySearch(searchRequest, NAMESPACE);
            if (!allDocs.isEmpty()) {
                List<String> idsToDelete = allDocs.stream()
                        .map(Document::getId)
                        .collect(Collectors.toList());
                vectorStore.delete(idsToDelete, NAMESPACE);
                log.info("Deleted {} old vectors from namespace '{}'", idsToDelete.size(), NAMESPACE);
            } else {
                log.info("No vectors to delete in namespace '{}'", NAMESPACE);
            }
        } catch (Exception e) {
            log.warn("Failed to delete old vectors: {}", e.getMessage());
        }

        // 2️⃣ Read full text
        TextReader textReader = new TextReader(new ClassPathResource("desc.txt"));
        String fullText = textReader.get().toString();

        // 3️⃣ Split text into phone sections
        String[] phoneSections = fullText.split("\\n\\n(?=[A-Z][a-z]+ .*\\d+)");

        List<Document> documents = new ArrayList<>();

        // 4️⃣ Split each phone section into smaller chunks and assign unique IDs
        for (String section : phoneSections) {
            TokenTextSplitter splitter = new TokenTextSplitter(
                    500,   // chunkSize
                    100,   // minChunkSizeChars
                    100,   // minChunkLengthToEmbed
                    1000,  // maxNumChunks
                    true   // keepSeparator
            );

            // Wrap section into a single Document
            Document originalDoc = Document.builder()
                    .id(UUID.randomUUID().toString()) // unique ID for the original section
                    .text(section)
                    .build();

            // Split the Document into chunks
            List<Document> chunks = splitter.split(List.of(originalDoc));

            // Assign unique IDs to each chunk
            List<Document> chunksWithId = chunks.stream().map(chunk ->
                    Document.builder()
                            .id(UUID.randomUUID().toString())
                            .text(chunk.getText())
                            .metadata(chunk.getMetadata())
                            .build()
            ).collect(Collectors.toList());

            documents.addAll(chunksWithId);
        }

        log.info("Total chunks created: {}", documents.size());

        // 5️⃣ Add chunks to Pinecone
        vectorStore.add(documents, NAMESPACE);
        log.info("Phones successfully indexed into Pinecone");
    }
}
