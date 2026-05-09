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

class WelcomeGuideWriterAgentTest {

    @Test
    void shouldGenerateWelcomeGuideUsingChatClient() {
        ChatClient.Builder builder = mock(ChatClient.Builder.class);
        ChatClient chatClient = mock(ChatClient.class, RETURNS_DEEP_STUBS);
        when(builder.build()).thenReturn(chatClient);
        when(chatClient.prompt().system(anyString()).user(anyString()).call().content())
                .thenReturn("1. HOLA MUNDO\n2. MAPA DEL TESORO\n3. PRIMEROS PASOS\n4. ARQUITECTURA");

        WelcomeGuideWriterAgent agent = new WelcomeGuideWriterAgent(builder);
        AgentState state = new AgentState();
        state.addMessage(new AgentMessage("analista_de_puntos_entrada", "analisis previo"));
        state.setStackDetectado("FastAPI");
        state.getEntryPoints().add("main.py");

        AgentMessage result = agent.execute(state, "https://example.com/repo.git");

        assertThat(result.name()).isEqualTo("redactor_guia_bienvenida");
        assertThat(result.content()).contains("HOLA MUNDO");
    }
}
