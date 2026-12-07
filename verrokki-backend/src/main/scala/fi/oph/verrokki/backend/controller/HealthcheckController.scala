package fi.oph.verrokki.backend.controller

import org.springframework.web.bind.annotation.{GetMapping, RequestMapping, RestController}

@RestController
@RequestMapping(path = Array("api"))
class HealthcheckController {

  @GetMapping(path = Array("healthcheck"))
  def healthcheck = "Verrokki is alive and kicking!"
}
