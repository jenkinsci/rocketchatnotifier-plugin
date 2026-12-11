package jenkins.plugins.rocketchatnotifier.rocket;

import jenkins.plugins.rocketchatnotifier.model.AttachmentField;
import jenkins.plugins.rocketchatnotifier.model.MessageAttachment;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.mockserver.client.MockServerClient;
import org.mockserver.integration.ClientAndServer;
import org.mockserver.model.JsonBody;
import org.mockserver.verify.VerificationTimes;

import java.util.Arrays;
import java.util.Collections;

import static org.mockserver.model.HttpRequest.request;
import static org.mockserver.model.HttpResponse.response;

/**
 * Sends a message with attachment fields through the real HTTP client to a MockServer
 * and verifies the JSON payload that arrives at chat.postMessage.
 */
class RocketChatClientFieldsAcceptanceTest {

  private static ClientAndServer server;

  @BeforeAll
  static void start() {
    server = ClientAndServer.startClientAndServer(0);
    server.when(request().withPath("/api/v1/login")).respond(
      response().withStatusCode(200)
        .withBody("{\"status\":\"success\",\"data\":{\"authToken\":\"token\",\"userId\":\"uid\"}}"));
    server.when(request().withPath("/api/v1/chat.postMessage")).respond(
      response().withStatusCode(200).withBody("{\"success\":true}"));
    server.when(request().withPath("/api/v1/channels.list")).respond(
      response().withStatusCode(200).withBody("{\"success\":true,\"channels\":[]}"));
  }

  @AfterAll
  static void stop() {
    server.stop();
  }

  @Test
  void attachmentFieldsArePostedAsJson() throws Exception {
    AttachmentField branch = new AttachmentField("Branch", "main");
    branch.setShort(true);
    MessageAttachment attachment = new MessageAttachment("Build");
    attachment.setFields(Arrays.asList(branch, new AttachmentField("Status", "SUCCESS")));

    RocketChatClientImpl client = new RocketChatClientImpl("127.0.0.1:" + server.getLocalPort(), true, "user", "pass");
    client.send("general", "hello", null, null,
      MessageAttachment.convertMessageAttachmentsToMaps(Collections.singletonList(attachment)));

    new MockServerClient("127.0.0.1", server.getLocalPort()).verify(
      request().withPath("/api/v1/chat.postMessage").withBody(JsonBody.json(
        "{\"attachments\":[{\"title\":\"Build\",\"fields\":["
          + "{\"title\":\"Branch\",\"value\":\"main\",\"short\":true},"
          + "{\"title\":\"Status\",\"value\":\"SUCCESS\"}]}]}",
        org.mockserver.matchers.MatchType.ONLY_MATCHING_FIELDS)),
      VerificationTimes.exactly(1));
  }
}
