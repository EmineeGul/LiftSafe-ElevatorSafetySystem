"""Offline JDK 17 worker. The parent passes only canonical, locally rendered tests."""
import os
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
                raise Blocked("dependency_missing:"+name)
            shutil.copyfile(jar, d/"lib"/jar.name)
    (d/"mockito-extensions").mkdir()
    (d/"mockito-extensions/org.mockito.plugins.MockMaker").write_text("mock-maker-proxy")
    shutil.copyfile(ROOT/"ReviewLauncher.java", d/"ReviewLauncher.java")
    (d/"sandbox.policy").write_text(POLICY.replace("WORK", d.as_posix()), "utf8")


def invoke(d, compile_step, args):
    binary = shutil.which("javac" if compile_step else "java")
    if not binary:
        raise Blocked("jdk_missing")
    env = {k: os.environ[k] for k in ("SystemRoot", "WINDIR") if k in os.environ}
    env.update(TMP=str(d), TEMP=str(d))
    result = subprocess.run([binary, *args], cwd=d, env=env, capture_output=True, timeout=20,
                            stdin=subprocess.DEVNULL, encoding="utf8", errors="replace")
    if result.returncode:
        raise Blocked("compilation" if compile_step else "sandbox_execution")
    return result.stdout.strip()


def check(kind, source, *, broken=None):
    with TemporaryDirectory(prefix="ls-review-") as temp:
        d = Path(temp).resolve()
        stage(d)
        cp = "." + os.pathsep + "lib/*"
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
            if files or not mutant:
                invoke(d, True, ["-J-Xmx192m", "-proc:none", "--release", "17", "-encoding", "UTF-8",
                                 "-classpath", cp, "-d", ".", *sorted(f.name for f in d.glob("*.java"))])
            result = invoke(d, False, ["-Xmx128m", "-XX:ActiveProcessorCount=1", "-XX:+DisableAttachMechanism",
                            "-Djava.security.manager", "-Djava.security.policy==sandbox.policy",
                            "-Duser.home=.", "-Djava.io.tmpdir=.", "-Dfile.encoding=UTF-8",
                            "-Dfixture.accept="+((after if mutant else before) if not files else ""),
                            "-cp", cp, "ReviewLauncher"])
            if mutant is None:
                if result != "ASSERTION":
                    raise Blocked("failure_not_reproduced")
                continue
            if result != ("ASSERTION" if mutant else "PASS"):
                raise Blocked("mutation_survived" if mutant else "baseline_failed")
