def forBranch(String target) {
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

    def config = environments[target]

    if (config == null) {
        error "Unsupported environment: ${target}"
    }

    return config
}
