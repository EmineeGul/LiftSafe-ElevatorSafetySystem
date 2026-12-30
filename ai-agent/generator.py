"""Generate allowlisted proposals only. No application connection."""
import json
from agent import ROOT, Groq, Provider, validate, Blocked

REPORTS = ROOT / "reports"
VERSION = "067-E.1"
# Source text, role, precondition, action, synthetic fixtures, oracle ID, expected.
RULES = {
    "DR-01": ("Kullanıcı, şirket ve rol bağlantılarını saklama",
              "admin", "own", "create", "tech auditor", "links", "stored_company_and_role_equal_input"),
    "NFR-01": ("BCrypt ve süreli, imzalı JWT doğrulaması",
               "user", "invalid", "session", "expired unsigned", "jwt", "no_authenticated_session"),
    "NFR-02": ("Rol ve şirket kapsamı dışındaki erişimi engelleme",
               "tech", "restricted", "manage", "add disable", "role", "denied_and_users_unchanged"),
    "BR-01": ("Hesap ve bağlı şirket aktif olmalı, şirket yöneticisinin şirketi bulunmalı",
              "admin", "inactive", "login", "account company", "active", "login_denied_no_token"),
    "NFR-07": ("Bakım sorgularında şirket izolasyonu, izinli sıralama ve sunucu sayfalaması",
               "admin", "foreign", "list", "first last", "tenant", "no_foreign_maintenance_rows"),
    "AR-03": ("Yetkili CSV ve XLSX aktarımında filtreler korunur",
              "admin", "filtered", "export", "csv xlsx", "filter", "export_equals_filtered_faults"),
    "FR-17": ("Şirket kapsamında salt okunur bakım detayı, plan kopyası, belge erişimi ve filtreli işlem geçmişi.",
              "admin", "foreign", "detail", "maintenance", "maintenance_scope", "own_detail_foreign_hidden"),
    "FR-08": ("Arıza yönetimi",
              "admin", "foreign", "faults", "first", "fault_scope", "own_faults_only"),
    "FR-09": ("Güvenlik denetimleri",
              "admin", "active", "checklist", "active", "audit_template", "active_then_hidden"),
    "FR-01": ("E-posta ve parola ile giriş, oturum bilgisi",
              "admin", "valid", "identity", "own", "session_identity", "own_session_returned"),
    "V-Platform yönetimi": ("Şirketler, abonelik ve paketler, ödeme ve finans kayıtları, sistem izleme ve ayarlar.",
              "admin", "restricted", "finance", "summary", "finance_role", "company_admin_denied"),
}

# Only fixtures backed by executable checks can enter a live batch.
LIVE = {"DR-01": ("tech",), "NFR-01": ("expired",), "NFR-02": ("add",),
        "BR-01": ("company", "account"), "NFR-07": ("first",),
        "FR-17": ("maintenance",), "FR-08": ("first",), "FR-09": ("active",),
        "FR-01": ("own",), "V-Platform yönetimi": ("summary",)}
FIELDS = "id requirement role precondition action data rule".split()
ITEM = dict(type="object", properties={k: {"type": "string"} for k in FIELDS},
            required=FIELDS, additionalProperties=False)
ITEM["properties"]["rule"]["enum"] = [row[5] for row in RULES.values()]
SCHEMA = dict(type="object", properties={"cases": dict(type="array", items=ITEM)},
              required=["cases"], additionalProperties=False)


def select(requirements, inventory, gaps, *, live=False):
    tests = inventory["tests"]
    if not tests or sum(inventory["counts"].values()) != len(tests):
        raise Blocked("inventory")
    candidates = {}
    pinned = {g["id"] for g in gaps["scenarios"] if g.get("regression")}
    if pinned - (LIVE if live else RULES).keys() or len(pinned) > 5:
        raise Blocked("unsupported_regression")
    for gap in gaps["scenarios"]:
        key = gap["id"]
        if key not in pinned and (key not in (LIVE if live else RULES) or not gap["selected"]
                or (not live and gap["priority"] != "P0")
                or gap["status"] not in ("missing", "partial")):
            continue
        if requirements[key]["expected"] != RULES[key][0]:
            raise Blocked("rule_version")
        refs = gap["evidence"] + gap["indirect"]
        if any(t not in tests for t in refs):
            raise Blocked("stale_evidence")
        candidates[key] = (not gap["impacted"], gap["status"] != "missing",
                           not gap["nonpassing"], list(RULES).index(key))
    if live:
        return sorted(candidates, key=lambda k: (k not in pinned, candidates[k]))
    selected = sorted(candidates, key=lambda k: (k not in pinned, candidates[k]))[:5]
    return sorted(selected, key=candidates.get)


def prompt(keys):
    rows = []
    for i, key in enumerate(keys, 1):
        _, role, pre, action, data, rule, _ = RULES[key]
        rows.append(f"S{i} {key} {role} {pre} {action} {data.replace(' ', '|')} rule={rule}")
    return ("Generate one case per row. Copy fields exactly except data: choose ONE option "
            "per row for high risk. Use the exact value after rule=.\n"+" ".join(FIELDS)+"\n"+"\n".join(rows))


def review(keys, cases, *, order=None):
    valid, rejected, seen = [], [], set()
    slots = {key: f"S{i}" for i, key in enumerate(order or keys, 1) if key in keys}
    for n, case in enumerate(cases, 1):
        try:
            validate(ITEM, case)
            key = case["requirement"]
            if key not in slots:
                raise Blocked("unsupported_requirement")
            _, role, pre, action, data, rule, expected = RULES[key]
            if case["id"] != slots[key]:
                raise Blocked("invalid_id")
            if case["rule"] != rule:
                raise Blocked("rule_override")
            if (case["role"], case["precondition"], case["action"]) != (role, pre, action):
                raise Blocked("unauthorized_combination")
            if case["data"] not in data.split():
                raise Blocked("unsafe_or_unsupported_data")
            if key in seen:
                raise Blocked("duplicate")
            seen.add(key)
            valid.append(dict(case, expected=expected, version=VERSION))
        except Blocked as error:
            rejected.append(dict(position=n, reason=str(error)))
    for key in keys:
        if key not in seen:
            rejected.append(dict(requirement=key, reason="missing_valid_case"))
    return valid, rejected


def generate(provider: Provider, folder=REPORTS):
    valid, rejected, metrics = [], [], {}
    try:
        inputs = [json.loads((folder/(name+".json")).read_text("utf8"))
                  for name in ("requirements", "inventory", "gaps")]
        keys = select(*inputs)
        if len(keys) != 5:
            raise Blocked("insufficient_supported_gaps")
        result = provider.generate(prompt(keys), SCHEMA)
        metrics = {k: result[k] for k in ("calls", "tokens", "unknown_usage", "elapsed_ms")}
        if result["status"] != "PASS":
            raise Blocked(result["reason"])
        validate(SCHEMA, result["data"])
        valid, rejected = review(keys, result["data"]["cases"])
    except Blocked as error:
        rejected.append(dict(reason=str(error)))
    except (ValueError, TypeError, KeyError, OSError):
        rejected.append(dict(reason="invalid_input"))
    summary = dict(generation="BLOCKED" if rejected else "GENERATED",
                   application="NOT_RUN", accepted=len(valid), **metrics)
    for name, items in (("scenarios", valid), ("rejected", rejected)):
        (folder/(name+".json")).write_text(json.dumps({**summary, name: items}, indent=2),
                                            encoding="utf8")
    return summary


def completion_schema(keys, missing):
    props = {}
    for key in missing:
        slot = f"S{keys.index(key)+1}"
        _, role, pre, action, data, rule, _ = RULES[key]
        values = (slot, key, role, pre, action, data, rule)
        props[slot] = dict(ITEM, properties={
            field: dict(type="string", enum=value.split())
            for field, value in zip(FIELDS, values, strict=True)})
    return dict(type="object", properties=props, required=list(props), additionalProperties=False)


def complete(folder=REPORTS, transport=None):
    def read(name):
        return json.loads((folder/(name+".json")).read_text("utf8"))

    first, second, previous = map(read, ("067-E-attempt1", "rejected", "scenarios"))
    keys = select(*map(read, ("requirements", "inventory", "gaps")))
    old = previous["scenarios"]
    existing = [item["requirement"] for item in old]
    missing = [key for key in keys if key not in existing]
    calls = first["calls"] + second["calls"]
    if (calls != 2 or previous["calls"] != second["calls"] or len(keys) != 5
            or len(old) != 3 or missing != ["NFR-01", "BR-01"]):
        raise Blocked("completion_state")
    raw = [{field: item[field] for field in FIELDS} for item in old]
    if review(existing, raw, order=keys) != (old, []):
        raise Blocked("invalid_previous_cases")
    schema = completion_schema(keys, missing)
    validate(schema)
    client = Groq(retry=False)
    if transport is not None:
        client.transport = transport
    client.calls = calls
    # Exclusive reservation also preserves the original evidence across interruptions.
    with (folder/"067-E-attempt2.json").open("x", encoding="utf8") as archive:
        json.dump(dict(previous, rejected=second["rejected"]), archive, indent=2)
    result = client.generate("Choose one high-risk synthetic fixture per slot. "
                             "S2 invalid JWT session, S4 inactive login.", schema)
    if result["status"] == "PASS":
        new, rejected = review(missing, list(result["data"].values()), order=keys)
    else:
        new, rejected = [], [dict(reason=result["reason"])]
    merged = sorted(old + new, key=lambda item: item["id"])
    summary = dict(generation="GENERATED" if len(merged) == 5 and not rejected else "BLOCKED",
                   application="NOT_RUN", accepted=len(merged), calls=result["calls"],
                   tokens=first["tokens"]+second["tokens"]+result["tokens"],
                   unknown_usage=first["unknown_usage"]+second["unknown_usage"]+result["unknown_usage"],
                   last_tokens=result["tokens"], elapsed_ms=result["elapsed_ms"])
    for name, items in (("scenarios", merged), ("rejected", rejected)):
        path = folder/(name+".json")
        temp = path.with_suffix(".tmp")
        temp.write_text(json.dumps({**summary, name: items}, indent=2), encoding="utf8")
        temp.replace(path)
    return summary


if __name__ == "__main__":
    if (REPORTS/"067-E-attempt2.json").exists():
        raise SystemExit("BLOCKED: call_budget")
    outcome = complete() if (REPORTS/"067-E-attempt1.json").exists() else generate(Groq(retry=False))
    print(json.dumps(outcome))
    raise SystemExit(0 if outcome["generation"] == "GENERATED" else 2)
