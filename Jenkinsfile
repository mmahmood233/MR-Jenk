pipeline {
    agent any
    
    parameters {
        choice(
            name: 'ENVIRONMENT',
            choices: ['development', 'staging', 'production'],
            description: 'Select deployment environment'
        )
        booleanParam(
            name: 'RUN_TESTS',
            defaultValue: true,
            description: 'Run automated tests'
        )
        booleanParam(
            name: 'DEPLOY',
            defaultValue: true,
            description: 'Deploy after successful build'
        )
    }
    
    environment {
        DOCKER_REGISTRY = 'docker.io'
        DOCKER_CREDENTIALS_ID = 'docker-hub-credentials'
        SLACK_CHANNEL = '#builds'
        EMAIL_RECIPIENTS = 'team@example.com'
    }
    
    options {
        buildDiscarder(logRotator(numToKeepStr: '10'))
        timestamps()
        timeout(time: 30, unit: 'MINUTES')
    }
    
    stages {
        stage('Checkout') {
            steps {
                script {
                    echo "🔄 Checking out code from Git..."
                    checkout scm
                    
                    env.GIT_COMMIT_SHORT = sh(
                        script: "git rev-parse --short HEAD",
                        returnStdout: true
                    ).trim()
                    
                    env.BUILD_VERSION = "${env.BUILD_NUMBER}-${env.GIT_COMMIT_SHORT}"
                }
            }
        }
        
        stage('Build Backend Services') {
            parallel {
                stage('Build User Service') {
                    steps {
                        dir('services/user-service') {
                            sh 'mvn clean package -DskipTests'
                        }
                    }
                }
                stage('Build Product Service') {
                    steps {
                        dir('services/product-service') {
                            sh 'mvn clean package -DskipTests'
                        }
                    }
                }
                stage('Build Order Service') {
                    steps {
                        dir('services/order-service') {
                            sh 'mvn clean package -DskipTests'
                        }
                    }
                }
                stage('Build Inventory Service') {
                    steps {
                        dir('services/inventory-service') {
                            sh 'mvn clean package -DskipTests'
                        }
                    }
                }
            }
        }
        
        stage('Build Frontend') {
            steps {
                dir('frontend/ecommerce-app') {
                    sh 'npm install'
                    sh 'npm run build --prod'
                }
            }
        }
        
        stage('Run Tests') {
            when {
                expression { params.RUN_TESTS == true }
            }
            parallel {
                stage('Backend Tests') {
                    steps {
                        script {
                            def services = ['user-service', 'product-service', 'order-service', 'inventory-service']
                            services.each { service ->
                                dir("services/${service}") {
                                    sh 'mvn test'
                                    junit '**/target/surefire-reports/*.xml'
                                }
                            }
                        }
                    }
                }
                stage('Frontend Tests') {
                    steps {
                        dir('frontend/ecommerce-app') {
                            sh 'npm test -- --watch=false --browsers=ChromeHeadless'
                            junit '**/test-results/*.xml'
                        }
                    }
                }
            }
            post {
                failure {
                    echo "❌ Tests failed! Pipeline will stop."
                    error("Test stage failed")
                }
            }
        }
        
        stage('Code Quality Analysis') {
            steps {
                script {
                    echo "📊 Running code quality checks..."
                    def services = ['user-service', 'product-service', 'order-service', 'inventory-service']
                    services.each { service ->
                        dir("services/${service}") {
                            sh 'mvn verify'
                        }
                    }
                }
            }
        }
        
        stage('Build Docker Images') {
            steps {
                script {
                    echo "🐳 Building Docker images..."
                    
                    def services = ['user-service', 'product-service', 'order-service', 'inventory-service']
                    services.each { service ->
                        dir("services/${service}") {
                            sh "docker build -t ${service}:${env.BUILD_VERSION} ."
                            sh "docker tag ${service}:${env.BUILD_VERSION} ${service}:latest"
                        }
                    }
                    
                    dir('frontend/ecommerce-app') {
                        sh "docker build -t ecommerce-frontend:${env.BUILD_VERSION} ."
                        sh "docker tag ecommerce-frontend:${env.BUILD_VERSION} ecommerce-frontend:latest"
                    }
                }
            }
        }
        
        stage('Deploy') {
            when {
                expression { params.DEPLOY == true }
            }
            steps {
                script {
                    echo "🚀 Deploying to ${params.ENVIRONMENT} environment..."
                    
                    try {
                        sh """
                            docker-compose down || true
                            docker-compose up -d
                        """
                        
                        echo "✅ Deployment successful!"
                        
                        sleep(time: 30, unit: 'SECONDS')
                        
                        sh '''
                            curl -f http://localhost:8081/actuator/health || exit 1
                            curl -f http://localhost:8082/actuator/health || exit 1
                            curl -f http://localhost:8083/actuator/health || exit 1
                            curl -f http://localhost:8084/actuator/health || exit 1
                        '''
                        
                        echo "✅ Health checks passed!"
                        
                    } catch (Exception e) {
                        echo "❌ Deployment failed! Initiating rollback..."
                        currentBuild.result = 'FAILURE'
                        error("Deployment failed: ${e.message}")
                    }
                }
            }
            post {
                failure {
                    script {
                        echo "🔄 Rolling back to previous version..."
                        sh '''
                            docker-compose down
                            docker tag user-service:previous user-service:latest
                            docker tag product-service:previous product-service:latest
                            docker tag order-service:previous order-service:latest
                            docker tag inventory-service:previous inventory-service:latest
                            docker tag ecommerce-frontend:previous ecommerce-frontend:latest
                            docker-compose up -d
                        '''
                        echo "✅ Rollback completed!"
                    }
                }
                success {
                    script {
                        sh '''
                            docker tag user-service:latest user-service:previous
                            docker tag product-service:latest product-service:previous
                            docker tag order-service:latest order-service:previous
                            docker tag inventory-service:latest inventory-service:previous
                            docker tag ecommerce-frontend:latest ecommerce-frontend:previous
                        '''
                    }
                }
            }
        }
        
        stage('Archive Artifacts') {
            steps {
                script {
                    echo "📦 Archiving build artifacts..."
                    archiveArtifacts artifacts: '**/target/*.jar', fingerprint: true
                    archiveArtifacts artifacts: 'frontend/ecommerce-app/dist/**/*', fingerprint: true
                }
            }
        }
    }
    
    post {
        always {
            cleanWs()
        }
        success {
            script {
                echo "✅ Pipeline completed successfully!"
                
                emailext(
                    subject: "✅ Build Success: ${env.JOB_NAME} #${env.BUILD_NUMBER}",
                    body: """
                        <h2>Build Successful</h2>
                        <p><strong>Job:</strong> ${env.JOB_NAME}</p>
                        <p><strong>Build Number:</strong> ${env.BUILD_NUMBER}</p>
                        <p><strong>Environment:</strong> ${params.ENVIRONMENT}</p>
                        <p><strong>Build Version:</strong> ${env.BUILD_VERSION}</p>
                        <p><strong>Build URL:</strong> <a href="${env.BUILD_URL}">${env.BUILD_URL}</a></p>
                    """,
                    to: "${env.EMAIL_RECIPIENTS}",
                    mimeType: 'text/html'
                )
                
                slackSend(
                    channel: "${env.SLACK_CHANNEL}",
                    color: 'good',
                    message: "✅ Build Success: ${env.JOB_NAME} #${env.BUILD_NUMBER} - ${params.ENVIRONMENT}"
                )
            }
        }
        failure {
            script {
                echo "❌ Pipeline failed!"
                
                emailext(
                    subject: "❌ Build Failed: ${env.JOB_NAME} #${env.BUILD_NUMBER}",
                    body: """
                        <h2>Build Failed</h2>
                        <p><strong>Job:</strong> ${env.JOB_NAME}</p>
                        <p><strong>Build Number:</strong> ${env.BUILD_NUMBER}</p>
                        <p><strong>Environment:</strong> ${params.ENVIRONMENT}</p>
                        <p><strong>Build URL:</strong> <a href="${env.BUILD_URL}">${env.BUILD_URL}</a></p>
                        <p>Please check the console output for details.</p>
                    """,
                    to: "${env.EMAIL_RECIPIENTS}",
                    mimeType: 'text/html'
                )
                
                slackSend(
                    channel: "${env.SLACK_CHANNEL}",
                    color: 'danger',
                    message: "❌ Build Failed: ${env.JOB_NAME} #${env.BUILD_NUMBER} - ${params.ENVIRONMENT}"
                )
            }
        }
    }
}
