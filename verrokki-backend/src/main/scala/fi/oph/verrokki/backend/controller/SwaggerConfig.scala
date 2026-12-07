package fi.oph.verrokki.backend.controller

import io.swagger.v3.oas.models.info.Info
import io.swagger.v3.oas.models.servers.Server
import io.swagger.v3.oas.models.{Components, OpenAPI}
import org.springdoc.core.models.GroupedOpenApi
import org.springframework.context.annotation.{Bean, Configuration}

@Configuration
class SwaggerConfig {

  @Bean
  def publicApi(): GroupedOpenApi =
    GroupedOpenApi
      .builder()
      .group("verrokki-apis")
      .pathsToMatch("/**")
      .build()

  @Bean
  def verrokkiOpenApi(): OpenAPI =
    OpenAPI()
      .info(Info().title("Verrokki API").version("1"))
      .components(Components())
      .addServersItem(new Server().url("/"))
}
