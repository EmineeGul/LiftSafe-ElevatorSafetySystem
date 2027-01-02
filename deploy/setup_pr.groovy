// Paste into Manage Jenkins > Script Console on the LiftSafe controller.
// Creates only a disabled LiftSafe-PR. No builds, plugin installs or restarts.
import jenkins.model.Jenkins
import org.jenkinsci.plugins.gwt.GenericTrigger
import org.jenkinsci.plugins.gwt.GenericVariable
import org.jenkinsci.plugins.gwt.ExpressionType
import java.security.MessageDigest

def server = Jenkins.get()
def main = server.getItem('LiftSafe-CI-CD')
assert main != null
def name = 'LiftSafe-PR'
def required = ['http_request', 'pipeline-utility-steps', 'generic-webhook-trigger']
def active = required.collect { id ->
    def plugin = server.pluginManager.getPlugin(id)
    println "${id} ${plugin?.version} active=${plugin?.active}"
    plugin?.active == true
}
def user = System.getProperty('user.name')
println "Jenkins JVM user=${user}"
def url = new URL('https://github.com/')
def conn = url.openConnection()
try {
    conn.requestMethod = 'HEAD'
    conn.instanceFollowRedirects = false
    conn.connectTimeout = 12000
    conn.readTimeout = 12000
    int status = conn.responseCode
    println "github.com HTTPS=${status}"
    assert status >= 200 && status < 400
} finally {
    conn.disconnect()
}
assert active.every { it }
def bytes = new File('C:/YDG/LiftSafe/deploy/LiftSafe-PR.xml').bytes
def digest = MessageDigest.getInstance('SHA-256').digest(bytes).encodeHex().toString()
assert digest == '5e7428d6fb0960cf98431c32b56c1de033d07e04a77cf2411013667241f0cabc'
def xml = new XmlSlurper().parseText(new String(bytes, 'UTF-8'))
assert xml.disabled.text() == 'true' && xml.definition.sandbox.text() == 'true'
def source = xml.definition.script.text()
assert source.contains("agent { label 'isolated-pr-full' }")
assert !source.contains("stage('Deploy')") && !source.contains("liftsafe-deploy-config")
assert !source.contains('githubPush()')
def existing = server.getItem(name)
if (existing != null) {
    println "Existing ${name} unchanged. disabled=${existing.disabled}"
    return
}
def vars = ['LS_NUMBER':'$.number', 'LS_EVENT_ACTION':'$.action',
            'LS_BASE':'$.pull_request.base.ref', 'LS_REPOSITORY':'$.repository.full_name']
def fields = vars.collect { k, v ->
    assert source.contains("key: '${k}', value: '${v}'")
    def field = new GenericVariable(k, v)
    field.expressionType = ExpressionType.JSONPath
    field
}
def setting = { key ->
    def match = source =~ ("(?m)^ +"+key+": '([^']+)'")
    assert match.count == 1
    match[0][1]
}
def trigger = new GenericTrigger(fields, [], [])
trigger.tokenCredentialId = setting('tokenCredentialId')
trigger.regexpFilterText = setting('regexpFilterText')
trigger.regexpFilterExpression = setting('regexpFilterExpression')
trigger.printContributedVariables = false
trigger.printPostContent = false
def job = server.createProjectFromXML(name, new ByteArrayInputStream(bytes))
assert job.disabled && job.definition.sandbox && job.definition.script == source
job.addTrigger(trigger)
job.save()
assert job.triggers.values().any { it instanceof GenericTrigger && it.tokenCredentialId == 'liftsafe-pr-webhook' }
assert server.getItem('LiftSafe-CI-CD').is(main)
println 'LiftSafe-PR created, disabled, trigger registered. No build scheduled.'
println "Online isolated agent: ${!server.getLabel('isolated-pr-full').isOffline()}"
