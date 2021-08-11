package io.kevinng.blockdata.ingestion.consumer

import io.kevinng.blockdata.core.logging.RunContext

object ConsumerDrainModeSpec {
  def main(args: Array[String]): Unit = {
    ConsumerDrainMode.resetForTests()
    assert(ConsumerDrainMode.canStartNewPoll)
    ConsumerDrainMode.requestDrain("deploy-123")
    assert(!ConsumerDrainMode.canStartNewPoll)
    assert(ConsumerDrainMode.isDrainRequested)
    assert(ConsumerDrainMode.lastDrainReason.contains("deploy-123"))
    ConsumerDrainMode.logState(RunContext("j", "c", "d", None, None))
    ConsumerDrainMode.resetForTests()
  }
}
