
if(!getToken()){
    window.location.href="index.html"
}

const statusE1=document.getElementById("status")
document.getElementById("logout-btn").addEventListener("click",function(){
       
      clearToken();
      window.location.href="index.html"
})
apiRequest("/jobs",{auth: true})
.then(function(data){
     statusE1.textContent="Session verified with the server."
     console.log(data)
})
.catch(function(error){
     statusE1.textContent=error.message
})