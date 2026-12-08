#!/usr/bin/env python3
"""Validate the declared runtime state without implying runtime readiness."""
from __future__ import annotations

import json
import sys
from pathlib import Path
from typing import Any


REQUIRED_PATHS = (
    ("manifest_version",),
    ("target", "guest_format"),
    ("target", "guest_machine"),
    ("target", "graphics_api"),
    ("execution", "translator"),
    ("execution", "translator_host_abi"),
    ("execution", "windows_runtime"),
    ("execution", "windows_guest_abi"),
    ("execution", "status"),
    ("graphics", "status"),
    ("audio", "status"),
    ("input", "status"),
    ("steamworks", "status"),
    ("launch_enabled",),
    ("redistributable_runtime_payload_included",),
)


def get_path(data: dict[str, Any], path: tuple[str, ...]) -> Any:
    value: Any = data
    for key in path:
        if not isinstance(value, dict) or key not in value:
            raise ValueError(f"Missing required field: {'.'.join(path)}")
        value = value[key]
    return value


def validate(data: dict[str, Any]) -> list[str]:
    errors: list[str] = []
    for path in REQUIRED_PATHS:
        try:
            get_path(data, path)
        except ValueError as exc:
            errors.append(str(exc))

    if errors:
        return errors

    expected = {
        ("manifest_version",): 1,
        ("target", "guest_format"): "PE32",
        ("target", "guest_machine"): "i386",
        ("target", "graphics_api"): "Direct3D 9",
        ("execution", "translator"): "Box64",
        ("execution", "translator_host_abi"): "arm64-v8a",
        ("execution", "windows_runtime"): "Wine WoW64",
        ("execution", "windows_guest_abi"): "x86",
    }
    for path, wanted in expected.items():
        actual = get_path(data, path)
        if actual != wanted:
            errors.append(
                f"Invalid {'.'.join(path)}: expected {wanted!r}, got {actual!r}"
            )

    launch_enabled = get_path(data, ("launch_enabled",))
    if not isinstance(launch_enabled, bool):
        errors.append("launch_enabled must be a boolean")
    elif launch_enabled:
        statuses = (
            ("execution", "status"),
            ("graphics", "status"),
            ("audio", "status"),
            ("input", "status"),
            ("steamworks", "status"),
        )
        not_ready = [
            ".".join(path)
            for path in statuses
            if get_path(data, path) != "verified"
        ]
        if not_ready:
            errors.append(
                "launch_enabled cannot be true until all runtime subsystems "
                f"are verified: {', '.join(not_ready)}"
            )

    payload = get_path(data, ("redistributable_runtime_payload_included",))
    if not isinstance(payload, bool):
        errors.append("redistributable_runtime_payload_included must be a boolean")

    return errors


def main(argv: list[str]) -> int:
    manifest = Path(argv[1]) if len(argv) > 1 else Path("runtime/runtime-manifest.json")
    try:
        data = json.loads(manifest.read_text(encoding="utf-8"))
        if not isinstance(data, dict):
            raise ValueError("Manifest root must be a JSON object")
        errors = validate(data)
    except (OSError, json.JSONDecodeError, ValueError) as exc:
        print(f"INVALID: {exc}", file=sys.stderr)
        return 2

    if errors:
        for error in errors:
            print(f"ERROR: {error}", file=sys.stderr)
        return 1

    print("VALID: runtime manifest is internally consistent; this does not test execution.")
    return 0


if __name__ == "__main__":
    raise SystemExit(main(sys.argv))
