pipeline {
    agent any

    tools {
        jdk 'JDK-21'
        maven 'Maven-3.9'
    }

    options {
        timeout(time: 15, unit: 'MINUTES')
        timestamps()
        buildDiscarder(logRotator(numToKeepStr: '10'))
    }

    environment {
        SELENIUM_URL = 'http://selenium-chrome:4444/wd/hub'
    }

    stages {
        stage('1. Checkout') {
            steps {
                checkout scm
            }
        }

        stage('2. Build & Compile') {
            steps {
                sh 'mvn clean compile test-compile'
            }
        }

        stage('3. Priority Smoke Tests (P1)') {
            steps {
                sh 'mvn test -Psmoke'
            }
        }

        stage('4. Full Regression & UI Tests (P2)') {
            steps {
                sh "mvn test -Pregression -Dselenium.url=${SELENIUM_URL}"
            }
        }

        stage('5. SonarQube Cloud Analysis') {
            steps {
                withSonarQubeEnv('SonarQube') {
                    sh 'mvn sonar:sonar -Dsonar.organization=sadyk2022 -Dsonar.projectKey=Sadyk2022_lab15-cicd-pipeline'
                }
            }
        }

        stage('6. Quality Gate') {
            steps {
                timeout(time: 3, unit: 'MINUTES') {
                    waitForQualityGate abortPipeline: false
                }
            }
        }
    }

    post {
        always {
            junit allowEmptyResults: true, testResults: '**/target/surefire-reports/*.xml'
            recordCoverage tools: [[parser: 'JACOCO', pattern: '**/target/site/jacoco/jacoco.xml']]
            allure commandline: 'Allure', includeProperties: false, jdk: '', results: [[path: 'target/allure-results']]
        }
        cleanup {
            cleanWs()
        }
    }
}
