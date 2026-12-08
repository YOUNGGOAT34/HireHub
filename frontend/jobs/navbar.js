
import {getToken,clearToken} from "../auth/api.js"

const loginLink=document.getElementById("login-link")
const logoutBtn=document.getElementById("logout-btn")

if(getToken()){
     loginLink.classList.add("hidden")
     logoutBtn.classList.remove("hidden")
}

logoutBtn.addEventListener("click",function(){
      clearToken()
      window.location.reload()
})




