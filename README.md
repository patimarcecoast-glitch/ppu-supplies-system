# Panpacific University – Supplies & Uniform System (Phase 1)
1. MySQL Workbench: open `database/01_schema.sql`, run it (creates `ppu_supplies_db`).
2. Edit `src/main/resources/application.properties` → set `spring.datasource.password`.
3. IDE: open folder as Maven project (JDK 17+), run `SuppliesApplication`, or `mvn spring-boot:run`.
4. Browse http://localhost:8080 — seeded logins: admin/admin123, officer/officer123, head/head123, guard/guard123. Students/faculty/employees self-register.

## Phase 2 – supplies, requests & approval workflow
Run `database/02_phase2_requests.sql` in MySQL Workbench after the Phase 1 script.
Workflow: requester submits → Supplies Officer endorses/rejects → Head of Administration approves/rejects → Officer releases (stock deducted, receipt generated).
Statuses used: Pending, Endorsed, Approved (ready for release), Rejected, Released.

## Phase 3 – uniforms & temporary passes
Run `database/03_phase3_uniforms_passes.sql` in MySQL Workbench.
Officer: Uniforms (categories, uniforms, stock-in by size), Uniform Issuance, read-only Temporary Passes and Verify Pass.
Authorized Personnel (`guard`): review passes (approve with validity dates → pass no. `TP-000001`, or reject), revoke, active passes, verify, history, reports.
Pass status Active/Expired is computed from the validity dates.
