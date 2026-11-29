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
     length: (value)=>value.length>=8,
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


function validateName(input,message){
     if(input.value.trim().length<2){
         showError(input,message+" is required")
         return false
        }
     return true
}

function validateEmail(input){
      if(!isValidEmail(input.value.trim())){
         showError(input,"please enter a valid email address")
         return false
        }
        return true
    }

function validateLoginPassword(input){
     if(input.value===""){
         showError(input,"Please enter your password")
         return false
     }
     return true;
}

function validateSignupPassword(input){
     const allRulesMet=Object.values(passwordRules).every(function(rule){
         return rule(input.value)
        })

     if(!allRulesMet){
        showError(input,"Password does not meet all the rules")
        return false;
    }
     return true
}

function validateConfirm(confirmInput,passwordInput){
     if(confirmInput.value==="" || confirmInput.value !==passwordInput.value){
         showError(confirmInput,"Passwords do not match")
         return false
        }

        return true
}

function attachLiveValidation(input,validate){
     input.addEventListener("blur",function(){
           validate(input)
     })
      
     input.addEventListener("input",function(){
          if(input.classList.contains("invalid")){
             validate(input)
          }
     })
}


const loginEmail=document.getElementById("login-email")
const loginPassword=document.getElementById("login-password")

const firstName=document.getElementById("signup-first-name")
const lastName=document.getElementById("signup-last-name")
const signupEmail=document.getElementById("signup-email")
const signupPassword=document.getElementById("signup-password")
const signupConfirm=document.getElementById("signup-confirm")

attachLiveValidation(loginEmail,validateEmail)
attachLiveValidation(loginPassword,validateLoginPassword)
attachLiveValidation(firstName,function(){
    return validateName(firstName,"First name")
})

attachLiveValidation(lastName,function(){
     return validateName(lastName,"Last name")
})

attachLiveValidation(signupEmail,validateEmail)
attachLiveValidation(signupPassword,validateSignupPassword)
attachLiveValidation(signupConfirm,function(input){
      return validateConfirm(input,signupPassword)
})
signupPassword.addEventListener("input",function(){
      updateRuleList(signupPassword.value);
      if(signupConfirm.value !==""){
         validateConfirm(signupConfirm,signupPassword)
      }

})
// login form logic
const loginForm=document.getElementById("login-form")
loginForm.addEventListener("submit",function(event){
     event.preventDefault()

      const emailOk=validateEmail(loginEmail)
      if(emailOk){
         alert("Login successful")
      }
})

//sign up form logic
const signUpForm=document.getElementById("signup-form")
signUpForm.addEventListener("submit",function(event){
    
     event.preventDefault();

     const firstNameOk=validateName(firstName,"First name")
     const lastNameOk=validateName(lastName,"Last name")
     const passwordOk=validateSignupPassword(signupPassword)
     const confirmOk=validateConfirm(signupConfirm,signupPassword)

     if(firstNameOk && lastNameOk && passwordOk && confirmOk){
          alert("account created successfully")
     }
})
