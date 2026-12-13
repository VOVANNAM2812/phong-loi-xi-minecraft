# Test report — 2026-12-13

| Gate | Status | Evidence / limitation |
| --- | --- | --- |
| G0 | NOT RUN / incomplete | Exact tuple, artifact hashes and Gradle wrapper not verified; Fabric Maven and Modrinth API inaccessible from shell. |
| G1 | NOT RUN / incomplete | Isolated queue unit test passed below; no Fabric project, remapped JAR or dedicated-server boot. |
| G2 | NOT RUN | No playable game integration. |
| G3 | NOT RUN | No render stack or game playtest. |
| G4 | NOT RUN | No target-hardware benchmark or release. |

## Standalone queue test

On Linux, Java runtime from PyPI `jdk4py==21.0.8.2` in `/tmp/phong-jdk`, Eclipse
batch compiler from npm `@vscjava/java-language-server@0.1.2` in `/tmp/phong-compiler`:

```sh
/tmp/phong-jdk/jdk4py/java-runtime/bin/java -jar /tmp/phong-compiler/unpacked/package/server/plugins/org.eclipse.jdt.core.compiler.batch_*.jar \
  -17 -d /tmp/phong-classes src/main/java/vn/phongloixi/core/DestructionQueue.java \
  src/test/java/vn/phongloixi/core/DestructionQueueTest.java
/tmp/phong-jdk/jdk4py/java-runtime/bin/java -cp /tmp/phong-classes vn.phongloixi.core.DestructionQueueTest
```

Result: compile exit 0; `DestructionQueueTest: PASS`, exit 0. Tests cover capacity, dedup,
FIFO, unloaded/protected positions, inspection/mutation attempt limits, failed mutation,
exception retry, clear and invalid budgets. With an installed JDK, `tools/test_domain.sh`
uses `javac --release 17`; this convenience script was **not run** here (no `javac` installed).

This only checks an isolated data structure with a fake world. It does not test Minecraft
world modification, actor permissions, sweep coverage, global scheduling, tick time, networking,
movement backpressure, rendering, or dedicated server. Do not deploy it as terrain destruction
until integrated and verified. A caller must use one queue per player/dimension, enforce a
shared global cap and fairness, check loaded chunks and permissions without loading, and
revalidate the collision corridor before moving. A scan cursor with its own bounded budget,
backpressure, and cleanup on logout/world unload are still needed. Tick and all world calls
must remain on the server thread. If a world adapter throws after mutating, it must not duplicate
drops on retry.

Kit check: `python3 tools/check_kit.py` — 52 passed, 0 failed, exit 0. This validates only the
kit, not the mod. The previous Arena review is historical; its exact numerical visual estimates,
DH fallback ideas and inferred stack constraints are proposals, not verified implementation facts.
