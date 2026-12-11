package jenkins.plugins.rocketchatnotifier.model;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.JsonNode;
import jenkins.plugins.rocketchatnotifier.utils.IgnoreInheritedIntrospector;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AttachmentFieldTest {

  private JsonNode toJson(AttachmentField field) {
    ObjectMapper mapper = new ObjectMapper();
    mapper.setAnnotationIntrospector(new IgnoreInheritedIntrospector());
    return mapper.valueToTree(field);
  }

  @Test
  void serializesShortAsShort() {
    AttachmentField field = new AttachmentField("t", "v");
    field.setShort(true);
    JsonNode json = toJson(field);
    assertEquals("t", json.get("title").asText());
    assertEquals("v", json.get("value").asText());
    assertTrue(json.get("short").asBoolean());
    assertEquals(3, json.size());
  }

  @Test
  void omitsShortWhenFalseOrNull() {
    AttachmentField field = new AttachmentField("t", "v");
    assertFalse(toJson(field).has("short"));
    field.setShort(false);
    assertNull(field.getShort());
    assertFalse(toJson(field).has("short"));
  }

  @Test
  void equalsAndHashCode() {
    AttachmentField a = new AttachmentField("t", "v");
    AttachmentField b = new AttachmentField("t", "v");
    assertEquals(a, b);
    assertEquals(a.hashCode(), b.hashCode());
    b.setShort(true);
    assertNotEquals(a, b);
  }
}
