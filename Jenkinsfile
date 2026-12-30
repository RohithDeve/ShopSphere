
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
                    def currentCommit = env.GIT_COMMIT?.trim()
                    def changedFiles = []

                    if (!currentCommit) {
                        error 'Unable to identify current Git commit.'
                    }

                    def parentCommit = powershell(
                        returnStdout: true,
                        script: """
                            git rev-parse ${currentCommit}^1
                        """
                    ).trim()

                    if (!parentCommit) {
                        echo 'No parent commit found. Building all services.'
                        changedFiles = ['BUILD_ALL']
                    } else {
                        def changedOutput = powershell(
                            returnStdout: true,
                            script: """
                                git diff --name-only ${parentCommit} ${currentCommit}
                            """
                        ).trim()

                        changedFiles = changedOutput
                            ? changedOutput.readLines().collect {
                                it.trim().replace('\\', '/').toLowerCase()
                            }
                            : []

                        echo "Detected files: ${changedFiles}"
                    }

                    def buildAll = changedFiles.contains('BUILD_ALL') ||
                        changedFiles.any { file ->
                            !(file.startsWith('product-service/') ||
                              file.startsWith('cart-service/') ||
                              file.startsWith('order-service/') ||
                              file.startsWith('payment-service/') ||
                              file.startsWith('notification-service/'))
                        }

                    def product = buildAll || changedFiles.any {
                        it.startsWith('product-service/')
                    }

                    def cart = buildAll || changedFiles.any {
                        it.startsWith('cart-service/')
                    }

                    def order = buildAll || changedFiles.any {
                        it.startsWith('order-service/')
                    }

                    def payment = buildAll || changedFiles.any {
                        it.startsWith('payment-service/')
                    }

                    def notification = buildAll || changedFiles.any {
                        it.startsWith('notification-service/')
                    }

                    env.BUILD_PRODUCT = product.toString()
                    env.BUILD_CART = cart.toString()
                    env.BUILD_ORDER = order.toString()
                    env.BUILD_PAYMENT = payment.toString()
                    env.BUILD_NOTIFICATION = notification.toString()

                    echo """
                    ===== SERVICE DETECTION RESULT =====
                    Product      : ${env.BUILD_PRODUCT}
                    Cart         : ${env.BUILD_CART}
                    Order        : ${env.BUILD_ORDER}
                    Payment      : ${env.BUILD_PAYMENT}
                    Notification : ${env.BUILD_NOTIFICATION}
                    ====================================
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
