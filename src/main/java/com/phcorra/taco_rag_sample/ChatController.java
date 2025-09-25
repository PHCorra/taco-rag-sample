package com.phcorra.taco_rag_sample;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.ChatClientResponse;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.ai.chat.prompt.SystemPromptTemplate;
import org.springframework.ai.vectorstore.pgvector.PgVectorStore;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ChatController {

    private final ChatClient chatClient;
    private final PgVectorStore vectorStore;

    public ChatController(ChatClient.Builder builder, PgVectorStore vectorStore) {
        this.chatClient = builder
                .defaultSystem("You are a fitness assistant with access to taco table")
                .defaultAdvisors(QuestionAnswerAdvisor.builder(vectorStore).build(),
                        SimpleLoggerAdvisor.builder().build())
                .build();
        this.vectorStore = vectorStore;
    }

    @PostMapping("/")
    public ChatClientResponse chat() {
        return chatClient.prompt()
                .user("Me de da tabela taco todas as informações que voce tem de uma porção de azeite de oliva extra virgem, consegue me trazer tambem a energia/kcal do alimento? ")
                .call()
                .chatClientResponse();
    }

    @PostMapping("/entity")
    public TacoNutritionInfo entity() {
        return chatClient.prompt()
                .user("me traga todas as informações possiveis do azeite de oliva baseado na tabela taco e baseado em 100g de parte comestivel, se lembre de trazer a energia/kcal do alimento, e outros pontos como umidade, proteina, fibra_alimentar, magnesio.")
                .call()
                .entity(TacoNutritionInfo.class);
    }
}
