package fi.oph.verrokki.backend.repository

import com.fasterxml.jackson.databind.JsonNode
import fi.oph.verrokki.backend.domain.{Tutkinto, TutkintoHakuParams, TutkintoHakuTulos}
import org.opensearch.client.opensearch.OpenSearchClient
import org.opensearch.client.opensearch._types.FieldValue
import org.opensearch.client.opensearch._types.query_dsl.{Operator, Query}
import org.opensearch.client.opensearch.core.SearchRequest
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Repository

import scala.jdk.CollectionConverters.*

@Repository
class TutkintoRepository(
  openSearchClient: OpenSearchClient,
  @Value("${verrokki.opensearch.index}") indexName: String
) {

  def hae(params: TutkintoHakuParams): TutkintoHakuTulos = {
    val request = new SearchRequest.Builder()
      .index(indexName)
      .query(buildQuery(params))
      .from(params.sivu * params.koko)
      .size(params.koko)
      .trackTotalHits(t => t.enabled(true))
      .build()

    val response = openSearchClient.search(request, classOf[JsonNode])
    val tulokset = response.hits().hits().asScala.toSeq.map(hit => toTutkinto(hit.id(), hit.source()))
    val yhteensa = Option(response.hits().total()).map(_.value()).getOrElse(tulokset.size.toLong)

    TutkintoHakuTulos(tulokset, yhteensa)
  }

  private def buildQuery(params: TutkintoHakuParams): Query = {
    val hakuehto: Query = params.hakusana.map(_.trim).filter(_.nonEmpty) match {
      case Some(hakusana) =>
        Query.of(q =>
          q.multiMatch(m =>
            m.fields(Seq(TutkintoIndeksi.Alkuperaisnimi, TutkintoIndeksi.Kaannosnimi).asJava)
              .query(hakusana)
              .operator(Operator.And)
          )
        )
      case None =>
        Query.of(q => q.matchAll(m => m))
    }

    // suoritusmaa on tekstikenttä, joten pitää käyttää geneeristä matchia
    val rajaukset: Seq[Query] = Seq(
      params.suoritusmaa.map(maa =>
        Query.of(q =>
          q.`match`(m => m.field(TutkintoIndeksi.Suoritusmaa).query(FieldValue.of(maa)).operator(Operator.And))
        )
      ),
      params.suoritusvuosi.map(vuosi =>
        Query.of(q => q.term(t => t.field(TutkintoIndeksi.Suoritusvuosi).value(FieldValue.of(vuosi.toString))))
      )
    ).flatten

    Query.of(q => q.bool(b => b.must(hakuehto).filter(rajaukset.asJava)))
  }

  private def toTutkinto(id: String, source: JsonNode): Tutkinto = {
    def field(name: String): Option[JsonNode] =
      Option(source).flatMap(s => Option(s.get(name))).filterNot(_.isNull)

    def intField(name: String): Option[Int] =
      field(name).flatMap(n => if (n.isNumber) Some(n.asInt()) else n.asText().trim.toIntOption)

    Tutkinto(
      id = id,
      alkuperaisnimi = field(TutkintoIndeksi.Alkuperaisnimi).map(_.asText()),
      kaannosnimi = field(TutkintoIndeksi.Kaannosnimi).map(_.asText()),
      suoritusmaa = field(TutkintoIndeksi.Suoritusmaa).map(_.asText()),
      suoritusvuosi = intField(TutkintoIndeksi.Suoritusvuosi),
      kestoVuosina = intField(TutkintoIndeksi.KestoVuosina)
    )
  }
}
