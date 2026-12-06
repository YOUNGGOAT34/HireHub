
const API_BASE_URL="http://localhost:8080"
const TOKEN_KEY="auth_token"

function saveToken(token){
     localStorage.setItem(TOKEN_KEY,token)
}

function getToken(){
     return localStorage.getItem(TOKEN_KEY)
}

function clearToken(){
     localStorage.removeItem(TOKEN_KEY)
}

async function apiRequest(path,{method="GET",body,auth=false}={}){
        const headers={"Content-Type":"application/json"}
        if(auth){
            const token=getToken();
            if(token){
                headers["Authorization"]="Bearer "+token;
            }
        }

        let response;
        try{
             response=await fetch(API_BASE_URL+path,{
                  method:method,
                  headers:headers,
                  body:body?JSON.stringify(body):undefined
             })
        }catch(networkError){
             throw new Error("Cannot reach the server.")
        }     
        const data=await response.json().catch(function (){
             return null;
        })

        if(response.status==401 && auth){
             clearToken();
             goToLogin()
             throw new Error("Session expired. Please log in again")
        }
        if(!response.ok){
              const error= new Error(data.detail || data.message || "Request failed (" +response.status+")")
              error.status=response.status
              throw error
        }
        return data;
}


function goToLogin(){
      const page=window.location.pathname.split("/").pop()+window.location.search;
    
      window.location.href="index.html?redirect="+encodeURIComponent(page)
}

function getSafeRedirect(){
       const target=new URLSearchParams(window.location.search).get("redirect")
       const isSafe=target && /^[\w-]+\.html(\?[\w=&%.-]*)?$/.test(target)
       return isSafe ? target:"../jobs/jobs.html"
}