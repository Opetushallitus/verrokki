package fi.oph.verrokki.backend.config

import com.fasterxml.jackson.databind.ObjectMapper
import org.apache.hc.core5.http.HttpHost
import org.opensearch.client.json.jackson.JacksonJsonpMapper
import org.opensearch.client.opensearch.OpenSearchClient
import org.opensearch.client.transport.httpclient5.ApacheHttpClient5TransportBuilder
import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.{Bean, Configuration}

@Configuration
class OpenSearchClientConfig {

  @Bean
  def openSearchClient(
    @Value("${verrokki.opensearch.url}") openSearchUrl: String,
    mapper: ObjectMapper
  ): OpenSearchClient = {
    val transport = ApacheHttpClient5TransportBuilder
      .builder(HttpHost.create(openSearchUrl))
      .setMapper(new JacksonJsonpMapper(mapper.copy()))
      .build()
    new OpenSearchClient(transport)
  }
}
