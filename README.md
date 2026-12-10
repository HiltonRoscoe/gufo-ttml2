# gUFO-Timed Text Markup Language 2

A gUFO specification ontology of Timed Text Markup Language 2, W3C Recommendation, 8 November 2018. Namespace `https://hiltonroscoe.com/ns/gufo/ttml2#`. Turtle prefix `ttml2`.

The pinned edition is `references/REC-ttml2-20181108.html`. TTML1 (Third Edition, 8 November 2018), IMSC 1.1 (8 November 2018), IMSC 1.0.1 (24 April 2018), and the SDP-US Note (5 February 2013) are separate editions. They are cited and not imported.

Time coordinates are atomic values of the XSD 1.1 datatypes at commit `2d5a1163de507439da746c42cb012625c5a865ce`. A timing magnitude is a quality. A presentation is an event. A content element aligns with an XML 1.0 element and is not a subclass of it. Namespace names are the Namespaces in XML 1.0 concepts.

The gate is `com.hiltonroscoe.gufo:gufo-harness`. This repository does not vendor gUFO or the gUFO shapes. `Bundled.gufoOntology()` and `Bundled.gufoShapes()` supply them. Manifest and registry terms are `https://hiltonroscoe.com/ns/gufo/coverage#`, prefix `cov`, from `com.hiltonroscoe.gufo:gufo-coverage`. Clause and coverage individuals stay in this namespace. The spine declares `cov:clauseNumber` and does not import the vocabulary. Glossary generation, content-model automata, and infoset lowering are not part of the harness. Add them here only when this specification needs them.


The gate re-extracts each `.html`, `.htm`, `.xhtml`, `.xml`, and `.txt` file in `references/` and compares it with `ontology/extracted-manifest.txt` and `ontology/provisions.tsv`. `gufo-harness-html` is a test dependency. A PDF edition adds `com.hiltonroscoe.gufo:gufo-harness-pdf` and is not part of that comparison.


```powershell
.\ci\gate.ps1
```

The gate is the OWL 2 DL profile, HermiT consistency and coherence, gUFO SHACL, the competency catalog, and a coverage entry for every leaf. `cq/foundational-cq.ttl` and `cq/core-cq.ttl` are the question list. A negative is an inconsistency probe or an asserted `owl:disjointWith`. A phase passes only when all of them pass. Sibling checkouts supply markup, citation, XML 1.0, Namespaces in XML 1.0, and XSD 1.1 datatypes. Set `GUFO_SIBLINGS` when those checkouts are not next to this repository.

Definitions in the Turtle are original wording. `ttml2:specQuote` is declared and unused.

## Event-B

Read with `skills/eventb-spec-reading/SKILL.md` against `references/REC-ttml2-20181108.html`. Markup, XML 1.0, Namespaces in XML 1.0, and XSD 1.1 datatypes are already on `main` and are not restated. Namespaces has no Event-B model. A carrier is a class declared in the module that declares the clause's term, or in a document that module imports.

Clause 8.1.1 is a transition. An omitted `xml:space` on the `tt` element is treated as `default`. The development is `eventb/xml-space-default/`. The clause-by-clause registry is `eventb/xml-space-coverage.ttl`. It does not import a reasoned module, and no reasoned module imports the Event-B coverage vocabulary.

The validity prune and the clock, tick, media, epoch, real-time, drop-frame, and SMPTE arithmetic stay recorded. The checker rejects those assignments, so the development does not replace them with a phase.

When the gate fails, use `skills/ontology-inconsistency-triage/`. Fix a modeling error. Stop when the specification text does not force the reading.


```
references/                    pinned edition (PDF files are gitignored)
ontology/foundational.ttl      spine. Imports gUFO and markup. No domain class
ontology/load.ttl              import closure: spine, XSD 1.1 builtins, namespace concepts, citation
ontology/documents.ttl         document instances, elements, document types, encodings
ontology/vocabulary.ttl        TTML namespace names
ontology/time.ttl              time expressions, atomic coordinates, timing qualities
ontology/presentation.ttl      presentation and transformation events
ontology/alignment.ttl         markup:alignsWith XML 1.0
ontology/references.ttl        citation records
ontology/clauses.ttl           leaf manifest
ontology/coverage.ttl          one Coverage- entry per leaf
eventb/xml-space-default/      Camille context, abstract machine, concrete machine
eventb/xml-space-coverage.ttl  clause-by-clause Event-B registry
ontology/extracted-manifest.txt  re-extraction of references/
ontology/provisions.tsv        requirement rows from that extraction
cq/                            competency-question catalogs the gate executes
docs/clause-map.md             clause to phase map, written before any class
tests are under src/test/java
skills/ontology-inconsistency-triage/
ci/gate.ps1
```

Write the clause map before adding a class. Generation declares no domain class. Do not fill the empty spine with a `gufo:Kind` of `gufo:Object`. For each construct that also exists in another ontology, record import, subclass, alignment, citation, or a shared third ontology in the module comment before the axiom. Modules of this specification import one another. Do not add classes to another specification's namespace.

Each later phase is one module, one A-box, one catalog, and one gate test. A normative production is encoded, or recorded with a rationale that names an expressivity limit.
