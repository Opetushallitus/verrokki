package fi.oph.verrokki.backend.controller

import com.fasterxml.jackson.databind.ObjectMapper
import fi.oph.verrokki.backend.domain.TutkintoHakuParams
import fi.oph.verrokki.backend.service.TutkintoHakuService
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.responses.ApiResponse
import org.slf4j.{Logger, LoggerFactory}
import org.springframework.http.{HttpStatus, MediaType, ResponseEntity}
import org.springframework.web.bind.annotation.*

import scala.util.{Failure, Success, Try}

@RestController
@RequestMapping(path = Array("api"))
class TutkintoController(tutkintoHakuService: TutkintoHakuService, mapper: ObjectMapper) {
  val LOG: Logger = LoggerFactory.getLogger(classOf[TutkintoController])

  @GetMapping(path = Array("tutkinnot"), produces = Array(MediaType.APPLICATION_JSON_VALUE))
  @Operation(
    summary = "Hakee tutkintoja verrokki-indeksistä",
    responses = Array(
      new ApiResponse(responseCode = "200", description = RESPONSE_200_DESCRIPTION),
      new ApiResponse(responseCode = "400", description = RESPONSE_400_DESCRIPTION),
      new ApiResponse(responseCode = "500", description = RESPONSE_500_DESCRIPTION)
    )
  )
  def haeTutkinnot(
    @RequestParam(required = false) hakusana: String,
    @RequestParam(required = false) suoritusmaa: String,
    @RequestParam(required = false) suoritusvuosi: Integer,
    @RequestParam(required = false, defaultValue = "0") sivu: Int,
    @RequestParam(required = false, defaultValue = "20") koko: Int
  ): ResponseEntity[Any] = {
    if (sivu < 0 || koko < 1 || koko > TutkintoHakuParams.MaksimiKoko) {
      return ErrorResponses.of(
        HttpStatus.BAD_REQUEST,
        s"Virheellinen sivutus: sivu >= 0 ja 1 <= koko <= ${TutkintoHakuParams.MaksimiKoko}"
      )
    }

    val params = TutkintoHakuParams(
      hakusana = Option(hakusana).filter(_.trim.nonEmpty),
      suoritusmaa = Option(suoritusmaa).filter(_.trim.nonEmpty),
      suoritusvuosi = Option(suoritusvuosi).map(_.intValue),
      sivu = sivu,
      koko = koko
    )

    Try(tutkintoHakuService.hae(params)) match {
      case Success(tulos) =>
        ResponseEntity.status(HttpStatus.OK).body(mapper.writeValueAsString(tulos))
      case Failure(exception) =>
        LOG.error("Tutkintojen haku epäonnistui", exception)
        ErrorResponses.of(HttpStatus.INTERNAL_SERVER_ERROR, "Tutkintojen haku epäonnistui")
    }
  }
}
