 what opencode did :
 
 Installed a full JDK 21 at ~/.jdks/temurin-21 (your Java 21 was JRE-only, so javac was missing and Maven couldn't compile).
- Added ~/.mavenrc so Maven always uses that JDK.
- Fixed the build: the Aliyun mirror had cached a false "missing" for weblaf, so builds must bypass that (-llr).
- Pinned Derby back to 10.14.2.0 in pom.xml (10.17 no longer ships EmbeddedDriver, which broke startup).
- Pointed db.driverlib in ~/unicentaopos.properties to the real Derby jar (backup at ~/unicentaopos.properties.bak).
- Added the required --add-opens Java flags to src/scripts/start.sh (WebLaF/XStream need them on Java 17+).
- Killed a hung mvn clean install from another session (as you approved).
- Built and launched the app — the uniCenta oPOS 5.0 window is open and the Derby database loaded with no errors.
How to re-run
cd ~/Desktop/unicenta-opos/target
./start.sh
How to rebuild after code changes
cd ~/Desktop/unicenta-opos
mvn -o -llr clean package -DskipTests
cd target && ./start.sh
The -o -llr avoids the broken Aliyun cache. I can permanently fix your ~/.m2/settings.xml so a plain mvn clean package works too, if you want.