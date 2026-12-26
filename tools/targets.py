#!/usr/bin/env python3
"""The build targets used by both the game tests and the release.

Run with an output directory to collect the mod jars and print the CurseForge matrix.
"""
import json
import os
import re
import shutil
import sys
import zipfile

ROOT = os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)), ".."))
LOADER_NAMES = {"fabric": "Fabric", "forge": "Forge", "neoforge": "NeoForge"}


def configured_targets():
    """The nodes settings.gradle.kts declares, in its order."""
    with open(os.path.join(ROOT, "settings.gradle.kts"), encoding="utf-8") as source:
        settings = source.read()
    return [f"{minecraft}-{loader}"
            for minecraft, loaders in re.findall(r'^\s*target\("([^"]+)", (.*)\)$', settings, re.MULTILINE)
            for loader in re.findall(r'"(\w+)"', loaders)]


def properties(path):
    with open(path, encoding="utf-8") as source:
        return dict(line.strip().split("=", 1) for line in source if "=" in line and not line.startswith("#"))


def target_list_problems(targets):
    """Where versions/ disagrees with settings.gradle.kts."""
    versions = os.path.join(ROOT, "blockpilot", "versions")
    # A removed target's folder can stay behind holding only its ignored run and build output.
    folders = {name for name in os.listdir(versions)
               if os.path.exists(os.path.join(versions, name, "gradle.properties"))}
    problems = [f"{name} is in blockpilot/versions but not read from settings.gradle.kts; is its target( line wrapped?"
                for name in sorted(folders - set(targets))]
    problems += [f"{name} is in settings.gradle.kts but has no folder in blockpilot/versions"
                 for name in sorted(set(targets) - folders)]
    if not problems:
        try:
            list(release_groups(targets))
        except ValueError as error:
            problems.append(str(error))
    return problems


def node_dir(target):
    return os.path.join(ROOT, "blockpilot", "versions", target)


def jar_path(minecraft, loader):
    mod_version = properties(os.path.join(ROOT, "blockpilot", "gradle.properties"))["mod_version"]
    return os.path.join(ROOT, "build", "libs", f"blockpilot-{mod_version}+{minecraft}-{loader}.jar")


def contents(path):
    """Compare every file, including loader metadata. Only the build tools' per-node stamps may differ."""
    with zipfile.ZipFile(path) as jar:
        files = {name: jar.read(name) for name in jar.namelist() if not name.endswith("/")}
    manifest = "META-INF/MANIFEST.MF"
    files[manifest] = re.sub(rb"^(Stonecutter-Node-(Project|Version)|Fabric-Minecraft-Version): .*\n", b"",
                             files[manifest], flags=re.MULTILINE)
    return files


def release_label(loader, versions, version_range):
    """A stable range must cover exactly the consecutive patches we built and tested."""
    first, last = versions[0], versions[-1]
    if len(versions) == 1:
        if "-" in first or loader == "vanilla":
            return first
        label = first
        expected = first if loader == "fabric" else f"[{first}]"
    else:
        prefix, patch = first.rsplit(".", 1)
        if versions != [f"{prefix}.{int(patch) + i}" for i in range(len(versions))]:
            raise ValueError(f"{loader} {version_range} has nonconsecutive builds: {versions}")
        label = f"{first}-{last}"
        expected = f">={first} <={last}" if loader == "fabric" else f"[{first},{last}]"
    if version_range != expected:
        raise ValueError(f"{label}-{loader} declares {version_range}, expected {expected}")
    return label


def release_groups(targets):
    # Only nodes explicitly declaring the same Minecraft range can share a release jar.
    groups = {}
    for target in targets:
        props = properties(os.path.join(node_dir(target), "gradle.properties"))
        loader = target.rsplit("-", 1)[1]
        minecraft = props["minecraft_version"]
        key = (loader, props["java_version"], props.get("minecraft_version_range", minecraft))
        groups.setdefault(key, []).append(minecraft)

    for (loader, java, version_range), versions in groups.items():
        yield loader, java, release_label(loader, versions, version_range), versions


def collect(directory):
    targets = configured_targets()
    problems = target_list_problems(targets)
    if problems:
        raise ValueError("\n".join(problems))
    rows = []
    for loader, java, label, versions in release_groups(targets):
        first = versions[0]
        path = jar_path(first, loader)
        if len(versions) > 1:
            common = contents(path)
            for version in versions[1:]:
                other = jar_path(version, loader)
                if contents(other) != common:
                    raise ValueError(f"{path} and {other} differ. Split their Minecraft ranges before release.")
        filename = os.path.basename(jar_path(label, loader))
        shutil.copyfile(path, os.path.join(directory, filename))
        # Vanilla agents and jars built against Minecraft pre-releases ship on GitHub alone.
        if loader != "vanilla" and "-" not in first:
            rows.append({"minecraft": label, "versions": ",".join(versions), "loader": loader,
                         "loader-name": LOADER_NAMES[loader], "java": java,
                         "dependencies": "fabric-api:required" if loader == "fabric" else ""})
    return rows


if __name__ == "__main__":
    print(json.dumps(collect(sys.argv[1])))
