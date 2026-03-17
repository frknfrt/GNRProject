const API = "http://localhost:8080/api/session"

export async function startSession() {

  const res = await fetch(`${API}/start`)

  return await res.json()
}

export async function submitAnswer(
  sentenceOrder,
  userAnswer,
  responseTimeMs
) {

  const res = await fetch(`${API}/answer`, {

    method: "POST",

    headers: {
      "Content-Type": "application/json"
    },

    body: JSON.stringify({

      sentenceOrder,
      userAnswer,
      responseTimeMs

    })

  })

  return await res.json()
}