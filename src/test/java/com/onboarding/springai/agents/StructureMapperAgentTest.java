package com.onboarding.springai.agents;

import com.onboarding.springai.state.AgentMessage;
import com.onboarding.springai.state.AgentState;
import com.onboarding.springai.tools.RepoExplorationTool;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.client.ChatClient;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class StructureMapperAgentTest {

    @Test
    void shouldInvokeChatClientAndPopulateStructuredFields() {
        ChatClient.Builder builder = mock(ChatClient.Builder.class);
        ChatClient chatClient = mock(ChatClient.class, RETURNS_DEEP_STUBS);
        RepoExplorationTool repoExplorationTool = mock(RepoExplorationTool.class);
        when(builder.build()).thenReturn(chatClient);
        when(chatClient.prompt().system(anyString()).user(anyString()).tools(repoExplorationTool).call().content())
                .thenReturn("STACK_DETECTADO:\nLangGraph + FastAPI\n\nARQUITECTURA_RESUMEN:\nFlujo principal");

        StructureMapperAgent agent = new StructureMapperAgent(builder, repoExplorationTool);
        AgentState state = new AgentState();

        AgentMessage result = agent.execute(state, "https://example.com/repo.git");

        assertThat(result.name()).isEqualTo("mapeador_de_estructura");
        assertThat(state.getStackDetectado()).contains("LangGraph");
        assertThat(state.getArquitecturaResumen()).contains("Flujo principal");
    }
}
