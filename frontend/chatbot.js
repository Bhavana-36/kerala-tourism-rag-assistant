const chatbotBox = document.getElementById("chatbot-box");
const toggleBtn = document.getElementById("chatbot-toggle");
const closeBtn = document.getElementById("close-chat");
const messages = document.getElementById("chat-messages");
const suggestionsDiv = document.getElementById("suggestions");
const fullscreenBtn = document.getElementById("fullscreen-btn");

// FULLSCREEN TOGGLE
fullscreenBtn.onclick = () => {
    chatbotBox.classList.toggle("fullscreen");

    // icon change
    if (chatbotBox.classList.contains("fullscreen")) {
        fullscreenBtn.textContent = "🗗"; // minimize
    } else {
        fullscreenBtn.textContent = "⛶"; // fullscreen
    }
};

// ---------------- OPEN / CLOSE ----------------
toggleBtn.onclick = () => {
    chatbotBox.classList.add("show");
};

closeBtn.onclick = () => {
    chatbotBox.classList.remove("show");
};

// ---------------- WELCOME MESSAGE ----------------
window.onload = () => {

    setTimeout(() => {
        // 🔥 OPEN CHATBOT AUTOMATICALLY
        chatbotBox.classList.add("show");

        // Optional welcome message
        addBotMessage("Hi 👋 I’m here to help you explore Kerala tourism!");

        showSuggestions(["Munnar", "Alleppey", "Wayanad"]);

    }, 2000); // 2 seconds delay
};


// ---------------- USER MESSAGE ----------------
function addUserMessage(text) {
    const msg = document.createElement("div");
    msg.className = "user";
    msg.innerText = text;

    messages.appendChild(msg);
    messages.scrollTop = messages.scrollHeight;
}

// ---------------- BOT MESSAGE (CREATOR ONLY) ----------------
function createBotMessage() {
    const msg = document.createElement("div");
    msg.className = "bot";

    messages.appendChild(msg);

    // 🔥 force UI render BEFORE typing starts
    requestAnimationFrame(() => {
        messages.scrollTop = messages.scrollHeight;
    });

    return msg;
}

// ---------------- SIMPLE BOT MESSAGE ----------------
function addBotMessage(text) {
    const msg = document.createElement("div");
    msg.className = "bot";
    msg.innerText = text;

    messages.appendChild(msg);
    messages.scrollTop = messages.scrollHeight;
}

// ---------------- TYPING EFFECT ----------------
function streamMessage(element, text) {

    text = text
    .replace(/([a-z])([A-Z])/g, "$1 $2")
    .replace(/:/g, ": ")
    .replace(/-/g, "\n- ")
    .replace(/\s+/g, " ")
    .trim();

    let i = 0;

    function type() {
        if (i < text.length) {
            element.innerText += text.charAt(i);
            i++;
            messages.scrollTop = messages.scrollHeight;
            setTimeout(type, 8);
        }
    }

    type();
}
// ---------------- TYPING INDICATOR ----------------
function showTyping() {
    const typing = document.createElement("div");
    typing.className = "bot";
    typing.id = "typing";
    typing.innerHTML = "typing...";
    typing.style.opacity = "0.6";

    messages.appendChild(typing);
    messages.scrollTop = messages.scrollHeight;
}

function removeTyping() {
    const typing = document.getElementById("typing");
    if (typing) typing.remove();
}

// ---------------- SUGGESTIONS ----------------
function showSuggestions(list) {
    suggestionsDiv.innerHTML = "";

    list.forEach(item => {
        const btn = document.createElement("div");
        btn.className = "suggestion";
        btn.innerText = item;
        btn.onclick = () => sendMessage(item);
        suggestionsDiv.appendChild(btn);
    });
}

// ---------------- MAIN SEND FUNCTION ----------------
function sendMessage(text = null) {
    const input = document.getElementById("user-input");
    const userText = text || input.value;

    if (!userText.trim()) return;

    addUserMessage(userText);
    input.value = "";

    showTyping();

    fetch("http://localhost:8080/chat", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ message: userText })
    })
    .then(res => res.text())
    .then(data => {

        removeTyping();

        // 🔥 create bot bubble FIRST
        const botMsg = createBotMessage();

        // 🔥 THEN stream text
        streamMessage(botMsg, data);

        // suggestions
        if (userText.toLowerCase().includes("munnar")) {
            showSuggestions([
                "Best time for Munnar",
                "How to reach Munnar",
                "Places in Munnar"
            ]);
        } else {
            showSuggestions(["Munnar", "Alleppey", "Wayanad"]);
        }
    })
    .catch(err => {
        console.error(err);
        removeTyping();
        addBotMessage("⚠️ Something went wrong. Try again.");
    });
}
