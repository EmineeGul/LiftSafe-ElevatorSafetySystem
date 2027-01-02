import hashlib
from pathlib import Path
import sqlite3
import sys
import tempfile
import unittest
from unittest.mock import patch

sys.path.insert(0,str(Path(__file__).parent/"panel"))
import details as d


class PanelTests(unittest.TestCase):
    def test_evidence(self):
        gap = dict(status="missing", missing_methods=["Example.check"], nonpassing=[], count_mismatch=False)
        self.assertEqual(d.explain(gap,{}, {})[0],"Test kaynağı eksik")
        self.assertEqual(d.explain(gap,{}, {"Example":["void check()"]})[0],"Kanıt eksik")
        gap["missing_methods"] = []
        self.assertIn("envanter", d.explain(gap, {"mapping_incomplete": True}, {})[1])
        self.assertEqual(d.explain(gap,{}, {})[0],"Kanıt eksik")

    def test_install(self):
        with tempfile.TemporaryDirectory() as tmp:
            root = Path(tmp).resolve()
            folder = root/"runs/1"
            (folder/"review").mkdir(parents=True)
            path = folder/"review/ReviewTest.java"
            source = d.p.render("mockito",d.p.BODIES["mockito"].replace("VALUE","TEKNISYEN"))
            path.write_text(source,"utf8")
            item = dict(kind="mockito",requirement="DR-01",job="LiftSafe-Panel",build=1,status="accepted",
                        reason="baseline_pass_mutation_killed",generated=1,accepted=1,rejected=0,
                        sha256=hashlib.sha256(path.read_bytes()).hexdigest())
            with patch.multiple(d.c,AGENT=root/"ai-agent",RUNS=folder.parent,DB=root/"test.db",busy=lambda:False):
                db = sqlite3.connect(d.c.DB)
                db.execute("CREATE TABLE proposals(job,build,fingerprint,status)")
                db.execute("INSERT INTO proposals VALUES(?,?,?,?)",(item["job"],1,d.p.fingerprint("mockito"),"accepted"))
                db.commit()
                db.close()
                d.c.write(folder,"state",dict(status="PASS"))
                d.c.write(folder,"proposals",item)
                d.install(folder,item,source)
                with self.assertRaises(FileExistsError):
                    d.install(folder,item,source)
                path.write_text("changed","utf8")
                self.assertIsNone(d.approved_source(folder,item))
