"""PDD-067-H2: isolated dashboard mutation demonstration."""
import html
import json
import os
import re
import shutil
import subprocess
import tempfile
from collections import Counter
from contextlib import closing
from datetime import date, datetime, timedelta, timezone
from pathlib import Path

import memory
from agent import Groq, MODEL
from analysis import analyze
from inventory import ROOT, catalog, inventory
from reporting import quality_gate

HERE = Path(__file__).resolve().parent
UI = ROOT / 'frontend'
OUT = HERE / 'demo-h2'
TABLE = UI / 'src/components/dashboard/GuvenlikUyarilariTablosu.jsx'
UTIL = UI / 'src/utils/dashboardTarih.js'


def check(condition, message):
    if not condition:
        raise ValueError(message)


def select(report):
    tests, excluded = inventory(ROOT / 'backend/target')
    entries = catalog()
    gaps = analyze(entries, tests)
    old = json.loads((HERE/'reports/scenarios.json').read_text('utf8'))['scenarios']
    report.update(tests=len(tests), excluded=excluded, groups=Counter(t['group'] for t in tests.values()),
                  requirements=len(entries), coverage=Counter(g['status'] for g in gaps),
                  existing=[s['requirement'] for s in old])
    check(len(tests) == 635 and len(old) == 5, 'inventory changed')
    paths = {ROOT/'backend/src'/('e2e' if t['group']=='selenium' else 'test')/'java'/
             (key.split('#')[0].split('$')[0].replace('.', '/')+'.java') for key,t in tests.items()}
    pattern = re.compile(r'dashboardTarih|tarihBicimle|guvenlik-uyarilari|uyari-detay|GuvenlikUyarilari|Güvenlik Uyarıları', re.I)
    hits = [p.name for p in paths if pattern.search(p.read_text('utf8'))]
    report.update(sourceCount=len(paths), duplicateSignals=hits, search=pattern.pattern)
    # Only select a missing requirement with an available executable adapter.
    candidates = [g for g in gaps if g['status']=='missing' and g['id'] not in report['existing']
                  and 'şirket paneli' in entries[g['id']]['expected'].lower()
                  and not hits and 'tarihBicimle(tarih, kayit.gun)' in TABLE.read_text('utf8')]
    check(bool(candidates), 'no uncovered dashboard contract')
    key = candidates[0]['id']
    report.update(selected=key, requirement=entries[key], missing=[g['id'] for g in gaps if g['status']=='missing'])
    (OUT/'inventory.json').write_text(json.dumps(dict(tests=tests, entries=entries, gaps=gaps), ensure_ascii=False), 'utf8')
    return key


def ask(provider, report, prompt, **fields):
    props = {k: dict(type='string', **({'enum':v} if v else {})) for k,v in fields.items()}
    before = provider.tokens
    result = provider.generate(prompt, dict(type='object', required=list(props),
                               properties=props, additionalProperties=False))
    report['usage'].append(dict(status=result['status'], tokens=provider.tokens-before or None))
    check(result['status']=='PASS', result.get('reason','Groq'))
    check(all(s.strip() for s in result['data'].values()), 'empty response')
    return result['data']


def run(report, provider, tmp, db):
    key = select(report)
    table = tmp/'src/components/dashboard'
    table.mkdir(parents=True)
    util = tmp/'src/utils/dashboardTarih.js'
    util.parent.mkdir()
    shutil.copy(TABLE, table/'table.jsx')
    shutil.copy(HERE/'h2.mjs', table)
    original = UTIL.read_bytes()
    old = b'getDate() + gunFarki'
    check(original.count(old)==1, 'mutation unavailable')
    util.write_bytes(original)
    data = ask(provider, report, f'{key} şirket paneli güvenlik uyarısı tespit tarihi için ay sınırını geçen bir test tasarla. '
               '1 Mart tarihinden negatif gün farkını uygula. Beklenen sonucu ISO YYYY-MM-DD yaz. Türkçe başlık ver.',
               title=None, day=['2024-03-01','2025-03-01','2028-03-01'], delta=['-1','-2','-3'], expected=None)
    target = date.fromisoformat(data['day']) + timedelta(days=int(data['delta']))
    check(target.isoformat()==data['expected'], 'invalid calendar oracle')
    expected = f'{target.day} Şub {target.year}'
    case = dict(id='H2', requirement=key, role='viewer', action='render_alert',
                precondition='March 1', data=data, expected=expected, rule='local_calendar_offset', priority='P2')
    report['scenario'] = case
    def execute(phase):
        res = subprocess.run(['node','h2.mjs',data['day'],data['delta'],expected], cwd=table,
                             capture_output=True, timeout=30, encoding='utf8',
                             env={k:v for k,v in os.environ.items() if k in ('PATH','SYSTEMROOT','TEMP','TMP')})
        if res.returncode not in (0,2):
            raise RuntimeError('Node execution blocked: '+res.stderr[:300])
        evidence = json.loads(res.stdout)
        status = 'PASS' if evidence['actual']==expected else 'FAIL'
        check((res.returncode==0)==(status=='PASS'), 'exit mismatch')
        rows = [dict(case,status=status,evidence=evidence)]
        memory.record(db,phase,datetime.now(timezone.utc).isoformat(timespec='microseconds'),None,rows)
        defects = [dict(r) for r in db.execute('SELECT state,hits,critical FROM defects')]
        gate = quality_gate([case], rows, Counter([status]), memory.required(db),
                            dict(generation='GENERATED'), dict(status=status), defects)
        report['runs'].append(dict(phase=phase,status=status,gate=gate,defects=defects,**evidence))
        return status,gate,[(d['state'],d['hits']) for d in defects]

    check(execute('baseline')==('PASS','PASS',[]), 'baseline')
    try:
        util.write_bytes(original.replace(old,b'getDate() - gunFarki'))
        check(execute('mutation')==('FAIL','FAIL',[('OPEN',1)]), 'mutation')
        check(execute('repeat')==('FAIL','FAIL',[('KNOWN',2)]), 'deduplication')
        logs = dict(input=data, failures=report['runs'][1:], expression='gun.getDate() - gunFarki')
        diagnosis = ask(provider,report,'Türkçe kök neden ve düzeltme öner. Beklenen kural tarih + işaretli gün farkı. '
                        +json.dumps(logs,ensure_ascii=False),cause=None,suggestion=None)
        report['diagnosis'] = diagnosis
        with db:
            db.execute('UPDATE defects SET analysis=? WHERE fingerprint=?',
                       (json.dumps(diagnosis),memory.fingerprint(case)))
    finally:
        util.write_bytes(original)
    check(execute('restored')==('PASS','PASS',[('RESOLVED',2)]), 'resolution')


def main():
    OUT.mkdir(exist_ok=True)
    provider = Groq(retry=False)
    report = dict(status='BLOCKED',model=MODEL,usage=[],runs=[])
    try:
        with tempfile.TemporaryDirectory(dir=UI,prefix='h2-') as folder:
            tmp = Path(folder)
            with closing(memory.connect(tmp/'demo.sqlite3')) as db:
                run(report,provider,tmp,db)
        report['status']='PASS'
    except Exception as exc:
        report['error']=str(exc)
    report.update(calls=provider.calls,tokens=provider.tokens)
    publish(report)
    print(report['status'],report.get('error',''),report['usage'])
    return int(report['status']!='PASS')


def publish(report):
    if report['status']=='PASS':
        report['verifiedCause'] = ('İşaretli fark çıkarılınca negatif değer ileri gün ekledi. '
            'Ay geçişini Date.setDate yönetiyor. Doğrulanan düzeltme gun.setDate(gun.getDate() + gunFarki). '
            'Groq yorumu ham öneridir. Yerel tarih için UTC dönüşümü gerekmez.')
    raw=json.dumps(report,ensure_ascii=False,indent=2)
    (OUT/'results.json').write_text(raw,'utf8')
    rows=''.join('<tr>'+''.join(f'<td>{html.escape(str(r[k]))}</td>' for k in
                 ('phase','expected','actual','status','gate','defects'))+'</tr>' for r in report['runs'])
    page = """<!doctype html><meta charset=utf-8><title>LiftSafe · H2</title>
    <style>body{font:16px system-ui;margin:5%;color:#173652}td,th{padding:12px;border-bottom:1px solid #abc}
    pre{white-space:pre-wrap;background:#eff6fa;padding:20px}table{width:100%;text-align:left}</style>
    <h1>LiftSafe · PDD-067-H2 · """+report['status']+"""</h1><table><tr><th>Aşama<th>Beklenen<th>Gözlenen<th>Test<th>Quality Gate<th>SQLite</tr>"""+rows+'</table><pre>'+html.escape(raw)+'</pre>'
    (OUT/'index.html').write_text(page,'utf8')


if __name__=='__main__':
    raise SystemExit(main())
