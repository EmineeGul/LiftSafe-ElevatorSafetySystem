"""Read-only rendering of CI evidence and separately recorded local checks."""
import streamlit as st
import core


def http_failure(row, local=False):
    st.subheader(f"{row.get('requirement')} · {row.get('id')} · {row.get('status')}")
    st.write("Beklenen", row.get("expected", "—"))
    st.write("Gerçek", row.get("actual", "—"))
    signals = row.get("evidence") or {}
    st.caption("HTTP kanıtları")
    st.json(signals)
    cause = "Kök neden doğrulanmadı."
    repair = "İzole ortamda isteği tekrarlayın ve uygulama günlükleriyle karşılaştırın."
    if local:
        cause, repair = row["cause"], row["repair"]
    elif signals.get("disclosed") is True:
        cause += " Başka şirkete ait kayıt yanıtta görüldü."
        repair = "Şirket filtresini ve nesne yetkisini inceleyin. Yetkisiz istekte 404 ve boş içerik bekleyin."
    st.write("**Kök neden**", cause)
    st.write("**Onarım önerisi**", repair)


def deployment(item):
    checks = item.get("checks") or {}
    restored = item.get("rollback_checks") or {}
    rollback = item.get("rollback", "—")
    active = "Doğrulanmadı"
    if rollback == "VERIFIED":
        active = item.get("previous") or restored.get("slot") or active
    elif item.get("status") == "PASS" and checks.get("health") is True:
        active = item.get("version") or active
    st.write("**İşlem sonucu**", item.get("status", "—"), "·", item.get("reason", "—"))
    st.write("**İşlem sonunda aktif sürüm**", active)
    st.write("**SHA (aday)**", item.get("commit") or "Kaydedilmedi")
    st.write("**Sağlık kontrolü**", checks.get("slot") or item.get("slot", "—"),
             health(checks))
    st.write("**Rollback**", rollback)
    if restored:
        st.write("**Geri dönüş kontrolü**", restored.get("slot", ""), health(restored))
    with st.expander("Kontrol ayrıntıları"):
        st.json({"aday": checks, "geri dönüş": restored})


def health(checks):
    if "http" in checks:
        return f"HTTP {checks['http']}"
    return {True: "PASS", False: "FAIL"}.get(checks.get("health"), "Kaydedilmedi")


def local_record(key):
    st.divider()
    st.subheader("Yerel deney · PDD-080-A")
    st.caption("31.12.2026 · İzole ortam · docs/reports/080-A-jenkins.md")
    record = core.read(core.AGENT.parent / "docs/reports", "080-A-local").get(key)
    if not record:
        st.warning("Yerel deney kaydı bulunamadı.")
    elif key == "http":
        http_failure(record, local=True)
    else:
        deployment(record)


def history(numbers):
    st.subheader("Jenkins · Blue-green geçmişi")
    st.caption("Her kayıt işlem sonundaki durumu gösterir. Canlı sisteme istek gönderilmez.")
    found = False
    for number in numbers:
        folder = core.BUILDS / str(number) / "archive/ai-agent/reports"
        item = core.read(folder, "deployment")
        if item:
            with st.expander(f"#{number} · {item.get('status')} · {item.get('version') or item.get('reason')}",
                             expanded=not found):
                deployment(item)
            found = True
    if not found:
        st.info("Dağıtım arşivi bulunamadı.")
    local_record("deployment")
