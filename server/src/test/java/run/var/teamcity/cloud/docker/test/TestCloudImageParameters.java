package run.var.teamcity.cloud.docker.test;

import jetbrains.buildServer.clouds.CloudImageParameters;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * Map-backed {@link CloudImageParameters} for testing.
 * <p>
 * Mimics the behavior of the formerly concrete TeamCity implementation: the image id is read from the
 * {@link CloudImageParameters#SOURCE_ID_FIELD} parameter, and the agent pool id from the
 * {@link CloudImageParameters#AGENT_POOL_ID_FIELD} parameter.
 * </p>
 */
public class TestCloudImageParameters extends CloudImageParameters {

    private final Map<String, String> parameters = new HashMap<>();

    public TestCloudImageParameters setParameter(@Nonnull String name, @Nullable String value) {
        parameters.put(name, value);
        return this;
    }

    @Override
    public String getId() {
        return parameters.get(SOURCE_ID_FIELD);
    }

    @Override
    public Integer getAgentPoolId() {
        String agentPoolId = parameters.get(AGENT_POOL_ID_FIELD);
        return agentPoolId == null ? null : Integer.valueOf(agentPoolId);
    }

    @Override
    public String getProfileId() {
        return "TEST";
    }

    @Override
    public String getParameter(String name) {
        return parameters.get(name);
    }

    @Override
    public Set<String> getParameterNames() {
        return Collections.unmodifiableSet(parameters.keySet());
    }

    @Override
    public Map<String, String> getParameters() {
        return Collections.unmodifiableMap(parameters);
    }

    @Override
    public String getInternalId() {
        return getId();
    }

    @Override
    public String getProjectId() {
        return "TEST_PROJECT";
    }
}
