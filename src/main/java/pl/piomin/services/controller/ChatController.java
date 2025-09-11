package pl.piomin.services.controller;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class ChatController {

    private final ChatClient chatClient;

    public ChatController(ChatClient.Builder chatClientBuilder) {
        this.chatClient = chatClientBuilder
                .defaultAdvisors(new SimpleLoggerAdvisor())
                .build();
    }

    @GetMapping("/chat")
    public ChatResponseDto chat(@RequestParam String input) {
        PromptTemplate pt = new PromptTemplate("""
                Interpret the message below, which is written in Brazilian Portuguese, and respond as objectively as possible.
                {input}
                Do not include any explanations or additional text.
                Return data in RFC8259 compliant JSON format.
                """);

        Prompt prompt = pt.create(Map.of("input", input));

        // Extrai o texto puro
        String modelResponse = chatClient.prompt(prompt)
                .call()
                .entity(String.class);

        // Retorna como JSON
        return new ChatResponseDto(modelResponse);
    }

    // DTO para serializar a resposta
    public static class ChatResponseDto {
        private final String response;

        public ChatResponseDto(String response) {
            this.response = response;
        }

        public String getResponse() {
            return response;
        }
    }
}
