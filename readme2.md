# Local development notes

Environment fixes applied on this machine to get the project building and running:

- Installed a full JDK 21 at `~/.jdks/temurin-21` (the installed Java 21 was JRE-only, so `javac` was missing and Maven could not compile).
- Added `~/.mavenrc` so Maven always uses that JDK.
- Worked around a broken build: the Aliyun mirror had cached a false "missing artifact" for WebLaF, so builds must bypass it (`-o -llr`).
- Pinned Derby back to `10.14.2.0` in `pom.xml` (10.17 no longer ships `EmbeddedDriver`, which broke startup).
- Pointed `db.driverlib` in `~/unicentaopos.properties` to the real Derby jar (backup at `~/unicentaopos.properties.bak`).
- Added the required `--add-opens` Java flags to `src/scripts/start.sh` (WebLaF/XStream need them on Java 17+).
- Built and launched the app: the uniCenta oPOS 5.0 window opens and the Derby database loads without errors.

## How to run

```bash
cd ~/Desktop/unicenta-opos/target
./start.sh
```

## How to rebuild after code changes

```bash
cd ~/Desktop/unicenta-opos
mvn -o -llr clean package -DskipTests
cd target && ./start.sh
```

The `-o -llr` flags avoid the broken Aliyun cache. Fixing `~/.m2/settings.xml` permanently would make a plain `mvn clean package` work as well.

# open insatalled version
/opt/unicenta-opos/bin/unicenta-opos