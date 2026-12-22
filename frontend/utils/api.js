
const API_BASE_URL="http://localhost:8080"
const TOKEN_KEY="auth_token"

export class ApiError extends Error{
       constructor(message,status,data){
           super(message)
           this.name="ApiError"
           this.status=status
           this.data=data
       }
}
export function saveToken(token){
     localStorage.setItem(TOKEN_KEY,token)
}
export function getToken(){
     return localStorage.getItem(TOKEN_KEY)
}
export function clearToken(){
     localStorage.removeItem(TOKEN_KEY)
}

async function request(path,{
        method="GET",body,auth=true
       }={}){
       const headers={}
       if(body!==undefined) headers["Content-Type"]="application/json"

       const token=getToken()

       if(auth && token) headers["Authorization"]=`Bearer ${token}`

       let response

       try{
        
           response=await fetch(`${API_BASE_URL}${path}`,{
                 method,
                 headers,
                 body: body !==undefined ? JSON.stringify(body) :undefined
           })

       }catch(error){
          
           throw new ApiError("Cannot reach the server. Check your internet connection and try again",0,null)
       }

       if(response.status==401 && auth){
           clearToken()
           goToLogin()
           throw new ApiError("Session expired. Please log in again",401,null)
       }
       const text=await response.text()
       let data=null
       if(text){
           try{
                data=JSON.parse(text)
           }catch{
                data=text
           }
       }
       if(!response.ok){
           const fieldErrors = data?.errors ? Object.values(data.errors) : [];
           const message = fieldErrors.length > 0 ? fieldErrors[0] : (data?.detail || `Request failed (${response.status})`);
           throw new ApiError(message,response.status,data)
       }
       return data
}
export const api={
       get:(path,opts)=>request(path,{...opts}),
       post:(path,body,opts)=>request(path,{method:"POST",body,...opts}),
       put:(path,body,opts)=>request(path,{method:"PUT",body,...opts}),
       delete:(path,opts)=>request(path,{method:"DELETE",...opts})
}

function goToLogin(){
      const page=window.location.pathname+window.location.search;
      window.location.href="../auth/index.html?redirect="+encodeURIComponent(page)
}

export function getSafeRedirect(){
       const target=new URLSearchParams(window.location.search).get("redirect")
       const isSafe = Boolean(target && /^\/?(?:[\w-]+\/)*[\w-]+\.html(\?[\w=&%.-]*)?$/.test(target));
       console.log(isSafe,target)
       return isSafe ? target:"../jobs/jobs.html"
}