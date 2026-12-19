BeknunBoomRod 1.5.0

Upload the CONTENTS of this ZIP directly to the ROOT of your GitHub repository.
Do not upload the enclosing folder as a nested directory.

Required root layout:
.github/workflows/build.yml
pom.xml
src/main/java/pl/beknun/boomrod/Main.java
src/main/resources/plugin.yml
src/main/resources/config.yml

Build with Java 21 and Maven:
mvn clean package

JAR output:
target/BeknunBoomRod-1.5.0.jar

GitHub Actions uploads an artifact named BeknunBoomRod-JAR.

Command: /boomrod
Permission: boomrod.give (default OP)

Behavior:
- Custom tagged fishing rod, one use after a successful block ray trace.
- Right-click traces up to 45 blocks and triggers visual explosion particles/sound at the hit point.
- Players within 4 blocks have health capped at 4 points (2 hearts), directly bypassing armor calculations.
- Fire is placed in a 3x3 pattern where there is solid ground and air above.
- The effect does not destroy blocks and does not spawn TNT.
