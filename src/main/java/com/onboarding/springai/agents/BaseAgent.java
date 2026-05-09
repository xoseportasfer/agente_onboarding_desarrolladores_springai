package com.onboarding.springai.agents;

import com.onboarding.springai.state.AgentMessage;
import com.onboarding.springai.state.AgentState;
import org.springframework.ai.chat.client.ChatClient;

import java.util.List;

public abstract class BaseAgent {

    private final ChatClient chatClient;

    protected BaseAgent(ChatClient.Builder chatClientBuilder) {
        this.chatClient = chatClientBuilder.build();
    }

    protected String buildConversationContext(AgentState state) {
        StringBuilder sb = new StringBuilder();
        for (AgentMessage msg : state.getMessages()) {
            sb.append("[").append(msg.name()).append("]\n")
                    .append(msg.content()).append("\n\n");
        }
        return sb.toString();
    }

    protected String buildStructuredContext(AgentState state) {
        String stack = valueOrDefault(state.getStackDetectado());
        String arquitectura = valueOrDefault(state.getArquitecturaResumen());
        String entryPoints = joinListOrDefault(state.getEntryPoints());
        String rutasApi = joinListOrDefault(state.getRutasApi());

        return """
                DATOS ESTRUCTURADOS:
                - stackDetectado: %s
                - entryPoints: %s
                - rutasApi: %s
                - arquitecturaResumen: %s
                """.formatted(stack, entryPoints, rutasApi, arquitectura);
    }

    protected List<String> parseBulletLines(String value) {
        return value.lines()
                .map(String::trim)
                .filter(line -> !line.isBlank())
                .map(line -> line.replaceFirst("^[\\-\\*\\d\\.\\)\\s]+", "").trim())
                .filter(line -> !line.isBlank())
                .toList();
    }

    protected String extractSection(String text, String startToken, String fallback) {
        int start = text.indexOf(startToken);
        if (start < 0) {
            return fallback;
        }
        int sectionStart = start + startToken.length();
        int nextToken = text.indexOf("\n\n", sectionStart);
        if (nextToken < 0) {
            nextToken = text.length();
        }
        String value = text.substring(sectionStart, nextToken).trim();
        return value.isBlank() ? fallback : value;
    }

    private String joinListOrDefault(List<String> values) {
        if (values == null || values.isEmpty()) {
            return "no disponible";
        }
        return String.join("; ", values);
    }

    private String valueOrDefault(String value) {
        return value == null || value.isBlank() ? "no disponible" : value;
    }

    protected ChatClient chatClient() {
        return chatClient;
    }

    public abstract AgentMessage execute(AgentState state, String repoUrl);
}
