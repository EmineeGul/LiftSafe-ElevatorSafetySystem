def verifyMainRevision() {
    final String repo = 'EmineeGul/LiftSafe-ElevatorSafetySystem'
    if (!mainPush() || env.LS_CHECKOUT_URL != "https://github.com/${repo}.git" ||
            (env.LS_PR_REPO && env.LS_PR_REPO != repo) ||
            !(env.GIT_COMMIT ==~ /[0-9a-f]{40}/)) {
        error 'Deploy BLOCKED: untrusted checkout'
    }
    // Public read only. Never pass the PR status writer to the deploy check.
    def response = httpRequest url: "https://api.github.com/repos/${repo}/git/ref/heads/main",
        httpMode: 'GET', validResponseCodes: '200', timeout: 30,
        quiet: true, consoleLogResponseBody: false
    def head = readJSON(text: response.content, returnPojo: true)
    if (head.ref != 'refs/heads/main' || head.object?.type != 'commit' ||
            head.object?.sha != env.GIT_COMMIT) {
        error 'Deploy BLOCKED: stale or invalid main'
    }
}

def github(path, payload = null) {
    if (!(env.LS_PR_REPO ==~ /[A-Za-z0-9_-]+\/[A-Za-z0-9_.-]+/) ||
            env.LS_PR_REPO.tokenize('/').last() in ['.', '..']) {
        error 'Missing trusted repository'
    }
    def response = httpRequest authentication: 'liftsafe-status',
        url: "https://api.github.com/repos/${env.LS_PR_REPO}/${path}",
        httpMode: payload ? 'POST' : 'GET', contentType: 'APPLICATION_JSON',
        requestBody: payload ?: '', validResponseCodes: payload ? '201' : '200',
        timeout: 30, quiet: true, consoleLogResponseBody: false
    if (!payload) { return readJSON(text: response.content, returnPojo: true) }
}

def notifyFull(state) {
    if (!(env.LS_HEAD ==~ /[0-9a-f]{40}/) || env.LS_CI_MODE != 'FULL') {
        error 'Invalid status scope'
    }
    github("statuses/${env.LS_HEAD}", writeJSON(returnText: true, json: [
        context: 'jenkins/liftsafe-full', state: state, target_url: env.BUILD_URL,
        description: "LiftSafe FULL #${env.BUILD_NUMBER}".toString()
    ]))
}

def trustedHead() {
    if (!(env.LS_NUMBER ==~ /[1-9][0-9]{0,9}/)) { error 'Invalid PR' }
    def pr = github("pulls/${env.LS_NUMBER}")
    if (pr.state != 'open' || pr.draft != false || pr.base.ref != 'main' ||
            pr.head.repo?.full_name != env.LS_PR_REPO || !(pr.head.sha ==~ /[0-9a-f]{40}/)) {
        error 'Untrusted PR'
    }
    return pr.head.sha
}

def prCheckout() {
    if (env.JOB_NAME != 'LiftSafe-PR' || env.NODE_NAME == 'liftsafe-pr' ||
            !(env.LS_PR_OWNER ==~ /[A-Za-z0-9_.@-]+/)) { error 'Invalid PR configuration' }
    env.CHANGE_ID = env.LS_NUMBER
    env.LS_HEAD = trustedHead()
    notifyFull('pending')
    timeout(time: 30, unit: 'MINUTES') {
        def approval = input message: "Trusted for FULL with Groq? PR #${env.CHANGE_ID} @ ${env.LS_HEAD}",
              submitter: env.LS_PR_OWNER, submitterParameter: 'APPROVER'
        def actor = approval instanceof Map ? approval.APPROVER : approval
        if (actor != env.LS_PR_OWNER) { error 'Owner approval required' }
    }
    if (trustedHead() != env.LS_HEAD) { error 'PR changed after approval' }
    def revision = checkout([$class: 'GitSCM', branches: [[name: env.LS_HEAD]],
        extensions: [[$class: 'CloneOption', honorRefspec: true, noTags: true]],
        userRemoteConfigs: [[credentialsId: 'liftsafe-read',
            url: "https://github.com/${env.LS_PR_REPO}.git",
            refspec: "+refs/pull/${env.CHANGE_ID}/head:refs/remotes/origin/pr"]]])
    if (revision.GIT_COMMIT != env.LS_HEAD) { error 'PR SHA mismatch' }
    return revision
}

def fullState(mode, result, gate, head, revision) {
    return mode == 'FULL' && result == 'SUCCESS' && gate == 'true' &&
        head == revision && (head ==~ /[0-9a-f]{40}/) ? 'success' : 'failure'
}

def mainPush() {
    return env.JOB_NAME == 'LiftSafe-CI-CD' && env.LS_PUSH == 'true' &&
        env.LS_CI_MODE == 'FULL' && env.GIT_BRANCH == 'origin/main' &&
        !env.CHANGE_ID && !env.LS_HEAD && (!env.BRANCH_NAME || env.BRANCH_NAME == 'main')
}

pipeline {
    agent any

    parameters {
        choice(name: 'CI_MODE', choices: ['FULL', 'FAST'], description: 'FAST: manual checks only, no deploy')
        booleanParam(name: 'FAILURE_ADVICE', defaultValue: true, description: 'Request Groq advice from diagnostic labels on early test failure')
        booleanParam(name: 'REVIEW_TESTS', defaultValue: true, description: 'Generate and validate one test for human review')
    }

    // deploy/pr_pipeline.py replaces this block for the trusted PR job.
    triggers {
        githubPush()
    }

    options {
        skipDefaultCheckout()
        disableRestartFromStage()
        disableConcurrentBuilds()
    }

    // Derleme araçlarını Jenkins Tools üzerinden seç.
    tools {
        jdk 'JDK17'
        maven 'Maven3'
    }

    stages {
        stage('Checkout') {
            steps {
                // İşte tanımlı GitHub deposunu ve dalı kullan.
                dir('backend/target') { deleteDir() }
                dir('ai-agent/reports') { deleteDir() }
                script {
                    def isPR = env.JOB_NAME == 'LiftSafe-PR'
                    if (isPR) { deleteDir() }
                    def push = !currentBuild.getBuildCauses('com.cloudbees.jenkins.GitHubPushCause').isEmpty()
                    def manual = currentBuild.getBuildCauses('hudson.model.Cause$UserIdCause').size() == 1 &&
                            currentBuild.getBuildCauses().size() == 1
                    if (!push && !manual && params.CI_MODE == 'FAST') {
                        error 'FAST requires a manual build'
                    }
                    env.LS_CI_MODE = (!isPR && !push && manual && params.CI_MODE == 'FAST') ? 'FAST' : 'FULL'
                    env.LS_PUSH = push.toString()
                    currentBuild.description = env.LS_CI_MODE
                    env.REVIEW_TESTS = (isPR || push || params.REVIEW_TESTS).toString()
                    env.FAILURE_ADVICE = (isPR || push || params.FAILURE_ADVICE).toString()
                    def revision = isPR ? prCheckout() : checkout(scm)
                    env.LS_CHECKOUT_URL = revision.GIT_URL ?: ''
                    env.GIT_COMMIT = revision.GIT_COMMIT ?: ''
                    env.GIT_BRANCH = revision.GIT_BRANCH ?: ''
                    env.LIFTSAFE_GATE_PASSED = 'false'
                }
                // Checkout may restore tracked output files.
                dir('backend/target') { deleteDir() }
                dir('ai-agent/reports') { deleteDir() }
                script {
                    env.LIFTSAFE_OBSERVE = 'true'
                    def paths = [] as Set
                    def cursor = currentBuild
                    while (cursor && (cursor.number == currentBuild.number || cursor.result != 'SUCCESS' || (cursor.buildVariables.LS_CI_MODE ?: cursor.description) in ['FAST','DOCS'])) {
                        for (def changes in cursor.changeSets) {
                            for (def entry in changes.items) {
                                for (def file in entry.affectedFiles) {
                                    paths.add(file.path && !(file.path =~ /[\r\n]/) ? file.path : 'UNKNOWN')
                                }
                            }
                        }
                        cursor = cursor.previousBuild
                    }
                    env.LIFTSAFE_BASELINE = cursor ? cursor.number.toString() : '0'
                    env.LS_PREVIOUS = cursor?.buildVariables?.LS_FULL_SCOPE ?: cursor?.description ?: ''
                    writeFile file: 'ai-agent/reports/changes.txt', text: paths.join('\n'), encoding: 'UTF-8'
                }
                bat(label: 'Java sürümü', script: 'java -version')
                bat(label: 'Java 17 doğrulaması', script: '''@echo off
java -XshowSettings:properties -version 2>&1 | findstr /R /C:"java.specification.version = 17$" >nul
if errorlevel 1 (
    echo Java 17 gerekli. Jenkins Tools altindaki JDK17 ayarini kontrol edin.
    exit /b 1
)
''')
                bat(label: 'Maven sürümü', script: 'call mvn --version')
                bat(label: 'Node.js sürümü', script: 'node --version')
                bat 'powershell.exe -NoProfile -ExecutionPolicy RemoteSigned -File ai-agent/ci-python.ps1 check'
                script {
                    if (env.LS_CI_MODE == 'FULL') {
                        bat 'powershell.exe -NoProfile -ExecutionPolicy RemoteSigned -File ai-agent/ci-python.ps1 scope'
                        def scope = readFile('ai-agent/reports/scope.txt').trim()
                        if (!env.CHANGE_ID && env.JOB_NAME != 'LiftSafe-CI-CD' && env.LS_PUSH == 'true' && scope.startsWith('DOCS ')) {
                            env.LS_CI_MODE = 'DOCS'
                        } else {
                            env.LS_FULL_SCOPE = scope.replace('DOCS ', 'FULL ')
                        }
                    }
                    echo "CI mode: $env.LS_CI_MODE"
                }
                bat(label: 'NPM sürümü', script: 'call npm --version')
            }
        }

        stage('Build') {
            when { expression { env.LS_CI_MODE != 'DOCS' } }
            parallel {
                stage('Backend Compile') {
                    steps {
                        dir('backend') {
                            bat 'call mvn -B test-compile'
                        }
                    }
                }

                stage('Frontend Build') {
                    environment {
                        VITE_LIFTSAFE_API_URL = '/'
                    }
                    steps {
                        dir('frontend') {
                            // Vite derlemesi için geliştirme bağımlılıklarını da yükle.
                            bat(label: 'Kilit dosyasını denetle ve npm ci çalıştır', script: '''@echo off
if not exist package-lock.json (
    echo frontend/package-lock.json bulunamadi.
    exit /b 1
)
call npm ci --include=dev
''')
                            bat(label: 'Vite ile üretim derlemesi', script: 'call npm run build')
                        }
                    }
                }
            }
        }

        stage('Unit Test') {
            when { expression { env.LS_CI_MODE != 'DOCS' } }
            steps {
                dir('backend') {
                    bat 'call mvn -B jacoco:prepare-agent surefire:test -DfailIfNoTests=true -Djacoco.destFile=target/jacoco-unit.exec -Djacoco.sessionId=unit -Djacoco.append=false'
                }
            }
            post {
                always {
                    junit 'backend/target/surefire-reports/TEST-*.xml'
                }
            }
        }

        stage('Test preflight') {
            when { expression { env.LS_CI_MODE != 'DOCS' } }
            steps {
                powershell '''
                    $ErrorActionPreference = 'Stop'
                    $listeners = @(Get-NetTCPConnection -State Listen | Where-Object LocalPort -in 8085,5175)
                    $listeners | Select-Object LocalPort,OwningProcess
                    if ($listeners.Count) { throw 'LiftSafe port occupied' }
                '''
            }
        }

        stage('Isolated tests') {
            when { expression { env.LS_CI_MODE != 'DOCS' } }
            parallel {
                stage('Integration Test') {
                    steps {
                        bat 'powershell.exe -NoProfile -ExecutionPolicy RemoteSigned -File backend/integration.ps1 -Coverage -DeferReport'
                    }
                }
                stage('Selenium A') {
                    steps {
                        bat 'powershell.exe -NoProfile -ExecutionPolicy RemoteSigned -File backend/integration.ps1 -E2E -Coverage -Group A'
                    }
                }
                stage('Selenium B') {
                    steps {
                        bat 'powershell.exe -NoProfile -ExecutionPolicy RemoteSigned -File backend/integration.ps1 -E2E -Coverage -Group B'
                    }
                }
            }
            post {
                always {
                    bat 'powershell.exe -NoProfile -ExecutionPolicy RemoteSigned -File ai-agent/ci-python.ps1 collect'
                    junit 'backend/target/surefire-reports/TEST-*IT.xml,backend/target/surefire-reports/TEST-*E2E.xml'
                }
            }
        }

        stage('FAST analysis') {
            when { expression { env.LS_CI_MODE == 'FAST' } }
            steps {
                bat 'powershell.exe -NoProfile -ExecutionPolicy RemoteSigned -File ai-agent/ci-python.ps1 analysis'
                bat 'powershell.exe -NoProfile -ExecutionPolicy RemoteSigned -File ai-agent/ci-python.ps1 tests'
                bat 'powershell.exe -NoProfile -ExecutionPolicy RemoteSigned -File ai-agent/ci-python.ps1 fast'
            }
        }

        stage('Coverage') {
            when { expression { env.LS_CI_MODE == 'FULL' } }
            steps {
                dir('backend') {
                    bat 'call mvn -B jacoco:merge@combined jacoco:report'
                }
                bat 'powershell.exe -NoProfile -ExecutionPolicy RemoteSigned -File ai-agent/ci-python.ps1 coverage'
            }
        }

        stage('Backend Package') {
            when { expression { env.LS_CI_MODE == 'FULL' } }
            steps {
                script {
                    if (currentBuild.currentResult != 'SUCCESS') {
                        error 'Package BLOCKED: tests or coverage'
                    }
                }
                dir('backend') {
                    bat(label: 'Maven ile paketle', script: 'call mvn -B -DskipTests package')
                    script {
                        env.LIFTSAFE_PACKAGE_SHA256 = powershell(returnStdout: true, script: '''
                            $ErrorActionPreference = 'Stop'
                            $jars = @(Get-ChildItem -LiteralPath target -File -Filter '*.jar')
                            if ($jars.Count -ne 1) { throw 'Unexpected jar count' }
                            (Get-FileHash -LiteralPath $jars[0].FullName -Algorithm SHA256).Hash
                        ''').trim()
                    }
                }
            }
        }

        stage('AI Agent') {
            when { expression { env.LS_CI_MODE == 'FULL' } }
            steps {
                catchError(buildResult: 'FAILURE', stageResult: 'FAILURE', catchInterruptions: false) {
                    timeout(time: 5, unit: 'MINUTES') {
                        bat 'powershell.exe -NoProfile -ExecutionPolicy RemoteSigned -File ai-agent/ci-python.ps1 analysis'
                        bat 'powershell.exe -NoProfile -ExecutionPolicy RemoteSigned -File ai-agent/ci-python.ps1 tests'
                        script { env.LIFTSAFE_GENERATION_STARTED = 'true' }
                        withCredentials([string(credentialsId: 'groq-api-key', variable: 'GROQ_API_KEY')]) {
                            bat '@powershell.exe -NoProfile -ExecutionPolicy RemoteSigned -File ai-agent/ci-python.ps1 generate'
                        }
                        script {
                            if (env.REVIEW_TESTS == 'true') {
                                bat 'powershell.exe -NoProfile -ExecutionPolicy RemoteSigned -File ai-agent/ci-python.ps1 verify'
                            }
                        }
                        bat 'powershell.exe -NoProfile -ExecutionPolicy RemoteSigned -File backend/integration.ps1 -AiAgent'
                    }
                }
            }
        }

        stage('Quality Dashboard') {
            when { expression { env.LS_CI_MODE == 'FULL' } }
            steps {
                bat 'powershell.exe -NoProfile -ExecutionPolicy RemoteSigned -File ai-agent/ci-python.ps1 dashboard'
            }
        }

        stage('Quality Gate') {
            when { expression { env.LS_CI_MODE == 'FULL' } }
            steps {
                bat 'powershell.exe -NoProfile -ExecutionPolicy RemoteSigned -File ai-agent/ci-python.ps1 diagnose'
                script {
                    env.LS_DIAGNOSED = 'true'
                    if (fileExists('ai-agent/reports/failures.json')) { error 'Test diagnosis BLOCKED' }
                }
                bat 'powershell.exe -NoProfile -ExecutionPolicy RemoteSigned -File ai-agent/ci-python.ps1 gate'
                script {
                    if (currentBuild.currentResult != 'SUCCESS') {
                        error 'Mandatory stage failed'
                    }
                    env.LIFTSAFE_GATE_PASSED = 'true'
                }
            }
        }

        stage('Deploy') {
            when { expression { mainPush() } }
            environment {
                LIFTSAFE_DEPLOY_ENABLED = 'true'
                LIFTSAFE_DEPLOY_REF = 'origin/main'
            }
            steps {
                script {
                    if (currentBuild.currentResult != 'SUCCESS' || env.LIFTSAFE_GATE_PASSED != 'true') {
                        error 'Deploy BLOCKED: Quality Gate'
                    }
                    verifyMainRevision()
                    def command = '@powershell.exe -NoProfile -ExecutionPolicy RemoteSigned -File ai-agent/ci-python.ps1 deploy'
                    if (env.JOB_NAME == 'LiftSafe-CI-CD' &&
                            env.LIFTSAFE_DEPLOY_ENABLED == 'true' && env.LIFTSAFE_DEPLOY_REF &&
                            env.GIT_BRANCH == env.LIFTSAFE_DEPLOY_REF && !env.CHANGE_ID) {
                        timeout(time: 10, unit: 'MINUTES') {
                            withCredentials([file(credentialsId: 'liftsafe-deploy-config', variable: 'LIFTSAFE_DEPLOY_CONFIG')]) {
                                bat command
                            }
                        }
                    } else {
                        withEnv(['LIFTSAFE_DEPLOY_ENABLED=false', 'LIFTSAFE_DEPLOY_CONFIG=']) {
                            def outcome = bat(returnStatus: true, script: command)
                            if (outcome != 3) { error 'Release preparation failed' }
                        }
                        catchError(buildResult: 'SUCCESS', stageResult: 'NOT_BUILT') {
                            error 'Deploy BLOCKED: approved target or ref unavailable'
                        }
                    }
                }
            }
        }
    }

    post {
        always {
            script {
                if (env.LS_CI_MODE != 'FULL') {
                    echo "No release for $env.LS_CI_MODE"
                    return
                }
                if (env.LIFTSAFE_OBSERVE == 'true' && fileExists('ai-agent/reports/changes.txt')) {
                    catchError(buildResult: 'FAILURE', catchInterruptions: false) {
                        if (env.LS_DIAGNOSED != 'true') {
                            bat 'powershell.exe -NoProfile -ExecutionPolicy RemoteSigned -File ai-agent/ci-python.ps1 diagnose'
                        }
                        if (fileExists('ai-agent/reports/failures.json')) {
                            currentBuild.result = 'FAILURE'
                            if (env.FAILURE_ADVICE == 'true' && env.LIFTSAFE_GENERATION_STARTED != 'true') {
                                withCredentials([string(credentialsId: 'groq-api-key', variable: 'GROQ_API_KEY')]) {
                                    bat '@powershell.exe -NoProfile -ExecutionPolicy RemoteSigned -File ai-agent/ci-python.ps1 advise'
                                }
                                bat 'powershell.exe -NoProfile -ExecutionPolicy RemoteSigned -File ai-agent/ci-python.ps1 repair'
                            }
                        }
                    }
                }
                // Trusted main-only job. Enable only after repository owner approval.
                if (mainPush() && env.LS_PR_ENABLED == 'true' && env.LS_PR_REPO &&
                        env.LIFTSAFE_OBSERVE == 'true' && env.GIT_BRANCH == 'origin/main' &&
                        !env.CHANGE_ID && (!env.BRANCH_NAME || env.BRANCH_NAME == 'main') &&
                        ((env.LIFTSAFE_GATE_PASSED == 'true' && fileExists('ai-agent/reports/review/ReviewTest.java')) ||
                         fileExists('ai-agent/reports/repairs/ReviewTest.java'))) {
                    catchError(buildResult: 'UNSTABLE', catchInterruptions: false) {
                        withCredentials([string(credentialsId: 'liftsafe-test-pr', variable: 'LS_PR_TOKEN')]) {
                            bat '@powershell.exe -NoProfile -ExecutionPolicy RemoteSigned -File ai-agent/ci-python.ps1 publishPR'
                        }
                    }
                }
                if (!fileExists('ai-agent/reports/results.json')) {
                    writeFile file: 'ai-agent/reports/results.json', text: '{"gate":"BLOCKED","reason":"incomplete_agent"}'
                    if (!fileExists('ai-agent/reports/index.html')) {
                        writeFile file: 'ai-agent/reports/index.html', text: '<h1>AI Agent BLOCKED</h1><p>Incomplete execution</p>'
                    }
                }
                if (mainPush() && env.LIFTSAFE_OBSERVE == 'true' && fileExists('ai-agent/deployment.py') &&
                        !fileExists('ai-agent/reports/deployment.json')) {
                    bat returnStatus: true, script: 'powershell.exe -NoProfile -ExecutionPolicy RemoteSigned -File ai-agent/ci-python.ps1 deployFallback'
                }
                if (fileExists('backend/quality.py') && !fileExists('backend/target/site/quality-dashboard/index.html')) {
                    bat returnStatus: true, script: 'powershell.exe -NoProfile -ExecutionPolicy RemoteSigned -File ai-agent/ci-python.ps1 dashboard'
                }
            }
            archiveArtifacts artifacts: 'backend/target/surefire-reports/TEST-*.xml,backend/target/failsafe-reports/TEST-*.xml,backend/target/e2e-vite*.log,backend/target/jacoco*.exec,backend/target/site/jacoco/**,backend/target/site/quality-dashboard/**,ai-agent/reports/*.html,ai-agent/reports/*.json,ai-agent/reports/review/*.java,ai-agent/reports/repairs/*.java,ai-agent/reports/releases/*.zip', allowEmptyArchive: true
        }
        success {
            echo "LiftSafe CI PASS ($env.LS_CI_MODE)"
        }
        failure {
            echo 'LiftSafe CI başarısız. Hatanın ayrıntıları için başarısız aşamanın Jenkins konsol çıktısını inceleyin.'
        }
        cleanup {
            script {
                if (env.JOB_NAME == 'LiftSafe-PR' && env.LS_HEAD && env.LS_CI_MODE == 'FULL') {
                    def state = fullState(env.LS_CI_MODE, currentBuild.currentResult,
                        env.LIFTSAFE_GATE_PASSED, env.LS_HEAD, env.GIT_COMMIT)
                    if (state == 'success' && trustedHead() != env.LS_HEAD) {
                        notifyFull('failure')
                        error 'Superseded PR'
                    }
                    notifyFull(state)
                }
            }
        }
    }
}
