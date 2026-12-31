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
         "Mutasyon doğrulaması", "Hata analizi", "SQLite hafızası"]
tasks = {"scan":"Çevrimdışı analiz", "agent":"Analiz, üretim ve mutasyon",
         **{k:c.LABEL[k] for k in ("gaps","generate","verify","errors")}}
labels = {"missing":"Eksik","partial":"Kısmi","verified":"Doğrulandı","accepted":"Kabul edildi",
          "rejected":"Reddedildi","skipped":"Atlandı","NOT_RUN":"Çalıştırılmadı"}
colors = {"PASS":"#55dfbf","FAIL":"#fb8094","BLOCKED":"#ffc76a"}
reasons = {
    "incomplete_agent":"Ajan tüm adımları tamamlayamadı.",
    "test_failure":"Uygulama testlerinde hata bulundu.",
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


def launch(task, prior=0):
    try:
        folder, proc = c.start(task, build, prior)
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
usage = batch or errors or report
tokens = usage.get("tokens")
if tokens is None:
    tokens = report.get("known_tokens")
partial = usage.get("unknown_usage") or (report.get("tokens") is None and report.get("known_tokens"))
duration = state.get("seconds")
if choice=="archive" and build:
    match = re.search(rb"<duration>(\d+)</duration>", (c.BUILDS/str(build)/"build.xml").read_bytes())
    if match:
        duration = int(match[1])/1000

st.markdown(f'<div class="kicker">{"JENKINS" if not state else "YEREL İŞLEM"} &nbsp; / &nbsp; #{build or "—"}</div>', unsafe_allow_html=True)
st.title(page)
if not build:
    st.warning("Tamamlanmış LiftSafe-CI-CD arşivi bulunamadı. Manuel işlemler kapalı.")
if state.get("reason"):
    st.warning(state["reason"])


def tests():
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


def action(task):
    st.caption(f"Kaynak #{build} · Sonuçlar ayrı bir yerel kayda yazılır. Jenkins ve uygulama başlatılmaz.")
    allowed = not blocked
    if "generate" in c.PLANS[task]:
        if not os.getenv("GROQ_API_KEY","").strip():
            st.info("Groq anahtarı işlem ortamında yok. Üretim kapalı.")
            allowed = False
        confirm = st.checkbox("Bu işlem için Groq kullanımını onaylıyorum · En fazla 3 çağrı, çağrı başına 2.500 token", disabled=not allowed)
        allowed = allowed and confirm
    prior = 0
    if task=="verify":
        pending = [p for p in manual if (p/"proposal.tmp").is_file() and
                   c.read(p,"state").get("source")==build and c.read(p,"state").get("status")=="PASS"]
        if pending:
            prior = st.selectbox("Bekleyen yerel öneri", pending, format_func=stamp).name
        else:
            st.info("Bekleyen öneri yok. Önce aynı kaynak için yeni test üretin.")
            allowed = False
    if st.button(tasks[task]+" başlat", type="primary", disabled=not allowed):
        launch(task, prior)


if page==pages[0]:
    cols = st.columns(4)
    cols[0].metric("İşlem sonucu" if state else "Quality Gate", status)
    cols[1].metric("JUnit testi", sum(inv["counts"].values()) if inv.get("counts") else "—")
    cols[2].metric("İşlem süresi" if state else "Jenkins süresi", f"{duration:.1f} sn" if duration is not None else "—")
    cols[3].metric("Bilinen token" if partial else "Token", tokens if tokens is not None else "—")
    left,right = st.columns([1.25,1])
    with left, st.container(border=True):
        st.subheader("Gereksinim kapsamı")
        total = sum(counts.values())
        if total:
            st.markdown(f'**{counts.get("verified",0)} / {total}** gereksinim doğrulandı')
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
    selected = st.multiselect("Durum",["missing","partial","verified"],default=["missing","partial"],format_func=labels.get)
    table([{"Gereksinim":x["id"],"Öncelik":x["priority"],"Durum":labels.get(x["status"],x["status"]),
            "Modül":x["module"],"Konu":x["topic"],"Doğrudan kanıt":len(x["evidence"]),
            "Eksik metot":", ".join(x.get("missing_methods",[]))} for x in gaps.get("scenarios",[]) if x["status"] in selected])
elif page==pages[3]:
    action("generate")
    st.subheader("Üretilen testler")
    tests()
elif page==pages[4]:
    action("verify")
    st.subheader("Docker sonucu")
    if proposal:
        st.write("Gereksinim",proposal.get("requirement","—"),"·",proposal.get("kind","—"))
        st.write(labels.get(proposal["status"],proposal["status"]),reasons.get(proposal.get("reason"),proposal.get("reason","")))
        tests()
    else:
        st.caption("Bu kayıtta mutasyon raporu yok.")
elif page==pages[5]:
    action("errors")
    st.subheader("Bulgular")
    for reason in (report.get("reason"),proposal.get("reason") if proposal.get("status")=="rejected" else None):
        if reason:
            st.warning(reasons.get(reason,"Ajan bulgusu")+" · "+reason)
    table([{"Test":x["test"],"Grup":x["group"],"Kategori":x["category"],"İşaretler":", ".join(x["signals"]),
            "Durum":x.get("state","—")} for x in errors.get("failures",[])], "Bu kayıtta JUnit hata bulgusu yok.")
else:
    st.caption("Salt okunur · Her tabloda en fazla 100 kayıt")
    db = st.radio("Bellek", ["Ajan geçmişi","Panel geçmişi"], horizontal=True)
    try:
        rows = c.history(c.HISTORY if db=="Ajan geçmişi" else c.DB)
        for title,data in rows.items():
            st.subheader(title)
            table(data)
        if not rows:
            st.info("Görüntülenecek geçmiş yok.")
    except (sqlite3.Error, OSError):
        st.error("SQLite geçmişi okunamadı.")
