package com.onboarding.springai.agents;

import com.onboarding.springai.state.AgentMessage;
import com.onboarding.springai.state.AgentState;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Component;

@Component
public class EntryPointsAnalystAgent extends BaseAgent {

    public EntryPointsAnalystAgent(ChatClient.Builder chatClientBuilder) {
        super(chatClientBuilder);
    }

    @Override
    public AgentMessage execute(AgentState state, String repoUrl) {
        String prompt = """
                Eres un Analista Tecnico.
                Tu tarea es encontrar los entry points del codigo.
                Busca donde se inicia la ejecucion (por ejemplo: app.run(), workflow.compile(), if __name__ == "__main__").
                Identifica rutas de API (si las hay) o nodos principales del grafo de agentes.
                Explica como fluye la informacion a grandes rasgos.
                Devuelve SIEMPRE en este formato:

                ENTRY_POINTS:
                - <item>

                RUTAS_API:
                - <item o "sin rutas api detectadas">

                ARQUITECTURA_RESUMEN:
                <resumen de flujo>

                Contexto previo:
                %s
                
                %s
                """.formatted(buildConversationContext(state), buildStructuredContext(state));

        String content = chatClient().prompt()
                .system("Analiza proyectos Python y resume flujo tecnico.")
                .user(prompt)
                .call()
                .content();

        state.getEntryPoints().clear();
        state.getEntryPoints().addAll(parseBulletLines(extractSection(content, "ENTRY_POINTS:", "")));
        state.getRutasApi().clear();
        state.getRutasApi().addAll(parseBulletLines(extractSection(content, "RUTAS_API:", "")));
        state.setArquitecturaResumen(extractSection(content, "ARQUITECTURA_RESUMEN:", state.getArquitecturaResumen()));
        return new AgentMessage("analista_de_puntos_entrada", content);
    }
}
