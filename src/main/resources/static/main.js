const chatLog = document.getElementById("chat-log");
const userInput = document.getElementById("user-input");
const sendButton = document.querySelector(".input-container button");

function sendMessage() {
  const message = userInput.value.trim();
  if (!message) return; // ignore empty messages

  // Display user's message
  displayMessage("user", message);
  // Call the server to get the chatbot's response
  getChatbotResponse(message);
  // Clear user input
  userInput.value = "";
}

function displayMessage(sender, message) {
  const messageElement = document.createElement("div");
  messageElement.classList.add("message", sender);
  // Wrap the message in a <p> tag (innerText keeps it safe from HTML injection)
  const messageParagraph = document.createElement("p");
  messageParagraph.innerText = message;
  messageElement.appendChild(messageParagraph);
  chatLog.appendChild(messageElement);
  // Keep the newest message in view
  chatLog.scrollTop = chatLog.scrollHeight;
  return messageElement;
}

function setBusy(busy) {
  sendButton.disabled = busy;
  userInput.disabled = busy;
  if (!busy) userInput.focus();
}

function getChatbotResponse(userMessage) {
  setBusy(true);
  const thinking = displayMessage("chatbot", "Thinking…");

  // Make a request to your server with the user's message
  fetch("/getChatbotResponse", {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify({ userMessage }),
  })
    .then((response) => response.json())
    .then((data) => {
      thinking.remove();
      // Display chatbot's response
      displayMessage("chatbot", data.chatbotResponse);
    })
    .catch((error) => {
      console.error("Error:", error);
      thinking.remove();
      displayMessage("chatbot", "Sorry, I couldn't reach the server. Is it still running?");
    })
    .finally(() => setBusy(false));
}

// Send with the Enter key as well as the Send button
userInput.addEventListener("keydown", (event) => {
  if (event.key === "Enter") sendMessage();
});
