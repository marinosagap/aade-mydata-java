# Vendored AADE myDATA XSDs

Version: AADE myDATA v2.0.2
Mirror: https://github.com/firebed/aade-mydata (branch 5.x, directory xsd/)
Origin: AADE myDATA REST API specification.

These files are a runtime artifact. They are bundled so the library can validate
myDATA documents offline. `TransportTypes-v2.0.2.xsd` is included because
`InvoicesDoc-v2.0.2.xsd` includes it; its Java model is deferred to Phase 3B.

Re-vendor from AADE when the schema version changes.
