
import {api} from "../utils/api.js"


 async function loadProfile(){
    try{
        const profile=await api.get("/users/me",{auth:true})
        document.getElementById("profile-name").textContent=`${profile.firstName} ${profile.lastName}`
        document.getElementById("firstName").value=profile.firstName
        document.getElementById("lastName").value=profile.lastName
        document.getElementById("email").value=profile.email
        console.log(profile)
    }catch(error){
         console.log(error)
    }  
}

loadProfile()
