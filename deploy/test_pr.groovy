// Offline contract tests. Parse the actual Jenkinsfile without invoking pipeline().
def ci = new GroovyShell().parse(new File('Jenkinsfile'))
def sha = 'a' * 40
def env = [LS_PR_REPO:'org/repo', LS_NUMBER:'12', LS_CI_MODE:'FULL',
           JOB_NAME:'LiftSafe-PR', BUILD_NUMBER:'3', BUILD_URL:'https://ci.invalid/3/']
ci.binding.env = env
def calls = []
def pr = [state:'open', base:[ref:'main'], head:[sha:sha, repo:[full_name:'org/repo']]]
ci.binding.httpRequest = { options -> calls << options; [content:'stub'] }
ci.binding.readJSON = { options -> pr }
ci.binding.writeJSON = { options -> groovy.json.JsonOutput.toJson(options.json) }
ci.binding.error = { msg -> throw new IllegalStateException(msg) }
ci.binding.timeout = { options, body -> body() }
ci.binding.input = { options -> assert options.message.contains(sha) }
ci.binding.checkout = { options ->
    assert options.branches[0].name == sha
    assert options.userRemoteConfigs[0].refspec.startsWith('+refs/pull/12/head:')
    [GIT_COMMIT:sha]
}
assert ci.prCheckout().GIT_COMMIT == sha
assert calls[0].url.endsWith('/pulls/12')
assert calls[1].url.endsWith('/statuses/' + sha)
assert calls[1].requestBody.contains('"state":"pending"')
assert calls[1].requestBody.contains('jenkins/liftsafe-full')
assert !ci.mainPush()
assert ci.fullState('FULL','SUCCESS','true',sha,sha) == 'success'
['FAILURE','UNSTABLE','ABORTED','NOT_BUILT','PENDING',null].each {
    assert ci.fullState('FULL',it,'true',sha,sha) == 'failure'
}
['false','BLOCKED',null].each {
    assert ci.fullState('FULL','SUCCESS',it,sha,sha) == 'failure'
}
assert ci.fullState('FULL','SUCCESS','true',sha,'b'*40) == 'failure'
['FAST','DOCS'].each {
    env.LS_CI_MODE = it
    assert ci.fullState(it,'SUCCESS','true',sha,sha) == 'failure'
    try { ci.notifyFull('success'); assert false } catch (IllegalStateException expected) {}
}
assert calls.size() == 2
env.LS_CI_MODE = 'FULL'
pr.head.repo.full_name = 'fork/repo'
try { ci.prCheckout(); assert false } catch (IllegalStateException expected) {}
env.clear()
env.putAll([JOB_NAME:'LiftSafe-CI-CD', LS_PUSH:'true', LS_CI_MODE:'FULL', GIT_BRANCH:'origin/main'])
assert ci.mainPush()
[CHANGE_ID:'12', LS_PUSH:'false', GIT_BRANCH:'origin/feature', JOB_NAME:'LiftSafe-PR',
 LS_CI_MODE:'FAST', BRANCH_NAME:'feature'].each { k,v ->
    ci.binding.env = env + [(k):v]
    assert !ci.mainPush()
}
println 'PR contract PASS'
