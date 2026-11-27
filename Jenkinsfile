stage('Verify NVD Credential') {
    steps {
        withCredentials([
            string(credentialsId: 'nvd-api-key', variable: 'NVD_API_KEY')
        ]) {
            sh '''
                if [ -n "$NVD_API_KEY" ]; then
                    echo "SUCCESS: NVD API key was loaded."
                else
                    echo "ERROR: NVD API key is empty."
                    exit 1
                fi
            '''
        }
    }
}
