#!/usr/bin/env bash
set -euo pipefail

BASE_DIR="$(CDPATH= cd -- "$(dirname -- "$0")" && pwd)"
WORKSPACE_DIR="${WORKSPACE_DIR:-$(dirname "$BASE_DIR")}"
VENV_DIR="${VENV_DIR:-$BASE_DIR/.venv}"
MODE="${1:-lab}"
CONSOLE_KERNEL="${2:-groovy}"

KERNEL_REPOS=(
  beakerx_kernel_groovy
  beakerx_kernel_scala
)

if ! command -v java >/dev/null 2>&1; then
  echo "Java 25 is required on PATH." >&2
  exit 1
fi

JAVA_MAJOR="$(java -version 2>&1 | awk -F '[.\"]' '/version/ {print ($2 == 1 ? $3 : $2); exit}')"
if [[ "$JAVA_MAJOR" != "25" ]]; then
  echo "Java 25 is required; found Java $JAVA_MAJOR." >&2
  exit 1
fi

if [[ ! -x "$VENV_DIR/bin/python" ]]; then
  python3 -m venv "$VENV_DIR"
fi

source "$VENV_DIR/bin/activate"
python -m pip install --upgrade pip setuptools
python -m pip install jupyterlab jupyter-console

"$BASE_DIR/gradlew" clean install

for repo in "${KERNEL_REPOS[@]}"; do
  repo_dir="$WORKSPACE_DIR/$repo"
  if [[ ! -d "$repo_dir" ]]; then
    echo "Required kernel repository not found: $repo_dir" >&2
    exit 1
  fi

  case "$repo" in
    beakerx_kernel_groovy)
      distribution_dir="$repo_dir/groovy-dist"
      installer_name=beakerx_kernel_groovy
      ;;
    beakerx_kernel_scala)
      distribution_dir="$repo_dir/scala-dist"
      installer_name=beakerx_kernel_scala
      ;;
    *)
      echo "No distribution mapping for $repo" >&2
      exit 1
      ;;
  esac

  (
    cd "$repo_dir"
    ./gradlew clean build
  )
  python -m pip install --no-deps --no-build-isolation -e "$distribution_dir"
  "$VENV_DIR/bin/$installer_name" install
done

case "$MODE" in
  lab)
    exec jupyter lab
    ;;
  console)
    case "$CONSOLE_KERNEL" in
      groovy|scala)
        exec jupyter console --kernel "$CONSOLE_KERNEL"
        ;;
      *)
        echo "Console kernel must be groovy or scala." >&2
        exit 2
        ;;
    esac
    ;;
  *)
    echo "Usage: $0 [lab|console [groovy|scala]]" >&2
    exit 2
    ;;
esac
