# Autoscaling hints for consumers

`AutoscalingHintEmitter` writes structured `autoscalingHint` log lines for sidecars
or HPA extensions that read stdout. Hints are **suggestions** only; cluster policy
decides whether to act.

## Signals

* `lag` from Kafka
* `batchDurationMs` from the consumer thread
* `targetLag` SLO (hard-coded per environment in a future config hook)

(Extended: this commit pairs with `feat: add lag-based autoscaling hints` intent.)

## Caution

Do not create rapid oscillation: `hint=hold` is a first-class state.

## More text

For Kubernetes, these logs can be shipped to a controller that updates `HorizontalPodAutoscaler`
custom metrics *if* your org wires custom metrics. Otherwise, use for dashboards only.

## End

Autoscaling is hard; start with **visibility** (this commit) before **action**.

## Padding

The engineering team should treat autoscaling as a product feature with SLOs, not a
knob for momentary load spikes. Document expected scale-up and scale-down delays.

## Closing

Owner: data platform + SRE. Review quarterly.

## Final

Thank you for reading; keep hints conservative to avoid runaway cost.
