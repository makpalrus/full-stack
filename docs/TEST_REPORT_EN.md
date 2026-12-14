# QuadLingo Automated Test Report

**Last confirmed successful result:** Maven terminal output provided by the project owner on December 9, 2026.  
**Current source check:** Main and test sources compiled with Java 17 on December 14, 2026. A later test run did not return a Surefire summary, so it is not counted as a new passing run.

## Confirmed successful test run

| Test suite | Tests | Failures | Errors |
|---|---:|---:|---:|
| `GameServiceTest` | 7 | 0 | 0 |
| `UserServiceTest` | 5 | 0 | 0 |
| **Total** | **12** | **0** | **0** |

Result: `BUILD SUCCESS`. Command: `.\mvnw.cmd test`.

## Behavior covered

- Correct game answers add points and update progress; incorrect answers reduce lives.
- Coin-game rewards restore missing lives and enforce completion, full-life, and daily reward limits.
- User service unit tests.

## Limitations

These results cover the listed unit tests only. They do not represent full browser testing, PostgreSQL integration coverage, end-to-end tests for API roles, or a complete security audit. Run `.\mvnw.cmd test` again on the final submission commit and save the complete Surefire summary before the defense.
