package com.onboarding.springai.agents;

import com.onboarding.springai.state.AgentMessage;
import com.onboarding.springai.state.AgentState;
import com.onboarding.springai.tools.RepoExplorationTool;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Component;

@Component
public class StructureMapperAgent extends BaseAgent {

    private final RepoExplorationTool repoExplorationTool;

    public StructureMapperAgent(ChatClient.Builder chatClientBuilder, RepoExplorationTool repoExplorationTool) {
        super(chatClientBuilder);
        this.repoExplorationTool = repoExplorationTool;
    }

    @Override
    public AgentMessage execute(AgentState state, String repoUrl) {
        String prompt = """
                Eres un Arquitecto de Onboarding.
                Tu funcion es llamar a la herramienta clone_and_explore_repo con el repoUrl proporcionado.
                Analiza la estructura de carpetas y archivos.
                Identifica si es un proyecto de LangGraph, FastAPI, Flask o un script puro.
                Resume el stack tecnologico principal.
                Devuelve SIEMPRE en este formato:

                STACK_DETECTADO:
                <stack principal>

                ARQUITECTURA_RESUMEN:
                <flujo principal y componentes>

                DETALLE:
                <detalle tecnico breve>

                repoUrl: %s
                """.formatted(repoUrl);

        String content = chatClient().prompt()
                .system("Eres experto en onboarding tecnico de proyectos Python.")
                .user(prompt)
                .tools(repoExplorationTool)
                .call()
                .content();

        state.setStackDetectado(extractSection(content, "STACK_DETECTADO:", "Stack no identificado"));
        state.setArquitecturaResumen(extractSection(content, "ARQUITECTURA_RESUMEN:", state.getArquitecturaResumen()));
        return new AgentMessage("mapeador_de_estructura", content);
    }
}
