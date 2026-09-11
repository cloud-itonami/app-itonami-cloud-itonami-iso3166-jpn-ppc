# cloud-itonami-iso3166-jpn-ppc

Open ISO 3166 Agency Blueprint for **JPN-PPC**: Personal Information Protection Commission
(個人情報保護委員会, PPC) — a Japan-agency-level LEAF under
the `cloud-itonami-iso3166-jpn` country-level coordinator.

This repository designs a forkable OSS business for an independent
compliance consultant: an already-incorporated operator (typically one
already using `cloud-itonami-iso3166-jpn` for general Japan market entry)
gets a Compliance Advisor + independent **Data Protection Compliance Governor** to
navigate compliance with the Act on the Protection of Personal Information (個人情報の保護に関する法律/個人情報保護法, APPI) for a government contractor handling citizen personal data, data-breach notification obligations, and cross-border data-transfer restrictions relevant to foreign SaaS vendors.

## No robotics premise — digital/data service exemption

Agency-specific compliance navigation is a pure data/software service with
no physical-domain work — the same exemption class as `cloud-itonami-6310`
and `cloud-itonami-gtin-*`. `blueprint.edn` sets
`:itonami.blueprint/robotics false` and `:required-technologies` lists only
real capabilities (`:identity`, `:forms`, `:dmn`, `:bpmn`, `:audit-ledger`),
no `:robotics`.

## Core Contract

```text
operator intake + prior filing/compliance history
        |
        v
Compliance Advisor -> Data Protection Compliance Governor -> compliance draft, or human sign-off
        |
        v
gated filing / registration / compliance-program submission + audit ledger
```

No automated proposal can submit a filing or registration the governor
refuses, suppress a compliance record, or claim a legal conclusion the
governor has not cleared. `:filing/submit` is never in any phase's `:auto`
set — it always requires human sign-off (mirrors `cloud-itonami-M6910`'s
`filing-submit-never-auto-at-any-phase` invariant).

## What this is NOT

- **Not Personal Information Protection Commission (個人情報保護委員会) itself, and not the
  government of Japan.** See [`docs/business-model.md`](docs/business-model.md)
  for the boundary with `com-etzhayyim-ooyake`, `matsurigoto`,
  `com-etzhayyim-toritsugi`, `legal-entity.etzhayyim.com`,
  `cloud-itonami-M6910`, and the country-level `cloud-itonami-iso3166-jpn`.
- **Not legal or tax advice.** Every regulatory claim must cite the
  official PPC source — see [Regulatory sources](#regulatory-sources) — and
  route final filings to Japan-licensed counsel or a registered agent where
  the law requires licensed representation.

## Capability layer

Resolves via [`kotoba-lang/iso3166`](https://github.com/kotoba-lang/iso3166)
(code `JPN-PPC`, `:parent "JPN"`, cross-referenced to ooyake's
`gov.jpn.dataprotection`). Required capabilities:

- :identity
- :forms
- :dmn
- :bpmn
- :audit-ledger

See [`docs/business-model.md`](docs/business-model.md) and
[`docs/operator-guide.md`](docs/operator-guide.md).

## Regulatory sources

`facts.edn` is the register every regulatory claim in this repository has to
cite. It is tx-data, so it loads the same way as every other EDN corpus here:

```clojure
(d/transact conn (edn/read-string (slurp "facts.edn")))
```

`kbb --backend sci scripts/verify-facts.cljk` re-fetches all of it against the live
authority and exits `0` verified / `1` the register is wrong / `2` the run
could not answer. The third code exists because a check that could not run
must not return the same value as a check that ran and found nothing.

Each entry names *which* check establishes it, because they are not
interchangeable:

| `:source/verify` | What it establishes |
|---|---|
| `:e-gov-law-id` | The id resolves through the e-Gov law API to the recorded title, law number, **repeal status and revision status**. HTTP status is never consulted — see below. |
| `:page-identity` | 2xx, **and** the final URL is still the page asked for, **and** the declared charset, **and** the recorded `<title>`. |
| `:page-text` | All of the above, plus every string in `:page/must-contain` — after each needle has been cleared against the host's own 404 page. |

Three measured reasons that shape is not over-engineering. All three were
found on this register's own sources, by asking rather than assuming.

**A repealed Act answers exactly like a live one.** The 令和三年 reform
repealed 行政機関個人情報保護法 and 独立行政法人等個人情報保護法 on
2022-04-01 and folded both into APPI. Ask the e-Gov API about the repealed Act
today and it answers `total_count 1`, with the title and the law number
matching what a citer would have written down. A verifier that compares only
title and number reports **PASS for a statute that has not existed for
years** — and in this policy area those Acts governed precisely the
public-sector data handling this repository advises on. The distinguishing
field is `repeal_status`; it is declared per entry and re-measured. It is
*not* `remain_in_force`, which reads like the answer and is not: live APPI
carries `remain_in_force false`, the same value the repealed Act carries.
The four repealed instruments are kept in the register as
`:source/kind :repealed-statute` with `:law/in-force false`, so the negative
control is a real statute rather than an invented id.

**A needle that is on the 404 page is not a needle.** `www.ppc.go.jp` answers
a real 404, but its 404 body is a full ~35 KB page with the whole site chrome
attached. Measured present *on that 404 page*: 個人情報保護委員会, 〒105-0001,
東京都港区虎ノ門二丁目２－３, 虎ノ門アルセアタワー12階, 03-6457-9680,
令和７年11月25日, 漏えい等, オプトアウト, 認定個人情報保護団体. So "fetch the
access page and look for the postcode" passes on a page that does not exist.
The verifier fetches each host's 404 body once and **fails any
`:page/must-contain` string found on it**, rather than leaving the choice of
needle to care.

**`laws.e-gov.go.jp` cannot be checked as a page at all.**
`/law/415AC0000000057` (real) and `/law/999ZZ9999999999` (invented) both answer
HTTP 200, at the requested URL with no redirect, with 696-byte bodies and the
identical title `e-Gov 法令検索`. Status, final URL *and* title all agree, so
nothing is left for a page check to compare. The host is declared
`:indistinguishable`, page checks on it are refused, and the run re-measures
the indistinguishability — if the host ever starts telling the two apart, the
API-only rule could be revisited and this is what would notice.

The `:host-behaviour` entities are re-measured on **every** run rather than
recorded in a dated comment, because a dated comment becomes a constant the
moment it is written.

`:coverage/not-covered` records what the register does **not** establish: no
article text, no PDF, no claim about what the law *requires* (not the
breach-report window, not the consent exceptions, not the adequacy countries),
no sector guidelines, and nothing about `roueih.ppc.go.jp`, which does not
resolve. Not-cited is recorded as not-cited, never as absent.

### What this register already caught

- `organization.edn` recorded the HQ as **Chiyoda**, `:sourcing
  "authoritative"`, `:last-verified "2026-06-03"`, sourced from Wikidata. The
  Commission moved to **港区虎ノ門** on 令和７年11月25日 — six months *before*
  that verification date. Corrected, with the agency's own access page as
  provenance.
- The first draft of the `ppc.access` entry used a needle copied across from
  the relocation notice that is not on the access page. The first verifier run
  said so. That is the argument for a register whose entries are re-fetched
  rather than reviewed.

## License

AGPL-3.0-or-later.
