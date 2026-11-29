#!/usr/bin/env bash
# Adds a database from database/pg_service.conf to DBeaver as a saved connection.
# Passwords come from ~/.pgpass, never from this repo. Without a matching ~/.pgpass entry,
# DBeaver asks for the password on first connect.
# Run once per service and machine (running it again adds a duplicate):
#   database/dbeaver-create-connection.sh               adds who-am-i--local
#   database/dbeaver-create-connection.sh <service>     adds another service, e.g. who-am-i--test
#   database/dbeaver-create-connection.sh --list        lists the services in the file
set -o errexit -o nounset -o pipefail

service_file="$(dirname "$0")/pg_service.conf"
pgpass_file="${PGPASSFILE:-$HOME/.pgpass}"
default_service="who-am-i--local"
dbeaver_app="/Applications/DBeaver.app"
dbeaver_executable="$dbeaver_app/Contents/MacOS/dbeaver"

# Prints every [section] name in the service file
list_services() {
  sed -n 's/^\[\(.*\)\]$/\1/p' "$service_file"
}

# Prints the value of one key in the chosen [service] section (lines must be key=value, no spaces)
value() {
  awk -F= -v section="[$service]" -v key="$1" '
    $0 == section { in_section = 1; next }
    /^\[/         { in_section = 0 }
    in_section && $1 == key { print $2; exit }
  ' "$service_file"
}

# Succeeds when ~/.pgpass has an entry for host:port:database:user ("*" matches anything)
has_pgpass_entry() {
  [[ -f "$pgpass_file" ]] || return 1
  awk -F: -v host="$host" -v port="$port" -v db="$dbname" -v user="$user" '
    /^#/ { next }
    ($1 == host || $1 == "*") && ($2 == port || $2 == "*") &&
    ($3 == db || $3 == "*") && ($4 == user || $4 == "*") { found = 1; exit }
    END { exit !found }
  ' "$pgpass_file"
}

if [[ "${1:-}" == "--list" ]]; then
  list_services
  exit 0
fi

if [[ ! -x "$dbeaver_executable" ]]; then
  echo "DBeaver not found at $dbeaver_app" >&2
  exit 1
fi

service="${1:-$default_service}"

if ! list_services | grep --quiet --line-regexp --fixed-strings "$service"; then
  echo "No service [$service] in $service_file. Available services:" >&2
  list_services | sed 's/^/  /' >&2
  exit 1
fi

host="$(value host)"
port="$(value port)"
dbname="$(value dbname)"
user="$(value user)"

if [[ -z "$host" || -z "$port" || -z "$dbname" || -z "$user" ]]; then
  echo "Service [$service] is missing host, port, dbname or user in $service_file" >&2
  exit 1
fi

# One DBeaver -con parameter per line, joined with "|" below (like String.join in Java)
parameters=(
  "name=$service"
  "driver=postgres-jdbc"
  "host=$host"
  "port=$port"
  "database=$dbname"
  "user=$user"
  "prop.currentSchema=$dbname"
  "save=true"
  "connect=false"
)

if has_pgpass_entry; then
  # DBeaver reads the password from ~/.pgpass each time it connects
  parameters+=("auth=postgres_pgpass")
  echo "Using the password from $pgpass_file"
else
  echo "No $pgpass_file entry for $host:$port:$dbname:$user; DBeaver will ask for the password"
fi

connection="$(IFS="|"; echo "${parameters[*]}")"

if pgrep -f "$dbeaver_executable" > /dev/null; then
  # DBeaver is running: its executable hands -con to the running instance and exits.
  # (macOS "open --args" would drop the arguments for an app that is already open.)
  "$dbeaver_executable" -con "$connection"
else
  # DBeaver is not running: start it with the connection
  open -a "$dbeaver_app" --args -con "$connection"
fi

echo "Sent [$service] to DBeaver; check its Connections list"
