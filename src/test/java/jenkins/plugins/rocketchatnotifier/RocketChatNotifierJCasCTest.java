package jenkins.plugins.rocketchatnotifier;

import hudson.util.Secret;
import io.jenkins.plugins.casc.ConfiguratorRegistry;
import io.jenkins.plugins.casc.model.CNode;
import io.jenkins.plugins.casc.misc.junit.jupiter.WithJenkinsConfiguredWithCode;
import io.jenkins.plugins.casc.misc.JenkinsConfiguredWithCodeRule;
import io.jenkins.plugins.casc.ConfigurationContext;
import io.jenkins.plugins.casc.misc.ConfiguredWithCode;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Verifies the global configuration can be set and exported with Configuration as Code (JENKINS-55953).
 */
@WithJenkinsConfiguredWithCode
class RocketChatNotifierJCasCTest {

  @Test
  @ConfiguredWithCode("jcasc.yaml")
  void globalConfigurationIsImported(JenkinsConfiguredWithCodeRule j) {
    RocketChatNotifier.DescriptorImpl descriptor = j.jenkins.getDescriptorByType(RocketChatNotifier.DescriptorImpl.class);
    assertEquals("https://rocket.example.com", descriptor.getRocketServerUrl());
    assertTrue(descriptor.isTrustSSL());
    assertEquals("jenkins-bot", descriptor.getUsername());
    assertEquals("s3cr3t", Secret.toString(descriptor.getPassword()));
    assertEquals("#builds", descriptor.getChannel());
    assertEquals("https://jenkins.example.com/", descriptor.getBuildServerUrl());
    assertEquals("rocket-webhook", descriptor.getWebhookTokenCredentialId());
  }

  @Test
  @ConfiguredWithCode("jcasc.yaml")
  void globalConfigurationIsExportedWithoutPlaintextSecrets(JenkinsConfiguredWithCodeRule j) throws Exception {
    ConfiguratorRegistry registry = ConfiguratorRegistry.get();
    CNode unclassified = io.jenkins.plugins.casc.misc.Util.getUnclassifiedRoot(new ConfigurationContext(registry));
    CNode rocket = unclassified.asMapping().get("rocketChatNotifier");
    assertNotNull(rocket);
    String exported = io.jenkins.plugins.casc.misc.Util.toYamlString(rocket);
    assertTrue(exported.contains("rocketServerUrl: \"https://rocket.example.com\""), exported);
    assertFalse(exported.contains("s3cr3t"), exported);
  }
}
