import request from './request'

export function askQuestion(data) {
  return request.post('/chat/sync-ask', data)
}

export function askQuestionStream(data) {
  return fetch('/api/chat/ask', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json', 'Authorization': `Bearer ${localStorage.getItem('token')}` },
    body: JSON.stringify(data),
  })
}

export function getChatHistory(userId) {
  return request.get(`/chat/history/${userId}`)
}
