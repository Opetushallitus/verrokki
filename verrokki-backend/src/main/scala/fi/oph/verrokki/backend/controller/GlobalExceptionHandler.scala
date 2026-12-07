package fi.oph.verrokki.backend.controller

import fi.oph.verrokki.backend.config.JacksonConfig
import fi.oph.verrokki.backend.domain.ErrorMessage
import org.slf4j.{Logger, LoggerFactory}
import org.springframework.beans.TypeMismatchException
import org.springframework.http.converter.HttpMessageNotReadableException
import org.springframework.http.{HttpStatus, HttpStatusCode, MediaType, ResponseEntity}
import org.springframework.web.ErrorResponse
import org.springframework.web.bind.annotation.{ExceptionHandler, RestControllerAdvice}

/**
 * Viimeinen suojaus käsittelemättömille erroreille. Clientille palautetaan vain geneerinen viesti
 */
@RestControllerAdvice
class GlobalExceptionHandler {
  private val LOG: Logger = LoggerFactory.getLogger(classOf[GlobalExceptionHandler])

  @ExceptionHandler(Array(classOf[Exception]))
  def handle(exception: Exception): ResponseEntity[Any] = {
    val status: HttpStatusCode = exception match {
      case _: TypeMismatchException | _: HttpMessageNotReadableException => HttpStatus.BAD_REQUEST
      case e: ErrorResponse                                              => e.getStatusCode
      case _                                                             => HttpStatus.INTERNAL_SERVER_ERROR
    }

    if (status.is5xxServerError) {
      LOG.error("Käsittelemätön poikkeus", exception)
    } else {
      LOG.debug(s"Virheellinen pyyntö: ${exception.getMessage}")
    }

    ErrorResponses.of(status, ErrorResponses.messageFor(status))
  }
}

object ErrorResponses {
  def messageFor(status: HttpStatusCode): String = status.value() match {
    case 404           => RESPONSE_404_DESCRIPTION
    case s if s >= 500 => RESPONSE_500_DESCRIPTION
    case _             => RESPONSE_400_DESCRIPTION
  }

  def of(status: HttpStatusCode, message: String): ResponseEntity[Any] =
    ResponseEntity
      .status(status)
      .contentType(MediaType.APPLICATION_JSON)
      .body(JacksonConfig.mapper.writeValueAsString(ErrorMessage(message)))
}
