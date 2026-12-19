pipeline {
    agent any

    options {
        skipDefaultCheckout()
    }

    environment {
        CI = 'true'
    }

    tools {
        nodejs 'node'
    }

    stages {
        stage('Checkout') {
            steps {
                script {
                    def environments = [
                        main: [
                            image: 'nodemain',
                            container: 'nodemain',
                            port: '3000',
                            deployJob: 'Deploy_to_main'
                        ],
                        dev: [
                            image: 'nodedev',
                            container: 'nodedev',
                            port: '3001',
                            deployJob: 'Deploy_to_dev'
                        ]
                    ]

                    def config = environments[env.BRANCH_NAME]

                    if (config == null) {
                        error "Unsupported branch: ${env.BRANCH_NAME}"
                    }

                    env.IMAGE_NAME = config.image
                    env.CONTAINER_NAME = config.container
                    env.HOST_PORT = config.port
                    env.DEPLOY_JOB = config.deployJob
                }

                checkout scm
            }
        }

        stage('Build') {
            steps {
                sh 'npm install'
            }
        }

        stage('Test') {
            steps {
                sh 'npm test'
            }
        }

        stage('Build and Push Image') {
            steps {
                withCredentials([
                    usernamePassword(
                        credentialsId: 'dockerhub-credentials',
                        usernameVariable: 'DOCKERHUB_USER',
                        passwordVariable: 'DOCKERHUB_TOKEN'
                    )
                ]) {
                    script {
                        env.FULL_IMAGE =
                            "${env.DOCKERHUB_USER}/${env.IMAGE_NAME}:v1.0"

                        docker.withRegistry(
                            'https://index.docker.io/v1/',
                            'dockerhub-credentials'
                        ) {
                            def image = docker.build(env.FULL_IMAGE)
                            image.push()
                        }
                    }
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
