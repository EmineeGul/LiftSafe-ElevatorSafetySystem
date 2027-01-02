"""Offline JDK 17 worker. The parent passes only canonical, locally rendered tests."""
import os
from uuid import uuid4
import re
from pathlib import Path
import shutil
import subprocess
from tempfile import TemporaryDirectory

from agent import ROOT, Blocked

JAVA = ROOT.parent/"backend/src/main/java/com/liftsafe"
JARS = [
    ("org.junit.jupiter", "5.12.2", "junit-jupiter-api junit-jupiter-engine"),
    ("org.junit.platform", "1.12.2", "junit-platform-commons junit-platform-launcher junit-platform-engine"),
    ("org.apiguardian", "1.1.2", "apiguardian-api"),
    ("org.opentest4j", "1.3.0", "opentest4j"),
    ("org.springframework", "6.2.19", "spring-web spring-core spring-jcl spring-test spring-context spring-tx spring-beans"),
    ("org.springframework.data", "3.5.13", "spring-data-commons spring-data-jpa"),
    ("jakarta.persistence", "3.1.0", "jakarta.persistence-api"),
    ("org.mockito", "5.17.0", "mockito-core"),
    ("net.bytebuddy", "1.17.8", "byte-buddy byte-buddy-agent"),
    ("org.objenesis", "3.3", "objenesis"),
    ("org.seleniumhq.selenium", "4.27.0", "selenium-api"),
]

POLICY = """grant {
 permission java.io.FilePermission "WORK/-", "read";
 permission java.util.PropertyPermission "*", "read";
 permission java.lang.RuntimePermission "accessDeclaredMembers";
 permission java.lang.RuntimePermission "getClassLoader";
 permission java.lang.RuntimePermission "getProtectionDomain";
 permission java.lang.reflect.ReflectPermission "suppressAccessChecks";
};"""


def stage(d):
    repo = Path.home()/".m2/repository"
    (d/"lib").mkdir()
    for group, version, names in JARS:
        for name in names.split():
            jar = repo/group.replace(".", "/")/name/version/f"{name}-{version}.jar"
            if not jar.is_file():
                raise Blocked("BLOCKED:dependency_missing:"+name)
            shutil.copyfile(jar, d/"lib"/jar.name)
    (d/"mockito-extensions").mkdir()
    (d/"mockito-extensions/org.mockito.plugins.MockMaker").write_text("mock-maker-proxy")
    shutil.copyfile(ROOT/"ReviewLauncher.java", d/"ReviewLauncher.java")
    (d/"sandbox.policy").write_text(POLICY.replace("WORK", "/work"), "utf8")


IMAGE = "eclipse-temurin:17-jdk-jammy"
DOCKER = ["docker", "--host", ("npipe:////./pipe/dockerDesktopLinuxEngine"
                              if os.name == "nt" else "unix:///var/run/docker.sock")]

# Only fixed commands go through sh. Fixture values are positional arguments.
WORKER = r"""
set -eu
echo LS_STAGE_isolation >&2
test "$(id -u)" = 65534
test "$(id -G)" = 65534
grep -Eq ' /input ro(,| )' /proc/self/mountinfo
test ! -w /input
test ! -w /input/ReviewTest.java
test -z "${GROQ_API_KEY-}${DATABASE_URL-}${PGPASSWORD-}${JENKINS_URL-}"
test ! -w /tmp
test ! -w /dev/shm
test ! -e /run/docker.sock
test ! -e /run/secrets
test ! -e /input/.env
test ! -w /
test ! -S /var/run/docker.sock
test "$(ls /sys/class/net)" = lo
test ! -e /input/.git
test ! -e /input/backend
test ! -e /input/reports
test ! -e /input/.m2
test ! -e /input/.docker
test ! -e /input/application.properties
if touch /input/.write-test 2>/dev/null || touch /.write-test 2>/dev/null; then exit 1; fi
test "$(stat -f -c %T /work)" = tmpfs
test "$(df -k --output=size /work | tail -1 | tr -d ' ')" = 131072
test -w /work
grep -Eq '^NoNewPrivs:[[:space:]]+1$' /proc/self/status
grep -Eq '^CapEff:[[:space:]]+0+$' /proc/self/status
grep -Eq '^Seccomp:[[:space:]]+2$' /proc/self/status
echo LS_STAGE_limits >&2
cd /sys/fs/cgroup
test "$(cat memory.max)" = 536870912
test "$(cat memory.swap.max)" = 0
test "$(cat pids.max)" = 64
test "$(cat cpu.max)" = "100000 100000"
cd /work
echo LS_STAGE_jdk >&2
javac -version | grep -q '^javac 17[.]'
cp -R /input/* /work/
echo LS_STAGE_compile >&2
javac -J-Xmx192m -proc:none --release 17 -encoding UTF-8 -classpath '.:lib/*' -d . *.java
echo LS_STAGE_junit >&2
exec java -Xmx128m -XX:ActiveProcessorCount=1 -XX:+DisableAttachMechanism \
    -Djava.security.manager -Djava.security.policy==sandbox.policy \
    -Duser.home=. -Djava.io.tmpdir=. -Dfile.encoding=UTF-8 "-Dfixture.accept=$1" \
    -cp '.:lib/*' ReviewLauncher
"""


def docker(*args, timeout=10):
    # Ignore CLI proxy configuration, including authenticated proxy URLs.
    with TemporaryDirectory() as config:
        return subprocess.run([*DOCKER, "--config", config, *args], capture_output=True,
                              timeout=timeout, stdin=subprocess.DEVNULL, encoding="utf8",
                              errors="replace", env={k:v for k,v in os.environ.items()
                                                     if not k.startswith("DOCKER_")})


def invoke(d, fixture):
    name = "ls-review-" + uuid4().hex
    try:
        image = docker("image", "inspect", "--format", "{{.Id}}", IMAGE)
        digest = image.stdout.strip()
        if image.returncode or not re.fullmatch("sha256:[a-f0-9]{64}", digest):
            raise Blocked("BLOCKED:docker_or_image")
        limits = ("--pull=never", "--network=none", "--ipc=none",
                  "--user=65534:65534", "--cap-drop=ALL", "--security-opt=no-new-privileges",
                  "--read-only", "--cpus=1", "--memory=512m", "--memory-swap=512m",
                  "--pids-limit=64", "--log-driver=none", "--cgroupns=private")
        staging = name+"-input"
        try:
            # Avoid binding a private SYSTEM temp directory. Only
            # the client reads it. This holder never starts and owns one anonymous volume.
            created = docker("create", "--name", staging, *limits,
                             "--mount", "type=volume,dst=/input,volume-nocopy",
                             "--entrypoint=/usr/bin/false", digest)
            if created.returncode:
                raise Blocked("BLOCKED:input_create")
            if docker("cp", str(d)+"/.", staging+":/input").returncode:
                raise Blocked("BLOCKED:input_copy")
            result = docker(
                "run", "--name", name, *limits, "--volumes-from", staging+":ro",
                "--tmpfs", "/work:rw,noexec,nosuid,nodev,size=128m,uid=65534,gid=65534,mode=700",
                "--workdir=/work", "--entrypoint=/usr/bin/env", digest,
                "-i", "HOME=/work", "TMPDIR=/work", "PATH=/opt/java/openjdk/bin:/usr/bin:/bin",
                "timeout", "-k", "2", "30", "sh", "-c", WORKER, "review", fixture, timeout=45)
        finally:
            try:
                if docker("rm", "-fv", name).returncode:
                    raise Blocked("BLOCKED:cleanup:" + name)
            finally:
                if docker("rm", "-fv", staging).returncode:
                    raise Blocked("BLOCKED:cleanup:" + staging)
        if result.returncode:
            stages = re.findall(r"^LS_STAGE_(isolation|limits|jdk|compile|junit)$", result.stderr or "", re.M)
            error = Blocked("BLOCKED:container_execution")
            error.diagnostic = dict(stage=stages[-1] if stages else "startup", exit_code=result.returncode)
            raise error
        return result.stdout.strip()
    except (OSError, subprocess.SubprocessError) as exc:
        raise Blocked("BLOCKED:docker_unavailable") from exc


def check(kind, source, *, broken=None):
    with TemporaryDirectory(prefix="ls-review-") as temp:
        d = Path(temp).resolve() / "input"
        d.mkdir()
        stage(d)
        files = []
        if kind == "mockito":
            files = ["service/RolServisi", "repository/RolRepository", "entity/Rol",
                     "exception/KayitBulunamadiException"]
            before, after = "return rolRepository.existsByAd(", "return !rolRepository.existsByAd("
        elif kind == "selenium":
            jsx = (ROOT.parent/"frontend/src/components/ArizaKanitlari.jsx").read_text("utf8")
            values = re.findall(r'<input type="file" multiple accept="([.a-z,]+)"', jsx)
            if len(values) != 1:
                raise Blocked("ui_fixture")
            before, after = values[0], values[0].replace(".pdf", ".txt")
        else:
            files = ["service/DosyaBicimi", "exception/AsansorApiException"]
            before, after = (("sonEk <= 6", "sonEk < 6") if kind == "junit" else
                             ("!fotograf && pdf(b)", "pdf(b)"))
        if kind == "junitLongSuffix":
            before, after = "sonEk <= 6", "sonEk <= 7"
        if kind == "repair":
            before, after = "temiz.length() > 255", "temiz.length() > 355"
        for file in files:
            shutil.copyfile(JAVA/(file+".java"), d/(Path(file).name+".java"))
        for mutant in ((None, False, True) if broken else (False, True)):
            (d/"ReviewTest.java").write_text(broken if mutant is None else source, "utf8")
            if mutant:
                if before == after:
                    raise Blocked("no_mutation")
                if files:
                    file = d/(Path(files[0]).name+".java")
                    text = file.read_text("utf8")
                    if text.count(before) != 1:
                        raise Blocked("mutation_target")
                    file.write_text(text.replace(before, after), "utf8")
            if os.name == "posix":
                # Permit the container UID to traverse this private staging tree.
                # The parent temporary directory remains owner-only.
                d.chmod(0o755)
                for entry in d.rglob("*"):
                    entry.chmod(0o755 if entry.is_dir() else 0o644)
            try:
                result = invoke(d, "" if files else (after if mutant else before))
            except Blocked as error:
                if hasattr(error, "diagnostic"):
                    error.diagnostic["mutation"] = bool(mutant)
                raise
            if mutant is None:
                if result != "ASSERTION":
                    raise Blocked("failure_not_reproduced")
                continue
            if result != ("ASSERTION" if mutant else "PASS"):
                raise Blocked("mutation_survived" if mutant else "baseline_failed")
