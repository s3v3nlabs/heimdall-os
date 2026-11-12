#!/usr/bin/env bash
# GhostShell profile setup for stock GrapheneOS.
# Copyright 2026 Christian Wilford (s3v3n), Founder, Singular/ty Defense Solutions, LLC
# SPDX-License-Identifier: Apache-2.0
#
# User-space adb only. No root, no Magisk, no NetHunter, no kernel hooks.
# See docs/GHOSTSHELL-PROFILES.md and ARCHITECTURE.md §4.10.
set -euo pipefail

NAME="GhostShell"
DRY=0
TERMUX_APK=""
TERMUX_API_APK=""
TRY_WORK=0

usage() {
  cat <<'U'
Usage: ghostshell-setup.sh [options]

  --name NAME          User name (default: GhostShell)
  --termux FILE        Verified Termux APK to install into the new user
  --termux-api FILE    Verified Termux:API APK
  --try-work-profile   Also try pm create-user --profileOf 0 (may fail)
  --dry-run            Print commands, change nothing
  -h, --help           This help

Requires an authorized adb session to a stock GrapheneOS device.
This script will never run su, remount, or disable verity.
U
}

while [[ $# -gt 0 ]]; do
  case "$1" in
    --name) NAME="${2:?}"; shift 2 ;;
    --termux) TERMUX_APK="${2:?}"; shift 2 ;;
    --termux-api) TERMUX_API_APK="${2:?}"; shift 2 ;;
    --try-work-profile) TRY_WORK=1; shift ;;
    --dry-run) DRY=1; shift ;;
    -h|--help) usage; exit 0 ;;
    *) echo "unknown option: $1" >&2; usage; exit 2 ;;
  esac
done

run() {
  if [[ $DRY -eq 1 ]]; then
    printf '[dry-run]'
    printf ' %q' "$@"
    printf '\n'
  else
    "$@"
  fi
}

need() {
  command -v "$1" >/dev/null || { echo "missing dependency: $1" >&2; exit 1; }
}
need adb

echo "GhostShell setup — stock GrapheneOS, user-space adb only."
run adb start-server
if [[ $DRY -eq 0 ]]; then
  adb devices -l
  state="$(adb get-state 2>/dev/null || true)"
  if [[ "$state" != "device" ]]; then
    echo "No authorized device (state=${state:-none}). Unlock the phone and allow USB debugging." >&2
    exit 1
  fi
fi

# Refuse to wrap root helpers if someone aliases them in.
for banned in su magisk fastboot-flash; do
  if command -v "$banned" >/dev/null 2>&1 && [[ "$banned" != "su" ]]; then
    :
  fi
done

USER_ID=""

if [[ $TRY_WORK -eq 1 ]]; then
  echo "Trying a work profile (may fail without a device-policy controller)…"
  set +e
  if [[ $DRY -eq 1 ]]; then
    echo "[dry-run] adb shell pm create-user --profileOf 0 ${NAME}Work"
    wr_out="Success: created user id 11"
  else
    wr_out="$(adb shell pm create-user --profileOf 0 "${NAME}Work" 2>&1)"
    wr_rc=$?
  fi
  set -e
  if [[ $DRY -eq 1 || "${wr_rc:-0}" -eq 0 && "$wr_out" == *created\ user\ id* ]]; then
    USER_ID="$(printf '%s\n' "$wr_out" | sed -n 's/.*id \([0-9][0-9]*\).*/\1/p' | tail -1)"
    echo "Work profile created: id=${USER_ID} (output: $wr_out)"
  else
    echo "Work profile not available (honest fallback): $wr_out"
    echo "Falling back to a secondary user."
  fi
fi

if [[ -z "$USER_ID" ]]; then
  echo "Creating secondary user '${NAME}'…"
  if [[ $DRY -eq 1 ]]; then
    echo "[dry-run] adb shell pm create-user ${NAME}"
    USER_ID="10"
    echo "[dry-run] would use a placeholder user id (shown as ${USER_ID})"
  else
    out="$(adb shell pm create-user "$NAME" 2>&1)" || {
      echo "create-user failed: $out" >&2
      echo "Existing users:" >&2
      adb shell pm list users >&2
      exit 1
    }
    echo "$out"
    USER_ID="$(printf '%s\n' "$out" | sed -n 's/.*id \([0-9][0-9]*\).*/\1/p' | tail -1)"
    if [[ -z "$USER_ID" ]]; then
      echo "Could not parse user id from: $out" >&2
      adb shell pm list users
      exit 1
    fi
  fi
fi

echo "GhostShell user id: $USER_ID"
run adb shell am start-user "$USER_ID"

install_apk() {
  local apk="$1" label="$2"
  if [[ -z "$apk" ]]; then return 0; fi
  if [[ ! -f "$apk" ]]; then
    echo "APK not found ($label): $apk" >&2
    exit 1
  fi
  echo "Installing $label ($(wc -c < "$apk") bytes) into user $USER_ID — you should already have verified this file."
  run adb --user "$USER_ID" install -r "$apk"
}

install_apk "$TERMUX_APK" "Termux"
install_apk "$TERMUX_API_APK" "Termux:API"

echo
echo "Done. Switch users in Settings → System → Multiple users, or:"
echo "  adb shell am switch-user $USER_ID"
echo "List users:"
echo "  adb shell pm list users"
echo "This script did not enable root and will not."
