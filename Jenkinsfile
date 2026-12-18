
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
        stage('Configure') {
            steps {
                script {
                    def environments = [
                        main: [
                            image: 'nodemain',
                            container: 'nodemain',
                            port: '3000'
                        ],
                        dev: [
                            image: 'nodedev',
                            container: 'nodedev',
                            port: '3001'
                        ]
                    ]

                    def config = environments[env.BRANCH_NAME]

                    if (config == null) {
                        error "Unsupported branch: ${env.BRANCH_NAME}"
                    }

                    env.IMAGE_NAME = config.image
                    env.CONTAINER_NAME = config.container
                    env.HOST_PORT = config.port
                }
            }
        }

        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Install Dependencies') {
            steps {
                sh 'npm install'
            }
        }

        stage('Test') {
            steps {
                sh 'npm test'
            }
        }

        stage('Build Docker Image') {
            steps {
                sh 'docker build -t ${IMAGE_NAME}:v1.0 .'
            }
        }

        stage('Deploy') {
            steps {
                sh '''
                    if docker container inspect "$CONTAINER_NAME" >/dev/null 2>&1; then
                        docker rm -f "$CONTAINER_NAME"
                    fi

                    docker run -d \
                        --name "$CONTAINER_NAME" \
                        --expose "$HOST_PORT" \
                        -p "$HOST_PORT:3000" \
                        "$IMAGE_NAME:v1.0"
                '''
            }
        }
    }
}
