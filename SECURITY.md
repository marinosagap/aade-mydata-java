# Security Policy

## Supported versions

Security fixes are made for the latest release.

| Version | Supported |
|---------|-----------|
| 0.2.x   | Yes       |
| Older   | No        |

## Reporting a vulnerability

**Do not open a public issue, pull request or discussion for a security
problem.**

Report it privately through GitHub:
[**Report a vulnerability**](https://github.com/marinosagap/aade-mydata-java/security/advisories/new)
(or open the repository's security tab and choose *Report a vulnerability*). You
need a GitHub account.

Please include:

- the library version and Java version
- what the problem is and what an attacker could do with it
- steps or a small code sample that reproduces it
- a suggested fix, if you have one

Use made-up data. Never send real subscription keys, VAT numbers or invoices.

## What happens next

This project is maintained on a best-effort basis. The maintainer will
acknowledge your report, investigate it and tell you the outcome. If it is
confirmed, a fix is released and an advisory is published, crediting you unless
you prefer otherwise. Please keep the details private until then.

## Scope

In scope are problems in this library, for example:

- credentials leaking through logs, exceptions or redirects
- unsafe XML handling, such as external entity or external schema access
- requests being sent somewhere other than the configured address

Problems in the AADE myDATA service itself should be reported to
[AADE](https://www.aade.gr/mydata); this project is not affiliated with AADE.

## If your credentials were exposed

Replace your subscription key in your AADE account straight away. Removing it
from a file or from Git history is not enough.
