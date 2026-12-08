
import {api} from "../utils/api.js"


const viewSection=document.getElementById("view-section")
const editSection=document.getElementById("edit-section")
const editBtn=document.getElementById("edit-profile-btn")
const cancelEditBtn=document.getElementById("cancel-edit-btn")
const avatarActions=document.getElementById("avatar-actions")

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

function enterEditMode(){
      viewSection.classList.add("hidden")
      editSection.classList.remove("hidden")
      avatarActions.classList.remove("hidden")
      editBtn.classList.add("hidden")
}

function exitEditMode(){
     editSection.classList.add("hidden")
     avatarActions.classList.add("hidden")
     viewSection.classList.remove("hidden")
     editBtn.classList.remove("hidden")
}

editBtn.addEventListener("click",enterEditMode);
cancelEditBtn.addEventListener("click",()=>{
       exitEditMode()
})
