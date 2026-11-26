# Defect log

## SL-001 – problem_user sees the same broken image for every product

| Field | Value |
|---|---|
| Status | Open (demo defect built into Swag Labs) |
| Severity | Major: users cannot tell products apart by picture |
| Priority | Medium: purchases still work, because names and prices are correct |
| Environment | https://www.saucedemo.com, Chrome and Firefox, Windows and Linux (GitHub Actions) |
| Test | `ProblemUserImagesTest.problemUserSeesOwnImageForEachProduct` (group `known-defect`) |

**Steps to reproduce**
1. Open https://www.saucedemo.com
2. Log in with `problem_user` / `secret_sauce`
3. Look at the product images on the Products page

**Expected:** each of the 6 products shows its own image, as it does for `standard_user`.

**Actual:** all 6 products show the same image (`sl-404` placeholder).

**Evidence:** Allure report of the `known-defects` job (category *Known defects*), with the screenshot attached to the failed test.

**When fixed:** move `ProblemUserImagesTest` into `tests/regression` and change its tag to `regression`.
