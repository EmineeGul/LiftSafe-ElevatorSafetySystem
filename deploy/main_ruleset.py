"""Print a GitHub branch ruleset for manual review. Never contacts GitHub."""
import argparse
import json


def ruleset(app_id):
    if app_id <= 0:
        raise ValueError("A positive GitHub App ID is required")
    return {
        "name": "LiftSafe main FULL", "target": "branch", "enforcement": "active",
        "bypass_actors": [],
        "conditions": {"ref_name": {"include": ["refs/heads/main"], "exclude": []}},
        "rules": [
            {"type": "deletion"}, {"type": "non_fast_forward"},
            {"type": "pull_request", "parameters": {
                "required_approving_review_count": 1,
                "dismiss_stale_reviews_on_push": True,
                "require_code_owner_review": False,
                "require_last_push_approval": True,
                "required_review_thread_resolution": True,
            }},
            {"type": "required_status_checks", "parameters": {
                "strict_required_status_checks_policy": True,
                "required_status_checks": [{
                    "context": "jenkins/liftsafe-full", "integration_id": app_id
                }],
            }},
        ],
    }


if __name__ == "__main__":
    parser = argparse.ArgumentParser()
    parser.add_argument("app_id", type=int)
    print(json.dumps(ruleset(parser.parse_args().app_id), indent=2))
