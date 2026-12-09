
import { api, saveToken, getSafeRedirect } from "../utils/api.js"
import {setFormMessage,setLoading} from "../utils/utils.js"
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
// error helper functions
function showError(input, message) {
     const formGroup = input?.closest(".form-group")
     const errorEl = formGroup?.querySelector(".error-message")
     errorEl.textContent = message
     input?.classList.add("invalid");
}
function clearError(input) {
     input.addEventListener("focus", function (event) {
          const formGroup = input?.closest(".form-group")
          const errorEl = formGroup?.querySelector(".error-message");
          if (errorEl) {
               errorEl.textContent = "";
          }
          input.classList.remove("invalid")
     })
}
const allInputs = document.querySelectorAll("#login-form input,#signup-form input")
allInputs?.forEach(clearError)
//validation helpers
function isValidEmail(email) {
     const pattern = /^[^\s@]+@[^\s@]+\.[^\s@]+$/
     return pattern.test(email)
}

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

function validateName(input, message) {
     if (input?.value.trim().length < 2) {
          showError(input, message + " is required")
          return false
     }
     return true
}
function validateEmail(input) {
     if (!isValidEmail(input?.value.trim())) {
          showError(input, "please enter a valid email address")
          return false
     }
     return true
}
function validateLoginPassword(input) {
     if (input?.value === "") {
          showError(input, "Please enter your password")
          return false
     }
     return true;
}
function validateSignupPassword(input) {
     const allRulesMet = Object.values(passwordRules).every(function (rule) {
          return rule(input?.value)
     })

     if (!allRulesMet) {
          showError(input, "Password does not meet all the rules")
          return false;
     }
     return true
}

function validateConfirm(confirmInput, passwordInput) {
     if (confirmInput?.value === "" || confirmInput?.value !== passwordInput?.value) {
          showError(confirmInput, "Passwords do not match")
          return false
     }
     return true
}

function attachLiveValidation(input, validate) {
     input?.addEventListener("blur", function () {
          validate(input)
     })

     input?.addEventListener("input", function () {
          if (input?.classList.contains("invalid")) {
               validate(input)
          }
     })
}
const loginEmail = document.getElementById("login-email")
const loginPassword = document.getElementById("login-password")
const signupFirstName = document.getElementById("signup-first-name")
const signupLastName = document.getElementById("signup-last-name")
const signupEmail = document.getElementById("signup-email")
const signupPassword = document.getElementById("signup-password")
const signupConfirm = document.getElementById("signup-confirm")

attachLiveValidation(loginEmail, validateEmail)
attachLiveValidation(loginPassword, validateLoginPassword)
attachLiveValidation(signupFirstName, function () {
     return validateName(signupFirstName, "First name")
})

attachLiveValidation(signupLastName, function () {
     return validateName(signupLastName, "Last name")
})
attachLiveValidation(signupEmail, validateEmail)
attachLiveValidation(signupPassword, validateSignupPassword)
attachLiveValidation(signupConfirm, function (input) {
     return validateConfirm(input, signupPassword)
})
signupPassword?.addEventListener("input", function () {
     updateRuleList(signupPassword?.value);
     if (signupConfirm?.value !== "") {
          validateConfirm(signupConfirm, signupPassword)
     }

})
// login form logic
const loginForm = document.getElementById("login-form")
const loginMessage = document.getElementById("login-form-message")
loginForm?.addEventListener("submit", async function (event) {
     event.preventDefault()
     const emailOk = validateEmail(loginEmail)
     const passwordOk = validateLoginPassword(loginPassword)
     if (!emailOk || !passwordOk) {
          return
     }
     const submitButton = loginForm?.querySelector(".btn")
     setFormMessage(loginMessage, "", "")
     setLoading(submitButton, true, "Loggin in...")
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
               console.log("Here before")
               saveToken(result.token)
               console.log("Here after")
          }
          window.location.href = getSafeRedirect()
     } catch (error) {
          setFormMessage(loginMessage, error.message, "error")
     } finally {
          setLoading(submitButton, false, "Log in")
     }
})
//sign up form logic
const signupForm = document.getElementById("signup-form")
const signupMessage = document.getElementById("signup-form-message")
signupForm.addEventListener("submit", async function (event) {
     event.preventDefault();
     const firstNameOk = validateName(signupFirstName, "First name")
     const lastNameOk = validateName(signupLastName, "Last name")
     const passwordOk = validateSignupPassword(signupPassword)
     const confirmOk = validateConfirm(signupConfirm, signupPassword)
     if (!(firstNameOk && lastNameOk && passwordOk && confirmOk)) {
          return
     }
     const submitButton = signupForm.querySelector(".btn")
     setFormMessage(signupMessage, "", "")
     setLoading(submitButton, true, "Creating account")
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
          showLoginView();
          setFormMessage(loginMessage, "Account created. Please log in.", "success")

     } catch (error) {
          setFormMessage(signupMessage, error.message, "error")
     } finally {
          setLoading(submitButton, false, "sign up")
     }
})

