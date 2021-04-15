package io.kevinng.blockdata.ingestion.kafka

object TopicNameBuilder {
  def raw(chain: String, dataset: String): String =
    s"raw.${sanitize(chain)}.${sanitize(dataset)}"

  def chainScoped(chainSlug: String, dataset: String): String =
    raw(chainSlug, dataset)

  private def sanitize(value: String): String =
    value.trim.toLowerCase.replace('.', '-').replace(' ', '-')
}
