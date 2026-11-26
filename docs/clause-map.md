# Clause-to-phase map

Timed Text Markup Language 2 (TTML2), W3C Recommendation, 8 November 2018. Pinned copy: `references/REC-ttml2-20181108.html`.

TTML1 (Third Edition, 8 November 2018), IMSC 1.1 (8 November 2018), IMSC 1.0.1 (24 April 2018), and the SDP-US Note (5 February 2013) are separate editions. They are cited. This module is about TTML2.

| Construct | Relation | Where it is written |
|---|---|---|
| gUFO | Import | Every reasoned module |
| markup | Import | The spine |
| XSD 1.1 datatypes, 5 April 2012 | Import `xsddt#builtins` at `2d5a1163` | `ontology/time.ttl`. The bibliographic entry is XSD Part 2, 28 October 2004, so the spine IRI is not imported |
| Namespaces in XML 1.0, 8 December 2009 | Import `xmlns#concepts` | `ontology/vocabulary.ttl`. Same edition. Namespace names are that construct |
| XML 1.0, 26 November 2008 | Align | `ontology/alignment.ttl`. Same edition. The element axiom is false for an infoset-only instance |
| XML 1.1, 16 August 2006 | Cite | `ontology/references.ttl`. NameChar only |
| TTML1, IMSC 1.1, IMSC 1.0.1, SDP-US | Cite | `ontology/references.ttl` |

A datatype is a `gufo:Type`. An atomic value is the abstract individual. A timing magnitude is a quality and uses `gufo:hasQualityValue`. A presentation is an event. No placeholder document class is declared.

| Phase | Module | Leaves |
|---|---|---|
| P1 | `ontology/documents.ttl` | 3.1, 4.1, 4.2, 4.3, 8.1.1, A, B.2 |
| P1 | `ontology/vocabulary.ttl` | 5.1 |
| P1 | `ontology/time.ttl` | 12.3.1, 12.4 |
| P1 | `ontology/presentation.ttl` | 3.2.2, 3.2.3 |
| P1 | `ontology/time.ttl` | I.1, I.2, I.3 recorded. The frame and tick mapping is not an OWL axiom |

Later element vocabulary, style attributes, and feature designations are not leaves of this claim.
