# 🚀 Gemini Terminal Chat

A premium **AI-powered terminal chatbot** built with **Spring Boot** and **Spring AI**, using **Google Vertex AI Gemini** as the language model backend. Chat with Gemini directly from your terminal with a beautiful, color-rich CLI experience.

![Java](https://img.shields.io/badge/Java-21-orange?style=flat-square&logo=openjdk)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.x-brightgreen?style=flat-square&logo=springboot)
![Spring AI](https://img.shields.io/badge/Spring%20AI-2.0.0--M3-blue?style=flat-square)
![Vertex AI](https://img.shields.io/badge/Google%20Vertex%20AI-Gemini-red?style=flat-square&logo=google)
![License](https://img.shields.io/badge/license-MIT-lightgrey?style=flat-square)

---

## ✨ Features

- 🤖 **Gemini AI** — Powered by Google Vertex AI (`gemini-2.5-flash` model)
- 🎨 **Premium Terminal UI** — 256-color ANSI palette, box-drawing characters
- 📝 **Markdown Rendering** — Headers, bold, italic, inline code, bullet lists
- 🖥️ **Syntax Highlighted Code Blocks** — Highlighted keywords for Python, Java, JavaScript & more
- 📊 **Token Usage Display** — Prompt / Response / Total token count after every reply
- ⠿ **Thinking Indicator** — Real-time "Generating response..." feedback
- 🔁 **Streaming Response** — Full response buffered then rendered cleanly

---

## 📸 Preview

```
  ╔════════════════════════════════════════════════════════╗
  ║       🚀  GEMINI AI  •  ULTIMATE TERMINAL CHATBOT  🚀  ║
  ║          Powered by Google Vertex AI  •  Spring AI      ║
  ║       Type your question below. Type 'exit' to quit.    ║
  ╚════════════════════════════════════════════════════════╝

 ❯ You 👤  > python simple calculator

 🤖 GEMINI
 Here's a simple Python calculator:

 ╭─ 📝 PYTHON ───────────────────────────────────────────────────────────────╮
 │ def calculator():                                                          │
 │     num1 = float(input("Enter first number: "))                           │
 │     ...                                                                    │
 ╰────────────────────────────────────────────────────────────────────────────╯

────────────────────────────────────────────────────────────────────────────────
 📊 Tokens  │  Prompt: 12  │  Response: 320  │  Total: 332
────────────────────────────────────────────────────────────────────────────────
```

---

## 🛠️ Tech Stack

| Technology | Version | Purpose |
|---|---|---|
| Java | 21 | Language |
| Spring Boot | 4.0.4 | Application Framework |
| Spring AI | 2.0.0-M3 | AI Abstraction Layer |
| Google Vertex AI | Gemini 2.5 Flash | LLM Backend |
| Project Reactor | (via WebFlux) | Streaming Support |
| Maven | 3.x | Build Tool |

---

## ⚙️ Setup & Installation

### Prerequisites

- Java 21+
- Maven 3.x
- A **Google Cloud Project** with:
  - ✅ Vertex AI API **enabled**
  - ✅ A **Service Account** with `Vertex AI User` role
  - ✅ A downloaded **Service Account JSON key**

### 1️⃣ Clone the Repository

```bash
git clone https://github.com/YOUR_USERNAME/gemini-terminal-chat.git
cd gemini-terminal-chat
```

### 2️⃣ Configure Application Properties

Copy the template and fill in your details:

```bash
cp src/main/resources/application.properties.template src/main/resources/application.properties
```

Edit `application.properties`:

```properties
spring.ai.vertex.ai.gemini.project-id=YOUR_GCP_PROJECT_ID
spring.ai.vertex.ai.gemini.location=us-central1
spring.ai.vertex.ai.gemini.credentials-uri=file:/absolute/path/to/your-key.json
spring.ai.vertex.ai.gemini.chat.options.model=gemini-2.5-flash
spring.ai.vertex.ai.gemini.transport=rest
```

### 3️⃣ Enable Vertex AI API

Go to the Google Cloud Console and enable the API for your project:

```
https://console.developers.google.com/apis/api/aiplatform.googleapis.com/overview?project=YOUR_PROJECT_ID
```

### 4️⃣ Run the Chatbot

```bash
mvn spring-boot:run
```

---

## 💬 Usage

| Command | Action |
|---|---|
| Type any message | Send a message to Gemini |
| `exit` | Quit the chatbot |

---

## 🔐 Security Note

> **Never commit your `application.properties` or Service Account JSON keys to Git!**
>
> Both files are already added to `.gitignore` by default in this project.
> Use `application.properties.template` as a reference for setting up locally.

---

## 📁 Project Structure

```
gemini-terminal-chat/
├── src/
│   └── main/
│       ├── java/com/chatbot/chatbot/
│       │   └── ChatbotApplication.java   # Main app + CLI logic
│       └── resources/
│           ├── application.properties          # (gitignored - your config)
│           └── application.properties.template # Safe template to share
├── pom.xml
└── README.md
```

---

## 📄 License

This project is licensed under the **MIT License**.
