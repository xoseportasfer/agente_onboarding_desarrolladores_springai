package com.onboarding.springai.state;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class AgentState {

    private final List<AgentMessage> messages = new ArrayList<>();
    private final List<String> entryPoints = new ArrayList<>();
    private final List<String> rutasApi = new ArrayList<>();
    private final Map<String, Integer> retryCountByAgent = new LinkedHashMap<>();
    private final Map<String, String> lastErrorByAgent = new LinkedHashMap<>();
    private String next;
    private String stackDetectado;
    private String arquitecturaResumen;

    public List<AgentMessage> getMessages() {
        return messages;
    }

    public void addMessage(AgentMessage message) {
        messages.add(message);
    }

    public String getNext() {
        return next;
    }

    public void setNext(String next) {
        this.next = next;
    }

    public List<String> getEntryPoints() {
        return entryPoints;
    }

    public List<String> getRutasApi() {
        return rutasApi;
    }

    public String getStackDetectado() {
        return stackDetectado;
    }

    public void setStackDetectado(String stackDetectado) {
        this.stackDetectado = stackDetectado;
    }

    public String getArquitecturaResumen() {
        return arquitecturaResumen;
    }

    public void setArquitecturaResumen(String arquitecturaResumen) {
        this.arquitecturaResumen = arquitecturaResumen;
    }

    public void registerFailure(String agentName, String errorMessage) {
        retryCountByAgent.merge(agentName, 1, Integer::sum);
        lastErrorByAgent.put(agentName, errorMessage);
    }

    public int getRetryCount(String agentName) {
        return retryCountByAgent.getOrDefault(agentName, 0);
    }

    public String getLastError(String agentName) {
        return lastErrorByAgent.get(agentName);
    }

    public Map<String, Integer> getRetryCountByAgent() {
        return retryCountByAgent;
    }
}
