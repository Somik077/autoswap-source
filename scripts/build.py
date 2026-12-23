"""Build and verify the AutoSwap client jars. Requires Python 3.9+ and a JDK."""
import argparse
import json
import os
from pathlib import Path
import shutil
import subprocess
from zipfile import ZipFile

ROOT = Path(__file__).resolve().parents[1]
OUTPUT = ROOT / "build" / "releases"
TARGETS = {
    "1.21": (ROOT / "versions/1.21", 21),
    "1.21.4": (ROOT, 21),
    "1.21.8": (ROOT / "versions/1.21.8", 21),
    "1.21.11": (ROOT / "versions/1.21.11", 21),
    "26.1": (ROOT / "versions/26.1", 25),
}


def verify(path, version):
    with ZipFile(path) as jar:
        manifest = json.loads(jar.read("fabric.mod.json"))
        target = manifest["depends"]["minecraft"].removeprefix("~")
        if manifest["id"] != "autoswap" or target != version:
            raise ValueError(f"Unexpected mod or Minecraft version in {path}")
        if manifest["environment"] != "client" or "fabric-api" not in manifest["depends"]:
            raise ValueError(f"Check Fabric metadata in {path}")
        required = {manifest["icon"], "assets/autoswap/font/autoswap_icons.ttf"}
        for lang in ("en_us", "ru_ru"):
            labels = json.loads(jar.read(f"assets/autoswap/lang/{lang}.json"))
            if not labels.get("autoswap.screen.filter.from_hand"):
                raise ValueError(f"Missing {lang} translations in {path}")
        for names in manifest["entrypoints"].values():
            required.update(name.replace(".", "/") + ".class" for name in names)
        if "autoswap.mixins.json" not in manifest["mixins"]:
            raise ValueError(f"Unregistered mixins in {path}")
        mixins = json.loads(jar.read("autoswap.mixins.json"))
        package = mixins["package"].replace(".", "/")
        required.update(f"{package}/{name}.class" for name in mixins["client"])
        missing = required.difference(jar.namelist())
        if missing or jar.testzip() is not None:
            raise ValueError(f"Invalid jar {path}, missing {sorted(missing)}")


def build(version, offline):
    project, java = TARGETS[version]
    env = os.environ.copy()
    if env.get(f"JAVA_{java}_HOME"):
        env["JAVA_HOME"] = env[f"JAVA_{java}_HOME"]
    wrapper = project / ("gradlew.bat" if os.name == "nt" else "gradlew")
    print(f"Building Minecraft {version} with JDK {java}", flush=True)
    args = [str(wrapper), "--console=plain", "build"]
    if offline:
        args.append("--offline")
    subprocess.run(args, cwd=project, env=env, check=True)
    props = dict(line.split("=", 1) for line in
                 (project / "gradle.properties").read_text(encoding="utf-8").splitlines()
                 if "=" in line and not line.startswith("#"))
    jar = project / "build" / "libs" / f"autoswap-{props['mod_version']}.jar"
    verify(jar, version)
    OUTPUT.mkdir(parents=True, exist_ok=True)
    result = OUTPUT / f"autoswap-{version}.jar"
    shutil.copyfile(jar, result)
    print(f"Verified {result}", flush=True)


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("version", nargs="?", choices=TARGETS, help="Build just one target")
    parser.add_argument("--offline", action="store_true", help="Use the local Gradle cache")
    options = parser.parse_args()
    for target in ([options.version] if options.version else TARGETS):
        build(target, options.offline)
