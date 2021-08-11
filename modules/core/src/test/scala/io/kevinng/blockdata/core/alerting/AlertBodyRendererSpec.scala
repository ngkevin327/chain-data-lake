package io.kevinng.blockdata.core.alerting

object AlertBodyRendererSpec {
  def main(args: Array[String]): Unit = {
    val s = AlertBodyRenderer.slackMarkdown("t", List("a", "b"), "https://x")
    assert(s.contains("*t*") && s.contains("•"))
    val t2 = "x" * 5000
    val s2 = AlertBodyRenderer.slackMarkdown(t2, Nil, "u")
    assert(s2.length <= AlertBodyRenderer.SlackMaxChars + 32)
    val pd = AlertBodyRenderer.pagerDutySummary("p", "k1")
    assert(pd.contains("k1"))
    val e = AlertBodyRenderer.emailPlain("e", List("1", "2"))
    assert(e.contains("1"))
    val c = AlertBodyRenderer.slackWithClass("x", List("d"), "u", "ingestion")
    assert(c.contains("ingestion"))
    val d = AlertBodyRenderer.safeDetailLine("a*b\nc\n")
    assert(!d.contains('\n') && !d.contains('*'))
  }
}
