#!/bin/sh
#    uniCenta oPOS Touch Friendly Point of Sale designed for Touch Screen
#    Copyright (C) 2009-2017 uniCenta
#    http://sourceforge.net/projects/unicentaopos
#
#    This file is part of uniCenta oPOS.
#
#    uniCenta oPOS is free software: you can redistribute it and/or modify
#    it under the terms of the GNU General Public License as published by
#    the Free Software Foundation, either version 3 of the License, or
#    (at your option) any later version.
#
#    uniCenta oPOS is distributed in the hope that it will be useful,
#    but WITHOUT ANY WARRANTY; without even the implied warranty of
#    MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
#    GNU General Public License for more details.
#
#    You should have received a copy of the GNU General Public License
#    along with uniCenta oPOS.  If not, see <http://www.gnu.org/licenses/>.

DIRNAME=`dirname $0`
CP=$DIRNAME/unicentaopos.jar

CP=$CP:$DIRNAME/locales/
CP=$CP:$DIRNAME/reports/

# Select the library folder
case "`uname -s`" in
    Linux)
    case "`uname -m`" in
    i686) LIBRARYPATH=/lib/Linux/i686-unknown-linux-gnu;;
    ia64) LIBRARYPATH=/lib/Linux/ia64-unknown-linux-gnu;;
    x86_64|amd64) LIBRARYPATH=/lib/Linux/x86_64-unknown-linux-gnu;;
    esac;;
    SunOS)
    case "`uname -m`" in
    sparc32) LIBRARYPATH=/Solaris/sparc-solaris/sparc32-sun-solaris2.8;;
    sparc64) LIBRARYPATH=/Solaris/sparc-solaris/sparc64-sun-solaris2.8;;
    esac;;
Darwin) LIBRARYPATH=/lib/Mac_OS_X;;
CYGWIN*|MINGW32*) LIBRARYPATH=/lib/Windows/i368-mingw32;;
esac

# Prefer the JDK in JAVA_HOME: distro JREs are often headless-only (they ship
# libawt_headless.so but no libawt_xawt.so), which makes the GUI die with
# java.awt.HeadlessException and the process exit silently.
if [ -n "$JAVA_HOME" ] && [ -x "$JAVA_HOME/bin/java" ]; then
    JAVA="$JAVA_HOME/bin/java"
else
    JAVA=java
fi

java_home_of() {
    "$1" -XshowSettings:properties -version 2>&1 | sed -n 's/.*java.home = //p' | head -1
}

has_gui_awt() {
    [ -n "$1" ] \
        && { [ -e "$1/lib/libawt_xawt.so" ] \
             || [ -e "$1/lib/libawt_lwawt.dylib" ] \
             || [ -e "$1/bin/awt.dll" ]; }
}

JAVA_HOME_DETECTED=`java_home_of "$JAVA"`

# If the selected java is headless, look for a graphical JDK (e.g. one
# installed by IntelliJ under ~/.jdks) instead of failing straight away.
if ! has_gui_awt "$JAVA_HOME_DETECTED"; then
    FOUND_GUI_JAVA=""
    # Search user-installed JDKs first, then the distro/other locations.
    for JDK_DIR in "$HOME/.jdks" /usr/lib/jvm /opt/java; do
        [ -d "$JDK_DIR" ] || continue
        CANDIDATES=`ls -1d "$JDK_DIR"/*/bin/java 2>/dev/null | sort -r`
        for CANDIDATE in $CANDIDATES; do
            [ -x "$CANDIDATE" ] || continue
            CANDIDATE_HOME=`java_home_of "$CANDIDATE"`
            if has_gui_awt "$CANDIDATE_HOME"; then
                FOUND_GUI_JAVA="$CANDIDATE"
                break
            fi
        done
        [ -n "$FOUND_GUI_JAVA" ] && break
    done
    if [ -n "$FOUND_GUI_JAVA" ]; then
        echo "NOTE: $JAVA is headless; using $FOUND_GUI_JAVA instead." >&2
        JAVA="$FOUND_GUI_JAVA"
        JAVA_HOME_DETECTED=`java_home_of "$JAVA"`
    fi
fi

if ! has_gui_awt "$JAVA_HOME_DETECTED"; then
    echo "ERROR: $JAVA is a headless Java runtime (no graphical AWT library in $JAVA_HOME_DETECTED)." >&2
    echo "       The POS needs a JDK with graphical support. For example:" >&2
    echo "       JAVA_HOME=\$HOME/.jdks/temurin-21 ./start.sh" >&2
    exit 1
fi

# start uniCenta oPOS
# --add-opens is required on Java 17+ because WebLaF/XStream use reflection
# on JDK internal classes that are strongly encapsulated since Java 17.
JAVA_OPTS="--add-opens java.base/java.util=ALL-UNNAMED \
 --add-opens java.base/java.lang=ALL-UNNAMED \
 --add-opens java.base/java.lang.reflect=ALL-UNNAMED \
 --add-opens java.base/java.text=ALL-UNNAMED \
 --add-opens java.base/java.math=ALL-UNNAMED \
 --add-opens java.base/java.io=ALL-UNNAMED \
 --add-opens java.base/java.net=ALL-UNNAMED \
 --add-opens java.desktop/java.awt.font=ALL-UNNAMED \
 --add-opens java.desktop/javax.swing=ALL-UNNAMED \
 --add-opens java.desktop/java.awt=ALL-UNNAMED"

"$JAVA" $JAVA_OPTS -cp $CP -Xms512m -Xmx1024m -splash:unicenta_splash_dark.png -Djava.library.path=$DIRNAME$LIBRARYPATH -Ddirname.path=$DIRNAME/ com.unicenta.pos.forms.StartPOS