# Operator Guide

## First Deployment

1. Confirm the client already uses (or has completed the equivalent of)
   `cloud-itonami-iso3166-jpn` for general Japan market-entry; this repo is
   an agency-specific supplement, not a substitute.
2. Register the client's intake: business type, the specific
   PPC-regulated activity involved, prior filing/compliance
   history in Japan if any.
3. Run the advisor in read-only mode against Personal Information Protection Commission's
   (個人情報保護委員会) published guidance. Run `kbb --backend sci scripts/verify-facts.cljk`
   first: it re-fetches every source the advisor is allowed to cite, and a
   non-zero exit means the guidance underneath has moved.

   Two traps it exists to stop, both measured on these sources. A **repealed**
   Act still answers the e-Gov API with its correct title and law number, so
   citing 行政機関個人情報保護法 — repealed 2022-04-01 and folded into APPI —
   looks verified right up until a client relies on it. And `www.ppc.go.jp`
   serves its **404 page with the full site chrome**, including the
   Commission's address and phone number, so confirming a page by searching
   its body for the address confirms nothing.
4. Compare the checklist against the client's current documentation.
5. Enable gated filing/compliance-draft assistance once the
   Data Protection Compliance Governor contract is trusted; actual submission always
   requires human sign-off.

## Minimum Production Controls

- client-owned data store for compliance documents
- clear provenance (official PPC source citation) for every
  requirement surfaced — the citable set is [`facts.edn`](../facts.edn);
  a law or page not in that register has no spec-basis here, and
  `kbb --backend sci scripts/verify-facts.cljk` re-fetches all of it against the live
  authority (`0` verified / `1` register wrong / `2` could not answer)
- approval workflow for any filing, registration, or compliance-program
  submission
- named referral relationship with Japan-licensed counsel or a registered
  agent for anything beyond checklist/draft assistance
- monthly audit export

## Certification

Certified operators must prove data provenance, audit traceability, that
automated actions cannot bypass the Data Protection Compliance Governor, and a working
referral relationship with Japan-licensed counsel or a registered agent for
whatever licensed representation Japanese law requires for actual
PPC filings.
