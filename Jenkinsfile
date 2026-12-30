
pipeline {
    agent any

    tools {
        jdk 'JDK21'
        maven 'Maven3'
    }

    options {
        timestamps()
        disableConcurrentBuilds()
    }

    environment {
        BUILD_PRODUCT = 'false'
        BUILD_CART = 'false'
        BUILD_ORDER = 'false'
        BUILD_PAYMENT = 'false'
        BUILD_NOTIFICATION = 'false'
    }

    stages {

        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Detect Changed Services') {
            steps {
                script {
                    def previousCommit =
                        env.GIT_PREVIOUS_SUCCESSFUL_COMMIT?.trim()

                    def currentCommit = env.GIT_COMMIT?.trim()

                    if (!previousCommit || !currentCommit) {
                        echo 'First build or previous commit unavailable. Building all services.'

                        env.BUILD_PRODUCT = 'true'
                        env.BUILD_CART = 'true'
                        env.BUILD_ORDER = 'true'
                        env.BUILD_PAYMENT = 'true'
                        env.BUILD_NOTIFICATION = 'true'

                    } else {
                        def changedOutput = powershell(
                            returnStdout: true,
                            script: """
                                git diff --name-only '${previousCommit}' '${currentCommit}'
                            """
                        ).trim()

                        def changedFiles = changedOutput
                            ? changedOutput.readLines().collect {
                                it.replace('\\', '/').toLowerCase()
                            }
                            : []

                        echo "Changed files:\\n${changedFiles.join('\n')}"

                        def buildAll = changedFiles.any { file ->
                            !(file.startsWith('product-service/') ||
                              file.startsWith('cart-service/') ||
                              file.startsWith('order-service/') ||
                              file.startsWith('payment-service/') ||
                              file.startsWith('notification-service/'))
                        }

                        if (buildAll) {
                            echo 'Shared or root-level changes detected. Building all services.'

                            env.BUILD_PRODUCT = 'true'
                            env.BUILD_CART = 'true'
                            env.BUILD_ORDER = 'true'
                            env.BUILD_PAYMENT = 'true'
                            env.BUILD_NOTIFICATION = 'true'

                        } else {
                            env.BUILD_PRODUCT = changedFiles.any {
                                it.startsWith('product-service/')
                            } ? 'true' : 'false'

                            env.BUILD_CART = changedFiles.any {
                                it.startsWith('cart-service/')
                            } ? 'true' : 'false'

                            env.BUILD_ORDER = changedFiles.any {
                                it.startsWith('order-service/')
                            } ? 'true' : 'false'

                            env.BUILD_PAYMENT = changedFiles.any {
                                it.startsWith('payment-service/')
                            } ? 'true' : 'false'

                            env.BUILD_NOTIFICATION = changedFiles.any {
                                it.startsWith('notification-service/')
                            } ? 'true' : 'false'
                        }
                    }

                    echo """
                    Services selected for CI:
                    Product      : ${env.BUILD_PRODUCT}
                    Cart         : ${env.BUILD_CART}
                    Order        : ${env.BUILD_ORDER}
                    Payment      : ${env.BUILD_PAYMENT}
                    Notification : ${env.BUILD_NOTIFICATION}
                    """
                }
            }
        }

        stage('Build Product Service') {
            when {
                expression { env.BUILD_PRODUCT == 'true' }
            }
            steps {
                bat 'mvn -B -f product-service/pom.xml clean verify'
                bat 'docker build -t shopsphere-product:ci-%BUILD_NUMBER% ./product-service'
            }
        }

        stage('Build Cart Service') {
            when {
                expression { env.BUILD_CART == 'true' }
            }
            steps {
                bat 'mvn -B -f cart-service/pom.xml clean verify'
                bat 'docker build -t shopsphere-cart:ci-%BUILD_NUMBER% ./cart-service'
            }
        }

        stage('Build Order Service') {
            when {
                expression { env.BUILD_ORDER == 'true' }
            }
            steps {
                bat 'mvn -B -f order-service/pom.xml clean verify'
                bat 'docker build -t shopsphere-order:ci-%BUILD_NUMBER% ./order-service'
            }
        }

        stage('Build Payment Service') {
            when {
                expression { env.BUILD_PAYMENT == 'true' }
            }
            steps {
                bat 'mvn -B -f payment-service/pom.xml clean verify'
                bat 'docker build -t shopsphere-payment:ci-%BUILD_NUMBER% ./payment-service'
            }
        }

        stage('Build Notification Service') {
            when {
                expression { env.BUILD_NOTIFICATION == 'true' }
            }
            steps {
                bat 'mvn -B -f notification-service/pom.xml clean verify'
                bat 'docker build -t shopsphere-notification:ci-%BUILD_NUMBER% ./notification-service'
            }
        }
    }

    post {
        success {
            echo 'ShopSphere CI completed successfully!'
        }

        failure {
            echo 'ShopSphere CI failed. Check the failed stage.'
        }
    }
}
