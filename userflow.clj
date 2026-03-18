(config
  (text-field
   :name        "user_id"
   :label       "User ID"
   :placeholder "Enter User ID"
   :required     true)

 (password-field
  :name        "api_key"
  :label       "API Key"
  :placeholder "Enter your Userflow API Key"
  :required    true))


(default-source
 (http/get :base-url "https://api.userflow.com"
           (header-params
            "Authorization" (str "Bearer " (:api_key config))
            "Content-Type" "application/json"
            "Accept" "application/json"
            "Userflow-Version" "2020-01-03"))
 
 (paging/cursor-based
  :limit-param "limit"
  :cursor-param "starting_after")
 
 (error-handler
  (when :status 400 :action fail)
  (when :status 401 :action fail)
  (when :status 403 :action fail)
  (when :status 404 :action skip)
  (when :status 429 :action rate-limit)
  (when :status 500 :action retry)
  (when :status 503 :action retry)))


(temp-entity users
             (api-docs-url "https://docs.userflow.com/docs/api#list-users")
             (source
              (http/get :url "/users")
              (setup-test
               (upon-receiving
                :code 200 :action (pass)
                :code 401 :action (fail "Invalid Environment API key - please check your API credentials")
                :code 403 :action (fail "Access forbidden - verify environment API key has required permissions"))
               :instructions-docs-path "https://userflow.com/docs/api#users-api-authentication"
               :running-default-message "Testing Environment API key credentials..."
               :failure-default-message "Failed to authenticate with provided environment API key. Please verify your environment API key is correct."))
             (fields
              id :id))
 
