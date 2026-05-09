package com.onboarding.springai.agents;

import com.onboarding.springai.state.AgentMessage;
import com.onboarding.springai.state.AgentState;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.client.ChatClient;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class EntryPointsAnalystAgentTest {

    @Test
    void shouldExtractEntryPointsAndApiRoutes() {
        ChatClient.Builder builder = mock(ChatClient.Builder.class);
        ChatClient chatClient = mock(ChatClient.class, RETURNS_DEEP_STUBS);
        when(builder.build()).thenReturn(chatClient);
        when(chatClient.prompt().system(anyString()).user(anyString()).call().content())
                .thenReturn("""
                        ENTRY_POINTS:
                        - main.py
                        - app.py

                        RUTAS_API:
                        - /health

                        ARQUITECTURA_RESUMEN:
                        Flujo request -> handler
                        """);

        EntryPointsAnalystAgent agent = new EntryPointsAnalystAgent(builder);
        AgentState state = new AgentState();
        state.addMessage(new AgentMessage("mapeador_de_estructura", "contexto"));

        AgentMessage result = agent.execute(state, "https://example.com/repo.git");

        assertThat(result.name()).isEqualTo("analista_de_puntos_entrada");
        assertThat(state.getEntryPoints()).contains("main.py", "app.py");
        assertThat(state.getRutasApi()).contains("/health");
        assertThat(state.getArquitecturaResumen()).contains("handler");
    }
}
