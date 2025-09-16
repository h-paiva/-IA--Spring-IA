package pl.piomin.services.controller;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.web.bind.annotation.*;

import pl.piomin.services.model.Person;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/persons")
public class PersonController {

    private final ChatClient chatClient;

    public PersonController(ChatClient.Builder chatClientBuilder) {
        this.chatClient = chatClientBuilder.build();
    }

    @GetMapping
    public List<Person> findAll() {
        PromptTemplate pt = new PromptTemplate("""
                Generate a list with 2 random persons.
                Each object must contain an auto-incremented id field.
                The age value must be a random number between 18 and 99.
                Do not include any explanations or additional text.
                Return data in RFC8259 compliant JSON format.
                """);

        Prompt prompt = pt.create();

        return this.chatClient.prompt(prompt)
                .call()
                .entity(new ParameterizedTypeReference<>() {});
    }

    @GetMapping("/{id}")
    public Person findById(@PathVariable String id) {
        PromptTemplate pt = new PromptTemplate("""
                Generate one person object with id {id}.
                The age value must be a random number between 18 and 99.
                Return data in RFC8259 compliant JSON format.
                """);

        Prompt prompt = pt.create(Map.of("id", id));

        return this.chatClient.prompt(prompt)
                .call()
                .entity(Person.class);
    }
}
