pipeline {
    agent any

    tools {
        jdk 'JDK21'
        maven 'Maven3'
    }

    stages {

        stage('Build Product Service') {
            steps {
                bat 'mvn -B -f product-service/pom.xml -Dmaven.test.skip=true clean package'
            }
        }

        stage('Build Cart Service') {
            steps {
                bat 'mvn -B -f cart-service/pom.xml -Dmaven.test.skip=true clean package'
            }
        }

        stage('Build Order Service') {
            steps {
                bat 'mvn -B -f order-service/pom.xml -Dmaven.test.skip=true clean package'
            }
        }

        stage('Build Payment Service') {
            steps {
                bat 'mvn -B -f payment-service/pom.xml -Dmaven.test.skip=true clean package'
            }
        }

        stage('Build Notification Service') {
            steps {
                bat 'mvn -B -f notification-service/pom.xml -Dmaven.test.skip=true clean package'
            }
        }

        stage('Docker Environment Check') {
            steps {
                bat 'docker version'
            }
        }

        stage('Build Docker Images') {
            steps {
                bat 'docker build -t shopsphere-product:latest ./product-service'
                bat 'docker build -t shopsphere-cart:latest ./cart-service'
                bat 'docker build -t shopsphere-order:latest ./order-service'
                bat 'docker build -t shopsphere-payment:latest ./payment-service'
                bat 'docker build -t shopsphere-notification:latest ./notification-service'
            }
        }
    }

    post {
        success {
            echo 'ShopSphere CI Build Successful!'
        }
        failure {
            echo 'ShopSphere CI Build Failed!'
        }
    }
}
