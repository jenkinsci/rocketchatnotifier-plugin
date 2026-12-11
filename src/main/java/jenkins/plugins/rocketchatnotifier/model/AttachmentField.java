package jenkins.plugins.rocketchatnotifier.model;

import com.fasterxml.jackson.annotation.JsonIgnoreType;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import hudson.Extension;
import hudson.model.AbstractDescribableImpl;
import hudson.model.Descriptor;
import org.kohsuke.stapler.DataBoundConstructor;
import org.kohsuke.stapler.DataBoundSetter;

import java.util.Objects;

/**
 * A single entry of the <code>fields</code> property of a Rocket.Chat message attachment.
 *
 * @see <a href="https://developer.rocket.chat/apidocs/send-message">Rocket.Chat API</a>
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class AttachmentField extends AbstractDescribableImpl<AttachmentField> {

  private final String title;
  private final String value;

  @JsonProperty("short")
  private Boolean shortField;

  @DataBoundConstructor
  public AttachmentField(String title, String value) {
    this.title = title;
    this.value = value;
  }

  public String getTitle() {
    return title;
  }

  public String getValue() {
    return value;
  }

  /** Whether the field is displayed side by side with other short fields. */
  @JsonProperty("short")
  public Boolean getShort() {
    return shortField;
  }

  @DataBoundSetter
  public void setShort(final Boolean shortField) {
    // only transmit the flag if it is set, like the other optional booleans
    this.shortField = Boolean.TRUE.equals(shortField) ? Boolean.TRUE : null;
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) return true;
    if (o == null || getClass() != o.getClass()) return false;
    AttachmentField that = (AttachmentField) o;
    return Objects.equals(title, that.title) &&
      Objects.equals(value, that.value) &&
      Objects.equals(shortField, that.shortField);
  }

  @Override
  public int hashCode() {
    return Objects.hash(title, value, shortField);
  }

  @Extension
  @JsonIgnoreType
  public static class DescriptorImpl extends Descriptor<AttachmentField> {
    public String getDisplayName() {
      return "";
    }
  }
}
