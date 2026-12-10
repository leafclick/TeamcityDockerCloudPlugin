package run.var.teamcity.cloud.docker.test;

import jetbrains.buildServer.BuildAgent;
import jetbrains.buildServer.LicenseNotGrantedException;
import jetbrains.buildServer.agentServer.AgentBuild;
import jetbrains.buildServer.agentServer.AgentBuildResult;
import jetbrains.buildServer.serverSide.AgentDescription;
import jetbrains.buildServer.serverSide.BuildAgentEx;
import jetbrains.buildServer.serverSide.BuildAgentInit;
import jetbrains.buildServer.serverSide.RunType;
import jetbrains.buildServer.serverSide.SBuildType;
import jetbrains.buildServer.serverSide.SFinishedBuild;
import jetbrains.buildServer.serverSide.SRunningBuild;
import jetbrains.buildServer.serverSide.agentPools.AgentPool;
import jetbrains.buildServer.serverSide.agentTypes.SAgentType;
import jetbrains.buildServer.serverSide.comments.Comment;
import jetbrains.buildServer.users.SUser;
import jetbrains.buildServer.users.User;
import jetbrains.buildServer.util.Action;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * {@link AgentDescription} for testing.
 */
public class TestSBuildAgent implements BuildAgentEx, BuildAgentInit {

    private String name = "";
    private boolean removable = true;
    private boolean enabled = true;
    private String hostAddress = null;

    private final Map<String, String> availableParameters = new ConcurrentHashMap<>();
    private final Map<String, String> configurationParameters = new ConcurrentHashMap<>();

    @Nonnull
    @Override
    public List<RunType> getAvailableRunTypes() {
        return Collections.emptyList();
    }

    @Nonnull
    @Override
    public List<String> getAvailableVcsPlugins() {
        return Collections.emptyList();
    }

    @Nonnull
    @Override
    public String getOperatingSystemName() {
        return "Linux";
    }

    @Override
    public int getCpuBenchmarkIndex() {
        return 1;
    }

    @Override
    public int getAgentPoolId() {
        return 0;
    }

    @Nonnull
    @Override
    public Map<String, String> getAvailableParameters() {
        return Collections.unmodifiableMap(availableParameters);
    }

    @Nonnull
    @Override
    @SuppressWarnings("deprecation")
    public Map<String, String> getDefinedParameters() {
        return Collections.emptyMap();
    }

    @Nonnull
    @Override
    public Map<String, String> getConfigurationParameters() {
        return configurationParameters;
    }

    @Nonnull
    @Override
    public Map<String, String> getBuildParameters() {
        return Collections.emptyMap();
    }

    @Override
    public boolean isCaseInsensitiveEnvironment() {
        throw new UnsupportedOperationException("Not a real agent.");
    }

    public TestSBuildAgent environmentVariable(String key, String value) {
        availableParameters.put("env." + key, value);
        return this;
    }

    @Override
    public int getAgentTypeId() {
        throw new UnsupportedOperationException("Not a real agent.");
    }

    @Nonnull
    @Override
    public String getVersion() {
        throw new UnsupportedOperationException("Not a real agent.");
    }

    @Nonnull
    @Override
    public String getPluginsSignature() {
        throw new UnsupportedOperationException("Not a real agent.");
    }

    @Override
    public boolean isOutdated() {
        throw new UnsupportedOperationException("Not a real agent.");
    }

    @Override
    public boolean isPluginsOutdated() {
        throw new UnsupportedOperationException("Not a real agent.");
    }

    @Nullable
    @Override
    public SRunningBuild getRunningBuild() {
        throw new UnsupportedOperationException("Not a real agent.");
    }

    @Nonnull
    @Override
    public String getAuthorizationToken() {
        throw new UnsupportedOperationException("Not a real agent.");
    }

    @Override
    public String getHostName() {
        throw new UnsupportedOperationException("Not a real agent.");
    }

    @Override
    public String getHostAddress() {
        return hostAddress;
    }

    @Override
    public int getPort() {
        throw new UnsupportedOperationException("Not a real agent.");
    }

    @Nonnull
    @Override
    public String getCommunicationProtocolDescription() {
        throw new UnsupportedOperationException("Not a real agent.");
    }

    @Nonnull
    @Override
    public String getCommunicationProtocolType() {
        throw new UnsupportedOperationException("Not a real agent.");
    }

    @Override
    public boolean ping() {
        throw new UnsupportedOperationException("Not a real agent.");
    }

    @Override
    public int getId() {
        throw new UnsupportedOperationException("Not a real agent.");
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public boolean isUpgrading() {
        throw new UnsupportedOperationException("Not a real agent.");
    }

    @Override
    public boolean isEnabled() {
        throw new UnsupportedOperationException("Not a real agent.");
    }

    @Override
    public boolean isAuthorized() {
        throw new UnsupportedOperationException("Not a real agent.");
    }

    @Nonnull
    @Override
    public Comment getStatusComment() {
        throw new UnsupportedOperationException("Not a real agent.");
    }

    @Nonnull
    @Override
    public Comment getAuthorizeComment() {
        throw new UnsupportedOperationException("Not a real agent.");
    }

    @Override
    public boolean isRegistered() {
        throw new UnsupportedOperationException("Not a real agent.");
    }

    @Nullable
    @Override
    public String getUnregistrationComment() {
        throw new UnsupportedOperationException("Not a real agent.");
    }

    @Nonnull
    @Override
    public Date getRegistrationTimestamp() {
        throw new UnsupportedOperationException("Not a real agent.");
    }

    @Override
    public Date getLastCommunicationTimestamp() {
        throw new UnsupportedOperationException("Not a real agent.");
    }

    @Override
    public void setEnabled(boolean enabled, @Nullable SUser user, @Nonnull String reason) {
        this.enabled = enabled;
    }

    @Override
    public void setEnabled(boolean enabled, @Nullable SUser user, @Nonnull String reason, long statusRestoringTimestamp) {
        this.enabled = enabled;
    }

    @Override
    public void setAuthorized(boolean authorized, @Nullable SUser user, @Nonnull String reason) throws LicenseNotGrantedException {
        throw new UnsupportedOperationException("Not a real agent.");
    }

    @Override
    public void releaseSources() {
        throw new UnsupportedOperationException("Not a real agent.");
    }

    @Override
    public void releaseSources(@Nonnull SBuildType buildType) {
        throw new UnsupportedOperationException("Not a real agent.");
    }

    @Nonnull
    @Override
    public List<SBuildType> getBuildConfigurationsBuilt() {
        throw new UnsupportedOperationException("Not a real agent.");
    }

    @Nullable
    @Override
    public Boolean getAgentStatusToRestore() {
        throw new UnsupportedOperationException("Not a real agent.");
    }

    @Nullable
    @Override
    public Date getAgentStatusRestoringTimestamp() {
        throw new UnsupportedOperationException("Not a real agent.");
    }

    @Override
    public long getIdleTime() {
        throw new UnsupportedOperationException("Not a real agent.");
    }

    @Nonnull
    @Override
    public String describe(boolean verbose) {
        throw new UnsupportedOperationException("Not a real agent.");
    }

    @Override
    public int compareTo(@Nonnull BuildAgent o) {
        throw new UnsupportedOperationException("Not a real agent.");
    }

    @Nonnull
    @Override
    public List<SFinishedBuild> getBuildHistory(@Nullable User user, boolean includeCanceled) {
        throw new UnsupportedOperationException("Not a real agent.");
    }

    @Override
    public boolean restoreAgent() {
        throw new UnsupportedOperationException("Not a real agent.");
    }

    @Override
    public void setId(int i) {
        throw new UnsupportedOperationException("Not a real agent.");
    }

    @Override
    public void setAgentTypeId(int i) {
        throw new UnsupportedOperationException("Not a real agent.");
    }

    @Override
    public void setAuthorizationToken(@Nonnull String s) {
        throw new UnsupportedOperationException("Not a real agent.");
    }

    @Override
    public void generateUniqueAgentAuthorizationToken() {
        throw new UnsupportedOperationException("Not a real agent.");
    }

    @Override
    public void setName(@Nonnull String s) throws IllegalStateException {
        this.name = s;
    }

    @Override
    public void initEnabled(boolean b) {
        throw new UnsupportedOperationException("Not a real agent.");
    }

    @Override
    public void initAuthorized(boolean b) {
        throw new UnsupportedOperationException("Not a real agent.");
    }

    public boolean isRemovable() {
        return removable;
    }

    public TestSBuildAgent name(String name) {
        this.name = name;
        return this;
    }

    public TestSBuildAgent removable(boolean removable) {
        this.removable = removable;
        return this;
    }

    @Override
    public void isLocal(Action<Boolean> action) {
        throw new UnsupportedOperationException("Not a real agent.");
    }

    @Nonnull
    @Override
    public SAgentType getAgentType() {
        throw new UnsupportedOperationException("Not a real agent.");
    }

    @Override
    public AgentBuildResult runBuild(@Nonnull AgentBuild agentBuild) {
        throw new UnsupportedOperationException("Not a real agent.");
    }

    @Override
    public boolean upgrade(Action<Boolean> action) {
        throw new UnsupportedOperationException("Not a real agent.");
    }

    @Override
    public void setUpgrading(boolean b) {
        throw new UnsupportedOperationException("Not a real agent.");
    }

    @Nonnull
    @Override
    public String getPingCode() {
        throw new UnsupportedOperationException("Not a real agent.");
    }

    @Override
    public void register() {
        throw new UnsupportedOperationException("Not a real agent.");
    }

    @Override
    public void unregister(@Nonnull String s) {
        throw new UnsupportedOperationException("Not a real agent.");
    }

    @Override
    public void setCommunicationTimestamp(Date date) {
        throw new UnsupportedOperationException("Not a real agent.");
    }

    @Override
    public void setAgentDescription(@Nonnull AgentDescription agentDescription) {
        throw new UnsupportedOperationException("Not a real agent.");
    }

    @Override
    public <T> T getRemoteInterface(@Nonnull Class<T> aClass) {
        throw new UnsupportedOperationException("Not a real agent.");
    }

    @Override
    public void updateAgent() {
        throw new UnsupportedOperationException("Not a real agent.");
    }

    @Override
    public AgentPool getAgentPool() {
        throw new UnsupportedOperationException("Not a real agent.");
    }

    public TestSBuildAgent hostAddress(String hostAddress) {
        this.hostAddress = hostAddress;
        return this;
    }

    public TestSBuildAgent configurationParameter(String key, String value) {
        configurationParameters.put(key, value);
        return this;
    }

    @Override
    public void buildStartedOnAgent(jetbrains.buildServer.serverSide.SRunningBuild arg0) {
        throw new UnsupportedOperationException("Not implemented.");
    }

    @Override
    public boolean canStartBuildIfAgentOutdated() {
        throw new UnsupportedOperationException("Not implemented.");
    }

    @Override
    public void clearSpecialState(jetbrains.buildServer.serverSide.BuildAgentSpecialState arg0) {
        throw new UnsupportedOperationException("Not implemented.");
    }

    @Override
    public java.util.Set<java.lang.String> getAvailableRunTypeIds() {
        throw new UnsupportedOperationException("Not implemented.");
    }

    @Override
    public jetbrains.buildServer.serverSide.impl.agent.RemoteAgentConnection getConnection() {
        throw new UnsupportedOperationException("Not implemented.");
    }

    @Override
    public int getCpuCount() {
        throw new UnsupportedOperationException("Not implemented.");
    }

    @Override
    public java.lang.String getCurrentAgentPluginsSignature() {
        throw new UnsupportedOperationException("Not implemented.");
    }

    @Override
    public java.lang.String getCurrentAgentVersion() {
        throw new UnsupportedOperationException("Not implemented.");
    }

    @Override
    public java.util.Date getLastFinishedBuildDateOnAgent(java.util.Date arg0) {
        throw new UnsupportedOperationException("Not implemented.");
    }

    @Override
    public java.lang.Long getLastSuccessfulPingTime() {
        throw new UnsupportedOperationException("Not implemented.");
    }

    @Override
    public int getParametersChangedCounter() {
        throw new UnsupportedOperationException("Not implemented.");
    }

    @Override
    public jetbrains.buildServer.serverSide.BuildAgentSpecialState getSpecialState() {
        throw new UnsupportedOperationException("Not implemented.");
    }

    @Override
    public boolean hasRegisteredOnThisNode() {
        throw new UnsupportedOperationException("Not implemented.");
    }

    @Override
    public void incrementParametersChangedCounter() {
        throw new UnsupportedOperationException("Not implemented.");
    }

    @Override
    public void initAgentTypeId(int arg0) {
        throw new UnsupportedOperationException("Not implemented.");
    }

    @Override
    public boolean isCloudAgent() {
        throw new UnsupportedOperationException("Not implemented.");
    }

    @Override
    public boolean isFakeAgent() {
        throw new UnsupportedOperationException("Not implemented.");
    }

    @Override
    public java.lang.Boolean isLocalFast() {
        throw new UnsupportedOperationException("Not implemented.");
    }

    @Override
    public boolean isRemoved() {
        throw new UnsupportedOperationException("Not implemented.");
    }

    @Override
    public void markAsRemoved() {
        throw new UnsupportedOperationException("Not implemented.");
    }

    @Override
    public void setPingCode(java.lang.String arg0) {
        throw new UnsupportedOperationException("Not implemented.");
    }

    @Override
    public void statusRestored(boolean arg0, java.lang.String arg1) {
        throw new UnsupportedOperationException("Not implemented.");
    }

    @Override
    public boolean stopBuild(jetbrains.buildServer.serverSide.SRunningBuild arg0) {
        throw new UnsupportedOperationException("Not implemented.");
    }

    @Override
    public void updateCommunicationTimestampInMemory(java.util.Date arg0) {
        throw new UnsupportedOperationException("Not implemented.");
    }

    @Override
    public void updatePingCodeFromDatabase(java.lang.String arg0) {
        throw new UnsupportedOperationException("Not implemented.");
    }
}
