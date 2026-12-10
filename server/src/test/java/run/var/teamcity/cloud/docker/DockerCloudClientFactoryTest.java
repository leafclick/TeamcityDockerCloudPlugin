package run.var.teamcity.cloud.docker;

import run.var.teamcity.cloud.docker.test.TestCloudImageParameters;
import run.var.teamcity.cloud.docker.test.TestCloudClientParameters;
import jetbrains.buildServer.clouds.CloudClientParameters;
import jetbrains.buildServer.clouds.CloudImageParameters;
import org.junit.Before;
import org.junit.Test;
import run.var.teamcity.cloud.docker.test.TestCloudState;
import run.var.teamcity.cloud.docker.test.TestPluginDescriptor;
import run.var.teamcity.cloud.docker.test.TestSBuildAgent;
import run.var.teamcity.cloud.docker.test.TestSBuildServer;
import run.var.teamcity.cloud.docker.test.TestUtils;
import run.var.teamcity.cloud.docker.util.DockerCloudUtils;
import run.var.teamcity.cloud.docker.util.Node;

import java.util.Collection;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * {@link DockerCloudClientFactory} test suite.
 */
public class DockerCloudClientFactoryTest {

    private TestDockerCloudSupportRegistry testCloudSupportRegistry;
    private TestDockerCloudSupport testCloudSupport;

    @Before
    public void setup() {
        testCloudSupportRegistry = new TestDockerCloudSupportRegistry();
        testCloudSupport = testCloudSupportRegistry.getCloudSupport();
    }

    @Test
    public void getters() {
        DockerCloudClientFactory fty = createFactory();

        assertThat(fty.getCloudCode()).hasSize(4);
        assertThat(fty.getDisplayName()).isNotEmpty();
        assertThat(fty.getEditProfileUrl()).isNotEmpty();
        assertThat(fty.getInitialParameterValues()).isNotEmpty();
        assertThat(fty.getPropertiesProcessor()).isNotNull();
    }

    @Test
    public void createClient() {

        TestCloudClientParameters clientParams = new TestCloudClientParameters();

        // 1. Populate the client parameters with our own configuration fields.

        TestUtils.getSampleDockerConfigParams(false).forEach(clientParams::setParameter);

        DockerImageConfig imageConfig = DockerImageConfigBuilder.
                newBuilder("Test", Node.EMPTY_OBJECT).
                build();

        // 2. Create a set of TC cloud image parameters.
        TestCloudImageParameters imageParams = new TestCloudImageParameters();
        imageParams.setParameter(CloudImageParameters.SOURCE_ID_FIELD, "Test");
        imageParams.setParameter(CloudImageParameters.AGENT_POOL_ID_FIELD, "0");

        TestDockerImageConfigParser parser = testCloudSupport.getImageParser();
        parser.addConfig(imageConfig);
        clientParams.setParameter(DockerCloudUtils.IMAGES_PARAM, parser.getImagesParams().toString());

        DockerCloudClientFactory fty = createFactory();

        // 3. Register another set of cloud image parameters, as Java instance, in the cloud client parameters.
        imageParams.setParameter(CloudImageParameters.AGENT_POOL_ID_FIELD, "42");

        Collection<CloudImageParameters> imageParamsCol = Collections.singleton(imageParams);
        clientParams.setCloudImages(imageParamsCol);

        fty.createNewClient(new TestCloudState(), clientParams);

        // 4. Checks that the cloud image parameters instance from 3) have been imported in the image configuration.
        List<Collection<CloudImageParameters>> imagesParameters = parser.getImagesParametersList();
        assertThat(imagesParameters).hasSize(1);
        assertThat(TestUtils.areImageParametersEqual(imagesParameters.get(0), imageParamsCol)).isTrue();
    }

    @Test
    public void canBeAgentOfType() {
        DockerCloudClientFactory fty = createFactory();

        assertThat(fty.canBeAgentOfType(new TestSBuildAgent())).isFalse();
        assertThat(fty.canBeAgentOfType(new TestSBuildAgent().environmentVariable(DockerCloudUtils.ENV_CLIENT_ID,
                TestUtils.TEST_UUID.toString())));
    }

    private DockerCloudClientFactory createFactory() {
        return new DockerCloudClientFactory(testCloudSupport, testCloudSupportRegistry, new TestSBuildServer(), new
                TestPluginDescriptor());
    }
}
