import hashlib
import re
import sqlite3
from contextlib import closing

import core as c
import proposals as p


def module_name(value):
    return {"fault":"Arıza","security":"Güvenlik","maintenance":"Bakım","audit":"Denetim",
            "platform":"Platform","quality":"Kalite","lift":"Asansör","documents":"Belgeler","company":"Şirket",
            "user":"Kullanıcı","report":"Rapor","notification":"Bildirim"}.get(value,value)


def result_name(value):
    return {"pass":"Başarılı","fail":"Başarısız","error":"Hata","skipped":"Atlandı"}.get(value,value or "Bilinmiyor")


def test_sources():
    index = {}
    for tree in ("test","e2e"):
        for file in (c.AGENT.parent/"backend/src"/tree).rglob("*.java"):
            index.setdefault(file.stem,[]).append(file.read_text("utf-8-sig"))
    return index


def explain(x,req,sources):
    if x["status"] == "verified":
        return "Doğrulandı","Eşlenen testlerin tamamı başarılı."
    why = []
    if req.get("evidence_note"):
        why.append(req["evidence_note"])
    elif req.get("mapping_incomplete"):
        why.append("Geçmiş eşlemenin bir bölümü güncel envanterde yok. Kural için yeni kanıt gerekli.")
    absent = []
    for method in x["missing_methods"]:
        cls,_,name = method.rpartition(".")
        if cls and not any(re.search(r"\b"+re.escape(name)+r"\s*[(]",s) for s in sources.get(cls,[])):
            absent.append(method)
    if absent:
        why.append("Yerel Java dosyalarında eşlenen metot bulunamadı. Eşleme eskimiş olabilir. "+", ".join(absent))
    if x["missing_methods"]:
        why.append("JUnit kaydı yok · "+", ".join(x["missing_methods"]))
    if x["nonpassing"]:
        why.append("Başarılı olmayan sonuçlar · "+", ".join(x["nonpassing"]))
    if x["count_mismatch"]:
        if req.get("method_counts"):
            why.append("Metot bazında beklenen çalıştırmalar uyuşmuyor · " + str(req["method_counts"]))
        else:
            why.append(f'Beklenen çalıştırma {req.get("executions")}, bulunan {len(x["evidence"])}.')
    if req.get("classes") or not req.get("methods"):
        why.append("Sınıf veya modül ilişkisi tek başına yeterli değil. Doğrudan metot eşlemesi gerekli.")
    return ("Test kaynağı eksik" if absent else "Başarısız sonuç" if x["nonpassing"] else "Kanıt eksik")," ".join(why)


def approved_source(folder,item):
    kind = item.get("kind")
    if (kind not in p.RULES or item.get("requirement") != p.RULES[kind][0]
            or item.get("job") != "LiftSafe-Panel" or str(item.get("build")) != folder.name
            or item.get("status") != "accepted" or item.get("reason") != "baseline_pass_mutation_killed"
            or (item.get("generated"),item.get("accepted"),item.get("rejected")) != (1,1,0)):
        return None
    try:
        raw = (folder/"review/ReviewTest.java").read_bytes()
        if hashlib.sha256(raw).hexdigest() != item.get("sha256"):
            return None
        with closing(sqlite3.connect(c.DB.as_uri()+"?mode=ro",uri=True)) as db:
            if not db.execute("SELECT 1 FROM proposals WHERE job=? AND build=? AND fingerprint=? AND status='accepted'",
                              (item["job"],item["build"],p.fingerprint(kind))).fetchone():
                return None
        for value in p.RULES[kind][-1]:
            source = p.render(kind,p.BODIES[kind].replace("VALUE",value))
            if raw.decode("utf8").replace("\r\n","\n") == source:
                return source
    except (OSError,sqlite3.Error,UnicodeError):
        return None


def recorded_test(folder, item):
    if (item.get("sha256") != "34faea1cbea04c3eda9a52310c3eadd9559c6abf22f0e90397f39aacf6e5837b"
            or folder.name != "1798878748598787000" or not approved_source(folder, item)):
        return None
    path = c.AGENT.parent/"backend/src/test/java/com/liftsafe/service/DosyaBicimiTest.java"
    method = "uzunDosyaAdindaAltiHarfliUzantiKorunmaz"
    assertion = p.BODIES["junitLongSuffix"].replace("VALUE", "abcdef")
    pattern = r"@Test\s+void\s+" + method + r"\s*\(\s*\)\s*\{\s*" + re.escape(assertion) + r"\s*\}"
    if path.is_file() and re.search(pattern, path.read_text("utf8")):
        return path.stem + "." + method


def install(folder,item,source):
    dest = c.AGENT.parent/"backend/src/test/java/com/liftsafe/service/ReviewTest.java"
    if (not source or folder.parent != c.RUNS or not folder.name.isdecimal() or recorded_test(folder, item)
            or c.read(folder,"state").get("status") != "PASS" or c.read(folder,"proposals") != item
            or approved_source(folder,item) != source or dest.resolve() != dest or c.busy()):
        raise ValueError
    dest.parent.mkdir(parents=True,exist_ok=True)
    with dest.open("x",encoding="utf8") as f:
        f.write(source)
