import tempfile
import unittest
from pathlib import Path

from tools.audit_pe import PEFormatError, inspect_pe


def make_minimal_pe(machine=0x014C, magic=0x10B):
    optional_size = 224 if magic == 0x10B else 240
    data = bytearray(0x80 + 4 + 20 + optional_size + 40)
    data[:2] = b"MZ"
    data[0x3C:0x40] = (0x80).to_bytes(4, "little")
    data[0x80:0x84] = b"PE\0\0"
    coff = 0x84
    data[coff:coff + 2] = machine.to_bytes(2, "little")
    data[coff + 2:coff + 4] = (1).to_bytes(2, "little")
    data[coff + 16:coff + 18] = optional_size.to_bytes(2, "little")
    opt = coff + 20
    data[opt:opt + 2] = magic.to_bytes(2, "little")
    data[opt + 16:opt + 20] = (0x1000).to_bytes(4, "little")
    data[opt + 56:opt + 60] = (0x2000).to_bytes(4, "little")
    data[opt + 68:opt + 70] = (2).to_bytes(2, "little")
    section = opt + optional_size
    data[section:section + 5] = b".text"
    data[section + 8:section + 12] = (0x100).to_bytes(4, "little")
    data[section + 12:section + 16] = (0x1000).to_bytes(4, "little")
    data[section + 16:section + 20] = (0x100).to_bytes(4, "little")
    data[section + 20:section + 24] = (section + 40).to_bytes(4, "little")
    return bytes(data)


class AuditPeTests(unittest.TestCase):
    def test_detects_x86_pe32(self):
        with tempfile.TemporaryDirectory() as tmp:
            path = Path(tmp) / "game.exe"
            path.write_bytes(make_minimal_pe())
            report = inspect_pe(path)
            self.assertEqual(report["machine_name"], "x86")
            self.assertEqual(report["pe_kind"], "PE32")
            self.assertEqual(report["section_count"], 1)

    def test_detects_x64_pe32_plus(self):
        with tempfile.TemporaryDirectory() as tmp:
            path = Path(tmp) / "game.exe"
            path.write_bytes(make_minimal_pe(0x8664, 0x20B))
            report = inspect_pe(path)
            self.assertEqual(report["machine_name"], "x86_64")
            self.assertEqual(report["pe_kind"], "PE32+")

    def test_rejects_non_pe(self):
        with tempfile.TemporaryDirectory() as tmp:
            path = Path(tmp) / "bad.exe"
            path.write_bytes(b"not a PE")
            with self.assertRaises(PEFormatError):
                inspect_pe(path)


if __name__ == "__main__":
    unittest.main()
