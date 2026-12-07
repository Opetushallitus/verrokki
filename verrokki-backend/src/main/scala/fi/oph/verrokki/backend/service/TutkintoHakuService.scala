package fi.oph.verrokki.backend.service

import fi.oph.verrokki.backend.domain.{TutkintoHakuParams, TutkintoHakuTulos}
import fi.oph.verrokki.backend.repository.TutkintoRepository
import org.springframework.stereotype.Service

@Service
class TutkintoHakuService(tutkintoRepository: TutkintoRepository) {

  def hae(params: TutkintoHakuParams): TutkintoHakuTulos = tutkintoRepository.hae(params)
}
