[简体中文](README.md) | **English**

## Preview and import a review ledger

Open /operations.html and expand the CSV panel after signing in. Columns in this project's template: id, requestRevision, approvedRevision, approvalExpiry, irreversible, distinctApprovers, identityBound.

Download the empty template or the example. Save UTF-8 CSV with a header (reordering is supported). Keep identifiers and decimals as text; use YYYY-MM-DD dates and the listed option codes. Files are limited to 1 MiB and 100 items after merging. The output report is not the input template.

Append refuses existing IDs. Merge uses a case-insensitive ID to update rows or add new ones, preserving unmentioned records. Replace removes absent rows. Check the insert/update/unchanged/removal preview first. Any error blocks the entire import. Download the issue list and correct the source file before trying again.

Confirm destructive changes explicitly. Evaluation is separate; a pinned baseline survives import. Undo restores the previous rows only before further edits or a date change. Reloading or ending the session clears the preview and undo buffer. Files are parsed locally. Running calculations sends business fields to the authenticated service but never posts a transaction. Protect downloaded files. See [ledger-import.js](frontend/public/ledger-import.js).

## Revision-bound tool permits

After a backup run Flyway through V2__tool_permits.sql. The permit desk is in both operator and administrative navigation. Unlike the rule simulator, the server owns the scope, expiry, actor and quota. Approval requires a separate QUALITY or ADMIN login. Staff can only access their own tickets. Reviewers see all applications. No tenant boundary is implied.

Use POST /api/agentsec/permits with externalNo, agent, toolKey, releaseTag, resource, operation, quota, minutes and justification. The validity period starts when the request is submitted. READ is limited to 50 uses and 1,440 minutes; WRITE/REMOVE are limited to one use and 60 minutes. Review using POST /api/agentsec/permits/{id}/review with action, version (current permit revision) and note. GET the same ticket without /review for active options and paginated history.

The owner's trusted client sends a fresh sequenceNo and the exact agent, toolKey, releaseTag, resource and operation to POST /api/agentsec/permits/{id}/check before use. This consumes one credit on ALLOW; retries are denied. See PermitRequestTests. Only act on HTTP 200 with a fresh explicit ALLOW. A failure or missing response is never a grant. The client must authenticate the actual tool version and mandatory downstream access checks. No remote tools, credentials or side effects are provided. Keep secrets out of identifiers and review notes.

## AGENTSEC · Period-to-period exception review

**Shared workstations:** Select **结束本次核算** to clear inputs, baseline, results and credentials from this tab. This does not log out of the main application. Access denial also clears the workspace. Remove any downloaded files separately.

On `/operations.html`, evaluate a batch, pin it, edit the current inputs and evaluate again. Compare by case-insensitive ID and export filtered metric changes as CSV. A missing row is not a resolution. Authenticated POST `/api/operations-review/movement` takes two evaluation inputs (baseline, current), re-evaluates both under the installed rules and never writes business data. Combined limit: 256 KiB, subject to parser limits. Baselines are held only in page memory.

**Input evidence.** Compare matched IDs by normalized input values independently of the decision and computed metrics. Each change includes `inputState` and `inputChanges`. Use ID, input status and decision movement together. CSV labels input vs output and uses current minus baseline for decimal differences. Dates are displayed separately. These are observations, not proof of causation.

## Functional update: Agent execution trace hash chain

Builds a SHA-256 execution trace chain covering sequence, tool name and input/output digests, then compares an independently retained expected root. Hashes are not signatures. Available to signed-in users with editable inputs, explicit validation and JSON export. See [API, examples and limitations](docs/AI_BUSINESS_UPGRADE_20261023.md). No external model calls or automatic business changes. Existing license and contact details are retained.

# ZhuaTech AgentSec

> A source-available enterprise project by [ZhuaTech](https://www.zhuatech.cn/en.html) for enterprise security, identity, compliance, and risk governance.

ZhuaTech AgentSec provides a practical, self-hosted foundation for enterprise security, identity, compliance, and risk governance. It is designed for security, risk, compliance, audit, and platform operations teams, with clear business records, controlled workflows, operational visibility, and auditable actions.

This repository is intended for learning, technical evaluation, and non-commercial collaboration. The included implementation, tests, database resources, and container configuration provide a reproducible starting point for further enterprise adaptation.

**Search topics:** enterprise agentsec, self-hosted agentsec, Java Spring Boot enterprise software, digital transformation.


## Update: Tool approval revision and expiry checks

This release adds an authenticated, structured batch workspace at `/operations.html`, backed by project-specific deterministic calculations, explicit validation, explainable decisions, and CSV/JSON exports. Decimal values are preserved exactly; no external model call is made.

Results are **read-only decision support**, not approvals or posted transactions. The feature does not send payments, sign contracts, destroy records, or control devices, and does not certify the whole application for production. See [the calculation contract and API guide](docs/OPERATIONS-REVIEW.md).
## Product Scope

- **Primary users:** Security, risk, compliance, audit, and platform operations teams.
- **Deployment model:** Self-hosted, with container-based local deployment where supported.
- **Governance baseline:** Role-aware operations, validation, approval boundaries, exception handling, and auditability.
- **Production boundary:** Review security, identity, backup, observability, capacity, and compliance controls before production use.

## Capability Map

- **Operating Unit** — Manage operating unit with ownership, validation, and explicit lifecycle states.
- **User** — Coordinate user through controlled workflows and approval gates.
- **Work Record** — Track work record metrics, exceptions, deadlines, and follow-up actions.
- **Activity Record** — Preserve activity record evidence in searchable, traceable operational history.
- **Review Record** — Expose review record in role-aware user and administration workspaces.
- **Resource Register** — Connect resource register to external systems through configurable integration boundaries.

## Technology Baseline

**Technology stack:** Java 21 · Spring Boot · Vue 3 · Vite · MySQL 8 · Docker Compose

### Repository Layout

- `backend/` — Java backend, domain services, APIs, validation, and automated tests
- `frontend/` — responsive user and administration interfaces
- `deploy/` — deployment and operations resources
- `docs/` — architecture, operations, screenshots, and supporting documentation
- `compose.yaml` — local multi-service orchestration

## Run Locally

```bash
docker compose up -d --build
```

- Review `compose.yaml` before changing published ports, storage paths, or production credentials.

## Verification

Run the checks supported by this repository before changing or deploying it:

```bash
cd backend && mvn test
cd frontend && npm ci && npm run build
```

## Interface Preview

### Agentsec Security Dashboard

![Agentsec Security Dashboard](docs/images/agentsec-security-dashboard.png)

### Agentsec Analyst H5

![Agentsec Analyst H5](docs/images/agentsec-analyst-h5.png)

## Security and Production Readiness

- Never commit real passwords, API keys, tokens, certificates, customer data, or production connection strings.
- Replace all local demonstration credentials and secrets before deployment.
- Apply least privilege, tenant isolation, backup and restore drills, monitoring, rate limiting, and vulnerability management.
- AI-related features must retain human review, provider configuration, traceability, and safe fallback behavior.
- Please report security issues privately through the contact channels below instead of publishing sensitive details.

## Usage and Commercial Licensing

Copyright © 2026 Shanghai Rujing Zhihua Information Technology Co., Ltd.

This project is a publicly available source edition intended solely for personal learning, technical research, and non-commercial communication. Commercial use, paid delivery, resale, hosted commercial services, and commercial derivative distribution require prior written authorization from the copyright holder.

Third-party dependencies remain subject to their respective licenses. Review the repository `LICENSE` and `NOTICE` files before use.

## Commercial Licensing and Enterprise Services

For commercial licensing, private deployment, enterprise customization, software outsourcing, implementation services, FDE outsourcing, OPC technical support, or AI transformation consulting, contact ZhuaTech:

- Email: [han@zhuatech.cn](mailto:han@zhuatech.cn)
- Email: [jack@zhuatech.cn](mailto:jack@zhuatech.cn)
- [WhatsApp: +86 17521234993](https://wa.me/8617521234993)
- Website: [https://www.zhuatech.cn/en.html](https://www.zhuatech.cn/en.html)

## About ZhuaTech

[ZhuaTech](https://www.zhuatech.cn/en.html) is operated by Shanghai Rujing Zhihua Information Technology Co., Ltd. We support small and medium-sized enterprises with digital transformation, AI adoption, enterprise software implementation, custom development, software project outsourcing, FDE services, OPC integration, and long-term technical support.

## Input comparison and versioned snapshots

The existing **Tool approval revision and expiry checks** calculation now supports a two-scenario workspace at `/comparison.html`. Both sides are recalculated with the current domain algorithm, paired by identifier, and shown with added/removed records, field-level changes and exact decimal deltas. Search, filtering, pagination and complete CSV/JSON exports are available. Versioned input snapshots are validated by the authenticated backend before atomic replacement; failed imports keep current input intact.

Snapshots identify the project, input contract and algorithm version. A less restrictive recommendation does not prove lower real-world risk. Input hashes are not signatures, and response actor/time metadata is not a persisted audit log. No model call or business write is added; this is not whole-system production certification. See [the comparison and API guide](docs/INPUT-COMPARISON.md).
