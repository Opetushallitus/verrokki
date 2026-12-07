package fi.oph.verrokki.backend.domain

case class Tutkinto(
  id: String,
  alkuperaisnimi: Option[String],
  kaannosnimi: Option[String],
  suoritusmaa: Option[String],
  suoritusvuosi: Option[Int],
  kestoVuosina: Option[Int]
)

case class TutkintoHakuParams(
  hakusana: Option[String] = None,
  suoritusmaa: Option[String] = None,
  suoritusvuosi: Option[Int] = None,
  sivu: Int = 0,
  koko: Int = TutkintoHakuParams.OletusKoko
)

object TutkintoHakuParams {
  val OletusKoko  = 20
  val MaksimiKoko = 100
}

case class TutkintoHakuTulos(
  tulokset: Seq[Tutkinto],
  yhteensa: Long
)
