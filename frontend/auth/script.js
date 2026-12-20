
console.log("Here")
import { api, saveToken, getSafeRedirect } from "../utils/api.js"
import { 
     setFormMessage,
     setLoading,
     validateName,
     validateEmail,
     hideError,
     showError,
     setupFormValidation
} from "../utils/utils.js"

const loginSection = document.getElementById("login-section")
const signupSection = document.getElementById("signup-section")
const showSignup = document.getElementById("show-signup")
const showLogin = document.getElementById("show-login")
//show sign up form
function showSignupView() {
     loginSection?.classList.add("hidden")
     signupSection?.classList.remove("hidden")
}


//show login form
function showLoginView() {
     loginSection?.classList.remove("hidden")
     signupSection?.classList.add("hidden")
}
showSignup.addEventListener("click", function (event) {
     event.preventDefault()
     showSignupView();
})
showLogin.addEventListener("click", function (event) {
     event.preventDefault()
     showLoginView();
})

//password visibility toggles
const toggleButtons = document.querySelectorAll(".toggle-password")
toggleButtons?.forEach(function (button) {
     const eyeOpen = button?.querySelector(".eye-open")
     const eyeClose = button?.querySelector(".eye-closed")
     button?.addEventListener("click", function () {
          const passwordInput = button?.previousElementSibling
          const isHidden = passwordInput?.type === "password"
          passwordInput.type = isHidden ? "text" : "password"
          eyeOpen?.classList.toggle("hidden", isHidden)
          eyeClose?.classList.toggle("hidden", !isHidden)
          button?.setAttribute("aria-label", isHidden ? "Hide password" : "Show password")
     })
})

//password rules and validators
const passwordRules = {
     length: (value) => value.length >= 8,
     uppercase: (value) => /[A-Z]/.test(value),
     number: (value) => /[0-9]/.test(value)
}

function updateRuleList(value) {
     const items = document.querySelectorAll("#password-rules li")
     items?.forEach(function (item) {
          const ruleName = item.dataset.rule;
          const passed = passwordRules[ruleName](value);
          item.classList.toggle("met", passed)
     })
}


function validateLoginPassword(input,silent=false) {
     if (input?.value === "") {
          if(!silent)showError(input, "Please enter your password")
          return false
     }
     hideError(input)
     return true;
}
function validateSignupPassword(input,silent=false) {
     const allRulesMet = Object.values(passwordRules).every(function (rule) {
          return rule(input?.value)
     })

     if (!allRulesMet) {
          if(!silent) showError(input, "Password does not meet all the rules")
          return false;
     }
     hideError(input)
     return true
}

function validateConfirm(confirmInput, passwordInput,silent=false) {
     if (confirmInput?.value === "" || confirmInput?.value !== passwordInput?.value) {
          if(!silent)showError(confirmInput, "Passwords do not match")
          return false
     }
     hideError(confirmInput)
     return true
}

const loginForm = document.getElementById("login-form")
const loginSubmitButton = loginForm?.querySelector(".btn")
const loginEmail = document.getElementById("login-email")
const loginPassword = document.getElementById("login-password")
const loginMessage=document.getElementById("login-form-message")

const signupForm = document.getElementById("signup-form")
const signupSubmitButton = signupForm.querySelector(".btn")
const signupFirstName = document.getElementById("signup-first-name")
const signupLastName = document.getElementById("signup-last-name")
const signupEmail = document.getElementById("signup-email")
const signupPassword = document.getElementById("signup-password")
const signupConfirm = document.getElementById("signup-confirm")
//setup login form validation
const refreshLoginBtn=setupFormValidation(loginForm,loginSubmitButton,[
         {input:loginEmail,validate:validateEmail},
         {input:loginPassword,validate:validateLoginPassword},
])
//setup signup form validation
const refreshSignupBtn=setupFormValidation(signupForm,signupSubmitButton,
     [
          {input:signupFirstName,validate:(el,silent)=>validateName(el,"First name",silent)},
          {input:signupLastName,validate:(el,silent)=>validateName(el,"Last name",silent)},
          {input:signupEmail,validate:validateEmail},
          {input:signupPassword,validate:validateSignupPassword},
          {input:signupConfirm,validate:(el,silent)=>validateConfirm(el,signupPassword,silent)}
     ]
)

signupPassword?.addEventListener("input", function () {
     updateRuleList(signupPassword?.value);
     if (signupConfirm?.value !== "") {
          validateConfirm(signupConfirm, signupPassword,false)
     }
     refreshSignupBtn()
})
// login form logic
loginForm?.addEventListener("submit", async function (event) {
  
     event.preventDefault()
     const emailOk = validateEmail(loginEmail)
     const passwordOk = validateLoginPassword(loginPassword)
     if (!emailOk || !passwordOk) return
     
     setFormMessage(loginMessage, "", "")
     setLoading(loginSubmitButton, true, "Loggin in...")
     try {
          const result = await api.post("/auth/login",
               {
                    email: loginEmail.value.trim(),
                    password: loginPassword.value.trim()
               },
               {
                    auth: false
               })

          if (result.token) {
               saveToken(result.token)
          }
          
          window.location.href = getSafeRedirect()
     } catch (error) {
          setFormMessage(loginMessage, error.message, "error")
     } finally {
          setLoading(loginSubmitButton, false, "Log in")
          refreshLoginBtn()
     }
})

//sign up form logic
const signupMessage = document.getElementById("signup-form-message")
signupForm.addEventListener("submit", async function (event) {
     event.preventDefault();
     const firstNameOk = validateName(signupFirstName, "First name")
     const lastNameOk = validateName(signupLastName, "Last name")
     const emailOk=validateEmail(signupEmail)
     const passwordOk = validateSignupPassword(signupPassword)
     const confirmOk = validateConfirm(signupConfirm, signupPassword)
     if (!(firstNameOk && lastNameOk && passwordOk && confirmOk && emailOk)) {
          return
     }
     
     setFormMessage(signupMessage, "", "")
     setLoading(signupSubmitButton, true, "Creating account")
     try {

          await api.post("/auth/register", {
               firstName: signupFirstName !== null ? signupFirstName.value.trim() : null,
               lastName: signupLastName !== null ? signupLastName.value.trim() : null,
               email: signupEmail !== null ? signupEmail.value.trim() : null,
               password: signupPassword !== null ? signupPassword.value.trim() : null
          }, {
               auth: false
          })

          signupForm.reset()
          updateRuleList("")
          refreshSignupBtn()
          showLoginView();
          setFormMessage(loginMessage, "Account created. Please log in.", "success")

     } catch (error){
          setFormMessage(signupMessage, error.message, "error")
     } finally {
          setLoading(signupSubmitButton, false, "sign up")
          refreshSignupBtn()
     }
})

