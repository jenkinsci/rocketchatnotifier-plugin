package jenkins.plugins.rocketchatnotifier.model;

import jenkins.model.Jenkins;
import net.sf.json.JSONObject;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Map;
import java.util.List;

import static org.hamcrest.CoreMatchers.equalTo;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.MatcherAssert.assertThat;

class MessageAttachmentTest {

  @Mock
  private Jenkins jenkins;

  private final List<AutoCloseable> closeableList = new ArrayList<>();

  @BeforeEach
  public void setup() throws Exception {
    closeableList.add(MockitoAnnotations.openMocks(this));

    MockedStatic<Jenkins> jenkinsMockedStatic = Mockito.mockStatic(Jenkins.class);
    jenkinsMockedStatic.when(Jenkins::get).thenReturn(jenkins);
    closeableList.add(jenkinsMockedStatic);
  }

  @AfterEach
  public void tearDown() throws Exception {
    for (AutoCloseable autoCloseable : closeableList) {
      if (autoCloseable != null) {
        autoCloseable.close();
      }
    }
  }

  @Test
  void fromJSONWithAllFields() {
    MessageAttachment messageAttachment = new MessageAttachment("test");
    messageAttachment.setColor("color");
    messageAttachment.setText("text");
    messageAttachment.setThumbUrl("thumbUrl");
    messageAttachment.setMessageLink("messageLink");
    messageAttachment.setCollapsed(true);
    messageAttachment.setAuthorName("AuthorName");
    messageAttachment.setAuthorIcon("AuthorIcon");
    messageAttachment.setAuthorLink("AuthorLink");
    messageAttachment.setTitleLink("titleLink");
    messageAttachment.setTitleLinkDownload(false);
    messageAttachment.setImageUrl("imageUrl");
    messageAttachment.setAudioUrl("audioUrl");
    messageAttachment.setVideoUrl("videoUrl");
    assertThat(MessageAttachment.fromJSON(JSONObject.fromObject(messageAttachment)), is(equalTo(messageAttachment)));
  }

  @Test
  void fromJSONWithRequiredFields() {
    MessageAttachment messageAttachment = new MessageAttachment("test");
    assertThat(MessageAttachment.fromJSON(JSONObject.fromObject(messageAttachment)), is(equalTo(messageAttachment)));
  }

  @Test
  void fromJSONWithFields() {
    MessageAttachment messageAttachment = new MessageAttachment("test");
    AttachmentField first = new AttachmentField("Branch", "main");
    first.setShort(true);
    messageAttachment.setFields(Arrays.asList(first, new AttachmentField("Status", "SUCCESS")));
    MessageAttachment parsed = MessageAttachment.fromJSON(JSONObject.fromObject(messageAttachment));
    assertThat(parsed, is(equalTo(messageAttachment)));
    assertThat(parsed.getFields().size(), is(2));
  }

  @Test
  void convertToMapsContainsFieldsWithShortKey() {
    MessageAttachment messageAttachment = new MessageAttachment("test");
    AttachmentField field = new AttachmentField("Branch", "main");
    field.setShort(true);
    messageAttachment.setFields(Collections.singletonList(field));

    List<Map<String, Object>> maps = MessageAttachment.convertMessageAttachmentsToMaps(Collections.singletonList(messageAttachment));

    List<?> fields = (List<?>) maps.get(0).get("fields");
    assertThat(fields.size(), is(1));
    Map<?, ?> fieldMap = (Map<?, ?>) fields.get(0);
    assertThat(fieldMap.get("title"), is((Object) "Branch"));
    assertThat(fieldMap.get("value"), is((Object) "main"));
    assertThat(fieldMap.get("short"), is((Object) Boolean.TRUE));
    assertThat(fieldMap.size(), is(3));
  }

  @Test
  void convertToMapsOmitsEmptyFieldsAndUnsetShort() {
    MessageAttachment withoutFields = new MessageAttachment("test");
    withoutFields.setFields(new ArrayList<>());
    assertThat(MessageAttachment.convertMessageAttachmentsToMaps(Collections.singletonList(withoutFields)).get(0).containsKey("fields"), is(false));

    MessageAttachment withField = new MessageAttachment("test");
    withField.setFields(Collections.singletonList(new AttachmentField("a", "b")));
    Map<?, ?> fieldMap = (Map<?, ?>) ((List<?>) MessageAttachment.convertMessageAttachmentsToMaps(Collections.singletonList(withField)).get(0).get("fields")).get(0);
    assertThat(fieldMap.containsKey("short"), is(false));
  }
}
