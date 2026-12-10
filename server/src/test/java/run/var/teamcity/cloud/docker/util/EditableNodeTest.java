package run.var.teamcity.cloud.docker.util;

import com.fasterxml.jackson.databind.JsonNode;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * {@link EditableNode} test suite.
 */
public class EditableNodeTest extends AbstractNodeTest<EditableNode> {

    @Override
    protected AbstractNode<EditableNode> createNode(JsonNode node) {
        return new EditableNode(node);
    }

    @org.junit.Test
    public void getOrCreateObjectWithPathLikeFieldName() {
        // Field names such as volume paths must not be interpreted as JSON pointers.
        EditableNode node = Node.EMPTY_OBJECT.editNode();
        node.getOrCreateObject("Volumes").getOrCreateObject("/opt/buildagent/plugins");
        node.getOrCreateObject("Volumes").getOrCreateObject("/opt/buildagent/plugins").put("x", 1);

        Node volumes = node.saveNode().getObject("Volumes");
        assertThat(volumes.getObjectValues()).containsOnlyKeys("/opt/buildagent/plugins");
        assertThat(volumes.getObject("/opt/buildagent/plugins").getAsInt("x")).isEqualTo(1);
    }
}
