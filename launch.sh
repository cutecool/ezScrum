#!/bin/bash

SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
if [ -d "$SCRIPT_DIR/dist/ezScrum_Ubuntu" ]; then
  cd "$SCRIPT_DIR/dist/ezScrum_Ubuntu"
else
  cd "$SCRIPT_DIR"
fi

# JDK 8 Jasper AntCompiler requires tools.jar + ant.jar + ant-launcher.jar
CP="start.jar:WebContent/WEB-INF/lib/ant.jar:WebContent/WEB-INF/lib/ant-launcher.jar"
if [ -n "$JAVA_HOME" ] && [ -f "$JAVA_HOME/lib/tools.jar" ]; then
  CP="$CP:$JAVA_HOME/lib/tools.jar"
fi

java -cp "$CP" ntut.csie.ezScrum.web.JettyServer &
