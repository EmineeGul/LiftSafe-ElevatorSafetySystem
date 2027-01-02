// Jenkins Script Console. Never reuse this inbound node name.
import jenkins.model.Jenkins
import hudson.slaves.JNLPLauncher

def server = Jenkins.get()
def name = 'liftsafe-pr'
def job = server.getItem('LiftSafe-PR')
assert job?.disabled == true
def node = server.getNode(name)
if (node != null) {
    assert node.nodeName == name && node.launcher instanceof JNLPLauncher
    def computer = node.toComputer()
    assert computer == null || computer.isIdle()
    server.removeNode(node)
}
assert server.getNode(name) == null
assert server.getComputer(name)?.channel == null
assert job.disabled
println 'liftsafe-pr absent, no active channel, LiftSafe-PR disabled.'
