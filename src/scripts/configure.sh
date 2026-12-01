#!/bin/sh
#    uniCenta oPOS Touch Friendly Point of Sale designed for Touch Screen
#    Copyright (c) 2009-2017 uniCenta & previous Openbravo POS works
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

# Prefer the JDK in JAVA_HOME: distro JREs are often headless-only and cannot
# open a window.
if [ -n "$JAVA_HOME" ] && [ -x "$JAVA_HOME/bin/java" ]; then
    JAVA="$JAVA_HOME/bin/java"
else
    JAVA=java
fi

JAVA_HOME_DETECTED=`"$JAVA" -XshowSettings:properties -version 2>&1 | sed -n 's/.*java.home = //p' | head -1`
if [ -n "$JAVA_HOME_DETECTED" ] \
        && [ ! -e "$JAVA_HOME_DETECTED/lib/libawt_xawt.so" ] \
        && [ ! -e "$JAVA_HOME_DETECTED/lib/libawt_lwawt.dylib" ] \
        && [ ! -e "$JAVA_HOME_DETECTED/bin/awt.dll" ]; then
    echo "ERROR: $JAVA is a headless Java runtime (no graphical AWT library in $JAVA_HOME_DETECTED)." >&2
    echo "       Set JAVA_HOME to a JDK with graphical support, e.g. JAVA_HOME=\$HOME/.jdks/temurin-21" >&2
    exit 1
fi

"$JAVA" -cp $CP -splash:unicenta_splash_dark.png com.unicenta.pos.config.JFrmConfig
