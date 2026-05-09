package com.onboarding.springai.workflow;

import com.onboarding.springai.agents.EntryPointsAnalystAgent;
import com.onboarding.springai.agents.OnboardingManagerAgent;
import com.onboarding.springai.agents.StructureMapperAgent;
import com.onboarding.springai.agents.WelcomeGuideWriterAgent;
import com.onboarding.springai.config.WorkflowProperties;
import com.onboarding.springai.state.AgentMessage;
import com.onboarding.springai.state.AgentState;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.OffsetDateTime;
import java.util.List;

@Component
public class OnboardingWorkflowRunner implements CommandLineRunner {

    private final OnboardingManagerAgent managerAgent;
    private final StructureMapperAgent structureMapperAgent;
    private final EntryPointsAnalystAgent entryPointsAnalystAgent;
    private final WelcomeGuideWriterAgent welcomeGuideWriterAgent;
    private final WorkflowProperties workflowProperties;

    public OnboardingWorkflowRunner(OnboardingManagerAgent managerAgent,
                                    StructureMapperAgent structureMapperAgent,
                                    EntryPointsAnalystAgent entryPointsAnalystAgent,
                                    WelcomeGuideWriterAgent welcomeGuideWriterAgent,
                                    WorkflowProperties workflowProperties) {
        this.managerAgent = managerAgent;
        this.structureMapperAgent = structureMapperAgent;
        this.entryPointsAnalystAgent = entryPointsAnalystAgent;
        this.welcomeGuideWriterAgent = welcomeGuideWriterAgent;
        this.workflowProperties = workflowProperties;
    }

    @Override
    public void run(String... args) {
        String repoUrl = args.length > 0 ? args[0] : workflowProperties.getDefaultRepoUrl();
        List<String> phases = workflowProperties.getPhases();
        AgentState state = new AgentState();
        state.addMessage(new AgentMessage("usuario", "Genera una guia de onboarding completa para: " + repoUrl));

        System.out.println("--- AGENTE DE ONBOARDING PARA DESARROLLADORES ---");
        int recursionLimit = workflowProperties.getRecursionLimit();

        for (int i = 0; i < recursionLimit; i++) {
            String next = managerAgent.decideNext(state, phases);
            state.setNext(next);

            if ("FINISH".equals(next)) {
                break;
            }

            try {
                AgentMessage message = executeAgent(next, state, repoUrl);
                state.addMessage(message);
                System.out.println("\n[FASE]: " + next.toUpperCase());
                System.out.println(message.content());
                System.out.println("-".repeat(60));
            } catch (Exception ex) {
                state.registerFailure(next, ex.getMessage());
                boolean shouldRetry = managerAgent.shouldRetry(state, next, workflowProperties.getMaxRetriesPerAgent());
                if (shouldRetry) {
                    System.out.println("\n[REINTENTO]: " + next + " - intento " + state.getRetryCount(next));
                    continue;
                }
                String degradedContent = "Fase degradada por error. Continuando con contexto parcial. Error: "
                        + state.getLastError(next);
                state.addMessage(new AgentMessage(next, degradedContent));
                System.out.println("\n[DEGRADADO]: " + next + " -> " + degradedContent);
            }
        }

        persistResults(state, repoUrl);
    }

    private AgentMessage executeAgent(String agentName, AgentState state, String repoUrl) {
        return switch (agentName) {
            case "mapeador_de_estructura" -> structureMapperAgent.execute(state, repoUrl);
            case "analista_de_puntos_entrada" -> entryPointsAnalystAgent.execute(state, repoUrl);
            case "redactor_guia_bienvenida" -> welcomeGuideWriterAgent.execute(state, repoUrl);
            default -> throw new IllegalArgumentException("Agente no soportado: " + agentName);
        };
    }

    private void persistResults(AgentState state, String repoUrl) {
        StringBuilder report = new StringBuilder();
        report.append("# Resultados de onboarding\n\n");
        report.append("- Fecha: ").append(OffsetDateTime.now()).append("\n");
        report.append("- Repositorio analizado: ").append(repoUrl).append("\n\n");
        report.append("## Estado estructurado\n\n");
        report.append("- stackDetectado: ").append(valueOrDefault(state.getStackDetectado())).append("\n");
        report.append("- entryPoints: ").append(state.getEntryPoints().isEmpty() ? "no disponible" : String.join("; ", state.getEntryPoints())).append("\n");
        report.append("- rutasApi: ").append(state.getRutasApi().isEmpty() ? "no disponible" : String.join("; ", state.getRutasApi())).append("\n");
        report.append("- arquitecturaResumen: ").append(valueOrDefault(state.getArquitecturaResumen())).append("\n\n");
        report.append("## Fases\n\n");
        for (AgentMessage message : state.getMessages()) {
            if ("usuario".equals(message.name())) {
                continue;
            }
            report.append("### ").append(message.name()).append("\n\n");
            report.append(message.content()).append("\n\n");
        }

        Path outputPath = Path.of(workflowProperties.getOutputFile());
        try {
            Files.writeString(outputPath, report.toString(), StandardCharsets.UTF_8);
            System.out.println("\n[OUTPUT]: resultados guardados en " + outputPath.toAbsolutePath());
        } catch (IOException ex) {
            System.out.println("\n[WARN]: no se pudo guardar el reporte en archivo: " + ex.getMessage());
        }
    }

    private String valueOrDefault(String value) {
        return value == null || value.isBlank() ? "no disponible" : value;
    }
}
