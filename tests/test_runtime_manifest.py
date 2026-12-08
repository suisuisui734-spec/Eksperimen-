import json
import unittest
from pathlib import Path

from tools.validate_runtime_manifest import validate


MANIFEST = Path(__file__).resolve().parents[1] / "runtime" / "runtime-manifest.json"


class RuntimeManifestTests(unittest.TestCase):
    def setUp(self):
        self.data = json.loads(MANIFEST.read_text(encoding="utf-8"))

    def test_repository_manifest_is_valid_but_not_launchable(self):
        self.assertEqual(validate(self.data), [])
        self.assertFalse(self.data["launch_enabled"])

    def test_rejects_wrong_guest_architecture(self):
        self.data["target"]["guest_machine"] = "x86_64"
        self.assertTrue(any("guest_machine" in e for e in validate(self.data)))

    def test_rejects_d3d11_for_revolution_target(self):
        self.data["target"]["graphics_api"] = "Direct3D 11"
        self.assertTrue(any("graphics_api" in e for e in validate(self.data)))

    def test_rejects_launch_before_subsystems_verified(self):
        self.data["launch_enabled"] = True
        self.assertTrue(any("cannot be true" in e for e in validate(self.data)))

    def test_allows_launch_only_when_every_subsystem_is_verified(self):
        self.data["launch_enabled"] = True
        self.data["execution"]["status"] = "verified"
        self.data["graphics"]["status"] = "verified"
        self.data["audio"]["status"] = "verified"
        self.data["input"]["status"] = "verified"
        self.data["steamworks"]["status"] = "verified"
        self.assertEqual(validate(self.data), [])


if __name__ == "__main__":
    unittest.main()
