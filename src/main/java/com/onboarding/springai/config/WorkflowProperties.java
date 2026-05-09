package com.onboarding.springai.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.ArrayList;
import java.util.List;

@ConfigurationProperties(prefix = "onboarding.workflow")
public class WorkflowProperties {

    private int recursionLimit = 30;
    private int maxRetriesPerAgent = 1;
    private List<String> phases = new ArrayList<>(List.of(
            "mapeador_de_estructura",
            "analista_de_puntos_entrada",
            "redactor_guia_bienvenida"
    ));
    private String outputFile = "resultados_agente_onboarding_desarrolladores.md";
    private String defaultRepoUrl = "https://github.com/xoseportasfer/xestor_reputacion_dixital";

    public int getRecursionLimit() {
        return recursionLimit;
    }

    public void setRecursionLimit(int recursionLimit) {
        this.recursionLimit = recursionLimit;
    }

    public int getMaxRetriesPerAgent() {
        return maxRetriesPerAgent;
    }

    public void setMaxRetriesPerAgent(int maxRetriesPerAgent) {
        this.maxRetriesPerAgent = maxRetriesPerAgent;
    }

    public List<String> getPhases() {
        return phases;
    }

    public void setPhases(List<String> phases) {
        this.phases = phases;
    }

    public String getOutputFile() {
        return outputFile;
    }

    public void setOutputFile(String outputFile) {
        this.outputFile = outputFile;
    }

    public String getDefaultRepoUrl() {
        return defaultRepoUrl;
    }

    public void setDefaultRepoUrl(String defaultRepoUrl) {
        this.defaultRepoUrl = defaultRepoUrl;
    }
}
