#!/usr/bin/env bash
# Captures README screenshots of the Prism sample on a running phone emulator with Android 13 or newer.
set -euo pipefail
source "$(dirname "$0")/screenshot-lib.sh"

# scene <tab> <text on the screen>
scene() {
  fresh_launch --es scene "$1"
  wait_for_scene "$1"
  # The rain needs a few seconds for the first rings.
  sleep 3
  capture "phone-$1" "$2"
}

install_sample
# The emulator runner turns animations off, and the water would stand still.
adb shell settings put global animator_duration_scale 1

set_night_mode dark
scene foil "Moonlit Fox"
scene water "Koi pond"
scene filters "Duotone"
set_night_mode light
scene blur "Trails"
scene lens "Drag the glass"
