def buildImage(String imageName, String tag = 'v1.0') {
    def fullImage

    withCredentials([
        usernamePassword(
            credentialsId: 'dockerhub-credentials',
            usernameVariable: 'DOCKERHUB_USER',
            passwordVariable: 'DOCKERHUB_TOKEN'
        )
    ]) {
        fullImage = "${env.DOCKERHUB_USER}/${imageName}:${tag}"
        docker.build(fullImage)
    }

    return fullImage
}

def scanImage(String image) {
    withEnv(["IMAGE=${image}"]) {
        sh '''
            trivy --config "" --cache-dir /var/lib/jenkins/.cache/trivy image \
                --scanners vuln \
                --exit-code 0 \
                --format json \
                --output trivy-report.json \
                "$IMAGE"

            echo "Vulnerability Report:"

            trivy --config "" --cache-dir /var/lib/jenkins/.cache/trivy convert \
                --scanners vuln \
                --format table \
                trivy-report.json
        '''
    }
}

def pushImage(String image) {
    docker.withRegistry(
        'https://index.docker.io/v1/',
        'dockerhub-credentials'
    ) {
        docker.image(image).push()
    }
}

def pullImage(String image) {
    docker.withRegistry(
        'https://index.docker.io/v1/',
        'dockerhub-credentials'
    ) {
        docker.image(image).pull()
    }
}

def deployContainer(String image, String container, String port) {
    withEnv([
        "IMAGE=${image}",
        "CONTAINER_NAME=${container}",
        "HOST_PORT=${port}"
    ]) {
        sh '''
            if docker container inspect "$CONTAINER_NAME" >/dev/null 2>&1; then
                docker rm -f "$CONTAINER_NAME"
            fi

            docker run -d \
                --name "$CONTAINER_NAME" \
                --expose "$HOST_PORT" \
                -p "$HOST_PORT:3000" \
                "$IMAGE"
        '''
    }
}
