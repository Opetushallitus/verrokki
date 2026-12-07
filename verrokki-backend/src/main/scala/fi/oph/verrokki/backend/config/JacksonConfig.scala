package fi.oph.verrokki.backend.config

import com.fasterxml.jackson.databind.{DeserializationFeature, ObjectMapper, SerializationFeature}
import com.fasterxml.jackson.datatype.jdk8.Jdk8Module
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule
import com.fasterxml.jackson.module.scala.DefaultScalaModule
import org.springframework.context.annotation.{Bean, Configuration, Primary}

@Configuration
class JacksonConfig {

  @Bean
  @Primary
  def verrokkiMapper(): ObjectMapper = JacksonConfig.mapper
}

object JacksonConfig {
  lazy val mapper: ObjectMapper = configure(new ObjectMapper())

  private def configure(mapper: ObjectMapper): ObjectMapper = {
    mapper.registerModule(DefaultScalaModule)
    mapper.registerModule(new JavaTimeModule)
    mapper.registerModule(new Jdk8Module())

    mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false)
    mapper.configure(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS, false)
    mapper.configure(SerializationFeature.INDENT_OUTPUT, true)

    mapper
  }
}
