#!/usr/bin/env python3
"""Read-only PE32/PE32+ header and import auditor (Python standard library only)."""
from __future__ import annotations

import argparse
import hashlib
import json
import struct
import sys
from pathlib import Path


class PEFormatError(ValueError):
    """Raised when a file is not a structurally valid PE image."""


def _unpack(fmt: str, data: bytes, offset: int, label: str):
    size = struct.calcsize(fmt)
    if offset < 0 or offset + size > len(data):
        raise PEFormatError(f"{label}: field extends beyond file")
    return struct.unpack_from(fmt, data, offset)


def _cstring(data: bytes, offset: int, limit: int = 512) -> str:
    if offset < 0 or offset >= len(data):
        raise PEFormatError("string offset outside file")
    end = data.find(b"\0", offset, min(len(data), offset + limit))
    if end < 0:
        raise PEFormatError("unterminated PE string")
    return data[offset:end].decode("ascii", errors="replace")


def inspect_pe(path: Path) -> dict:
    data = path.read_bytes()
    if len(data) < 0x40 or data[:2] != b"MZ":
        raise PEFormatError("missing DOS MZ header")

    pe_offset = _unpack("<I", data, 0x3C, "e_lfanew")[0]
    if pe_offset + 24 > len(data) or data[pe_offset:pe_offset + 4] != b"PE\0\0":
        raise PEFormatError("missing or truncated PE signature")

    machine, section_count, timestamp, _, _, optional_size, characteristics = _unpack(
        "<HHIIIHH", data, pe_offset + 4, "COFF header"
    )
    optional = pe_offset + 24
    magic = _unpack("<H", data, optional, "optional header magic")[0]
    if magic == 0x10B:
        kind, directory_offset, number_offset = "PE32", 96, 92
        min_optional = 96
    elif magic == 0x20B:
        kind, directory_offset, number_offset = "PE32+", 112, 108
        min_optional = 112
    else:
        raise PEFormatError(f"unsupported optional header magic 0x{magic:04x}")
    if optional_size < min_optional or optional + optional_size > len(data):
        raise PEFormatError("truncated optional header")

    entry_rva = _unpack("<I", data, optional + 16, "entry point")[0]
    image_base = (_unpack("<I", data, optional + 28, "image base")[0]
                  if kind == "PE32" else
                  _unpack("<Q", data, optional + 24, "image base")[0])
    size_image = _unpack("<I", data, optional + 56, "SizeOfImage")[0]
    size_headers = _unpack("<I", data, optional + 60, "SizeOfHeaders")[0]
    subsystem = _unpack("<H", data, optional + 68, "subsystem")[0]
    directory_count = _unpack("<I", data, optional + number_offset, "directory count")[0]
    import_rva = import_size = 0
    if directory_count > 1 and optional_size >= directory_offset + 16:
        import_rva, import_size = _unpack(
            "<II", data, optional + directory_offset + 8, "import directory"
        )

    sections = []
    section_table = optional + optional_size
    if section_table + section_count * 40 > len(data):
        raise PEFormatError("truncated section table")
    for index in range(section_count):
        off = section_table + index * 40
        name = data[off:off + 8].split(b"\0", 1)[0].decode("ascii", errors="replace")
        virtual_size, virtual_address, raw_size, raw_pointer = _unpack(
            "<IIII", data, off + 8, "section header"
        )
        sections.append({
            "name": name, "virtual_address": virtual_address,
            "virtual_size": virtual_size, "raw_pointer": raw_pointer,
            "raw_size": raw_size,
        })

    def rva_to_offset(rva: int) -> int:
        if rva < 0:
            raise PEFormatError("negative RVA")
        if rva < size_headers:
            if rva >= len(data):
                raise PEFormatError("header RVA maps beyond file")
            return rva
        for sec in sections:
            span = max(sec["virtual_size"], sec["raw_size"])
            start = sec["virtual_address"]
            if start <= rva < start + span:
                delta = rva - start
                if delta >= sec["raw_size"]:
                    raise PEFormatError("RVA points to uninitialized section data")
                offset = sec["raw_pointer"] + delta
                if offset >= len(data):
                    raise PEFormatError("RVA maps beyond file")
                return offset
        raise PEFormatError(f"RVA 0x{rva:x} does not map to a section")

    imports = []
    if import_rva:
        descriptor = rva_to_offset(import_rva)
        max_descriptors = min(import_size // 20 + 1, 4096) if import_size else 4096
        for index in range(max_descriptors):
            off = descriptor + index * 20
            original_thunk, _, _, name_rva, first_thunk = _unpack(
                "<IIIII", data, off, "import descriptor"
            )
            if not any((original_thunk, name_rva, first_thunk)):
                break
            dll = _cstring(data, rva_to_offset(name_rva))
            imports.append(dll)
        else:
            raise PEFormatError("import descriptor table has no terminator")

    machine_names = {0x014C: "x86", 0x8664: "x86_64", 0x01C0: "ARM",
                     0x01C4: "ARMv7", 0xAA64: "ARM64"}
    subsystem_names = {2: "Windows GUI", 3: "Windows CUI"}
    return {
        "file": path.name,
        "size_bytes": len(data),
        "sha256": hashlib.sha256(data).hexdigest(),
        "machine": machine,
        "machine_name": machine_names.get(machine, "unknown"),
        "optional_magic": magic,
        "pe_kind": kind,
        "entry_point_rva": entry_rva,
        "image_base": image_base,
        "size_of_image": size_image,
        "subsystem": subsystem,
        "subsystem_name": subsystem_names.get(subsystem, "unknown"),
        "section_count": section_count,
        "sections": sections,
        "imports": sorted(set(imports), key=str.casefold),
    }


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("executable", type=Path)
    parser.add_argument("--json", type=Path, help="Optional JSON report output")
    args = parser.parse_args()
    try:
        report = inspect_pe(args.executable)
    except (OSError, PEFormatError) as exc:
        print(f"PE audit failed: {exc}", file=sys.stderr)
        return 2
    rendered = json.dumps(report, indent=2)
    print(rendered)
    if args.json:
        args.json.parent.mkdir(parents=True, exist_ok=True)
        args.json.write_text(rendered + "\n", encoding="utf-8")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
