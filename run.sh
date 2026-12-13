#!/bin/sh
# Starts the console menu. Use "./run.sh --acceptance" to only run the Appendix A scenarios.
cd "$(dirname "$0")"
[ -d out ] || ./build.sh
java -cp out ps.najah.hotelhub.Main "$@"
