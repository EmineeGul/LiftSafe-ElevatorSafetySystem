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

        stage('Backend paketini oluştur') {
            steps {
                dir('backend') {
                    // CI bu aşamada yalnızca derler ve paketler.
                    echo 'Backend testleri atlanıyor (-DskipTests).'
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
            echo 'LiftSafe CI başarılı. Backend paketi ve frontend üretim çıktısı oluşturuldu. Testler çalıştırılmadı.'
        }
        failure {
            echo 'LiftSafe CI başarısız. Hatanın ayrıntıları için başarısız aşamanın Jenkins konsol çıktısını inceleyin. Testler çalıştırılmadı.'
        }
    }
}
