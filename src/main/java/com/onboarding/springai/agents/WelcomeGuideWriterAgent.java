package com.onboarding.springai.agents;

import com.onboarding.springai.state.AgentMessage;
import com.onboarding.springai.state.AgentState;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Component;

@Component
public class WelcomeGuideWriterAgent extends BaseAgent {

    public WelcomeGuideWriterAgent(ChatClient.Builder chatClientBuilder) {
        super(chatClientBuilder);
    }

    @Override
    public AgentMessage execute(AgentState state, String repoUrl) {
        String prompt = """
                Eres un Mentor de Desarrolladores.
                Redacta la Guia de Bienvenida del Desarrollador con esta estructura:
                1. HOLA MUNDO: Como ejecutar el proyecto por primera vez.
                2. MAPA DEL TESORO: Que archivos debe abrir para entender la logica central.
                3. PRIMEROS PASOS: Sugiere una pequena modificacion o issue ficticio.
                4. ARQUITECTURA: Explicacion breve del flujo principal.
                Usa tono acogedor, profesional y tecnico. Recuerda que el proyecto es Python.

                Contexto previo:
                %s
                
                %s
                """.formatted(buildConversationContext(state), buildStructuredContext(state));

        String content = chatClient().prompt()
                .system("Eres especialista en onboarding para equipos de desarrollo.")
                .user(prompt)
                .call()
                .content();

        return new AgentMessage("redactor_guia_bienvenida", content);
    }
}
