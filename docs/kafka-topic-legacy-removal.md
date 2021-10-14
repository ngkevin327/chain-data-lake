# Removal of raw topic alias keys

The `platform.kafka.topic-legacy-aliases` block was a transitional mapping from
early single-chain topic names. All operators and tools now use the canonical
`platform.kafka.topics.*` keys only. The alias block was deleted to avoid
drift where scripts might still point at unprovisioned topic names.

If you have an old shell script, replace:

* `eth-deprecated-blocks` → `ethereum-blocks`
* `eth-deprecated-tx` → `ethereum-transactions`
* `poly-deprecated-blocks` → `polygon-blocks`

The cluster does not create the `raw.*-legacy.*` topics in non-lab accounts.
