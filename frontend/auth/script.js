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
    const formGroup=input.closest(".form-group")
     const errorE1=formGroup.querySelector(".error-message")
     errorE1.textContent=message
     input.classList.add("invalid");
}

function clearError(input){
    input.addEventListener("focus", function (event) {
        const formGroup=input.closest(".form-group")
        const errorE1=formGroup?.querySelector(".error-message");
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


//sign up form logic
const signUpForm=document.getElementById("signup-form")
signUpForm.addEventListener("submit",function(event){
    
     event.preventDefault();
     const firstName=document.getElementById("signup-first-name")
     const lastName=document.getElementById("signup-last-name")
     const email=document.getElementById("signup-email")
     const password=document.getElementById("signup-password")
     const confirm=document.getElementById("signup-confirm")
     
    let isValid=true
    if(firstName.value.trim().length<2){
         showError(firstName,"first name is required")
         isValid=false;
    }

    if(lastName.value.trim().length<2){
         showError(lastName,"last name is required")
         isValid=false
    }

    if(!isValidEmail(email.value.trim())){
         showError(email,"Please enter a valid email address")
         isValid=false;
    }

    if(password.value.length<8){
         showError(password,"Password must be at least 8 characters")
         isValid=false;
    }

    if(confirm.value!==password.value){
        showError(confirm,"passwords do not match")
        isValid=false
    }
     
    if(isValid){
        alert("account created successfully")
    }
 
})

const toggleButtons=document.querySelectorAll(".toggle-password")
toggleButtons.forEach(function (button){
    const eyeOpen = button.querySelector(".eye-open")
    const eyeClose = button.querySelector(".eye-closed")
     button.addEventListener("click",function(){
         const passwordInput=button.previousElementSibling
         const isHidden=passwordInput.type==="password"
         passwordInput.type=isHidden ? "text" : "password"
         eyeOpen.classList.toggle("hidden",isHidden)
         eyeClose.classList.toggle("hidden",!isHidden)
        button.setAttribute("aria-label",isHidden?"Hide password":"Show password")
     })
})

const passwordRules={
     length: (value)=>value.legth>=8,
     uppercase: (value)=>/[A-Z]/.test(value),
     number: (value)=>/[0-9]/.test(value)
}


function updateRuleList(value){
     const items=document.querySelectorAll("#password-rules li")
     items.forEach(function(item){
          const ruleName=item.dataset.rule;
          const passed=passwordRules[ruleName](value);
          item.classList.toggle("met",passed)
     })
}


