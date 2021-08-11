package io.kevinng.blockdata.core.alerting

/**
  * Separates human-readable notification bodies from failure detectors so detectors
  * stay pure and templates can be swapped for Slack vs email vs PagerDuty formats.
  */
object AlertBodyRenderer {
  val SlackMaxChars: Int = 3000

  def slackMarkdown(
      title: String,
      details: List[String],
      runbookUrl: String
  ): String = {
    val body = details.map(d => s"• $d").mkString("\n")
    val s = s"""*$title*
       |$body
       |<${runbookUrl}|Runbook>""".stripMargin
    if (s.length > SlackMaxChars) s.take(SlackMaxChars) + "\n…(truncated)" else s
  }

  def pagerDutySummary(
      title: String,
      dedupKey: String
  ): String =
    s"$title key=$dedupKey"

  def emailPlain(
      title: String,
      details: List[String]
  ): String =
    (title :: details).mkString("\n\n")

  def slackWithClass(
      title: String,
      details: List[String],
      runbookUrl: String,
      failureClass: String
  ): String =
    slackMarkdown(s"[$failureClass] $title", details, runbookUrl)

  /** Strips a few markdown-sensitive characters; detectors should stay ASCII-only. */
  def safeDetailLine(
      s: String
  ): String =
    s
      .replaceAll("[\\r\\n\\t]+", " ")
      .replace("*", " ")
      .trim
}
