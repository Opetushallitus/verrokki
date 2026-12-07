package fi.oph.verrokki.backend

import org.springframework.boot.SpringApplication
import org.springframework.boot.autoconfigure.SpringBootApplication

object VerrokkiBackendApplication {
  def main(args: Array[String]): Unit =
    SpringApplication.run(classOf[VerrokkiBackendApplication], args: _*)
}

@SpringBootApplication
class VerrokkiBackendApplication
