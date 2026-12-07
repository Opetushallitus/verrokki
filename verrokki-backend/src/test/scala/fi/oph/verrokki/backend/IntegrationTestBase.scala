package fi.oph.verrokki.backend

import org.junit.jupiter.api.TestInstance
import org.junit.jupiter.api.TestInstance.Lifecycle
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment
import org.springframework.test.context.{DynamicPropertyRegistry, DynamicPropertySource}
import org.testcontainers.containers.GenericContainer
import org.testcontainers.containers.wait.strategy.Wait

import java.net.URI
import java.net.http.{HttpClient, HttpRequest, HttpResponse}
import java.time.Duration
import scala.io.Source

object IntegrationTestBase {
  val TestIndex = "tutkinto-test"

  private class OpenSearchContainer extends GenericContainer[OpenSearchContainer]("opensearchproject/opensearch:3.7.0")

  private val openSearchContainer =
    new OpenSearchContainer()
      .withExposedPorts(9200)
      .withEnv("discovery.type", "single-node")
      .withEnv("DISABLE_SECURITY_PLUGIN", "true")
      .withEnv("OPENSEARCH_JAVA_OPTS", "-Xms512m -Xmx512m")
      .waitingFor(Wait.forHttp("/_cluster/health").forPort(9200).withStartupTimeout(Duration.ofMinutes(2)))

  private lazy val openSearchUrl: String = {
    openSearchContainer.start()
    val url = s"http://${openSearchContainer.getHost}:${openSearchContainer.getMappedPort(9200)}"
    seedIndex(url)
    url
  }

  @DynamicPropertySource
  def configureProperties(registry: DynamicPropertyRegistry): Unit = {
    registry.add("verrokki.opensearch.url", () => openSearchUrl)
    registry.add("verrokki.opensearch.index", () => TestIndex)
  }

  private def seedIndex(url: String): Unit = {
    val client = HttpClient.newHttpClient()

    def send(method: String, path: String, contentType: String, body: String): Unit = {
      val request = HttpRequest
        .newBuilder(URI.create(s"$url$path"))
        .header("Content-Type", contentType)
        .method(method, HttpRequest.BodyPublishers.ofString(body))
        .build()
      val response = client.send(request, HttpResponse.BodyHandlers.ofString())
      if (response.statusCode() >= 300 || response.body().contains("\"errors\":true")) {
        throw new IllegalStateException(s"$method $path epäonnistui: ${response.body()}")
      }
    }

    send("PUT", s"/$TestIndex", "application/json", readResource("opensearch/tutkinto-index.json"))
    send(
      "POST",
      s"/$TestIndex/_bulk?refresh=true",
      "application/x-ndjson",
      readResource("opensearch/tutkinto-testidata.ndjson")
    )
  }

  private def readResource(name: String): String = {
    val source = Source.fromResource(name)
    try source.mkString
    finally source.close()
  }
}

@SpringBootTest(webEnvironment = WebEnvironment.MOCK, classes = Array(classOf[VerrokkiBackendApplication]))
@TestInstance(Lifecycle.PER_CLASS)
class IntegrationTestBase
