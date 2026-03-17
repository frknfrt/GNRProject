import React, { useRef, useState, useEffect } from "react";
import { startSession, submitAnswer } from "./Api";

export default function GnrSession() {
  const [started, setStarted] = useState(false);
  const [finished, setFinished] = useState(false);
  const [sentence, setSentence] = useState(null);
  const [input, setInput] = useState("");
  const [timer, setTimer] = useState(10);
  const [history, setHistory] = useState([]);
  const [result, setResult] = useState(null);

  const intervalRef = useRef(null);
  const startTimeRef = useRef(null);
  // Timer'ın güncel değerini takip etmek için ref
  const currentTimerRef = useRef(10);

  const tableHeaderStyle = {
    padding: "12px",
    textAlign: "left",
    borderBottom: "2px solid #ddd"
  };

  const tableCellStyle = {
    padding: "10px",
    fontSize: "15px"
  };

  async function handleStart() {
    const firstSentence = await startSession();
    setSentence(firstSentence);
    setStarted(true);
    startTimer();
  }

  function startTimer() {
    stopTimer(); // Varsa eskiyi temizle
    setTimer(10);
    currentTimerRef.current = 10;
    startTimeRef.current = Date.now();

    intervalRef.current = setInterval(() => {
      currentTimerRef.current -= 1;
      setTimer(currentTimerRef.current);

      if (currentTimerRef.current <= 0) {
        stopTimer();
        handleSubmit(true); // Süre bittiğinde otomatik gönder
      }
    }, 1000);
  }

  function stopTimer() {
    if (intervalRef.current) clearInterval(intervalRef.current);
  }

  async function handleSubmit(timeout = false) {
    if (!sentence || result) return; // Zaten cevaplanmışsa durdur

    stopTimer();
    const responseTime = timeout ? 3000 : (Date.now() - startTimeRef.current);
    const userText = timeout ? "(Süre Doldu)" : input;

    try {
      // Not: backend sentence.order bekliyor olabilir, API'ye göre güncelledim
      const res = await submitAnswer(
        sentence.order,
        userText,
        responseTime
      );
     setHistory(prev => [{
          turkish: sentence.turkish,
          userAnswer: userText,
          correctAnswer: res.correctAnswer,
          isCorrect: res.correct,
          isTimeout: timeout
        }, ...prev]);

      setResult({
        correct: res.correct,
        correctAnswer: res.correctAnswer
      });

      if (res.sessionFinished && res.nextSentence === null) {
        setTimeout(() => setFinished(true), 2000);
        return;
      }

      // 1.5 saniye sonucu göster sonra otomatik geç
      setTimeout(() => {
        setSentence(res.nextSentence);
        setInput("");
        setResult(null);
        startTimer();
      }, 1500);

    } catch (error) {
      console.error("Cevap gönderilemedi:", error);
    }
  }

  if (!started) return (
    <div style={{ textAlign: 'center', marginTop: 50 }}>
      <button onClick={handleStart} style={{ padding: '10px 20px', fontSize: 18 }}>
        Eğitimi Başlat (GNR)
      </button>
    </div>
  );

  if (finished) return (
    <div style={{ textAlign: 'center', marginTop: 50 }}>
      <h2>Tebrikler! Oturum Tamamlandı.</h2>
      <button onClick={() => window.location.reload()}>Tekrar Başla</button>
    </div>
  );

  return (
    <div style={{ padding: 40, maxWidth: 500, margin: 'auto', textAlign: 'center' }}>
      <div style={{ marginBottom: 20, fontSize: 24 }}>
        <strong>{sentence?.turkish}</strong>
      </div>

      <div style={{ color: timer <= 1 ? 'red' : 'black', fontSize: 20 }}>
        Süre: {timer}s
      </div>

      <input
        autoFocus
        value={input}
        onChange={e => setInput(e.target.value)}
        disabled={result !== null}
        onKeyDown={(e) => e.key === 'Enter' && handleSubmit(false)}
        style={{ width: '100%', padding: 10, margin: '20px 0', fontSize: 18 }}
        placeholder="İngilizcesini yazın..."
      />

      <button
        onClick={() => handleSubmit(false)}
        disabled={result !== null}
        style={{ padding: '10px 30px', cursor: 'pointer' }}
      >
        Gönder
      </button>

      {result && (
        <div style={{
          marginTop: 20,
          padding: 15,
          borderRadius: 8,
          backgroundColor: result.correct ? "#e6fffa" : "#fff5f5",
          color: result.correct ? "green" : "red",
          fontWeight: "bold",
          border: `1px solid ${result.correct ? "green" : "red"}`
        }}>
          {result.correct ? "✓ Doğru!" : "✗ Yanlış veya Süre Doldu!"}
          <div style={{ fontSize: 22, marginTop: 5 }}>{result.correctAnswer}</div>
        </div>
      )}
      {/* Cevap Geçmişi Tablosu */}
      {history.length > 0 && (
        <div style={{ marginTop: 40, borderTop: "2px solid #eee", paddingTop: 20 }}>
          <h3>Oturum Geçmişi</h3>
          <table style={{ width: "100%", borderCollapse: "collapse", marginTop: 10 }}>
            <thead>
              <tr style={{ backgroundColor: "#f8f9fa" }}>
                <th style={tableHeaderStyle}>Türkçe</th>
                <th style={tableHeaderStyle}>Cevabınız</th>
                <th style={tableHeaderStyle}>Doğru Cevap</th>
              </tr>
            </thead>
            <tbody>
              {history.map((item, index) => (
                <tr key={index} style={{ borderBottom: "1px solid #eee" }}>
                  <td style={tableCellStyle}>{item.turkish}</td>
                  <td style={{
                    ...tableCellStyle,
                    color: item.isCorrect ? "green" : "red",
                    fontWeight: "bold"
                  }}>
                    {item.userAnswer}
                  </td>
                  <td style={{ ...tableCellStyle, color: "green" }}>
                    {item.correctAnswer}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </div>
  );
}