package fi.oph.verrokki.backend.config

import org.springframework.context.annotation.Configuration
import org.springframework.web.method.HandlerTypePredicate
import org.springframework.web.servlet.config.annotation.{PathMatchConfigurer, WebMvcConfigurer}

@Configuration
class WebConfig extends WebMvcConfigurer {

  override def configurePathMatch(configurer: PathMatchConfigurer): Unit = {
    configurer.addPathPrefix(
      "/verrokki-backend",
      HandlerTypePredicate.forBasePackage("fi.oph.verrokki.backend.controller")
    )
  }
}
