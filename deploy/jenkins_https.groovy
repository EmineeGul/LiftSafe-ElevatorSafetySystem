// Jenkins administrator console, controller JVM. No credentials or redirects.
println "JVM user: ${System.getProperty('user.name')}"
def connection = new URL('https://github.com/').openConnection()
try {
    connection.requestMethod = 'HEAD'
    connection.instanceFollowRedirects = false
    connection.connectTimeout = 10000
    connection.readTimeout = 10000
    int status = connection.responseCode
    println "github.com HTTPS: ${status}"
    assert status >= 200 && status < 400
} finally {
    connection.disconnect()
}
