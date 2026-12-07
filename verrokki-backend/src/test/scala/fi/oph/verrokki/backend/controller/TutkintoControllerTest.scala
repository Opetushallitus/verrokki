package fi.oph.verrokki.backend.controller

import fi.oph.verrokki.backend.IntegrationTestBase
import fi.oph.verrokki.backend.domain.TutkintoHakuParams
import fi.oph.verrokki.backend.repository.TutkintoRepository
import org.hamcrest.Matchers.{containsInAnyOrder, containsString, not}
import org.junit.jupiter.api.Test
import org.mockito.ArgumentMatchers.any
import org.mockito.Mockito.doThrow
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
import org.springframework.test.context.bean.`override`.mockito.MockitoSpyBean
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.json.JsonCompareMode
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.{content, jsonPath, status}

@AutoConfigureMockMvc
class TutkintoControllerTest extends IntegrationTestBase {

  @Autowired
  var mockMvc: MockMvc = _

  @MockitoSpyBean
  var tutkintoRepository: TutkintoRepository = _

  private val url = "/verrokki-backend/api/tutkinnot"

  @Test
  def palauttaaKaikkiTutkinnotIlmanHakuehtoja(): Unit =
    mockMvc
      .perform(get(url))
      .andExpect(status().isOk)
      .andExpect(jsonPath("$.yhteensa").value(5))
      .andExpect(jsonPath("$.tulokset.length()").value(5))

  @Test
  def hakeeAlkuperaisnimella(): Unit =
    mockMvc
      .perform(get(url).param("hakusana", "computer science"))
      .andExpect(status().isOk)
      .andExpect(jsonPath("$.tulokset[*].id", containsInAnyOrder("2", "3")))

  @Test
  def hakeeKaannosnimella(): Unit =
    mockMvc
      .perform(get(url).param("hakusana", "tietojenkäsittelytieteen"))
      .andExpect(status().isOk)
      .andExpect(jsonPath("$.tulokset[*].id", containsInAnyOrder("2", "3")))

  @Test
  def rajaaSuoritusmaallaJaPalauttaaKaikkiKentat(): Unit =
    mockMvc
      .perform(get(url).param("hakusana", "computer science").param("suoritusmaa", "ruotsi"))
      .andExpect(status().isOk)
      .andExpect(jsonPath("$.yhteensa").value(1))
      .andExpect(jsonPath("$.tulokset[0].id").value("2"))
      .andExpect(jsonPath("$.tulokset[0].alkuperaisnimi").value("Master of Science in Computer Science"))
      .andExpect(jsonPath("$.tulokset[0].kaannosnimi").value("Tietojenkäsittelytieteen maisteri"))
      .andExpect(jsonPath("$.tulokset[0].suoritusmaa").value("Ruotsi"))
      .andExpect(jsonPath("$.tulokset[0].suoritusvuosi").value(2020))
      .andExpect(jsonPath("$.tulokset[0].kestoVuosina").value(2))

  @Test
  def rajaaSuoritusvuodella(): Unit =
    mockMvc
      .perform(get(url).param("suoritusvuosi", "2020"))
      .andExpect(status().isOk)
      .andExpect(jsonPath("$.tulokset[*].id", containsInAnyOrder("2", "3")))

  @Test
  def sivuttaaTulokset(): Unit =
    mockMvc
      .perform(get(url).param("sivu", "2").param("koko", "2"))
      .andExpect(status().isOk)
      .andExpect(jsonPath("$.yhteensa").value(5))
      .andExpect(jsonPath("$.tulokset.length()").value(1))

  @Test
  def hylkaaVirheellisenSivutuksen(): Unit =
    mockMvc
      .perform(get(url).param("koko", "0"))
      .andExpect(status().isBadRequest)
      .andExpect(jsonPath("$.message").value("Virheellinen sivutus: sivu >= 0 ja 1 <= koko <= 100"))

  @Test
  def palauttaaGeneerisenVirheenVaarantyyppisestaParametrista(): Unit =
    mockMvc
      .perform(get(url).param("suoritusvuosi", "abc"))
      .andExpect(status().isBadRequest)
      .andExpect(content().json(s"""{"message": "$RESPONSE_400_DESCRIPTION"}""", JsonCompareMode.STRICT))

  @Test
  def palauttaaGeneerisenVirheenTuntemattomastaPolusta(): Unit =
    mockMvc
      .perform(get("/verrokki-backend/api/ei-ole-olemassa"))
      .andExpect(status().isNotFound)
      .andExpect(content().json(s"""{"message": "$RESPONSE_404_DESCRIPTION"}""", JsonCompareMode.STRICT))

  @Test
  def eiPaljastaSisaistaVirhettaClientille(): Unit = {
    doThrow(new IllegalStateException("index [tutkinto-test] sisäinen virhe"))
      .when(tutkintoRepository)
      .hae(any[TutkintoHakuParams])

    mockMvc
      .perform(get(url))
      .andExpect(status().isInternalServerError)
      .andExpect(jsonPath("$.message").value("Tutkintojen haku epäonnistui"))
      .andExpect(content().string(not(containsString("sisäinen virhe"))))
      .andExpect(content().string(not(containsString("IllegalStateException"))))
  }
}
