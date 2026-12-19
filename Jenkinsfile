
@Library('cicd-shared') _

pipeline {
    agent any

    options {
        skipDefaultCheckout()
    }

    environment {
        CI = 'true'
    }

    stages {
        stage('Checkout') {
            steps {
                script {
                    def config = environments.forBranch(env.BRANCH_NAME)

                    env.IMAGE_NAME = config.image
                    env.CONTAINER_NAME = config.container
                    env.HOST_PORT = config.port
                    env.DEPLOY_JOB = config.deployJob
                }

                checkout scm
            }
        }

        stage('Build') {
            agent {
                docker {
                    image 'node:7.8.0'
                    reuseNode true
                    args '--user 101:103 -e HOME=/tmp'
                }
            }

            steps {
                sh 'npm install'
            }
        }

        stage('Test') {
            agent {
                docker {
                    image 'node:7.8.0'
                    reuseNode true
                    args '--user 101:103 -e HOME=/tmp'
                }
            }

            steps {
                sh 'npm test'
            }
        }

        stage('Lint (Hadolint)') {
            steps {
                sh 'docker run --rm -i hadolint/hadolint < Dockerfile'
            }
        }

        stage('Build Image') {
            steps {
                script {
                    env.FULL_IMAGE = dockerOps.buildImage(env.IMAGE_NAME)
                }
            }
        }

        stage('Security Scan (Trivy)') {
            steps {
                script {
                    dockerOps.scanImage(env.FULL_IMAGE)
                }

                archiveArtifacts(
                    artifacts: 'trivy-report.json',
                    fingerprint: true
                )
            }
        }

        stage('Push Image') {
            steps {
                script {
                    dockerOps.pushImage(env.FULL_IMAGE)
                }
            }
        }

        stage('Trigger Deployment') {
            steps {
                build(
                    job: env.DEPLOY_JOB,
                    parameters: [
                        string(name: 'IMAGE', value: env.FULL_IMAGE),
                        string(name: 'CONTAINER_NAME', value: env.CONTAINER_NAME),
                        string(name: 'HOST_PORT', value: env.HOST_PORT)
                    ],
                    wait: false
                )
            }
        }
    }
}
