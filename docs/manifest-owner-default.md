# Default manifest owner

When a dataset manifest omits `owner` or leaves it empty, `ManifestReader` now
supplies the group id `data-platform` so catalog generation and validation do
not fail. Teams should still set a real team id when the dataset is promoted
past experimental.
