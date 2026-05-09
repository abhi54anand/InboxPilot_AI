# InboxPilot AI

InboxPilot AI is a modern, full-stack AI-powered email assistant platform. It helps users manage their emails by providing AI-generated reply suggestions, smart email summarization, and automatic priority classification.

## Showcase

### 📊 Smart Dashboard
View real-time statistics, email volume trends, and priority breakdowns using beautiful charts.
![InboxPilot AI Dashboard](ss1.jpg)

### 📥 Intelligent Inbox
Paginated email list with unread indicators and AI priority classification.
![Inbox Priority View](ss2.jpg)

### ✨ AI Reply Suggestions
Automatically generates Professional, Concise, and Friendly reply drafts using the Google Gemini API.
![AI Reply Suggestions](ss3.jpg)

### 📋 AI Summarization
Extracts key bullet points, action items, and deadlines from long email threads.
![AI Email Summary](ss4.jpg)

## Features

- **Smart Dashboard**: View real-time statistics, email volume trends, and priority breakdowns.
- **AI Reply Suggestions**: Generate Professional, Concise, and Friendly reply drafts instantly.
- **AI Summarization**: Get key bullet points, action items, and deadlines from long emails.
- **Priority Classification**: Categorize emails into Urgent, Important, or Informational using AI.
- **Dark Mode UI**: A premium SaaS dashboard experience built with TailwindCSS and React.
- **Secure Authentication**: JWT-based stateless authentication with Spring Security.

## Tech Stack

### Frontend
- **Framework**: React 18 (Vite)
- **Styling**: TailwindCSS
- **Routing**: React Router v6
- **Charts**: Recharts
- **Icons**: Lucide React
- **API Client**: Axios

### Backend
- **Framework**: Spring Boot 3.2.5
- **Security**: Spring Security 6 + JWT
- **Database**: H2 In-Memory Database (can be easily swapped to PostgreSQL)
- **AI Integration**: Google Gemini API via REST (`gemini-2.5-flash`)
