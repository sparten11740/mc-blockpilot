"""Checks that a shared release jar cannot advertise an untested patch or hide a different build."""
import tempfile
import unittest
import zipfile
from pathlib import Path

from targets import contents, release_label


class ReleaseTest(unittest.TestCase):
    def test_patch_range(self):
        patches = ["1.21.6", "1.21.7", "1.21.8"]
        for loader, declared in (("fabric", ">=1.21.6 <=1.21.8"), ("neoforge", "[1.21.6,1.21.8]")):
            self.assertEqual("1.21.6-1.21.8", release_label(loader, patches, declared))
            for incomplete in (patches[::2], patches[1:], patches[:1]):
                with self.assertRaises(ValueError):
                    release_label(loader, incomplete, declared)

    def test_only_build_stamps_may_differ(self):
        with tempfile.TemporaryDirectory() as directory:
            path = Path(directory) / "mod.jar"

            def build(version, code=b"code", metadata=b"metadata"):
                with zipfile.ZipFile(path, "w") as jar:
                    jar.writestr("META-INF/MANIFEST.MF", f"Stonecutter-Node-Version: {version}\r\n")
                    jar.writestr("Mod.class", code)
                    jar.writestr("fabric.mod.json", metadata)
                return contents(path)

            reference = build("1.21.9")
            self.assertEqual(reference, build("1.21.10"))
            self.assertNotEqual(reference, build("1.21.10", code=b"other"))
            self.assertNotEqual(reference, build("1.21.10", metadata=b"other"))
