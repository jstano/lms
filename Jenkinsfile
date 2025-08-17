@Library('unifocus-jenkins') _
pipeline {
   parameters {
      booleanParam(defaultValue: false, description: 'Whether or not to output a watsonSwing.jar artifact', name: 'buildWatsonSwingJar')
      booleanParam(defaultValue: false, description: 'Whether or not to output an rms-db-tool.jar artifact', name: 'buildImportExportDBFatJar')
      booleanParam(defaultValue: false, description: 'Whether to run integration tests', name: 'runIntegrationTests')
      booleanParam(defaultValue: false, description: 'Whether to run sonar', name: 'runSonar')
      string(defaultValue: 'java8', description: 'Which node to run builds on', name: 'buildNodeLabel')
   }

   agent {
      node {
         label params.buildNodeLabel
      }
   }

   options {
      buildDiscarder(logRotator(numToKeepStr: '5'))
      disableConcurrentBuilds()
      timestamps()
      skipDefaultCheckout()
   }

   triggers {
      pollSCM('H/2 * * * *')
   }

   environment {
      GRADLE_OPTS = getGradleOpts(params)
   }

   stages {
      stage('Clean Workspace') {
         steps {
            cleanWs()
            checkout scm
         }
      }
      stage('Build') {
         when {
            expression { !params.runIntegrationTests || !params.runSonar }
         }
         steps {
            gradlew(['clean', 'build', 'dockerPush', 'dockerImageUrl'])
         }
         post {
            always {
               junit testResults: '**/build/test-results/**/*.xml', allowEmptyResults: true
            }
         }
      }
      stage('Archive Artifacts') {
         when {
            expression { !params.runIntegrationTests || !params.runSonar }
         }
         steps {
            archiveArtifacts getArtifacts(params)
         }
      }
      stage('Integration Tests') {
         when {
            expression { params.runIntegrationTests }
         }
         steps {
            gradlew(['integrationTest'])
         }
         post {
            always {
               junit testResults: '**/build/test-results/**/*.xml', healthScaleFactor: 1.0
            }
         }
      }
      stage('Sonar Analysis') {
         when {
            expression { params.runSonar }
         }
         steps {
            gradlew(['sonarqube'])
         }
      }
   }

   post {
      success {
         tagBuild()
         cleanWs()
      }
      fixed {
         sendEmail()
      }
      failure {
         sendEmail()
      }
   }
}

def getArtifacts(params) {
   def artifacts = 'application-web/build/libs/taps.war, interfaces/legacy/build/libs/rms-interfaces.jar, application-web/build/docker-image-url.txt'
   if (params.buildWatsonSwingJar) {
      artifacts += ', watson-swing/build/libs/watsonSwing.jar'
   }
   if (params.buildImportExportDBFatJar) {
      artifacts += ', import-export-db/build/libs/rms-db-tool.jar'
   }

   echo "Artifacts = ${artifacts}"

   return artifacts
}

def getGradleOpts(params) {
   def gradleOpts = "-Xmx12g -Xss512m -XX:+UseG1GC -XX:+UseStringDeduplication"

   if (params.buildWatsonSwingJar) {
      gradleOpts += " -DbuildWatsonSwingJar"
   }

   if (params.buildImportExportDBFatJar) {
      gradleOpts += " -DbuildImportExportDBFatJar"
   }

   return gradleOpts.trim()
}
