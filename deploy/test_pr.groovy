// Offline contract tests. Parse the actual Jenkinsfile without invoking pipeline().
def source = args ? System.in.getText('UTF-8') : new File('Jenkinsfile').getText('UTF-8')
def ci = new GroovyShell().parse(source)
if (args) {
    assert source.contains("agent { label 'isolated-pr-full' }")
    ["stage('Deploy')", "liftsafe-deploy-config", "liftsafe-test-pr", "deployFallback", "publishPR"].each {
        assert !source.contains(it)
    }
    assert source.contains("stage('Quality Gate')")
    assert source.contains("LS_PR_REPO = 'EmineeGul/LiftSafe-ElevatorSafetySystem'")
    assert !source.contains('githubPush()')
    def filter = (source =~ /regexpFilterExpression: '([^']+)'/)[0][1]
    def repo = 'EmineeGul/LiftSafe-ElevatorSafetySystem'
    ['opened','reopened','synchronize','ready_for_review'].each {
        assert "${repo} main ${it} 12" ==~ filter
    }
    ['main closed 12','main opened 0','dev opened 12','main push 12'].each {
        assert !("${repo} ${it}" ==~ filter)
    }
    assert !('other/repo main opened 12' ==~ filter)
} else {
    assert source.contains('githubPush()') && !source.contains('GenericTrigger(')
}
def sha = 'a' * 40
def env = [LS_PR_OWNER:'owner', NODE_NAME:'fresh-worker', LS_PR_REPO:'org/repo', LS_NUMBER:'12', LS_CI_MODE:'FULL',
           JOB_NAME:'LiftSafe-PR', BUILD_NUMBER:'3', BUILD_URL:'https://ci.invalid/3/']
ci.binding.env = env
def calls = []
def pr = [state:'open', draft:false, base:[ref:'main'], head:[sha:sha, repo:[full_name:'org/repo']]]
ci.binding.httpRequest = { options -> calls << options; [content:'stub'] }
ci.binding.readJSON = { options -> pr }
ci.binding.writeJSON = { options -> groovy.json.JsonOutput.toJson(options.json) }
ci.binding.error = { msg -> throw new IllegalStateException(msg) }
ci.binding.timeout = { options, body -> body() }
ci.binding.input = { options -> assert options.message.contains(sha); assert options.submitter == 'owner'; 'owner' }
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
assert calls.size() == 3
env.LS_CI_MODE = 'FULL'
['SUCCESS':'success','FAILURE':'failure','UNSTABLE':'failure','ABORTED':'failure'].each { result,state ->
    ci.notifyFull(ci.fullState('FULL',result,'true',sha,sha))
    def request = calls.last()
    assert request.httpMode == 'POST' && request.validResponseCodes == '201'
    assert request.authentication == 'liftsafe-status'
    assert request.url == "https://api.github.com/repos/org/repo/statuses/${sha}"
    def body = new groovy.json.JsonSlurper().parseText(request.requestBody)
    assert body.state == state && body.context == 'jenkins/liftsafe-full'
    assert !ci.mainPush()
}
ci.binding.checkout = { options -> assert false : 'unapproved checkout' }
ci.binding.input = { options -> [APPROVER:'other'] }
try { ci.prCheckout(); assert false } catch (IllegalStateException expected) {
    assert expected.message == 'Owner approval required'
}
ci.binding.input = { options -> pr.head.sha = 'b'*40; 'owner' }
try { ci.prCheckout(); assert false } catch (IllegalStateException expected) {
    assert expected.message == 'PR changed after approval'
}
pr.head.sha = sha
ci.binding.input = { options -> [APPROVER:'owner'] }
ci.binding.checkout = { options -> [GIT_COMMIT:'b'*40] }
try { ci.prCheckout(); assert false } catch (IllegalStateException expected) {
    assert expected.message == 'PR SHA mismatch'
}
pr.head.repo.full_name = 'fork/repo'
try { ci.prCheckout(); assert false } catch (IllegalStateException expected) {}
env.clear()
env.putAll([JOB_NAME:'LiftSafe-CI-CD', LS_PUSH:'true', LS_CI_MODE:'FULL', GIT_BRANCH:'origin/main'])
assert ci.mainPush()
def repoName = 'EmineeGul/LiftSafe-ElevatorSafetySystem'
env.putAll([LS_CHECKOUT_URL:"https://github.com/${repoName}.git".toString(), GIT_COMMIT:sha])
def head = [ref:'refs/heads/main', object:[type:'commit', sha:sha]]
ci.binding.readJSON = { options -> head }
ci.verifyMainRevision()
assert calls.last().url == "https://api.github.com/repos/${repoName}/git/ref/heads/main"
assert calls.last().httpMode == 'GET' && calls.last().validResponseCodes == '200'
assert !calls.last().containsKey('authentication')
def blocked = {
    try { ci.verifyMainRevision(); assert false } catch (IllegalStateException expected) {
        assert expected.message.startsWith('Deploy BLOCKED:')
    }
}
head.object.sha = 'b'*40
blocked()
head.object.sha = sha
head.ref = 'refs/heads/other'
blocked()
head.ref = 'refs/heads/main'
head.object.type = 'tag'
blocked()
head.object.type = 'commit'
def before = calls.size()
[LS_CHECKOUT_URL:'https://github.com/fork/repo.git', LS_PR_REPO:'other/repo', GIT_COMMIT:''].each { k,v ->
    ci.binding.env = env + [(k):v]
    blocked()
}
[CHANGE_ID:'12', LS_PUSH:'false', GIT_BRANCH:'origin/feature', JOB_NAME:'LiftSafe-PR',
 LS_CI_MODE:'FAST', BRANCH_NAME:'feature'].each { k,v ->
    ci.binding.env = env + [(k):v]
    assert !ci.mainPush()
    blocked()
}
assert calls.size() == before
println 'PR contract PASS'
