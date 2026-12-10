package run.var.teamcity.cloud.docker.test;

import jetbrains.buildServer.clouds.CloudClientParameters;
import jetbrains.buildServer.clouds.CloudImageParameters;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Map-backed {@link CloudClientParameters} for testing.
 */
public class TestCloudClientParameters extends CloudClientParameters {

    private final Map<String, String> parameters = new HashMap<>();
    private final List<CloudImageParameters> cloudImages = new ArrayList<>();

    public TestCloudClientParameters setParameter(@Nonnull String name, @Nullable String value) {
        parameters.put(name, value);
        return this;
    }

    public TestCloudClientParameters setCloudImages(@Nonnull Collection<? extends CloudImageParameters> images) {
        cloudImages.clear();
        cloudImages.addAll(images);
        return this;
    }

    @Override
    public String getParameter(String name) {
        return parameters.get(name);
    }

    @Override
    public Collection<String> listParameterNames() {
        return Collections.unmodifiableSet(parameters.keySet());
    }

    @Override
    public Collection<CloudImageParameters> getCloudImages() {
        return Collections.unmodifiableList(cloudImages);
    }

    @Override
    public Map<String, String> getParameters() {
        return Collections.unmodifiableMap(parameters);
    }

    @Override
    public String getProfileId() {
        return "TEST";
    }

    @Override
    public String getProfileDescription() {
        return "Test profile";
    }
}
