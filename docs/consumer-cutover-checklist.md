# Production cutover checklist for new consumers

Use this when an internal team first depends on a gold or domain mart in Athena.

1. **Contract review**  
   * Confirm `schema-version` and `layer` in the dataset manifest.  
   * Open the static discovery page for the table; verify readiness and usage notes.

2. **SLO alignment**  
   * Note `catalog.default-freshness-slo-hours` and whether your dashboard tolerates
     next-day data only.

3. **Query patterns**  
   * Run a narrow `WHERE chain = ? AND ds = ?` smoke query before broad scans.  
   * Save the query in your team’s Athena saved-queries folder (cost attribution).

4. **Failure modes**  
   * Ask for a sample of expected late-arrival behavior; late rows may land in the
     next `ds` partition.  
   * If you join across layers, re-run a silver vs gold count check for your keys.

5. **Ownership**  
   * Add your product owner to the manifest’s `owner` if you are the new sponsor
     for schema questions (requires a manifest PR + review).

6. **Sign-off**  
   * Capture the date, consumer team, and tables in the internal service catalog
     (wiki link) so on-call can route future incidents.
