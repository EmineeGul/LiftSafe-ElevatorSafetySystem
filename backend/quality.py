"""Build a static dashboard from local reports, without running Maven."""
from datetime import datetime
from pathlib import Path
from xml.etree import ElementTree as ET
import json
import csv
import re

base = Path(__file__).resolve().parent
target = base / 'target'
jac = target / 'site/jacoco'
output = target / 'site/quality-dashboard/index.html'
notes, suites, packages = [], [], []
metrics = ['LINE', 'BRANCH', 'METHOD', 'CLASS', 'INSTRUCTION']
sources = {p: p.stat().st_mtime for p in (base/'src').rglob('*.java')}
main = max((t for p,t in sources.items() if 'main' in p.parts), default=0)


def date(t):
    return datetime.fromtimestamp(t).strftime('%d.%m.%Y %H:%M:%S') if t else 'Tarih yok'


def read(path):
    try:
        return ET.parse(path).getroot()
    except (OSError, ET.ParseError):
        notes.append(path.name + ' eksik veya okunamadı.')


def counters(node):
    values = {c.get('type'): [int(c.get('covered')), int(c.get('missed'))]
              for c in node.findall('counter')}
    return [values.get(k, [0, 0]) for k in metrics]


def link(name):
    path = jac/name
    if path.is_relative_to(jac) and '..' not in path.parts and path.is_file():
        return '../jacoco/' + name
    return ''


for folder in ['surefire-reports', 'failsafe-reports']:
    for path in sorted((target/folder).glob('TEST-*.xml')):
        suite = read(path)
        if suite is None:
            continue
        name = suite.get('name', '')
        group = 'Selenium' if '.e2e.' in name or name.endswith('E2E') else (
            'Entegrasyon' if '.integration.' in name or name.endswith('IT') else 'Birim')
        source = base/'src'/('e2e' if group == 'Selenium' else 'test')/'java'/(name.split('$')[0].replace('.', '/')+'.java')
        if source not in sources:
            notes.append(name + ' için kaynak bulunamadı, toplam dışında.')
            continue
        time = path.stat().st_mtime
        tests = []
        for case in suite.findall('testcase'):
            failure = case.find('failure')
            if failure is None:
                failure = case.find('error')
            status = 2 if failure is not None else 3 if case.find('skipped') is not None else 1
            detail = ''
            if failure is not None:
                detail = failure.get('type','') + '\n' + '\n'.join(
                    line for line in (failure.text or '').splitlines() if 'at com.liftsafe.' in line)[:2000]
            tests.append([case.get('name'), status, detail])
        suites.append(dict(name=name, group=group, time=time, date=date(time), tests=tests,
                           old=time < max(main, sources[source])))
# A suite may survive in both report directories after a runner change.
latest = {}
for suite in sorted(suites, key=lambda s: s['time']):
    if suite['name'] in latest:
        notes.append(suite['name'] + ' için yalnızca son XML sayıldı.')
    latest[suite['name']] = suite
suites = list(latest.values())
if any(s['group'] == 'Selenium' and s['old'] for s in suites):
    notes.append('Eski olarak işaretlenen Selenium sonuçları önceki çalışmaya aittir.')
for p in sources:
    if ('test' in p.parts or 'e2e' in p.parts) and re.search('(Test|IT|E2E)$', p.stem):
        if not any(s['name'].endswith('.'+p.stem) for s in suites):
            notes.append(p.stem + ' için JUnit XML yok.')

root = read(jac/'jacoco.xml')
stamp = 0
if root is not None:
    stamp = max((int(x.get('dump'))/1000 for x in root.findall('sessioninfo')), default=0)
    if stamp < main:
        notes.append('JaCoCo oturumu kaynaklardan eski veya tarihsiz.')
    for pkg in root.findall('package'):
        name = pkg.get('name').replace('/', '.')
        classes = []
        files = {f.get('name'): f for f in pkg.findall('sourcefile')}
        lines = {}
        for filename, f in files.items():
            url = link(name+'/'+filename+'.html')
            lines[filename] = [url, [[int(l.get(k)) for k in ('nr','ci','mi','cb','mb')]
                                     for l in f.findall('line')]]
        for c in pkg.findall('class'):
            methods = [[m.get('name'), m.get('desc'), m.get('line'), counters(m)]
                       for m in c.findall('method')]
            classes.append([c.get('name').split('/')[-1], c.get('sourcefilename'), counters(c), methods])
        packages.append(dict(name=name, counts=counters(pkg), classes=classes, files=lines))
index = link('index.html')
if not index:
    notes.append('JaCoCo HTML bulunamadı.')
else:
    html = (jac/'index.html').read_text(encoding='utf8')
    if any(p['name']+'/index.html' not in html for p in packages):
        notes.append('JaCoCo HTML ve XML paket listeleri uyuşmuyor.')
    if root is not None and abs((jac/'index.html').stat().st_mtime - (jac/'jacoco.xml').stat().st_mtime) > 60:
        notes.append('JaCoCo HTML ve XML farklı zamanlarda üretildi.')
sessions = {s.get('id') for s in root.findall('sessioninfo')} if root is not None else set()
groups = [label for key, label in [('unit', 'Birim'), ('integration', 'Entegrasyon'), ('selenium', 'Selenium')] if key in sessions]
if 'Selenium' not in groups and any(s['group'] == 'Selenium' for s in suites):
    notes.append('Selenium sonuçları XML raporlarından alındı. Bu JaCoCo ölçümünde Selenium oturumu yok.')
data = dict(groups=groups, suites=suites, packages=packages, notes=notes, index=index, date=date(stamp),
            generated=date(datetime.now().timestamp()), counts=counters(root) if root is not None else [])
output.parent.mkdir(parents=True, exist_ok=True)
audit = base.parent / 'docs/testing/094-C-kararlar.csv'
if audit.is_file():
    with audit.open(encoding='utf-8-sig', newline='') as f:
        data['trace094'] = [[row['Kimlik'], row['Önce'], row['Sonra'], row['Karar']]
                            for row in csv.DictReader(f)]
template = (base/'quality.html').read_text(encoding='utf8')
output.write_text(template.replace('__DATA__', json.dumps(data).replace('<', r'\u003c')), encoding='utf8')
print(output, len(packages), sum(len(s['tests']) for s in suites), notes)
