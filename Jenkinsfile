pipeline {
    agent any

    tools {
        jdk 'JDK21'
        maven 'Maven'
    }

    stages {
        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Run IAM Automation Tests') {
            steps {
                bat 'mvn clean test -Dheadless=true'
            }
        }
    }

    post {
        always {

            archiveArtifacts artifacts: 'target/cucumber-reports/*, target/screenshots/*',
                             allowEmptyArchive: true

            emailext(
                to: '$DEFAULT_RECIPIENTS',
           
                subject: "IAM Automation - Build ${currentBuild.currentResult}",
                mimeType: 'text/html',
                body: """
                    <h2>IAM Automation Build Notification</h2>

                    <p><b>Project:</b> ${env.JOB_NAME}</p>
                    <p><b>Build Number:</b> ${env.BUILD_NUMBER}</p>
                    <p><b>Build Status:</b> ${currentBuild.currentResult}</p>

                    <p><b>Build URL:</b>
                    <a href="${env.BUILD_URL}">${env.BUILD_URL}</a></p>

                    <p>Regards,<br/>Jenkins Automation</p>
                """
            )
        }
    }
}