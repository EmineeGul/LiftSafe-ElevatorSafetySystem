from datetime import datetime
from html import escape
from pathlib import Path
import os
import re
import sqlite3
import sys
import time

import streamlit as st

sys.path.insert(0, str(Path(__file__).resolve().parent))
import core as c
import evidence
sys.path.append(str(c.AGENT))
import proposals
from details import explain, test_sources, module_name, result_name, approved_source, install, recorded_test
supported = {rule[0] for rule in proposals.RULES.values()}

st.set_page_config(page_title="LiftSafe · Ajan merkezi", page_icon="◈", layout="wide")
st.markdown("""<style>
.block-container{max-width:1380px;padding-top:3rem;padding-bottom:3rem}
[data-testid=stSidebar]{background:#0d1624;border-right:1px solid #223043}
[data-testid=stSidebar] [role=radiogroup] label{padding:9px 4px;width:100%;border-radius:9px}
[data-testid=stSidebar] [role=radiogroup] label:has(input:checked){background:#163335;color:#68e6c7}
[data-testid=stMetric]{border:1px solid #263449;background:linear-gradient(135deg,#142033,#101927);
 border-radius:14px;padding:15px 18px;min-height:115px}
[data-testid=stMetricLabel]{color:#a3b7cc}
[data-testid=stMetricValue]{font-size:1.7rem;letter-spacing:-.04em;font-weight:650}
h1,h2,h3{letter-spacing:-.035em}h1{font-size:2rem!important}
.brand{font-weight:800;font-size:24px;letter-spacing:-1px}.brand b,.kicker{color:#60e4c4}
.kicker{font-size:11px;font-weight:700;letter-spacing:2px}
.rail{height:12px;border-radius:6px;overflow:hidden;display:flex;background:#23354d;margin:16px 0}
.rail i{display:block;height:100%}.hint{color:#9fb1c9;font-size:13px}
.pill{display:inline-block;background:#1b2a3e;padding:4px 10px;border-radius:7px;font-size:12px;font-weight:700}
[data-testid=stVerticalBlockBorderWrapper]{border-radius:14px}
</style>""", unsafe_allow_html=True)
pages = ["Genel bakış", "Ajanı çalıştır", "Eksik test analizi", "Yeni test üretimi",
         "Mutasyon doğrulaması", "Hata analizi", "SQLite hafızası", "Dağıtım ve rollback"]
tasks = {"scan":"Çevrimdışı analiz", "agent":"Analiz, üretim ve mutasyon",
         **{k:c.LABEL[k] for k in ("gaps","generate","verify","errors")}}
labels = {"missing":"Eksik","partial":"Kısmi","verified":"Doğrulandı","accepted":"Kabul edildi",
          "rejected":"Reddedildi","skipped":"Atlandı","NOT_RUN":"Çalıştırılmadı"}
colors = {"PASS":"#55dfbf","FAIL":"#fb8094","BLOCKED":"#ffc76a"}
reasons = {
    "incomplete_agent":"Ajan tüm adımları tamamlayamadı.",
    "test_failure":"Uygulama testlerinde hata bulundu.",
    "BLOCKED:input_create":"Docker girdi birimi oluşturulamadı.",
    "BLOCKED:input_copy":"Yalıtılmış test girdileri Docker birimine kopyalanamadı.",
    "BLOCKED:container_execution":"Docker doğrulama işlemi tamamlanamadı.",
    "BLOCKED:docker_or_image":"Docker motoru veya onaylı imaj kullanılamıyor.",
    "unsafe_or_invalid_assertion":"Öneri izinli doğrulama kuralıyla eşleşmedi.",
    "baseline_pass_mutation_killed":"Test özgün kodda geçti ve mutasyonu yakaladı.",
    "no_unique_target":"Yeni ve benzersiz hedef bulunamadı.",
    "call_budget":"Çağrı bütçesi doldu.",
}


def stamp(folder):
    return datetime.fromtimestamp(int(folder.name)/1e9).strftime("%d.%m %H:%M:%S")


def badge(value):
    return f'<span class="pill" style="color:{colors.get(value,"#a5bdd9")}">{escape(str(value))}</span>'


def table(rows, empty="Bu kaynakta kayıt yok."):
    if rows:
        st.dataframe(rows, hide_index=True, width="stretch")
    else:
        st.caption(empty)


def launch(task, prior=0, target=None):
    try:
        folder, proc = c.start(task, build, prior, target)
    except (OSError, ValueError):
        st.error("İşlem başlatılamadı. Jenkins durumunu ve dizin izinlerini kontrol edin.")
        return
    st.session_state.active = (folder, proc)
    st.rerun()


def progress(folder, proc):
    info = c.read(folder, "state")
    plan = c.PLANS[info["task"]]
    done = info["steps"]
    status = info["status"]
    if status in ("QUEUED","RUNNING") and proc.poll() is not None:
        status = "BLOCKED"
    elapsed = info.get("seconds", time.time()-info["start"])
    with st.container(border=True):
        st.markdown(f'{badge(status)} &nbsp; **{tasks[info["task"]]}** · #{info["source"]} · {elapsed:.1f} sn',
                    unsafe_allow_html=True)
        st.progress(len(done)/len(plan), text=f"{len(done)}/{len(plan)} adım tamamlandı")
        st.caption("  ·  ".join(f'{c.LABEL[s["step"]]} {s["seconds"]:.2f} sn' for s in done))
        if status in ("QUEUED","RUNNING"):
            st.write(c.LABEL.get(info.get("current"), "Başlatılıyor…"))
            time.sleep(0.5)
            st.rerun()
        if status == "BLOCKED":
            st.warning(info.get("reason") or "İşlem kesildi.")
        if st.button("Çalışma raporunu aç"):
            del st.session_state.active
            st.session_state.report = folder.name
            st.session_state.source = info["source"]
            st.rerun()


if "active" in st.session_state:
    progress(*st.session_state.active)
    st.stop()

numbers = c.archives()
manual = c.runs()
blocked = c.busy()
with st.sidebar:
    st.markdown('<div class="brand"><b>◈</b> LiftSafe</div><div class="kicker">AI AGENT &nbsp; / &nbsp; KONTROL</div>', unsafe_allow_html=True)
    st.divider()
    page = st.radio("Bölüm", pages, label_visibility="collapsed")
    st.divider()
    build = st.selectbox("Jenkins arşivi", numbers, format_func=lambda n:f"LiftSafe-CI-CD  ·  #{n}", key="source")
    options = {"archive":"Jenkins raporu"}
    for path in manual:
        state = c.read(path,"state")
        if state.get("source")==build:
            options[path.name] = stamp(path)+" · "+state["status"]
    choice = st.selectbox("Görüntülenen kayıt", list(options), format_func=options.get, key="report")
    if st.button("Kayıtları yenile", width="stretch"):
        st.rerun()
    st.caption("●  Manuel işlemler kilitli" if blocked else "●  Yerel mod · Jenkins boşta")
    st.caption("127.0.0.1  /  8501")

folder = c.BUILDS/str(build)/"archive/ai-agent/reports" if choice=="archive" else c.RUNS/choice
get = lambda name: c.read(folder, name)
report, gaps, inv, batch, proposal, state = map(get, ("results","gaps","inventory","scenarios","proposals","state"))
errors = get("failures") or report.get("incidents", {})
counts = gaps.get("counts", {})
scenarios = batch.get("scenarios", [])
observed = {r["id"]:r for r in report.get("results", [])}
status = state.get("status") or report.get("gate","—")
usage = report if "calls" in report else batch or errors or report
tokens = usage.get("tokens")
if tokens is None:
    tokens = report.get("known_tokens")
partial = usage.get("unknown_usage") or (report.get("tokens") is None and report.get("known_tokens"))
duration = state.get("seconds")
if choice=="archive" and build:
    match = re.search(rb"<duration>(\d+)</duration>", (c.BUILDS/str(build)/"build.xml").read_bytes())
    if match:
        duration = int(match[1])/1000

if page != pages[7]:
    st.markdown(f'<div class="kicker">{"JENKINS" if choice=="archive" else "YEREL İŞLEM"} &nbsp; / &nbsp; #{build or "—"}</div>', unsafe_allow_html=True)
st.title(page)
if not build:
    st.warning("Tamamlanmış LiftSafe-CI-CD arşivi bulunamadı. Manuel işlemler kapalı.")
if state.get("reason"):
    st.warning(state["reason"])


def tests():
    if saved := recorded_test(folder, proposal):
        st.success("PDD-094-B · Kullanıcı onayı alındı · Kalıcı kayıt doğrulandı")
        st.write("Groq üretimi · PDD-094-A · Docker testi geçti · Mutasyon yakalandı")
        st.code(saved)
        st.caption("Onay belgesi · docs/prompts/094-B-agent.md · Hedefli Surefire 2/2 · JaCoCo +1 satır ve +1 dal")
    table([{"Test":s["id"],"Gereksinim":s["requirement"],"İşlem":s["action"],"Kural":s["rule"],
            "Beklenen":s["expected"],"Sonuç":observed.get(s["id"],{}).get("status","Çalıştırılmadı"),
            "Süre (ms)":observed.get(s["id"],{}).get("elapsed_ms")} for s in scenarios],
          "Bu kayıtta üretilmiş senaryo yok.")
    java = folder/"review/ReviewTest.java"
    verified = java.is_file()
    if not verified:
        java = folder/"preview.java"
    if java.is_file():
        with st.expander("Doğrulanmış Java testi" if verified else "Üretilen Java adayı · Önizleme"):
            st.code(java.read_text("utf8"), language="java")


def action(task, target=None):
    st.caption(f"Kaynak #{build} · Sonuçlar ayrı bir yerel kayda yazılır. Jenkins ve uygulama başlatılmaz.")
    allowed = not blocked
    if "generate" in c.PLANS[task]:
        if not os.getenv("GROQ_API_KEY","").strip():
            st.info("Groq anahtarı işlem ortamında yok. Üretim kapalı.")
            allowed = False
        confirm = st.checkbox("Bu işlem için Groq kullanımını onaylıyorum · En fazla 3 çağrı, çağrı başına 2.500 token", disabled=not allowed, key=f"consent-{task}-{build}-{target}")
        allowed = allowed and confirm
    prior = 0
    if task=="verify":
        pending = [p for p in manual if (p/"proposal.tmp").is_file() and
                   c.read(p,"state").get("source")==build and c.read(p,"state").get("status")=="PASS"]
        if pending:
            prior = st.selectbox("Bekleyen yerel öneri", pending, format_func=lambda p: stamp(p)+" · "+(c.read(p,"state").get("target") or "Genel")).name
            st.code((c.RUNS/prior/"preview.java").read_text("utf8"), language="java")
        else:
            st.info("Bekleyen öneri yok. Önce aynı kaynak için yeni test üretin.")
            allowed = False
    if st.button(tasks[task]+" başlat", type="primary", disabled=not allowed):
        launch(task, prior, target)


if page==pages[0]:
    cols = st.columns(4)
    cols[0].metric("İşlem sonucu" if state else "Quality Gate", status)
    cols[1].metric("JUnit testi", sum(inv["counts"].values()) if inv.get("counts") else "—")
    cols[2].metric("İşlem süresi" if state else "Jenkins süresi", f"{duration:.1f} sn" if duration is not None else "—")
    cols[3].metric("Bilinen token" if partial else "Token", tokens if tokens is not None else "—")
    source_dir = c.BUILDS/str(build)/"archive/ai-agent/reports"
    py = c.read(source_dir, "python-tests")
    coverage = c.read(source_dir, "results").get("coverage", {}).get("current", {})
    groups = inv.get("counts") or c.read(source_dir, "inventory").get("counts", {})
    st.caption(f"Kaynak #{build} · Birim {groups.get('unit','—')} · Entegrasyon {groups.get('integration','—')} "
               f"· Selenium {groups.get('selenium','—')} · Python {py.get('count','—')} "
               + ("PASS" if py.get("passed") else "FAIL" if py else ""))
    if all(isinstance(coverage.get(k), (float,int)) for k in ("LINE","BRANCH")):
        st.caption(f"JaCoCo #{build} · Satır %{coverage['LINE']:.2f} · Dal %{coverage['BRANCH']:.2f}")
    else:
        st.caption("Bu arşivde JaCoCo özeti yok.")
    left,right = st.columns([1.25,1])
    with left, st.container(border=True):
        st.subheader("Gereksinim kapsamı")
        total = sum(counts.values())
        if total:
            st.markdown(f'**{counts.get("verified",0)} / {total}** izlenebilirlik kaydı doğrulandı')
            st.caption("Metot kayıtları dahildir. Eksik eşleme tek başına test açığı göstermez.")
            bar = ""
            for k,color in zip(("verified","partial","missing"),("#55dfbf","#8a9cff","#ffb566")):
                bar += f'<i style="background:{color};width:{100*counts.get(k,0)/total}%"></i>'
            st.markdown('<div class="rail">'+bar+'</div>',unsafe_allow_html=True)
            for col,k in zip(st.columns(3),("verified","partial","missing")):
                col.caption(labels[k])
                col.markdown(f"### {counts.get(k,0)}")
        else:
            st.caption("Kapsam raporu yok.")
    with right, st.container(border=True):
        st.subheader("Ajan etkinliği")
        st.write("Groq çağrısı", usage.get("calls","—"))
        st.write("Üretilen / çalıştırılan", f"{len(scenarios)} / {len(observed)}" if batch else "—")
        if proposal:
            st.write("Java önerisi",labels.get(proposal.get("status"),"—"))
        reason = proposal.get("reason") or report.get("reason")
        if reason:
            st.caption(reasons.get(reason, reason))
        if partial:
            st.caption("Sağlayıcı tüm çağrılar için token sayısı bildirmedi.")
    if state:
        table([{"Adım":c.LABEL[x["step"]],"Durum":x["status"],"Saniye":x["seconds"]} for x in state["steps"]])
    st.subheader("Test senaryoları")
    tests()
elif page==pages[1]:
    task = st.radio("Çalışma türü", ["scan","agent"], format_func=tasks.get, horizontal=True)
    for i,key in enumerate(c.PLANS[task],1):
        st.write(f"{i:02}  ·  {c.LABEL[key]}")
    st.info("Arşivdeki JUnit kanıtları güncel yerel gereksinimlerle karşılaştırılır. HTTP senaryolarının canlı çalıştırılması ve Quality Gate Jenkins’e aittir.")
    action(task)
    st.subheader("Son yerel işlemler")
    table([{"Zaman":stamp(p),"Kaynak":"#"+str(s["source"]),"İşlem":tasks[s["task"]],"Durum":s["status"],
            "Saniye":s.get("seconds")} for p in manual[:15] if (s:=c.read(p,"state"))])
elif page==pages[2]:
    action("gaps")
    reqs = get("requirements")
    rows = gaps.get("scenarios", [])
    search = st.text_input("Gereksinim, açıklama veya test ara").lower().replace("̇","")
    left, right = st.columns(2)
    selected = left.multiselect("Durum", ["missing","partial","verified"], format_func=labels.get)
    modules = right.multiselect("Modül", sorted({x["module"] for x in rows}), format_func=module_name)
    priorities = left.multiselect("Öncelik", ["P0","P1","P2"])
    categories = right.multiselect("Eksiklik türü", ["Test kaynağı eksik","Kanıt eksik","Başarısız sonuç","Doğrulandı"])
    sources = test_sources()
    matches = []
    for x in rows:
        key = x["id"]
        req = reqs.get(key,{})
        category, why = explain(x,req,sources)
        if ((selected and x["status"] not in selected) or (modules and x["module"] not in modules)
            or (priorities and x["priority"] not in priorities) or (categories and category not in categories)
            or search not in str((x,req,category,module_name(x["module"]))).lower().replace("̇","")):
            continue
        matches.append((x,req,category,why))
    st.caption(f"{len(matches)} / {len(rows)} gereksinim · JUnit sonuçları seçilen kayıttan, kaynak kontrolü güncel yerel testlerden.")
    if matches:
        event = st.dataframe([{"Gereksinim":x["id"],"Öncelik":x["priority"],"Durum":labels[x["status"]],
            "Değerlendirme":cat,"Modül":module_name(x["module"]),"Doğrudan kanıt":len(x["evidence"]),
            "Beklenen davranış":r.get("expected","")} for x,r,cat,_ in matches],
            hide_index=True,on_select="rerun",selection_mode="single-row",key="grid"+str(folder)+str([v[0]["id"] for v in matches]))
        st.caption("Ayrıntılar için bir satıra tıklayın.")
        x,r,cat,why = matches[(event.selection.rows or [0])[0]]
        key = x["id"]
        st.subheader(key+" · "+cat)
        st.write(r.get("expected","Açıklama kayıtlı değil."))
        st.caption(r.get("source",""))
        st.write(why)
        st.write("Eşlenen metot ve sınıflar", ", ".join(r.get("methods",[])+r.get("classes",[])) or "Eşleme yok")
        for title,field in [("Doğrudan testler","evidence"),("Dolaylı testler","indirect")]:
            with st.expander(f"{title} ({len(x[field])})", expanded=field=="evidence"):
                table([{"Test":tid,"Sonuç":result_name(inv.get("tests",{}).get(tid,{}).get("status"))} for tid in x[field]])
        if key in supported:
            st.subheader(key+" için Java testi üret")
            action("generate",key)
        else:
            st.info("Bu gereksinim için izinli Java şablonu yok. Desteklenenler · "+", ".join(sorted(supported)))
elif page==pages[3]:
    action("generate")
    st.subheader("Üretilen testler")
    tests()
elif page==pages[4]:
    action("verify")
    st.subheader("Docker sonucu")
    if proposal:
        if diag := proposal.get("diagnostic"):
            stage = {"startup":"Başlatma","isolation":"Yalıtım","limits":"Kaynak sınırları",
                     "jdk":"JDK ve kopyalama","compile":"Derleme","junit":"JUnit"}.get(diag["stage"],"Bilinmiyor")
            st.warning(f'{stage} · Çıkış kodu {diag["exit_code"]} · '+("Mutasyon" if diag["mutation"] else "Temel test"))
        st.write("Gereksinim",proposal.get("requirement","—"),"·",proposal.get("kind","—"))
        st.write(labels.get(proposal["status"],proposal["status"]),reasons.get(proposal.get("reason"),proposal.get("reason","")))
        tests()
        if choice != "archive" and state.get("status") == "PASS" and proposal.get("status") == "accepted":
            source = approved_source(folder,proposal)
            if source and not recorded_test(folder, proposal):
                st.code(source,language="java")
                consent = st.checkbox("Bu testi backend test kaynaklarına eklemeyi onaylıyorum",key="add"+choice+proposal["sha256"])
                if st.button("Test dosyasını ekle",disabled=blocked or not consent):
                    try:
                        with c.lock():
                            install(folder,proposal,source)
                        st.success("ReviewTest.java eklendi.")
                    except (OSError,ValueError):
                        st.error("Kayıt değişti, Jenkins meşgul veya hedef mevcut. Yazma durduruldu.")
            elif not source:
                st.warning("Test bütünlüğü doğrulanamadı.")
    else:
        st.caption("Bu kayıtta mutasyon raporu yok.")
elif page==pages[5]:
    st.subheader("Seçili kayıt · HTTP hataları")
    failed = [r for r in report.get("results", []) if r.get("status") in ("FAIL","BLOCKED")]
    for row in failed:
        evidence.http_failure(row)
    if not failed:
        st.caption("Bu kayıtta HTTP hata kanıtı yok.")
    evidence.local_record("http")
    st.divider()
    st.subheader("Seçili kayıt · JUnit analizi")
    action("errors")
    st.subheader("Bulgular")
    for reason in (report.get("reason"),proposal.get("reason") if proposal.get("status")=="rejected" else None):
        if reason:
            st.warning(reasons.get(reason,"Ajan bulgusu")+" · "+reason)
    table([{"Test":x["test"],"Grup":x["group"],"Kategori":x["category"],"İşaretler":", ".join(x["signals"]),
            "Durum":x.get("state","—")} for x in errors.get("failures",[])], "Bu kayıtta JUnit hata bulgusu yok.")
elif page==pages[7]:
    evidence.history(numbers)
else:
    st.caption("Yerel SQLite geçmişi · Jenkins arşivinden bağımsız · Her tabloda en fazla 100 kayıt")
    db = st.radio("Bellek", ["Ajan geçmişi","Panel geçmişi"], horizontal=True)
    try:
        rows = c.history(c.HISTORY if db=="Ajan geçmişi" else c.DB)
        for title,data in rows.items():
            st.subheader(title)
            if title == "GitHub PR":
                st.dataframe(data, hide_index=True, width="stretch",
                             column_config={"GitHub": st.column_config.LinkColumn("GitHub")})
            else:
                table(data)
        if not rows:
            st.info("Görüntülenecek geçmiş yok.")
    except (sqlite3.Error, OSError):
        st.error("SQLite geçmişi okunamadı.")
