pipeline {
    agent any

    options {
        skipDefaultCheckout()
    }

    // Derleme araçlarını Jenkins Tools üzerinden seç.
    tools {
        jdk 'JDK17'
        maven 'Maven3'
    }

    stages {
        stage('Kaynak kodu al') {
            steps {
                // İşte tanımlı GitHub deposunu ve dalı kullan.
                checkout scm
            }
        }

        stage('Araç sürümlerini denetle') {
            steps {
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
                bat(label: 'NPM sürümü', script: 'call npm --version')
            }
        }

        stage('Backend Unit Test') {
            steps {
                // Yeniden kullanılan çalışma alanındaki eski test raporlarını temizle.
                dir('backend/target/surefire-reports') {
                    deleteDir()
                }
                dir('backend') {
                    // Maven hata kodu döndürürse sonraki aşamalar atlanır.
                    bat(label: 'Maven ile birim testlerini çalıştır', script: 'call mvn -B test')
                }
            }
            post {
                always {
                    // Testler başarısız olsa da Surefire sonuçlarını Jenkins'e aktar.
                    junit 'backend/target/surefire-reports/TEST-*.xml'
                }
            }
        }

        stage('Backend Integration Test') {
            steps {
                dir('backend/target/surefire-reports') {
                    deleteDir()
                }
                bat 'powershell.exe -NoProfile -ExecutionPolicy RemoteSigned -File backend/integration.ps1'
            }
            post {
                always {
                    junit 'backend/target/surefire-reports/TEST-*IT.xml'
                }
            }
        }

        stage('Backend paketini oluştur') {
            steps {
                dir('backend') {
                    // Birim testleri önceki aşamada çalıştı, paketlerken tekrar çalıştırma.
                    bat(label: 'Maven ile paketle', script: 'call mvn -B -DskipTests clean package')
                }
            }
        }

        stage('Frontend bağımlılıklarını yükle') {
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
                }
            }
        }

        stage('Frontend üretim derlemesini oluştur') {
            steps {
                dir('frontend') {
                    bat(label: 'Vite ile üretim derlemesi', script: 'call npm run build')
                }
            }
        }
    }

    post {
        success {
            echo 'LiftSafe CI başarılı. Backend birim testleri geçti, backend paketi ve frontend üretim çıktısı oluşturuldu.'
        }
        failure {
            echo 'LiftSafe CI başarısız. Hatanın ayrıntıları için başarısız aşamanın Jenkins konsol çıktısını inceleyin.'
        }
    }
}
