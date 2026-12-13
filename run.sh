#!/usr/bin/env bash
# Build and run the Smart City app without NetBeans/Ant/sudo.
# Usage: ./run.sh start | stop | build
# Runtimes (Tomcat 10.1, MySQL 8.0, libaio) live in $RUNTIME.
set -euo pipefail

PROJECT="$(cd "$(dirname "$0")" && pwd)"
RUNTIME="${RUNTIME:-$HOME/smart-city-runtime}"
TOMCAT="$RUNTIME/tomcat"
MYSQL="$RUNTIME/mysql"
DATA="$RUNTIME/mysql-data"
SOCK="$RUNTIME/mysql-run/mysql.sock"
APP="$TOMCAT/webapps/scm"          # context path /scm (from web/META-INF/context.xml)
export LD_LIBRARY_PATH="$RUNTIME/libaio/usr/lib/x86_64-linux-gnu:$RUNTIME/libaio/lib/x86_64-linux-gnu${LD_LIBRARY_PATH:+:$LD_LIBRARY_PATH}"

build() {
  echo ">> Building into $APP"
  rm -rf "$APP" && mkdir -p "$APP/WEB-INF/classes" "$APP/WEB-INF/lib"
  cp -r "$PROJECT/web/." "$APP/"
  cp -r "$PROJECT/web/images/." "$APP/"   # pages reference images at the root
  cp "$PROJECT/build/web/WEB-INF/lib/mysql-connector-j-8.2.0.jar" "$APP/WEB-INF/lib/"
  javac --release 11 -nowarn -d "$APP/WEB-INF/classes" \
    -cp "$TOMCAT/lib/servlet-api.jar:$APP/WEB-INF/lib/mysql-connector-j-8.2.0.jar" \
    "$PROJECT"/src/java/*.java
}

start_mysql() {
  # `mysqladmin ping` exits 0 whenever the server is alive, even if auth fails.
  if "$MYSQL/bin/mysqladmin" --no-defaults -uroot -S "$SOCK" ping &>/dev/null; then
    echo ">> MySQL already running"
  else
    echo ">> Starting MySQL on 3306"
    mkdir -p "$RUNTIME/mysql-run"
    nohup "$MYSQL/bin/mysqld" --no-defaults --basedir="$MYSQL" --datadir="$DATA" \
      --port=3306 --bind-address=127.0.0.1 --socket="$SOCK" \
      --pid-file="$RUNTIME/mysql-run/mysqld.pid" --mysqlx=OFF \
      --log-error="$RUNTIME/mysql-run/error.log" >/dev/null 2>&1 &
    for _ in $(seq 30); do
      "$MYSQL/bin/mysqladmin" --no-defaults -uroot -S "$SOCK" ping &>/dev/null && break
      sleep 1
    done
  fi
  # First run: root has no password -> set the one hard-coded in the servlets.
  if "$MYSQL/bin/mysql" --no-defaults -uroot -S "$SOCK" -e 'select 1' &>/dev/null; then
    "$MYSQL/bin/mysql" --no-defaults -uroot -S "$SOCK" \
      -e "ALTER USER 'root'@'localhost' IDENTIFIED BY 'iiits123';"
  fi
  MYSQL_PWD=iiits123 "$MYSQL/bin/mysql" --no-defaults -uroot -S "$SOCK" < "$PROJECT/db/schema.sql"
}

case "${1:-start}" in
  build) build ;;
  start)
    start_mysql
    build
    echo ">> Starting Tomcat on 8080"
    "$TOMCAT/bin/startup.sh" >/dev/null
    echo ">> Open http://localhost:8080/scm/  (logs: $TOMCAT/logs/catalina.out)"
    ;;
  stop)
    "$TOMCAT/bin/shutdown.sh" >/dev/null 2>&1 || true
    "$MYSQL/bin/mysqladmin" --no-defaults -uroot -piiits123 -S "$SOCK" shutdown 2>/dev/null || true
    echo ">> Stopped"
    ;;
  *) echo "Usage: $0 start|stop|build"; exit 1 ;;
esac
