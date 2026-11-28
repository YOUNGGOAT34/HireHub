const loginSection=document.getElementById("login-section")
const signUpSection=document.getElementById("signup-section")
const showSignup=document.getElementById("show-signup")
const showLogin=document.getElementById("show-login")

//show sign up form
showSignup.addEventListener("click",function(event){
      event.preventDefault()
      loginSection.classList.add("hidden")
      signUpSection.classList.remove("hidden")
})

//show login form
showLogin.addEventListener("click",function(event){
     event.preventDefault()
     loginSection.classList.remove("hidden")
     signUpSection.classList.add("hidden")
})

// error helper functions
function showError(input,message){
     const errorE1=input.parentElement.querySelector(".error-message")
     errorE1.textContent=message
     input.classList.add("invalid");
}

function clearError(input){
    input.addEventListener("focus", function (event) {
        const errorE1=input.parentElement?.querySelector(".error-message");
        if(errorE1){
            errorE1.textContent="";
        }
        input.classList.remove("invalid")
    })
    
}


const allInputs=document.querySelectorAll("#login-form input,#signup-form input")
allInputs.forEach(clearError)

//validation helpers
function isValidEmail(email){
     const pattern=/^[^\s@]+@[^\s@]+\.[^\s@]+$/
     return pattern.test(email)
}


// login form logic
const loginForm=document.getElementById("login-form")
loginForm.addEventListener("submit",function(event){
     event.preventDefault()
     const email=document.getElementById("login-email")
     const password=document.getElementById("login-password")
     let isValid=true
      
     if(!isValidEmail(email.value.trim())){
         showError(email,"please enter a valid email address")
         isValid=false;
     }

     if(password.value.length<8){
         showError(password,"Password must be atleast 8 characters.")
         isValid=false
     }

     if(isValid){
        console.log("Login data",{
             email: email.value.trim(),
             password: password.value
        })

        alert("Login successful (demo")
     }
})



