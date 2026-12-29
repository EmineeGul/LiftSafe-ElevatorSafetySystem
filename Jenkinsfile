pipeline {
    agent any

    triggers {
        githubPush()
    }

    options {
        skipDefaultCheckout()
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
                checkout scm
                bat(label: 'Java sürümü', script: 'java -version')
                bat(label: 'Java 17 doğrulaması', script: '''@echo off
java -XshowSettings:properties -version 2>&1 | findstr /R /C:"java.specification.version = 17$" >nul
if errorlevel 1 (
    echo Java 17 gerekli. Jenkins Tools altindaki JDK17 ayarini kontrol edin.
    exit /b 1
)
''')
                bat(label: 'Maven sürümü', script: 'call mvn --version')
                bat(label: 'Git sürümü', script: 'git --version')
                bat(label: 'Node.js sürümü', script: 'node --version')
                bat 'powershell.exe -NoProfile -ExecutionPolicy RemoteSigned -File ai-agent/ci-python.ps1 check'
                bat(label: 'NPM sürümü', script: 'call npm --version')
            }
        }

        stage('Unit Test') {
            steps {
                dir('backend') {
                    bat 'call mvn -B org.jacoco:jacoco-maven-plugin:0.8.13:prepare-agent test -Djacoco.append=false'
                }
            }
            post {
                always {
                    junit 'backend/target/surefire-reports/TEST-*.xml'
                }
            }
        }

        stage('Integration Test') {
            steps {
                bat 'powershell.exe -NoProfile -ExecutionPolicy RemoteSigned -File backend/integration.ps1 -Coverage -DeferReport'
            }
            post {
                always {
                    junit 'backend/target/surefire-reports/TEST-*IT.xml'
                }
            }
        }

        stage('Coverage') {
            steps {
                dir('backend') {
                    bat 'call mvn -B org.jacoco:jacoco-maven-plugin:0.8.13:report'
                }
                bat 'powershell.exe -NoProfile -ExecutionPolicy RemoteSigned -File ai-agent/ci-python.ps1 coverage'
            }
        }

        stage('Backend Package') {
            steps {
                dir('backend') {
                    // Birim testleri önceki aşamada çalıştı, paketlerken tekrar çalıştırma.
                    bat(label: 'Maven ile paketle', script: 'call mvn -B -DskipTests package')
                }
            }
        }

        stage('Frontend Build') {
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

        stage('Selenium E2E') {
            steps {
                powershell '''
                    $ErrorActionPreference = 'Stop'
                    $listeners = @(Get-NetTCPConnection -State Listen | Where-Object LocalPort -in 8085,5175)
                    $listeners | Select-Object LocalPort,OwningProcess
                    if ($listeners.Count) { throw 'LiftSafe port occupied' }
                '''
                bat 'powershell.exe -NoProfile -ExecutionPolicy RemoteSigned -File backend/integration.ps1 -E2E'
            }
            post {
                always {
                    junit 'backend/target/surefire-reports/TEST-*E2E.xml'
                }
            }
        }

        stage('AI Agent') {
            steps {
                catchError(buildResult: 'FAILURE', stageResult: 'FAILURE', catchInterruptions: false) {
                    timeout(time: 5, unit: 'MINUTES') {
                        bat 'powershell.exe -NoProfile -ExecutionPolicy RemoteSigned -File ai-agent/ci-python.ps1 analysis'
                        bat 'powershell.exe -NoProfile -ExecutionPolicy RemoteSigned -File ai-agent/ci-python.ps1 tests'
                        withCredentials([string(credentialsId: 'groq-api-key', variable: 'GROQ_API_KEY')]) {
                            bat '@powershell.exe -NoProfile -ExecutionPolicy RemoteSigned -File ai-agent/ci-python.ps1 generate'
                        }
                        bat 'powershell.exe -NoProfile -ExecutionPolicy RemoteSigned -File backend/integration.ps1 -AiAgent'
                    }
                }
            }
        }

        stage('Quality Dashboard') {
            steps {
                bat 'powershell.exe -NoProfile -ExecutionPolicy RemoteSigned -File ai-agent/ci-python.ps1 dashboard'
            }
        }

        stage('Quality Gate') {
            steps {
                bat 'powershell.exe -NoProfile -ExecutionPolicy RemoteSigned -File ai-agent/ci-python.ps1 gate'
                script {
                    if (currentBuild.currentResult != 'SUCCESS') {
                        error 'Mandatory stage failed'
                    }
                }
            }
        }
    }

    post {
        always {
            script {
                if (!fileExists('ai-agent/reports/results.json')) {
                    writeFile file: 'ai-agent/reports/results.json', text: '{"gate":"BLOCKED","reason":"incomplete_agent"}'
                    writeFile file: 'ai-agent/reports/index.html', text: '<h1>AI Agent BLOCKED</h1><p>Incomplete execution</p>'
                }
                if (fileExists('backend/quality.py') && !fileExists('backend/target/site/quality-dashboard/index.html')) {
                    bat returnStatus: true, script: 'powershell.exe -NoProfile -ExecutionPolicy RemoteSigned -File ai-agent/ci-python.ps1 dashboard'
                }
            }
            archiveArtifacts artifacts: 'backend/target/surefire-reports/TEST-*.xml,backend/target/failsafe-reports/TEST-*.xml,backend/target/e2e-vite.log,backend/target/jacoco.exec,backend/target/site/jacoco/**,backend/target/site/quality-dashboard/**,ai-agent/reports/*.html,ai-agent/reports/*.json', allowEmptyArchive: true
        }
        success {
            echo 'LiftSafe CI başarılı. Backend birim testleri geçti, backend paketi ve frontend üretim çıktısı oluşturuldu.'
        }
        failure {
            echo 'LiftSafe CI başarısız. Hatanın ayrıntıları için başarısız aşamanın Jenkins konsol çıktısını inceleyin.'
        }
    }
}
