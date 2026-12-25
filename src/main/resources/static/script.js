// ==========================================
// THE SPIDER AI ASSISTANT
// ==========================================

const userInput = document.getElementById("userInput");
const chatBox = document.getElementById("chatBox");

const sendButton = document.getElementById("sendButton");
const micButton = document.getElementById("micButton");
const clearChatButton = document.getElementById("clearChatButton");

const CHAT_STORAGE_KEY = "spiderChatHistory";


// ==========================================
// CHAT HISTORY
// ==========================================

let chatHistory = [];

function saveChatHistory() {

    localStorage.setItem(
        CHAT_STORAGE_KEY,
        JSON.stringify(chatHistory)
    );
}


function loadChatHistory() {

    const savedChat = localStorage.getItem(CHAT_STORAGE_KEY);

    if (savedChat) {

        try {

            chatHistory = JSON.parse(savedChat);

            chatBox.innerHTML = "";

            chatHistory.forEach(message => {
                displayMessage(message.sender, message.text);
            });

        } catch (error) {

            console.error("Error loading chat history:", error);

            chatHistory = [];
        }
    }

    if (chatHistory.length === 0) {

        const welcomeMessage = {
            sender: "Spider",
            text: "Hello! I am THE SPIDER. Your personal AI assistant. How can I help you today?"
        };

        chatHistory.push(welcomeMessage);

        displayMessage(
            welcomeMessage.sender,
            welcomeMessage.text
        );

        saveChatHistory();
    }
}


// ==========================================
// DISPLAY MESSAGE
// ==========================================

function displayMessage(sender, text) {

    const messageDiv = document.createElement("div");

    messageDiv.classList.add("message");

    const avatar = document.createElement("div");

    avatar.classList.add("avatar");

    const messageContent = document.createElement("div");

    messageContent.classList.add("message-content");

    const senderLabel = document.createElement("span");

    senderLabel.classList.add("sender");

    const messageText = document.createElement("p");

    // Safely display text without interpreting it as HTML
    messageText.textContent = text;

    if (sender === "You") {

        messageDiv.classList.add("user-message");

        avatar.textContent = "👤";

        senderLabel.textContent = "YOU";

    } else {

        messageDiv.classList.add("spider-message");

        avatar.textContent = "🕷️";

        senderLabel.textContent = "SPIDER";
    }

    messageContent.appendChild(senderLabel);

    messageContent.appendChild(messageText);

    messageDiv.appendChild(avatar);

    messageDiv.appendChild(messageContent);

    chatBox.appendChild(messageDiv);

    chatBox.scrollTop = chatBox.scrollHeight;
}


// ==========================================
// SEND MESSAGE TO SPRING BOOT
// ==========================================

async function sendMessage() {

    const message = userInput.value.trim();

    if (message === "") {
        return;
    }

    // Save and display user message
    const userMessage = {
        sender: "You",
        text: message
    };

    chatHistory.push(userMessage);

    displayMessage(
        userMessage.sender,
        userMessage.text
    );

    saveChatHistory();

    userInput.value = "";

    sendButton.disabled = true;
    micButton.disabled = true;

    // Thinking indicator
    const thinkingMessage = document.createElement("div");

    thinkingMessage.classList.add("message", "spider-message");

    thinkingMessage.innerHTML = `
        <div class="avatar">🕷️</div>

        <div class="message-content">
            <span class="sender">SPIDER</span>
            <p class="thinking">🧠 Spider is thinking...</p>
        </div>
    `;

    chatBox.appendChild(thinkingMessage);

    chatBox.scrollTop = chatBox.scrollHeight;

    try {

        const response = await fetch("/api/spider/chat", {

            method: "POST",

            headers: {
                "Content-Type": "application/json"
            },

            body: JSON.stringify({
                message: message
            })

        });

        if (!response.ok) {
            throw new Error("Server error: " + response.status);
        }

        const data = await response.json();

        // Remove thinking indicator
        thinkingMessage.remove();

        // Display Spider response
        const spiderMessage = {
            sender: "Spider",
            text: data.response
        };

        chatHistory.push(spiderMessage);

        displayMessage(
            spiderMessage.sender,
            spiderMessage.text
        );

        saveChatHistory();

        // Speak Spider response
        speakSpider(spiderMessage.text);

    } catch (error) {

        thinkingMessage.remove();

        console.error("Error:", error);

        const errorMessage = {
            sender: "Spider",
            text: "Sorry, I couldn't connect to my AI brain. Please check whether the backend and Ollama are running."
        };

        chatHistory.push(errorMessage);

        displayMessage(
            errorMessage.sender,
            errorMessage.text
        );

        saveChatHistory();

    } finally {

        sendButton.disabled = false;
        micButton.disabled = false;

        userInput.focus();
    }
}


// ==========================================
// TEXT TO SPEECH
// ==========================================

function speakSpider(text) {

    if (!("speechSynthesis" in window)) {
        console.warn("Text-to-speech is not supported in this browser.");
        return;
    }

    // Cancel previous speech
    window.speechSynthesis.cancel();

    const speech = new SpeechSynthesisUtterance(text);

    speech.lang = "en-IN";

    speech.rate = 1;

    speech.pitch = 0.9;

    speech.volume = 1;

    window.speechSynthesis.speak(speech);
}


// ==========================================
// VOICE RECOGNITION
// ==========================================

function startListening() {

    const SpeechRecognition =
        window.SpeechRecognition ||
        window.webkitSpeechRecognition;

    if (!SpeechRecognition) {

        alert("Voice recognition is not supported in this browser. Please use Google Chrome.");

        return;
    }

    const recognition = new SpeechRecognition();

    recognition.lang = "en-IN";

    recognition.continuous = false;

    recognition.interimResults = false;

    micButton.classList.add("listening");

    micButton.textContent = "🔴";

    recognition.onstart = function() {

        console.log("Spider is listening...");

    };

    recognition.onresult = function(event) {

        const transcript =
            event.results[0][0].transcript;

        userInput.value = transcript;

        sendMessage();

    };

    recognition.onerror = function(event) {

        console.error("Voice recognition error:", event.error);

        alert("Microphone error: " + event.error);

    };

    recognition.onend = function() {

        micButton.classList.remove("listening");

        micButton.textContent = "🎙️";

    };

    recognition.start();
}


// ==========================================
// ENTER KEY SUPPORT
// ==========================================

userInput.addEventListener("keydown", function(event) {

    if (event.key === "Enter") {

        sendMessage();

    }

});


// ==========================================
// BUTTON EVENTS
// ==========================================

sendButton.addEventListener("click", sendMessage);

micButton.addEventListener("click", startListening);


// ==========================================
// CLEAR CHAT HISTORY
// ==========================================

clearChatButton.addEventListener("click", function() {

    const confirmClear = confirm(
        "Are you sure you want to clear your chat history?"
    );

    if (confirmClear) {

        chatHistory = [];

        localStorage.removeItem(CHAT_STORAGE_KEY);

        chatBox.innerHTML = "";

        loadChatHistory();

        window.speechSynthesis.cancel();

    }

});


// ==========================================
// INITIALIZE THE SPIDER
// ==========================================

window.addEventListener("load", function() {

    loadChatHistory();

    userInput.focus();

});