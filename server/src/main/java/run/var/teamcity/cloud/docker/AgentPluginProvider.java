package run.var.teamcity.cloud.docker;

import javax.annotation.Nonnull;
import java.util.Optional;

/**
 * Provides the agent-side part of this plugin, to be installed in agent containers.
 */
@FunctionalInterface
public interface AgentPluginProvider {

    /**
     * Provider never returning any archive.
     */
    AgentPluginProvider NONE = Optional::empty;

    /**
     * Gets the agent plugin archive.
     *
     * @return the agent plugin archive, or an empty optional if not available
     */
    @Nonnull
    Optional<AgentPluginArchive> getAgentPlugin();
}
