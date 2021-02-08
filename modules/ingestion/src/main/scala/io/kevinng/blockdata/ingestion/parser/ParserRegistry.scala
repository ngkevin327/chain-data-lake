package io.kevinng.blockdata.ingestion.parser

object ParserRegistry {
  def byDataset(dataset: String, parsers: List[RawEventParser]): RawEventParser =
    parsers.find(_.dataset == dataset).getOrElse {
      throw new IllegalArgumentException(s"Missing parser for dataset: $dataset")
    }
}
