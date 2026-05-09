package com.onboarding.springai.agents;

import com.onboarding.springai.state.AgentMessage;
import com.onboarding.springai.state.AgentState;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class OnboardingManagerAgentTest {

    @Test
    void shouldMoveThroughConfiguredPhasesAndFinish() {
        OnboardingManagerAgent manager = new OnboardingManagerAgent();
        AgentState state = new AgentState();
        List<String> phases = List.of("a", "b", "c");

        assertThat(manager.decideNext(state, phases)).isEqualTo("a");
        state.addMessage(new AgentMessage("a", "done"));
        assertThat(manager.decideNext(state, phases)).isEqualTo("b");
        state.addMessage(new AgentMessage("b", "done"));
        assertThat(manager.decideNext(state, phases)).isEqualTo("c");
        state.addMessage(new AgentMessage("c", "done"));
        assertThat(manager.decideNext(state, phases)).isEqualTo("FINISH");
    }

    @Test
    void shouldAllowRetryUpToConfiguredLimit() {
        OnboardingManagerAgent manager = new OnboardingManagerAgent();
        AgentState state = new AgentState();
        state.registerFailure("a", "error");
        assertThat(manager.shouldRetry(state, "a", 1)).isTrue();
        state.registerFailure("a", "error");
        assertThat(manager.shouldRetry(state, "a", 1)).isFalse();
    }
}
