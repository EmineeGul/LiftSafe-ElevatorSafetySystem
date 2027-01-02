"""Render the trusted inline LiftSafe-PR Pipeline locally, without running it."""
import argparse
from pathlib import Path
from xml.etree import ElementTree as ET

MAIN = """    triggers {
        githubPush()
    }"""

PR = r"""    triggers {
        GenericTrigger(
            genericVariables: [
                [key: 'LS_NUMBER', value: '$.number'],
                [key: 'LS_EVENT_ACTION', value: '$.action'],
                [key: 'LS_BASE', value: '$.pull_request.base.ref'],
                [key: 'LS_REPOSITORY', value: '$.repository.full_name']
            ],
            tokenCredentialId: 'liftsafe-pr-webhook',
            printContributedVariables: false,
            printPostContent: false,
            regexpFilterText: '$LS_REPOSITORY $LS_BASE $LS_EVENT_ACTION $LS_NUMBER',
            regexpFilterExpression: '^EmineeGul/LiftSafe-ElevatorSafetySystem main (opened|reopened|synchronize|ready_for_review) [1-9][0-9]{0,9}$'
        )
    }"""


def render():
    source = (Path(__file__).resolve().parents[1] / "Jenkinsfile").read_text("utf8")
    if source.count(MAIN) != 1 or source.count("githubPush()") != 1:
        raise ValueError("Unexpected main triggers")
    if source.count("    agent any") != 1:
        raise ValueError("Unexpected agent configuration")
    # Never include production steps or their credential bindings in the PR job.
    for start, end in [
        ("        stage('Deploy')", "    }\n\n    post {"),
        ("                // Trusted main-only job.", "                if (!fileExists('ai-agent/reports/results.json'))"),
        ("                if (mainPush() && env.LIFTSAFE_OBSERVE", "                if (fileExists('backend/quality.py')"),
    ]:
        left = source.index(start)
        source = source[:left] + source[source.index(end, left):]
    if any(word in source for word in ("liftsafe-deploy-config", "liftsafe-test-pr", "deployFallback", "publishPR")):
        raise ValueError("Production steps in PR pipeline")
    return source.replace(MAIN, PR).replace("    agent any", """    agent { label 'isolated-pr-full' }
    environment {
        LS_PR_OWNER = 'eminegul'
        LS_PR_REPO = 'EmineeGul/LiftSafe-ElevatorSafetySystem'
    }""")


def job_xml():
    job = ET.Element("flow-definition")
    ET.SubElement(job, "description").text = "LiftSafe-PR | FULL | main"
    definition = ET.SubElement(job, "definition", {
        "class": "org.jenkinsci.plugins.workflow.cps.CpsFlowDefinition"})
    ET.SubElement(definition, "script").text = render()
    ET.SubElement(definition, "sandbox").text = "true"
    ET.SubElement(job, "disabled").text = "true"
    return ET.tostring(job, encoding="utf-8", xml_declaration=True)


if __name__ == "__main__":
    parser = argparse.ArgumentParser()
    parser.add_argument("--xml", type=Path, help="Create a disabled Jenkins job XML")
    args = parser.parse_args()
    if args.xml:
        with args.xml.open("xb") as output:
            output.write(job_xml())
    else:
        print(render())
