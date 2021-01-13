package io.kevinng.blockdata.core.logging

object JobLogger {
  def info(context: RunContext, message: String): Unit =
    println(format("INFO", context, message))

  def warn(context: RunContext, message: String): Unit =
    println(format("WARN", context, message))

  def error(context: RunContext, message: String): Unit =
    println(format("ERROR", context, message))

  private def format(level: String, context: RunContext, message: String): String = {
    val window = RunContext.dateWindow(context.startDate, context.endDate)
    s"level=$level job=${context.jobName} chain=${context.chain} dataset=${context.dataset} window=$window message=$message"
  }
}
